package save;

import entity.Radio.Radio;
import entity.Staff;
import entity.StandardSchool;
import entity.Student;
import entity.Time;
import entity.Town;
import simulation.EntityStateManager;
import simulation.RoomOccupancyManager;
import simulation.SimulationEngine;
import simulation.TransitAssigner;
import utility.GameRandom;
import utility.LessonPlanGenerator;
import utility.RadioStationGenerator;
import utility.RoomConnector;
import utility.SocialLinkConnector;
import utility.TraversalStorage;

import java.util.HashMap;

/**
 * Turns a running game into save data and save data back into a running
 * game. Nothing here touches the user interface, so the same code serves the
 * Save/Load menu and the tests that check a loaded game continues exactly
 * like the one that was saved.
 */
public final class SaveGameSession {

    private SaveGameSession() {
    }

    /**
     * A game rebuilt from a save file: the saved world plus the runtime
     * helpers that are recreated rather than stored.
     */
    public record LoadedGame(Time time, Town town, StandardSchool school,
            HashMap<Integer, Student> students, HashMap<Integer, Staff> staff,
            RoomConnector roomConnector, Radio radio, SocialLinkConnector socialLinks,
            EntityStateManager entityStateManager, TraversalStorage traversalStorage,
            SimulationEngine engine) {
    }

    /**
     * Collects everything a save file needs from the running game. The
     * result shares the live objects, so write it out before the simulation
     * advances again.
     *
     * @param engine the running engine, or {@code null} if none was started
     */
    public static SaveGameData capture(Time time, Town town, StandardSchool school,
            HashMap<Integer, Student> students, HashMap<Integer, Staff> staff,
            RoomConnector roomConnector, SocialLinkConnector socialLinks,
            SimulationEngine engine, Radio radio) {
        SimulationRuntimeSnapshot runtime = engine != null ? engine.createRuntimeSnapshot() : null;
        return new SaveGameData(GameRandom.isInitialized() ? GameRandom.getSeed() : 0L,
                GameRandom.captureState(), time, town, school, students, staff, roomConnector,
                socialLinks != null ? socialLinks.createSnapshot() : null, runtime, radio);
    }

    /**
     * Restores the shared random stream and rebuilds a paused, ready-to-run
     * simulation from save data.
     */
    public static LoadedGame restore(SaveGameData saveData) {
        GameRandom.restoreState(saveData.getRandomState());

        Time time = saveData.getTime();
        Town town = saveData.getTown();
        StandardSchool school = saveData.getStandardSchool();
        HashMap<Integer, Student> students = saveData.getStudents();
        HashMap<Integer, Staff> staff = saveData.getStaff();
        RoomConnector roomConnector = saveData.getRoomConnector();
        Radio radio = saveData.getRadio();
        if (radio == null && school != null) {
            radio = RadioStationGenerator.generate(school.getSchoolName(),
                    new java.util.Random(GameRandom.getSeed()));
        }

        SocialLinkConnector socialLinks = new SocialLinkConnector();
        socialLinks.restoreFromSnapshot(students, saveData.getSocialLinks());

        EntityStateManager entityStateManager = new EntityStateManager(students, staff, school, time);
        entityStateManager.rebuildTransientState();
        // Commute groups are not stored; the saved transit modes give them back.
        TransitAssigner.rebuildTransitGroups(students, town);

        RoomOccupancyManager occupancyManager = new RoomOccupancyManager(school);
        occupancyManager.restoreCurrentOccupancy(students);

        TraversalStorage traversalStorage = roomConnector != null
                ? new TraversalStorage(students, null, roomConnector)
                : null;

        SimulationEngine engine = new SimulationEngine(time, school, students, staff);
        // Backfill lesson plans for saves created before the grading system.
        LessonPlanGenerator.ensureLessonPlans(staff);
        engine.setSocialLinkConnector(socialLinks);
        if (town != null) {
            engine.setTown(town);
        }
        engine.setRoomOccupancyManager(occupancyManager);
        if (traversalStorage != null) {
            engine.setTraversalStorage(traversalStorage);
        }
        if (roomConnector != null) {
            engine.setRoomConnector(roomConnector);
        }
        if (radio != null) {
            engine.setRadio(radio);
        }
        engine.restoreRuntimeSnapshot(saveData.getRuntime());

        return new LoadedGame(time, town, school, students, staff, roomConnector, radio,
                socialLinks, entityStateManager, traversalStorage, engine);
    }
}
