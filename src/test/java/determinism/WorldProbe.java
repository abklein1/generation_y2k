package determinism;

import config.DemographicsLoader;
import config.SchoolFundingModel;
import config.TownDemographics;
import entity.Radio.Radio;
import entity.Rooms.AthleticField;
import entity.Rooms.Auditorium;
import entity.Rooms.Gym;
import entity.Rooms.LibraryR;
import entity.Rooms.Room;
import entity.Staff;
import entity.StandardSchool;
import entity.Student;
import entity.Time;
import entity.Town;
import entity.Weather;
import save.SaveGameData;
import save.SaveGameService;
import save.SaveGameSession;
import simulation.EntityStateManager;
import simulation.RoomOccupancyManager;
import simulation.SimulationEngine;
import simulation.TransitAssigner;
import utility.CellPhoneAssignmentService;
import utility.CliqueAssigner;
import utility.Director;
import utility.GameLogger;
import utility.GameRandom;
import utility.Inspector;
import utility.LessonPlanGenerator;
import utility.OrientationAssigner;
import utility.RadioStationGenerator;
import utility.Randomizer;
import utility.RomanceAssigner;
import utility.RoomConnector;
import utility.RoomNameGenerator;
import utility.SchoolAssignmentService;
import utility.SchoolHistoryGenerator;
import utility.SiblingGenerator;
import utility.SocialLinkConnector;
import utility.StudentPopGenerator;
import utility.TownPopulationGenerator;
import utility.TraversalStorage;
import utility.personality.PersonalityTraitAssigner;
import view.GameView;

import javax.swing.JTextArea;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Writer;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static constants.SimConstants.STARTING_YEAR;

/**
 * Investigation tool: generates a world from a seed, writes a canonical
 * dump of it, and compares two such dumps.
 *
 * <pre>
 * WorldProbe gen &lt;seed&gt; &lt;burn&gt; &lt;outDir&gt; [--trace] [--full] [--runs N] [--ticks N]
 *                [--students N] [--staff N] [--save-at N] [--resave-at N]
 * WorldProbe resume &lt;saveFile&gt; &lt;ticks&gt; &lt;outDir&gt; [--trace] [--full]
 * WorldProbe compare &lt;dirA&gt; &lt;dirB&gt;
 * </pre>
 *
 * <p>With {@code --save-at N} the run saves the game after N ticks and then
 * continues twice to {@code --ticks}: once in the game that was saved
 * ({@code outDir/original}) and once in a game loaded from the save file
 * ({@code outDir/loaded}). Comparing those two directories shows whether a
 * loaded game continues exactly like the one that was saved. {@code resume}
 * does the loaded half on its own (for {@code ticks} more ticks), so the
 * load can also be checked in a separate JVM.</p>
 *
 * <p>With {@code --resave-at N} as well, the loaded game is saved again at
 * tick N and a third game is loaded from that save
 * ({@code outDir/reloaded}), which checks that a game that was itself
 * loaded can be saved and loaded again.</p>
 */
public final class WorldProbe {

