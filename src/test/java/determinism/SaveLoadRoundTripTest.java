package determinism;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the promise that saving and loading changes nothing: a game loaded
 * from a save file is, at that moment, the same world as the game that was
 * saved, and it goes on to live exactly the same day.
 *
 * <p>One world is generated and run to a first save point. From there three
 * games run to the same end: the one that was never loaded, one loaded from
 * the save, and one loaded from a second save that the loaded game makes
 * later on (people save games they have loaded). The three are compared
 * section by section at each save point and at the end.</p>
 *
 * <p>The save points are picked to catch state that is easy to lose:</p>
 * <ul>
 * <li>the first is in the middle of the walk between first and second block,
 * when students are partway along their hallway routes, rooms hold people in
 * arrival order, and the romance standouts have just been worked out;</li>
 * <li>the second is at noon during lunch, the minute the building's heating
 * switches to its afternoon setting.</li>
 * </ul>
 */
@DisplayName("Save, load, same game")
class SaveLoadRoundTripTest {

    private static final long SEED = 424242L;
    private static final int STUDENTS = 240;
    private static final int STAFF = 30;
    /** 09:55, five minutes into the first walk between classes. */
    private static final int SAVE_AT = 175;
    /** 12:00, first lunch under way. */
    private static final int RESAVE_AT = 300;
    /** 13:40, into the last block of the day. */
    private static final int TICKS = 400;

    @Test
    @DisplayName("A loaded game matches the saved one and continues identically")
    void testLoadedGameContinuesLikeTheSavedOne(@TempDir Path tempDir) throws Exception {
        WorldProbe.RoundTrip trip = WorldProbe.saveLoadRoundTrip(SEED, tempDir, SAVE_AT, RESAVE_AT, TICKS,
                STUDENTS, STAFF);
        Map<String, String> original = trip.original();

        for (String phase : List.of("at-save", "at-resave", "ticks")) {
            assertTrue(original.keySet().stream().anyMatch(key -> key.startsWith(phase + "/")),
                    "The probe should have fingerprinted the saved game at '" + phase + "'");
        }
        assertFalse(sections(original, "at-save").equals(sections(original, "ticks")),
                "The game should have moved on between the save point and the end");

        assertSame("at the first save point, the game loaded from the save", "at-save",
                original, trip.loaded());
        assertSame("at the second save point, the game loaded from the first save", "at-resave",
                original, trip.loaded());
        assertSame("at the end, the game loaded from the first save", "ticks",
                original, trip.loaded());
        assertSame("at the second save point, the game loaded from the second save", "at-resave",
                original, trip.reloaded());
        assertSame("at the end, the game loaded from the second save", "ticks",
                original, trip.reloaded());
    }

    private static void assertSame(String what, String phase, Map<String, String> expected,
            Map<String, String> actual) {
        Map<String, String> expectedSections = sections(expected, phase);
        Map<String, String> actualSections = sections(actual, phase);
        List<String> differing = new ArrayList<>();
        TreeSet<String> keys = new TreeSet<>(expectedSections.keySet());
        keys.addAll(actualSections.keySet());
        for (String key : keys) {
            if (!Objects.equals(expectedSections.get(key), actualSections.get(key))) {
                differing.add(key);
            }
        }
        assertTrue(differing.isEmpty(), () -> differing.size() + " of " + expectedSections.size()
                + " world sections differ from the game that was never loaded, " + what
                + "; first ones: " + differing.subList(0, Math.min(15, differing.size())));
    }

    private static Map<String, String> sections(Map<String, String> fingerprints, String phase) {
        Map<String, String> result = new java.util.TreeMap<>();
        String prefix = phase + "/";
        fingerprints.forEach((key, hash) -> {
            if (key.startsWith(prefix)) {
                result.put(key.substring(prefix.length()), hash);
            }
        });
        return result;
    }
}
