package determinism;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Guards the promise that a seed names one world: generating the same seed
 * again, in the same session and after another world was generated in
 * between, has to give the same town, school, schedules, social links and
 * the same simulation once it is run.
 *
 * <p>Each generation runs on its own thread, so objects get different
 * identity hash codes each time. That makes the test sensitive to hash-ordered
 * collections as well as to state left behind by an earlier world.</p>
 */
@DisplayName("Same seed, same world")
class SameSeedWorldTest {

    private static final long SEED = 424242L;
    private static final long OTHER_SEED = 77L;
    private static final int STUDENTS = 240;
    private static final int STAFF = 30;
    /** Enough ticks to reach arrival, first classes and peer interactions. */
    private static final int TICKS = 400;

    @Test
    @DisplayName("Regenerating a seed reproduces generation, setup and simulation")
    void testSameSeedReproducesWorld(@TempDir Path tempDir) throws Exception {
        Map<String, String> first = WorldProbe.fingerprints(SEED, tempDir.resolve("first"), TICKS, STUDENTS, STAFF);
        Map<String, String> other = WorldProbe.fingerprints(OTHER_SEED, tempDir.resolve("other"), TICKS, STUDENTS,
                STAFF);
        Map<String, String> again = WorldProbe.fingerprints(SEED, tempDir.resolve("again"), TICKS, STUDENTS, STAFF);

        assertTrue(first.keySet().stream().anyMatch(key -> key.startsWith("ticks/")),
                "The probe should have fingerprinted the simulated world");
        assertNotEquals(first, other, "A different seed should give a different world");

        List<String> differing = differingSections(first, again);
        assertTrue(differing.isEmpty(), () -> differing.size() + " of " + first.size()
                + " world sections changed when seed " + SEED + " was generated again; first ones: "
                + differing.subList(0, Math.min(15, differing.size())));
    }

    private static List<String> differingSections(Map<String, String> a, Map<String, String> b) {
        List<String> differing = new ArrayList<>();
        TreeSet<String> keys = new TreeSet<>(a.keySet());
        keys.addAll(b.keySet());
        for (String key : keys) {
            if (!java.util.Objects.equals(a.get(key), b.get(key))) {
                differing.add(key);
            }
        }
        return differing;
    }
}