    public static void main(String[] args) throws Exception {
        if (args.length >= 3 && args[0].equals("compare")) {
            compare(Path.of(args[1]), Path.of(args[2]));
            return;
        }
        boolean resume = args[0].equals("resume");
        long seed = resume ? 0L : Long.parseLong(args[1]);
        int burn = resume ? 0 : Integer.parseInt(args[2]);
        Path saveFile = resume ? Path.of(args[1]) : null;
        Path outDir = Path.of(args[3]);
        boolean trace = false;
        boolean full = false;
        int runs = 1;
        int ticks = resume ? Integer.parseInt(args[2]) : 0;
        int students = 0;
        int staff = 0;
        int saveAt = 0;
        int resaveAt = 0;
        for (int i = 4; i < args.length; i++) {
            switch (args[i]) {
                case "--trace" -> trace = true;
                case "--full" -> full = true;
                case "--runs" -> runs = Integer.parseInt(args[++i]);
                case "--ticks" -> ticks = Integer.parseInt(args[++i]);
                case "--students" -> students = Integer.parseInt(args[++i]);
                case "--staff" -> staff = Integer.parseInt(args[++i]);
                case "--save-at" -> saveAt = Integer.parseInt(args[++i]);
                case "--resave-at" -> resaveAt = Integer.parseInt(args[++i]);
                default -> throw new IllegalArgumentException(args[i]);
            }
        }
        if (saveAt > 0 && saveAt >= ticks) {
            throw new IllegalArgumentException("--save-at must be smaller than --ticks");
        }
        if (resaveAt > 0 && (saveAt <= 0 || resaveAt <= saveAt || resaveAt >= ticks)) {
            throw new IllegalArgumentException("--resave-at must lie between --save-at and --ticks");
        }
        final boolean traceFinal = trace;
        final boolean fullFinal = full;
        final int runsFinal = runs;
        final int ticksFinal = ticks;
        final int studentsFinal = students;
        final int staffFinal = staff;
        final int saveAtFinal = saveAt;
        final int resaveAtFinal = resaveAt;
        try {
            onDeepStack(() -> {
                if (resume) {
                    Files.createDirectories(outDir);
                    new WorldProbe(0L, outDir, traceFinal, fullFinal, ticksFinal, 0, 0, 0)
                            .resume(saveFile, ticksFinal, "at-save", null);
                    return null;
                }
                // Shift this thread's identity-hash sequence so every object
                // gets a different hash code than in a run with another burn.
                long sink = 0;
                for (int i = 0; i < burn; i++) {
                    sink += new Object().hashCode();
                }
                for (int run = 1; run <= runsFinal; run++) {
                    Path dir = runsFinal == 1 ? outDir : outDir.resolve("run" + run);
                    Files.createDirectories(dir);
                    WorldProbe probe = new WorldProbe(seed, dir, traceFinal, fullFinal, ticksFinal,
                            studentsFinal, staffFinal, saveAtFinal);
                    probe.resaveAt = resaveAtFinal;
                    probe.measureSaves = true;
                    probe.run();
                }
                if (sink == 42) {
                    System.out.println();
                }
                return null;
            });
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }

    /**
     * What a save/load round trip produced: one hash per fingerprint section,
     * keyed {@code phase/section}, for the game that was never loaded, the
     * game loaded from the first save, and the game loaded from the save
     * that the loaded game made in turn.
     *
     * <p>Phases: {@code at-save} (the first save point), {@code at-resave}
     * (the second) and {@code ticks} (the end). {@code reloaded} only exists
     * from the second save point on, so it has no {@code at-save} entries.</p>
     */
    public record RoundTrip(Map<String, String> original, Map<String, String> loaded,
            Map<String, String> reloaded) {
    }

    /**
     * Generates a world, runs it for {@code saveAt} ticks, saves it, and
     * continues to {@code ticks} three ways: in the game that was saved, in
     * a game loaded from the save file, and in a game loaded from a second
     * save that the loaded game makes at tick {@code resaveAt}. All three
     * must agree wherever they overlap.
     */
    public static RoundTrip saveLoadRoundTrip(long seed, Path dir, int saveAt, int resaveAt, int ticks,
            int students, int staff) throws Exception {
        if (saveAt <= 0 || resaveAt <= saveAt || resaveAt >= ticks) {
            throw new IllegalArgumentException("need 0 < saveAt < resaveAt < ticks");
        }
        Files.createDirectories(dir);
        return onDeepStack(() -> {
            try {
                WorldProbe probe = new WorldProbe(seed, dir, false, false, ticks, students, staff, saveAt);
                probe.resaveAt = resaveAt;
                probe.run();
            } finally {
                GameLogger.reset();
            }
            List<String> phases = List.of("at-save", "at-resave", "ticks");
            return new RoundTrip(readSummaries(dir.resolve("original"), phases),
                    readSummaries(dir.resolve("loaded"), phases),
                    readSummaries(dir.resolve("reloaded"), phases));
        });
    }

    private static Map<String, String> readSummaries(Path dir, List<String> phases) throws IOException {
        Map<String, String> result = new LinkedHashMap<>();
        for (String phase : phases) {
            Path summary = dir.resolve(phase + "-summary.txt");
            if (Files.exists(summary)) {
                readSummary(summary).forEach((section, hash) -> result.put(phase + "/" + section, hash));
            }
        }
        return result;
    }

    /**
     * Generates a world in this JVM, optionally runs the simulation, and
     * returns one hash per fingerprint section, keyed {@code phase/section}
     * (phases: {@code gen}, {@code init}, {@code ticks}). Two calls with the
     * same arguments must return equal maps.
     *
     * @param students enrolled student target, or 0 for the default town
     * @param staff    staff target, or 0 for the default town
     */
    public static Map<String, String> fingerprints(long seed, Path dir, int ticks, int students, int staff)
            throws Exception {
        Files.createDirectories(dir);
        return onDeepStack(() -> {
            try {
                new WorldProbe(seed, dir, false, false, ticks, students, staff, 0).run();
            } finally {
                // Do not leave the probe's closed log view behind for other tests.
                GameLogger.reset();
            }
            return readSummaries(dir, List.of("gen", "init", "ticks"));
        });
    }

    /** The dump recurses through the object graph, so run on a deep stack. */
    private static <T> T onDeepStack(java.util.concurrent.Callable<T> work) throws Exception {
        Object[] result = new Object[1];
        Throwable[] failure = new Throwable[1];
        Thread worker = new Thread(null, () -> {
            try {
                result[0] = work.call();
            } catch (Throwable t) {
                failure[0] = t;
            }
        }, "world-probe", 1L << 30);
        worker.start();
        worker.join();
        if (failure[0] instanceof Exception e) {
            throw e;
        }
        if (failure[0] != null) {
            throw new IllegalStateException(failure[0]);
        }
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }

    private final long seed;
    private Path dir;
    private final boolean trace;
    private final boolean full;
    private final int ticks;
    private final int studentPopulation;
    private final int staffPopulation;
    private final int saveAt;
    /** Tick at which the loaded game is saved a second time, or 0 for no second save. */
    private int resaveAt;
    /** Whether to record size, timing and stack needs next to each save (command line only). */
    private boolean measureSaves;
    private final List<String> stages = new ArrayList<>();
    private TracingRandom random;
    private Writer logWriter;
    private GameView view;

    private Time time;
    private StandardSchool school;
    private RoomConnector roomConnector;
    private Town town;
    private HashMap<Integer, Student> students;
    private HashMap<Integer, Staff> staff;
    private SocialLinkConnector socialLinks;
    private TraversalStorage traversalStorage;
    private Radio radio;

    private WorldProbe(long seed, Path dir, boolean trace, boolean full, int ticks,
            int studentPopulation, int staffPopulation, int saveAt) {
        this.seed = seed;
        this.dir = dir;
        this.trace = trace;
        this.full = full;
        this.ticks = ticks;
        this.studentPopulation = studentPopulation;
        this.staffPopulation = staffPopulation;
        this.saveAt = saveAt;
    }

    private void run() throws Exception {
        long start = System.currentTimeMillis();
        String summary;
        openOutputs();

        GameRandom.reset();
        GameRandom.initialize(seed);
        random = new TracingRandom(seed, trace ? dir : null);
        gameRandomField().set(null, random);

        time = new Time();
        time.reset();
        generate(view);
        stage("generated");
        fingerprint("gen");

        initializeSimulation();
        stage("simulation-initialized");
        fingerprint("init");

        if (ticks > 0 && saveAt > 0) {
            engineRef.start();
            tick(saveAt);
            stage("ticked-" + saveAt);
            Path baseDir = dir;
            Path saveFile = baseDir.resolve("save.dat");
            save(saveFile);
            closeOutputs();

            // The game that was saved keeps going...
            dir = baseDir.resolve("original");
            stages.clear();
            openOutputs();
            random.attach(trace ? dir : null);
            continueToEnd(saveAt, ticks, "at-save", null);
            summary = summary();
            releaseWorld();

            // ...and so does a copy loaded from the file, which is itself
            // saved again along the way if a second save point was asked for...
            Path secondSave = resaveAt > 0 ? baseDir.resolve("save-2.dat") : null;
            follower(baseDir.resolve("loaded")).resume(saveFile, -1, "at-save", secondSave);

            // ...and a copy loaded from that second save.
            if (secondSave != null) {
                follower(baseDir.resolve("reloaded")).resume(secondSave, -1, "at-resave", null);
            }
        } else {
            if (ticks > 0) {
                engineRef.start();
                tick(ticks);
                stage("ticked-" + ticks);
                fingerprint("ticks");
            }
            closeOutputs();
            summary = summary();
        }
        System.out.println("probe seed=" + seed + " -> " + dir + " in "
                + (System.currentTimeMillis() - start) + " ms, " + summary);
    }

    private String summary() {
        return "rngCalls=" + random.calls + ", students=" + students.size() + ", staff=" + staff.size();
    }

    /**
     * Lets go of this probe's world once it has run to the end, so the games
     * loaded from its saves do not have to share memory with it.
     */
    private void releaseWorld() {
        time = null;
        school = null;
        roomConnector = null;
        town = null;
        students = null;
        staff = null;
        socialLinks = null;
        traversalStorage = null;
        radio = null;
        engineRef = null;
        random = null;
    }

    /** A probe for a game loaded from one of this probe's saves, with the same settings. */
    private WorldProbe follower(Path outDir) {
        WorldProbe probe = new WorldProbe(seed, outDir, trace, full, ticks, 0, 0, 0);
        probe.resaveAt = resaveAt;
        probe.measureSaves = measureSaves;
        return probe;
    }

    /**
     * Loads a save file written by {@link #save} and runs it on.
     *
     * @param remainingTicks how many ticks to run after loading, or -1 to run
     *                       to this probe's {@code ticks}
     * @param phaseAtLoad    the fingerprint phase the save was made at
     * @param secondSave     where to save this game again at the second save
     *                       point, or null not to
     */
    private void resume(Path saveFile, int remainingTicks, String phaseAtLoad, Path secondSave)
            throws Exception {
        long start = System.currentTimeMillis();
        openOutputs();
        SaveGameData data = SaveGameService.load(saveFile);
        long loaded = System.currentTimeMillis();
        SaveGameSession.LoadedGame game = SaveGameSession.restore(data);
        long restored = System.currentTimeMillis();
        Inspector.setSocialLinkConnector(game.socialLinks());

        time = game.time();
        town = game.town();
        school = game.school();
        students = game.students();
        staff = game.staff();
        roomConnector = game.roomConnector();
        radio = game.radio();
        socialLinks = game.socialLinks();
        traversalStorage = game.traversalStorage();
        engineRef = game.engine();

        if (!(gameRandomField().get(null) instanceof TracingRandom restoredRandom)) {
            throw new IllegalStateException(saveFile + " was not written by WorldProbe");
        }
        random = restoredRandom;
        List<String> drawsWhileLoading = random.takeDrawsWhileLoading();
        random.attach(trace ? dir : null);
        List<String> info = new ArrayList<>(List.of(
                "read file ms = " + (loaded - start),
                "rebuild runtime ms = " + (restored - loaded),
                "random draws made while loading = " + drawsWhileLoading.size() + " call sites"));
        drawsWhileLoading.forEach(line -> info.add("  " + line));
        Files.write(dir.resolve("load-info.txt"), info, StandardCharsets.UTF_8);

        int fromTick = engineRef.getCurrentTick();
        continueToEnd(fromTick, remainingTicks >= 0 ? fromTick + remainingTicks : ticks, phaseAtLoad, secondSave);
        System.out.println("probe resume " + saveFile + " -> " + dir + " in "
                + (System.currentTimeMillis() - start) + " ms, rngCalls=" + random.calls);
    }

    /**
     * The part every side of a round trip runs identically: fingerprint where
     * the game stands, run to the end, fingerprint again. With a second save
     * point on the way, the game is fingerprinted there as well.
     *
     * @param fromTick   the tick the game is at now
     * @param endTick    the tick to run to
     * @param phase      the fingerprint phase for where the game stands now
     * @param secondSave where to save the game at the second save point, or null
     */
    private void continueToEnd(int fromTick, int endTick, String phase, Path secondSave) throws Exception {
        try {
            stage(phase);
            fingerprint(phase);
            int at = fromTick;
            if (resaveAt > at && resaveAt < endTick) {
                tick(resaveAt - at);
                at = resaveAt;
                stage("at-resave");
                fingerprint("at-resave");
                if (secondSave != null) {
                    save(secondSave);
                }
            }
            tick(endTick - at);
            stage("end");
            fingerprint("ticks");
        } finally {
            closeOutputs();
        }
    }

    private void tick(int count) {
        for (int i = 0; i < count; i++) {
            engineRef.tick();
        }
    }

    private void openOutputs() throws Exception {
        Files.createDirectories(dir);
        logWriter = Files.newBufferedWriter(dir.resolve("log.txt"), StandardCharsets.UTF_8);
        view = hiddenView(logWriter);
        GameLogger.reset();
        GameLogger.initialize(view, false);
    }

    private void closeOutputs() throws IOException {
        random.close();
        logWriter.close();
        Files.write(dir.resolve("stages.txt"), stages, StandardCharsets.UTF_8);
    }

    private static Field gameRandomField() throws NoSuchFieldException {
        Field field = GameRandom.class.getDeclaredField("random");
        field.setAccessible(true);
        return field;
    }

    // ==================== Save ====================

    /**
     * Writes the running game to a save file and records how saving behaves:
     * size, time, and whether it fits on an ordinary thread's stack (the
     * object graph is deeply linked, and Java serialization recurses).
     */
    private void save(Path saveFile) throws Exception {
        SaveGameData data = SaveGameSession.capture(time, town, school, students, staff, roomConnector,
                socialLinks, engineRef, radio);
        long start = System.currentTimeMillis();
        SaveGameService.save(data, saveFile);
        long saveMs = System.currentTimeMillis() - start;
        if (!measureSaves) {
            return;
        }

        Work write = () -> {
            try (ObjectOutputStream out = new ObjectOutputStream(OutputStream.nullOutputStream())) {
                out.writeObject(data);
            }
        };
        Work read = () -> {
            try (ObjectInputStream in = new ObjectInputStream(
                    new BufferedInputStream(Files.newInputStream(saveFile), 1 << 20))) {
                in.readObject();
            }
        };
        List<String> info = List.of(
                "saved after ticks = " + engineRef.getCurrentTick(),
                "sim time = day " + time.getDayCounter() + ", " + time.getFormattedDate(),
                "file bytes = " + Files.size(saveFile),
                "save ms = " + saveMs,
                "plain serialization on a default-size stack: write = " + onStack(0, write)
                        + ", read = " + onStack(0, read),
                "smallest stack that works: write = " + smallestStackMb(write) + " MB, read = "
                        + smallestStackMb(read) + " MB");
        String infoName = saveFile.getFileName().toString().replace(".dat", "") + "-info.txt";
        Files.write(saveFile.resolveSibling(infoName), info, StandardCharsets.UTF_8);
        info.forEach(line -> System.out.println("  " + line));
    }

    private interface Work {
        void run() throws Exception;
    }

    /**
     * Runs work on a thread with the given stack size (0 for the JVM's
     * default) and reports how it ended.
     */
    private static String onStack(long stackBytes, Work work) throws InterruptedException {
        String[] outcome = new String[1];
        Thread thread = new Thread(null, () -> {
            long start = System.currentTimeMillis();
            try {
                work.run();
                outcome[0] = "ok in " + (System.currentTimeMillis() - start) + " ms";
            } catch (Throwable t) {
                outcome[0] = t.getClass().getSimpleName();
            }
        }, "stack-test", stackBytes);
        thread.start();
        thread.join();
        return outcome[0];
    }

    private static String smallestStackMb(Work work) throws InterruptedException {
        for (int megabytes = 1; megabytes <= 1024; megabytes *= 2) {
            if (onStack((long) megabytes << 20, work).startsWith("ok")) {
                return String.valueOf(megabytes);
            }
        }
        return "over 1024";
    }

    private void stage(String name) throws IOException {
        random.mark(name);
        stages.add(name + " rngCalls=" + random.calls);
        logWriter.write("=== STAGE " + name + "\n");
    }

    /** Mirrors SchoolController.SchoolGenerationWorker.generateWithTown(). */
    private void generate(GameView view) throws IOException {
        SchoolFundingModel fundingModel = determineFundingLevel();
        stage("funding");
        TownDemographics demographics = DemographicsLoader.loadOrDefault();
        if (studentPopulation > 0) {
            demographics.setTotalStudentPopulation(studentPopulation);
        }
        if (staffPopulation > 0) {
            demographics.setTotalStaffPopulation(staffPopulation);
        }

        school = new StandardSchool();
        int targetPopulation = demographics.getTotalStudentPopulation();
        new Director(school, fundingModel, targetPopulation, view);
        stage("director");

        roomConnector = new RoomConnector(school, view);
        stage("room-connector");

        String[] colors = school.getSchoolColors();
        StudentPopGenerator.setSchoolColors(colors);
        SiblingGenerator.setSchoolColors(colors);

        town = TownPopulationGenerator.generateTown("Town", demographics, view);
        town.setTownColors(colors);
        stage("town");

        SchoolAssignmentService.populateSchoolDemandDriven(town, school, view);
        stage("populate-school");

        students = SchoolAssignmentService.getStudentHashMap(town, school);
        staff = SchoolAssignmentService.getStaffHashMap(town, school);

        SchoolAssignmentService.ExpansionReport expansionReport = SchoolAssignmentService
                .expandSchoolToMeetDemand(town, school, roomConnector, view);
        roomConnector.integrateNewRooms(school, view);
        if (expansionReport.expansionOccurred) {
            students = SchoolAssignmentService.getStudentHashMap(town, school);
            staff = SchoolAssignmentService.getStaffHashMap(town, school);
        }
        stage("expansion");

        SchoolHistoryGenerator.generate(students, staff, STARTING_YEAR, message -> { });
        stage("history");

        // updateWeatherLabels() in the controller rolls the day's weather here.
        Weather weather = new Weather(school.getSchoolName());
        weather.determineWeatherAMPM(time.getCurrentDate());
        weather.getTemp("TMIN");
        weather.getTemp("TMAX");
        stage("weather-labels");

        for (Gym gym : school.getGyms()) {
            RoomNameGenerator.generateRoomName(gym, school);
        }
        for (AthleticField athleticField : school.getAthleticFields()) {
            RoomNameGenerator.generateRoomName(athleticField, school);
        }
        for (LibraryR library : school.getLibraries()) {
            RoomNameGenerator.generateRoomName(library, school);
        }
        for (Auditorium auditorium : school.getAuditoriums()) {
            RoomNameGenerator.generateRoomName(auditorium, school);
        }
        stage("room-names");

        CliqueAssigner.assignCliques(students, view);
        stage("cliques");
        OrientationAssigner.assignOrientations(students);
        stage("orientations");
        PersonalityTraitAssigner.assignAll(students);
        stage("traits");
        StudentPopGenerator.applyAllPiercingAttributes(students);
        stage("piercings");
        StudentPopGenerator.applyAllHaircutAttributes(students);
        stage("haircuts");
        StudentPopGenerator.applyAllFavoriteBands(students, time.getCurrentDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate());
        stage("favorite-bands");
        StudentPopGenerator.applyAllClothingAttributes(students);
        stage("clothing");

        socialLinks = new SocialLinkConnector(students, school, message -> { });
        Inspector.setSocialLinkConnector(socialLinks);
        stage("social-links");

        RomanceAssigner.assignRomanticRelationships(students, socialLinks);
        stage("romance");

        CellPhoneAssignmentService.populatePhoneContacts(town, socialLinks);
        stage("phone-contacts");

        traversalStorage = new TraversalStorage(students, view, roomConnector);
        stage("traversal");
    }

    private SimulationEngine engineRef;

    /** Mirrors the world-affecting part of SchoolController.initializeSimulation(). */
    private void initializeSimulation() throws IOException {
        SimulationEngine engine = new SimulationEngine(time, school, students, staff);
        LessonPlanGenerator.ensureLessonPlans(staff);
        stage("lesson-plans");
        engine.setSocialLinkConnector(socialLinks);
        engine.setTown(town);
        radio = RadioStationGenerator.generate(school.getSchoolName(),
                new java.util.Random(GameRandom.getSeed()));
        engine.setRadio(radio);
        stage("radio");
        EntityStateManager entityStateManager = new EntityStateManager(students, staff, school, time);
        entityStateManager.initializeAll();
        entityStateManager.placeStaffAtStartOfDay();
        stage("entity-states");
        TransitAssigner.assignAll(students, town);
        stage("transit");
        RoomOccupancyManager occupancyManager = new RoomOccupancyManager(school);
        occupancyManager.initializeAllGrids();
        engine.setRoomOccupancyManager(occupancyManager);
        engine.setTraversalStorage(traversalStorage);
        engine.setRoomConnector(roomConnector);
        engineRef = engine;
    }

    /** Mirrors SchoolController.determineFundingLevel() without custom demographics. */
    private static SchoolFundingModel determineFundingLevel() {
        int random = Randomizer.setRandom(1, 100);
        if (random <= 10) {
            return new SchoolFundingModel(SchoolFundingModel.FundingLevel.SEVERELY_UNDERFUNDED);
        } else if (random <= 25) {
            return new SchoolFundingModel(SchoolFundingModel.FundingLevel.UNDERFUNDED);
        } else if (random <= 70) {
            return new SchoolFundingModel(SchoolFundingModel.FundingLevel.ADEQUATE);
        } else if (random <= 90) {
            return new SchoolFundingModel(SchoolFundingModel.FundingLevel.WELL_FUNDED);
        } else {
            return new SchoolFundingModel(SchoolFundingModel.FundingLevel.EXCELLENTLY_FUNDED);
        }
    }

    // ==================== Fingerprint ====================

    private void fingerprint(String name) throws Exception {
        Writer fullWriter = full
                ? Files.newBufferedWriter(dir.resolve(name + "-full.txt"), StandardCharsets.UTF_8)
                : null;
        WorldFingerprint fingerprint = new WorldFingerprint(fullWriter);

        for (Map.Entry<Integer, Student> entry : town.getStudentPool().getAllStudents().entrySet()) {
            fingerprint.registerEntity(entry.getValue(), "Student#" + entry.getKey());
        }
        for (Map.Entry<Integer, Staff> entry : town.getStaffPool().getAllStaff().entrySet()) {
            fingerprint.registerEntity(entry.getValue(), "Staff#" + entry.getKey());
        }
        for (Field field : StandardSchool.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(school);
            if (value instanceof Room room) {
                fingerprint.registerEntity(room, "Room:" + field.getName());
            } else if (value instanceof Room[] rooms) {
                for (int i = 0; i < rooms.length; i++) {
                    fingerprint.registerEntity(rooms[i], "Room:" + field.getName() + "[" + i + "]");
                }
            }
        }

        fingerprint.addLines("rng", List.of("calls = " + random.calls));
        if (engineRef != null) {
            fingerprint.addRoot("runtime", engineRef.createRuntimeSnapshot());
            addTransientState(fingerprint);
        }
        fingerprint.addRoot("time", time);
        fingerprint.addRoot("school", school);
        fingerprint.addRoot("town", town);
        fingerprint.addRoot("students", new TreeMap<>(students));
        fingerprint.addRoot("staff", new TreeMap<>(staff));
        fingerprint.addRoot("roomConnector", roomConnector);
        fingerprint.addRoot("socialLinks", socialLinks.createSnapshot());
        fingerprint.addRoot("traversalStorage", traversalStorage);
        if (radio != null) {
            fingerprint.addRoot("radio", radio);
        }
        List<WorldFingerprint.Section> sections = fingerprint.finish();
        if (fullWriter != null) {
            fullWriter.close();
        }

        List<String> lines = new ArrayList<>();
        StringBuilder all = new StringBuilder();
        for (WorldFingerprint.Section section : sections) {
            lines.add(section.name() + "\t" + section.hash() + "\t" + section.lineCount());
            all.append(section.name()).append(section.hash());
        }
        Files.write(dir.resolve(name + "-summary.txt"), lines, StandardCharsets.UTF_8);
        String worldHash = WorldFingerprint.sha256(all.toString());
        stages.add("fingerprint " + name + " sections=" + sections.size() + " hash=" + worldHash);
        List<String> notes = new ArrayList<>();
        notes.add("opaque types: " + fingerprint.getOpaqueTypes());
        notes.add("ambiguous orderings:");
        notes.addAll(fingerprint.getAmbiguousOrderings());
        Files.write(dir.resolve(name + "-notes.txt"), notes, StandardCharsets.UTF_8);
    }

    /**
     * Simulation state that lives outside the saved fields but steers what
     * happens next: who stands where in each room, who shares a commute,
     * where a student in the hallway is heading, and each character's recent
     * activity. Written through the public accessors, so it is compared
     * whether or not the underlying field is stored in a save.
     */
    private void addTransientState(WorldFingerprint fingerprint) throws Exception {
        Map<Student, Integer> ids = new java.util.IdentityHashMap<>();
        for (Map.Entry<Integer, Student> entry : town.getStudentPool().getAllStudents().entrySet()) {
            ids.put(entry.getValue(), entry.getKey());
        }
        List<String> occupancy = new ArrayList<>();
        for (Field field : StandardSchool.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(school);
            Room[] rooms = value instanceof Room room ? new Room[] { room }
                    : value instanceof Room[] array ? array : new Room[0];
            for (int i = 0; i < rooms.length; i++) {
                if (rooms[i] == null || rooms[i].getFloorGrid() == null) {
                    continue;
                }
                StringBuilder line = new StringBuilder(field.getName() + "[" + i + "] =");
                for (Student occupant : rooms[i].getFloorGrid().getOccupants()) {
                    int[] position = rooms[i].getFloorGrid().getPosition(occupant);
                    line.append(' ').append(ids.get(occupant)).append('@')
                            .append(position[0]).append(',').append(position[1]);
                }
                occupancy.add(line.toString());
            }
        }
        fingerprint.addLines("occupancy", occupancy);

        List<String> groups = new ArrayList<>();
        List<String> paths = new ArrayList<>();
        List<String> logs = new ArrayList<>();
        for (Map.Entry<Integer, Student> entry : new TreeMap<>(students).entrySet()) {
            entity.EntityState state = entry.getValue().getEntityState();
            if (state == null) {
                continue;
            }
            StringBuilder group = new StringBuilder(entry.getKey() + " =");
            if (state.getTransitGroup() != null) {
                for (Student member : state.getTransitGroup()) {
                    group.append(' ').append(ids.get(member));
                }
            } else {
                group.append(" none");
            }
            groups.add(group.toString());

            StringBuilder path = new StringBuilder(entry.getKey() + " =");
            if (state.getMovementPath() != null) {
                for (Room room : state.getMovementPath()) {
                    path.append(" | ").append(room.getRoomName());
                }
            } else {
                path.append(" none");
            }
            paths.add(path.toString());

            logs.add(entry.getKey() + " = " + logText(state));
        }
        for (Map.Entry<Integer, Staff> entry : new TreeMap<>(staff).entrySet()) {
            if (entry.getValue().getEntityState() != null) {
                logs.add("staff " + entry.getKey() + " = " + logText(entry.getValue().getEntityState()));
            }
        }
        fingerprint.addLines("transit-groups", groups);
        fingerprint.addLines("movement-paths", paths);
        fingerprint.addLines("action-logs", logs);
    }

    private static String logText(entity.EntityState state) {
        try {
            StringBuilder text = new StringBuilder();
            for (entity.EntityState.ActionLogEntry logEntry : state.getActionLog()) {
                text.append(logEntry.getText().replace("\n", "\\n")).append(" || ");
            }
            return text.toString();
        } catch (RuntimeException e) {
            return "<unreadable: " + e.getClass().getSimpleName() + ">";
        }
    }

    // ==================== Support ====================

    /** A GameView that never opens a window; output is captured to a file. */
    private static GameView hiddenView(Writer log) throws Exception {
        Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Object unsafe = unsafeField.get(null);
        GameView view = (GameView) unsafe.getClass()
                .getMethod("allocateInstance", Class.class).invoke(unsafe, GameView.class);
        Field output = GameView.class.getDeclaredField("statusOutput");
        output.setAccessible(true);
        output.set(view, new JTextArea() {
            @Override
            public void append(String text) {
                try {
                    log.write(text);
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }
        });
        return view;
    }

    /** A Random that counts draws and can record where each one came from. */
    private static final class TracingRandom extends Random {
        private static final long serialVersionUID = 1L;
        private static final int FRAMES = 6;

        private transient DataOutputStream out;
        private transient Map<String, Integer> siteIds;
        private transient List<String> marks;
        private transient Path dir;
        private transient boolean ready;
        /** Where draws came from between reading a save and attaching a trace; null otherwise. */
        private transient Map<String, Integer> drawsWhileLoading;
        long calls;

        TracingRandom(long seed, Path traceDir) throws IOException {
            super(seed);
            attach(traceDir);
        }

        /**
         * Starts a fresh trace in the given directory, or stops tracing when
         * it is {@code null}. Draws are counted either way.
         */
        void attach(Path traceDir) throws IOException {
            if (out != null) {
                close();
            }
            dir = traceDir;
            siteIds = new LinkedHashMap<>();
            marks = new ArrayList<>();
            out = traceDir == null ? null : new DataOutputStream(new BufferedOutputStream(
                    Files.newOutputStream(traceDir.resolve("trace.bin")), 1 << 20));
            ready = true;
        }

        /** A generator restored from a save file counts draws from the moment it exists. */
        private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            marks = new ArrayList<>();
            siteIds = new LinkedHashMap<>();
            drawsWhileLoading = new LinkedHashMap<>();
            ready = true;
        }

        /**
         * Draws made while a save was being turned back into a running game,
         * as "count, call site" lines. Loading should not draw at all: every
         * draw moves the loaded game away from the one that was saved.
         */
        List<String> takeDrawsWhileLoading() {
            List<String> lines = new ArrayList<>();
            if (drawsWhileLoading != null) {
                drawsWhileLoading.forEach((site, count) -> lines.add(count + "\t" + site));
                drawsWhileLoading = null;
            }
            return lines;
        }

        @Override
        protected int next(int bits) {
            int value = super.next(bits);
            if (!ready) {
                return value;
            }
            calls++;
            if (drawsWhileLoading != null) {
                drawsWhileLoading.merge(site(), 1, Integer::sum);
            }
            if (out != null) {
                try {
                    out.writeInt(value);
                    out.writeInt(siteId());
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }
            return value;
        }

        private int siteId() {
            String site = site();
            Integer id = siteIds.get(site);
            if (id == null) {
                id = siteIds.size();
                siteIds.put(site, id);
            }
            return id;
        }

        private static String site() {
            return StackWalker.getInstance().walk(frames -> {
                StringBuilder text = new StringBuilder();
                int[] kept = { 0 };
                frames.filter(frame -> {
                    String name = frame.getClassName();
                    // The probe's own frames are left out so a draw is named the
                    // same whichever part of the probe was driving the game.
                    return !name.startsWith("java.") && !name.startsWith("determinism.WorldProbe")
                            && !name.equals("utility.GameRandom") && !name.equals("utility.Randomizer");
                }).limit(FRAMES).forEach(frame -> {
                    if (kept[0]++ > 0) {
                        text.append(" < ");
                    }
                    text.append(frame.getClassName()).append('.').append(frame.getMethodName())
                            .append(':').append(frame.getLineNumber());
                });
                return text.toString();
            });
        }

        void mark(String name) {
            marks.add(calls + "\t" + name);
        }

        void close() throws IOException {
            if (out != null) {
                out.close();
                out = null;
                Files.write(dir.resolve("sites.txt"), new ArrayList<>(siteIds.keySet()), StandardCharsets.UTF_8);
                Files.write(dir.resolve("marks.txt"), marks, StandardCharsets.UTF_8);
            }
        }
    }

    // ==================== Compare ====================

    private static void compare(Path a, Path b) throws IOException {
        System.out.println("=== stages");
        List<String> stagesA = Files.readAllLines(a.resolve("stages.txt"));
        List<String> stagesB = Files.readAllLines(b.resolve("stages.txt"));
        boolean stagesEqual = true;
        for (int i = 0; i < Math.max(stagesA.size(), stagesB.size()); i++) {
            String lineA = i < stagesA.size() ? stagesA.get(i) : "<none>";
            String lineB = i < stagesB.size() ? stagesB.get(i) : "<none>";
            if (!lineA.equals(lineB)) {
                System.out.println("  first difference:\n    A: " + lineA + "\n    B: " + lineB);
                stagesEqual = false;
                break;
            }
        }
        if (stagesEqual) {
            System.out.println("  identical (" + stagesA.size() + " lines)");
        }
        for (String name : List.of("gen", "init", "at-save", "at-resave", "ticks")) {
            if (Files.exists(a.resolve(name + "-summary.txt")) && Files.exists(b.resolve(name + "-summary.txt"))) {
                compareSummaries(name, a, b);
            }
        }
        if (Files.exists(a.resolve("trace.bin")) && Files.exists(b.resolve("trace.bin"))) {
            compareTraces(a, b);
        }
    }

    private static Map<String, String> readSummary(Path file) throws IOException {
        Map<String, String> result = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split("\t");
            result.put(parts[0], parts[1]);
        }
        return result;
    }

    private static void compareSummaries(String name, Path a, Path b) throws IOException {
        Map<String, String> summaryA = readSummary(a.resolve(name + "-summary.txt"));
        Map<String, String> summaryB = readSummary(b.resolve(name + "-summary.txt"));
        List<String> differing = new ArrayList<>();
        Map<String, int[]> byKind = new TreeMap<>();
        for (Map.Entry<String, String> entry : summaryA.entrySet()) {
            String kind = entry.getKey().replaceAll("[#\\[].*", "");
            int[] counts = byKind.computeIfAbsent(kind, k -> new int[2]);
            counts[0]++;
            if (!entry.getValue().equals(summaryB.get(entry.getKey()))) {
                counts[1]++;
                differing.add(entry.getKey());
            }
        }
        int onlyInB = 0;
        for (String key : summaryB.keySet()) {
            if (!summaryA.containsKey(key)) {
                onlyInB++;
            }
        }
        System.out.println("=== fingerprint '" + name + "': " + summaryA.size() + " sections in A, "
                + summaryB.size() + " in B, " + differing.size() + " differ, " + onlyInB + " only in B");
        for (Map.Entry<String, int[]> entry : byKind.entrySet()) {
            if (entry.getValue()[1] > 0) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue()[1] + " of "
                        + entry.getValue()[0] + " differ");
            }
        }
        Path fullA = a.resolve(name + "-full.txt");
        Path fullB = b.resolve(name + "-full.txt");
        if (differing.isEmpty() || !Files.exists(fullA) || !Files.exists(fullB)) {
            return;
        }
        Map<String, List<String>> textA = readSections(fullA, differing);
        Map<String, List<String>> textB = readSections(fullB, differing);
        Map<String, Integer> patternCounts = new HashMap<>();
        int shown = 0;
        for (String section : differing) {
            List<String> linesA = textA.getOrDefault(section, List.of());
            List<String> linesB = textB.getOrDefault(section, List.of());
            Map<String, String> valuesB = new HashMap<>();
            for (String line : linesB) {
                int split = line.indexOf(" = ");
                valuesB.put(split < 0 ? line : line.substring(0, split), line);
            }
            List<String> examples = new ArrayList<>();
            for (String line : linesA) {
                int split = line.indexOf(" = ");
                String path = split < 0 ? line : line.substring(0, split);
                String other = valuesB.get(path);
                if (!line.equals(other)) {
                    String kind = section.replaceAll("[#\\[].*", "");
                    patternCounts.merge(kind + " " + path.replaceAll("\\d+", "N"), 1, Integer::sum);
                    if (examples.size() < 4) {
                        examples.add("      A: " + line + "\n      B: " + (other == null ? "<absent>" : other));
                    }
                }
            }
            if (shown < 6 && !examples.isEmpty()) {
                shown++;
                System.out.println("  -- " + section + " (" + linesA.size() + " vs " + linesB.size() + " lines)");
                examples.forEach(System.out::println);
            }
        }
        System.out.println("  -- most common differing paths:");
        patternCounts.entrySet().stream()
                .sorted((x, y) -> y.getValue() - x.getValue())
                .limit(45)
                .forEach(entry -> System.out.println("    " + entry.getValue() + "\t" + entry.getKey()));
    }

    private static Map<String, List<String>> readSections(Path file, List<String> wanted) throws IOException {
        Map<String, List<String>> result = new HashMap<>();
        java.util.Set<String> names = new java.util.HashSet<>(wanted.subList(0, Math.min(wanted.size(), 400)));
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            List<String> current = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("## ")) {
                    String name = line.substring(3);
                    current = names.contains(name) ? new ArrayList<>() : null;
                    if (current != null) {
                        result.put(name, current);
                    }
                } else if (current != null) {
                    current.add(line);
                }
            }
        }
        return result;
    }

    private static void compareTraces(Path a, Path b) throws IOException {
        List<String> sitesA = Files.readAllLines(a.resolve("sites.txt"));
        List<String> sitesB = Files.readAllLines(b.resolve("sites.txt"));
        List<String> marks = Files.readAllLines(a.resolve("marks.txt"));
        int window = 4;
        long[] recentA = new long[window];
        try (DataInputStream inA = new DataInputStream(new java.io.BufferedInputStream(
                Files.newInputStream(a.resolve("trace.bin")), 1 << 20));
                DataInputStream inB = new DataInputStream(new java.io.BufferedInputStream(
                        Files.newInputStream(b.resolve("trace.bin")), 1 << 20))) {
            long index = 0;
            while (true) {
                int valueA;
                int siteA;
                int valueB;
                int siteB;
                try {
                    valueA = inA.readInt();
                    siteA = inA.readInt();
                    valueB = inB.readInt();
                    siteB = inB.readInt();
                } catch (java.io.EOFException e) {
                    System.out.println("=== rng trace: no difference in the first " + index + " draws");
                    return;
                }
                String nameA = sitesA.get(siteA);
                String nameB = sitesB.get(siteB);
                if (valueA != valueB || !nameA.equals(nameB)) {
                    String stage = "<start>";
                    for (String mark : marks) {
                        String[] parts = mark.split("\t");
                        if (Long.parseLong(parts[0]) <= index) {
                            stage = parts[1];
                        }
                    }
                    System.out.println("=== rng trace: first difference at draw " + index
                            + " (after stage '" + stage + "')");
                    for (int i = 0; i < window; i++) {
                        long site = recentA[(int) ((index + i) % window)];
                        if (index - window + i >= 0) {
                            System.out.println("  before: " + sitesA.get((int) site));
                        }
                    }
                    System.out.println("  A: " + nameA);
                    System.out.println("  B: " + nameB);
                    return;
                }
                recentA[(int) (index % window)] = siteA;
                index++;
            }
        }
    }
}
