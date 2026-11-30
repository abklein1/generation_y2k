package utility.personality;

import constants.SimConstants;
import entity.Student;
import utility.GameLogger;
import utility.GameRandom;
import utility.StudentStatistics;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * Rolls two or three personality traits for each student.
 *
 * <p>Every student gets one classroom trait and one social trait, and
 * some get a third from either category. A trait's chance is its roll
 * weight from {@code personality_traits.json}:
 * {@code base + sum(coefficient * (stat - population mean))}, floored at
 * {@link SimConstants#PERSONALITY_TRAIT_MIN_ROLL_WEIGHT} so no trait is
 * ever impossible. Traits that conflict with one already rolled are
 * excluded, and traits that synergize with one are more likely.</p>
 *
 * <p>Rolls use a private random stream derived from the world seed and
 * the student's ID rather than the shared {@link GameRandom} stream. The
 * same seed still always gives a student the same traits, but assigning
 * traits does not shift any other generation step, and backfilling traits
 * into a save made before traits existed does not disturb that save's
 * restored random state.</p>
 *
 * <p>Must run after {@code OrientationAssigner}, since orientation decides
 * eligibility for some traits.</p>
 */
public final class PersonalityTraitAssigner {

    private PersonalityTraitAssigner() {
    }

    /**
     * Rolls traits for every student, replacing any they already have.
     *
     * @param studentHashMap the student population keyed by student ID
     */
    public static void assignAll(HashMap<Integer, Student> studentHashMap) {
        assign(studentHashMap, false);
    }

    /**
     * Rolls traits only for students who have none. Used when loading a
     * save made before personality traits existed.
     *
     * @param studentHashMap the student population keyed by student ID
     * @return how many students received traits
     */
    public static int assignMissing(HashMap<Integer, Student> studentHashMap) {
        return assign(studentHashMap, true);
    }

    /**
     * Rolls traits for one student from the given random source and
     * stores them on the student.
     *
     * @param student the student to assign traits to
     * @param random  the random source to roll with
     * @return the assigned trait IDs in declaration order
     */
    public static List<String> assign(Student student, Random random) {
        PersonalityTraitSet traitSet = PersonalityTraitLoader.load();
        List<String> rolled = roll(student.studentStatistics, random, traitSet);
        student.studentStatistics.setPersonalityTraits(rolled);
        return rolled;
    }

    private static int assign(HashMap<Integer, Student> studentHashMap, boolean onlyMissing) {
        if (studentHashMap == null || studentHashMap.isEmpty()) {
            return 0;
        }
        long worldSeed = GameRandom.getSeed();
        Map<String, Integer> counts = new LinkedHashMap<>();
        int assigned = 0;
        // Sorted by ID only so the summary log is stable; each student's
        // roll is independent of the order students are visited in.
        for (Map.Entry<Integer, Student> entry : new TreeMap<>(studentHashMap).entrySet()) {
            Student student = entry.getValue();
            if (student == null || student.studentStatistics == null) {
                continue;
            }
            if (onlyMissing && student.studentStatistics.hasPersonalityTraits()) {
                continue;
            }
            List<String> rolled = assign(student, randomFor(worldSeed, entry.getKey()));
            for (String id : rolled) {
                counts.merge(id, 1, Integer::sum);
            }
            assigned++;
        }
        if (assigned > 0) {
            logSummary(assigned, counts, onlyMissing);
        }
        return assigned;
    }

    /**
     * Rolls a trait list for a student without storing it.
     */
    static List<String> roll(StudentStatistics stats, Random random,
                             PersonalityTraitSet traitSet) {
        boolean thirdTrait = random.nextDouble() < SimConstants.PERSONALITY_TRAIT_THIRD_TRAIT_CHANCE;

        List<PersonalityTrait> chosen = new ArrayList<>();
        pickInto(chosen, traitSet.ofCategory(PersonalityTrait.Category.CLASSROOM), stats, random);
        pickInto(chosen, traitSet.ofCategory(PersonalityTrait.Category.SOCIAL), stats, random);
        if (thirdTrait) {
            pickInto(chosen, traitSet.all(), stats, random);
        }

        List<String> ids = new ArrayList<>();
        for (PersonalityTrait trait : chosen) {
            ids.add(trait.getId());
        }
        return traitSet.inDeclarationOrder(ids);
    }

    /**
     * Makes one weighted pick from the pool among traits the student may
     * still take, and adds it to the chosen list. Does nothing when no
     * trait in the pool is compatible.
     */
    private static void pickInto(List<PersonalityTrait> chosen, Collection<PersonalityTrait> pool,
                                 StudentStatistics stats, Random random) {
        List<PersonalityTrait> candidates = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        double total = 0.0;
        for (PersonalityTrait trait : pool) {
            if (!isAvailable(trait, chosen, stats)) {
                continue;
            }
            double weight = rollWeight(trait, chosen, stats);
            candidates.add(trait);
            weights.add(weight);
            total += weight;
        }
        if (candidates.isEmpty()) {
            return;
        }
        double roll = random.nextDouble() * total;
        double cumulative = 0.0;
        for (int i = 0; i < candidates.size(); i++) {
            cumulative += weights.get(i);
            if (roll < cumulative) {
                chosen.add(candidates.get(i));
                return;
            }
        }
        chosen.add(candidates.get(candidates.size() - 1));
    }

    private static boolean isAvailable(PersonalityTrait trait, List<PersonalityTrait> chosen,
                                       StudentStatistics stats) {
        if (!trait.isEligible(stats)) {
            return false;
        }
        for (PersonalityTrait held : chosen) {
            if (held.getId().equals(trait.getId()) || held.conflictsWith(trait.getId())) {
                return false;
            }
        }
        return true;
    }

    /**
     * The weight a trait rolls with for this student: the stat-driven
     * weight floored at the minimum, multiplied once for each trait
     * already held that it synergizes with.
     */
    static double rollWeight(PersonalityTrait trait, List<PersonalityTrait> chosen,
                             StudentStatistics stats) {
        double weight = Math.max(SimConstants.PERSONALITY_TRAIT_MIN_ROLL_WEIGHT,
                trait.rawRollWeight(stats));
        for (PersonalityTrait held : chosen) {
            if (held.synergizesWith(trait.getId())) {
                weight *= SimConstants.PERSONALITY_TRAIT_SYNERGY_MULTIPLIER;
            }
        }
        return weight;
    }

    /**
     * Builds the private random stream for one student. The seed and ID
     * are mixed (SplitMix64 finalizer) because {@link Random} produces
     * closely related first values for neighboring seeds.
     */
    static Random randomFor(long worldSeed, int studentId) {
        long z = worldSeed + (studentId + 1L) * 0x9E3779B97F4A7C15L;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        z ^= z >>> 31;
        return new Random(z);
    }

    private static void logSummary(int assigned, Map<String, Integer> counts,
                                   boolean backfill) {
        PersonalityTraitSet traitSet = PersonalityTraitLoader.load();
        GameLogger.logGeneration(backfill
                ? "=== Personality Trait Backfill Summary ==="
                : "=== Personality Trait Assignment Summary ===");
        StringBuilder sb = new StringBuilder();
        for (PersonalityTrait trait : traitSet.all()) {
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append(trait.getName()).append(": ")
                    .append(counts.getOrDefault(trait.getId(), 0));
        }
        GameLogger.logGeneration("Students: " + assigned + " | " + sb);
    }
}
