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
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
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
 *                [--students N] [--staff N]
 * WorldProbe compare &lt;dirA&gt; &lt;dirB&gt;
 * </pre>
 */
public final class WorldProbe {

    public static void main(String[] args) throws Exception {
        if (args.length >= 3 && args[0].equals("compare")) {
            compare(Path.of(args[1]), Path.of(args[2]));
            return;
        }
        long seed = Long.parseLong(args[1]);
        int burn = Integer.parseInt(args[2]);
        Path outDir = Path.of(args[3]);
        boolean trace = false;
        boolean full = false;
        int runs = 1;
        int ticks = 0;
        int students = 0;
        int staff = 0;
        for (int i = 4; i < args.length; i++) {
            switch (args[i]) {
                case "--trace" -> trace = true;
                case "--full" -> full = true;
                case "--runs" -> runs = Integer.parseInt(args[++i]);
                case "--ticks" -> ticks = Integer.parseInt(args[++i]);
                case "--students" -> students = Integer.parseInt(args[++i]);
                case "--staff" -> staff = Integer.parseInt(args[++i]);
                default -> throw new IllegalArgumentException(args[i]);
            }
        }
        final boolean traceFinal = trace;
        final boolean fullFinal = full;
        final int runsFinal = runs;
        final int ticksFinal = ticks;
        final int studentsFinal = students;
        final int staffFinal = staff;
        try {
            onDeepStack(() -> {
                // Shift this thread's identity-hash sequence so every object
                // gets a different hash code than in a run with another burn.
                long sink = 0;
                for (int i = 0; i < burn; i++) {
                    sink += new Object().hashCode();
                }
                for (int run = 1; run <= runsFinal; run++) {
                    Path dir = runsFinal == 1 ? outDir : outDir.resolve("run" + run);
                    Files.createDirectories(dir);
                    new WorldProbe(seed, dir, traceFinal, fullFinal, ticksFinal,
                            studentsFinal, staffFinal).run();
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
                new WorldProbe(seed, dir, false, false, ticks, students, staff).run();
            } finally {
                // Do not leave the probe's closed log view behind for other tests.
                GameLogger.reset();
            }
            Map<String, String> result = new LinkedHashMap<>();
            for (String phase : List.of("gen", "init", "ticks")) {
                Path summary = dir.resolve(phase + "-summary.txt");
                if (Files.exists(summary)) {
                    readSummary(summary).forEach((section, hash) -> result.put(phase + "/" + section, hash));
                }
            }
            return result;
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
    private final Path dir;
    private final boolean trace;
    private final boolean full;
    private final int ticks;
    private final int studentPopulation;
    private final int staffPopulation;
    private final List<String> stages = new ArrayList<>();
    private TracingRandom random;
    private Writer logWriter;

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
            int studentPopulation, int staffPopulation) {
        this.seed = seed;
        this.dir = dir;
        this.trace = trace;
        this.full = full;
        this.ticks = ticks;
        this.studentPopulation = studentPopulation;
        this.staffPopulation = staffPopulation;
    }

    private void run() throws Exception {
        long start = System.currentTimeMillis();
        logWriter = Files.newBufferedWriter(dir.resolve("log.txt"), StandardCharsets.UTF_8);
        GameView view = hiddenView(logWriter);
        GameLogger.reset();
        GameLogger.initialize(view, false);

        GameRandom.reset();
        GameRandom.initialize(seed);
        random = new TracingRandom(seed, trace ? dir : null);
        Field field = GameRandom.class.getDeclaredField("random");
        field.setAccessible(true);
        field.set(null, random);

        time = new Time();
        time.reset();
        generate(view);
        stage("generated");
        fingerprint("gen");

        initializeSimulation();
        stage("simulation-initialized");
        fingerprint("init");

        if (ticks > 0) {
            SimulationEngine engine = engineRef;
            engine.start();
            for (int i = 0; i < ticks; i++) {
                engine.tick();
            }
            stage("ticked-" + ticks);
            fingerprint("ticks");
        }

        random.close();
        logWriter.close();
        Files.write(dir.resolve("stages.txt"), stages, StandardCharsets.UTF_8);
        System.out.println("probe seed=" + seed + " -> " + dir + " in "
                + (System.currentTimeMillis() - start) + " ms, rngCalls=" + random.calls
                + ", students=" + students.size() + ", staff=" + staff.size());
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
        private final transient Map<String, Integer> siteIds = new LinkedHashMap<>();
        private final transient List<String> marks = new ArrayList<>();
        private final transient Path dir;
        private transient boolean ready;
        long calls;

        TracingRandom(long seed, Path traceDir) throws IOException {
            super(seed);
            this.dir = traceDir;
            if (traceDir != null) {
                out = new DataOutputStream(new BufferedOutputStream(
                        Files.newOutputStream(traceDir.resolve("trace.bin")), 1 << 20));
            }
            ready = true;
        }

        @Override
        protected int next(int bits) {
            int value = super.next(bits);
            if (!ready) {
                return value;
            }
            calls++;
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
            String site = StackWalker.getInstance().walk(frames -> {
                StringBuilder text = new StringBuilder();
                int[] kept = { 0 };
                frames.filter(frame -> {
                    String name = frame.getClassName();
                    return !name.startsWith("java.") && !name.startsWith("determinism.WorldProbe$TracingRandom")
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
            Integer id = siteIds.get(site);
            if (id == null) {
                id = siteIds.size();
                siteIds.put(site, id);
            }
            return id;
        }

        void mark(String name) {
            marks.add(calls + "\t" + name);
        }

        void close() throws IOException {
            if (out != null) {
                out.close();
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
        for (String name : List.of("gen", "init", "ticks")) {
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
