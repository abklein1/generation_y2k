package utility.personality;

import entity.SexualOrientation;
import entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utility.GameRandom;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Personality trait assigner")
class PersonalityTraitAssignerTest {

    @Test
    @DisplayName("Every student gets two or three compatible traits, one per category at least")
    void assignsCompatibleTraits() {
        PersonalityTraitSet traitSet = PersonalityTraitLoader.load();
        int withTwo = 0;
        int withThree = 0;
        Set<String> seen = new HashSet<>();

        for (long seed = 100L; seed < 105L; seed++) {
            GameRandom.reset();
            GameRandom.initialize(seed);
            HashMap<Integer, Student> students = randomPopulation(300, seed);
            PersonalityTraitAssigner.assignAll(students);

            for (Student student : students.values()) {
                List<String> ids = student.studentStatistics.getPersonalityTraits();
                assertTrue(ids.size() == 2 || ids.size() == 3,
                        "Expected 2-3 traits but got " + ids);
                assertEquals(ids.size(), new HashSet<>(ids).size(), "Traits must be distinct: " + ids);
                assertEquals(traitSet.inDeclarationOrder(ids), ids,
                        "Traits are stored in declaration order");

                boolean classroom = false;
                boolean social = false;
                for (String id : ids) {
                    PersonalityTrait trait = traitSet.get(id);
                    classroom |= trait.getCategory() == PersonalityTrait.Category.CLASSROOM;
                    social |= trait.getCategory() == PersonalityTrait.Category.SOCIAL;
                    for (String other : ids) {
                        assertFalse(trait.conflictsWith(other),
                                id + " conflicts with " + other + " in " + ids);
                    }
                }
                assertTrue(classroom, "Missing a classroom trait: " + ids);
                assertTrue(social, "Missing a social trait: " + ids);

                seen.addAll(ids);
                if (ids.size() == 2) {
                    withTwo++;
                } else {
                    withThree++;
                }
            }
        }

        assertTrue(withTwo > 0 && withThree > 0, "Both trait counts should occur");
        assertTrue(withTwo > withThree, "Two traits should be the more common count");
        assertEquals(traitSet.size(), seen.size(), "Every trait should be rollable: " + seen);
    }

    @Test
    @DisplayName("High determination skews toward Studious and away from Slacker")
    void determinationSkewsRolls() {
        GameRandom.reset();
        GameRandom.initialize(2024L);
        HashMap<Integer, Student> driven = uniformPopulation(600, 85, SexualOrientation.STRAIGHT);
        HashMap<Integer, Student> unmotivated = uniformPopulation(600, 20, SexualOrientation.STRAIGHT);
        PersonalityTraitAssigner.assignAll(driven);
        PersonalityTraitAssigner.assignAll(unmotivated);

        int drivenStudious = countWith(driven, "studious");
        int unmotivatedStudious = countWith(unmotivated, "studious");
        assertTrue(drivenStudious > unmotivatedStudious * 3,
                "Studious should be far more common with high determination; was "
                        + drivenStudious + " vs " + unmotivatedStudious);

        int drivenSlacker = countWith(driven, "slacker");
        int unmotivatedSlacker = countWith(unmotivated, "slacker");
        assertTrue(unmotivatedSlacker > drivenSlacker * 3,
                "Slacker should be far more common with low determination; was "
                        + unmotivatedSlacker + " vs " + drivenSlacker);
        assertTrue(unmotivatedStudious > 0 || drivenSlacker > 0,
                "The weight floor should keep unlikely traits possible");
    }

    @Test
    @DisplayName("Asexual students never roll Amorous")
    void asexualStudentsNeverRollAmorous() {
        GameRandom.reset();
        GameRandom.initialize(31415L);
        HashMap<Integer, Student> asexual = uniformPopulation(600, 50, SexualOrientation.ASEXUAL);
        HashMap<Integer, Student> straight = uniformPopulation(600, 50, SexualOrientation.STRAIGHT);
        PersonalityTraitAssigner.assignAll(asexual);
        PersonalityTraitAssigner.assignAll(straight);

        assertEquals(0, countWith(asexual, "amorous"));
        assertTrue(countWith(straight, "amorous") > 0,
                "The same population should roll Amorous when eligible");
    }

    @Test
    @DisplayName("The same seed gives the same traits and a different seed does not")
    void rollsAreSeeded() {
        GameRandom.reset();
        GameRandom.initialize(777L);
        HashMap<Integer, Student> first = randomPopulation(120, 9L);
        PersonalityTraitAssigner.assignAll(first);

        GameRandom.reset();
        GameRandom.initialize(777L);
        HashMap<Integer, Student> second = randomPopulation(120, 9L);
        PersonalityTraitAssigner.assignAll(second);

        GameRandom.reset();
        GameRandom.initialize(778L);
        HashMap<Integer, Student> other = randomPopulation(120, 9L);
        PersonalityTraitAssigner.assignAll(other);

        assertEquals(fingerprint(first), fingerprint(second));
        assertNotEquals(fingerprint(first), fingerprint(other));
    }

    @Test
    @DisplayName("Assigning traits leaves the shared random stream untouched")
    void doesNotConsumeSharedRandomStream() {
        // Built first: creating students draws from the shared stream.
        HashMap<Integer, Student> students = randomPopulation(50, 3L);

        GameRandom.reset();
        GameRandom.initialize(4242L);
        int expected = GameRandom.nextInt(1_000_000);

        GameRandom.reset();
        GameRandom.initialize(4242L);
        PersonalityTraitAssigner.assignAll(students);
        assertEquals(expected, GameRandom.nextInt(1_000_000),
                "World generation after trait assignment should be unchanged for a seed");
    }

    @Test
    @DisplayName("Backfill only touches students who have no traits")
    void assignMissingSkipsStudentsWithTraits() {
        GameRandom.reset();
        GameRandom.initialize(555L);
        HashMap<Integer, Student> students = randomPopulation(10, 5L);
        students.get(0).studentStatistics.setPersonalityTraits(List.of("restless", "loyal"));
        students.get(1).studentStatistics.setPersonalityTraits(null);

        int assigned = PersonalityTraitAssigner.assignMissing(students);

        assertEquals(9, assigned);
        assertEquals(List.of("restless", "loyal"),
                students.get(0).studentStatistics.getPersonalityTraits());
        for (Student student : students.values()) {
            assertTrue(student.studentStatistics.hasPersonalityTraits());
        }
        assertEquals(0, PersonalityTraitAssigner.assignMissing(students),
                "A second backfill has nothing left to do");
    }

    @Test
    @DisplayName("A synergy raises the roll weight and stats floor at the minimum")
    void rollWeightAppliesSynergyAndFloor() {
        PersonalityTraitSet traitSet = PersonalityTraitLoader.load();
        PersonalityTrait studious = traitSet.get("studious");
        PersonalityTrait ruleFollower = traitSet.get("rule_follower");

        Student average = student(50, SexualOrientation.STRAIGHT);
        double alone = PersonalityTraitAssigner.rollWeight(studious, List.of(), average.studentStatistics);
        double withSynergy = PersonalityTraitAssigner.rollWeight(studious, List.of(ruleFollower),
                average.studentStatistics);
        assertEquals(alone * constants.SimConstants.PERSONALITY_TRAIT_SYNERGY_MULTIPLIER,
                withSynergy, 1e-9);

        Student unmotivated = student(5, SexualOrientation.STRAIGHT);
        assertTrue(studious.rawRollWeight(unmotivated.studentStatistics) < 0,
                "The raw weight can go negative for a poor stat match");
        assertEquals(constants.SimConstants.PERSONALITY_TRAIT_MIN_ROLL_WEIGHT,
                PersonalityTraitAssigner.rollWeight(studious, List.of(), unmotivated.studentStatistics),
                1e-9);
    }

    private static int countWith(HashMap<Integer, Student> students, String traitId) {
        int count = 0;
        for (Student student : students.values()) {
            if (student.studentStatistics.getPersonalityTraits().contains(traitId)) {
                count++;
            }
        }
        return count;
    }

    private static String fingerprint(HashMap<Integer, Student> students) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < students.size(); i++) {
            sb.append(i).append(':')
                    .append(students.get(i).studentStatistics.getPersonalityTraits()).append('|');
        }
        return sb.toString();
    }

    /** Students at the population means except for the given determination. */
    private static HashMap<Integer, Student> uniformPopulation(int count, int determination,
                                                              SexualOrientation orientation) {
        HashMap<Integer, Student> students = new HashMap<>();
        for (int i = 0; i < count; i++) {
            students.put(i, student(determination, orientation));
        }
        return students;
    }

    /** Students with stats spread around the population means. */
    private static HashMap<Integer, Student> randomPopulation(int count, long statSeed) {
        Random stats = new Random(statSeed);
        HashMap<Integer, Student> students = new HashMap<>();
        for (int i = 0; i < count; i++) {
            Student student = student(spread(stats, 50), SexualOrientation.STRAIGHT);
            student.studentStatistics.setIntelligence(spread(stats, 100));
            student.studentStatistics.setCharisma(spread(stats, 50));
            student.studentStatistics.setAgility(spread(stats, 50));
            student.studentStatistics.setPerception(spread(stats, 50));
            student.studentStatistics.setEmpathy(spread(stats, 62));
            student.studentStatistics.setResponsibility(spread(stats, 62));
            student.studentStatistics.setCuriosity(spread(stats, 87));
            student.studentStatistics.setOpenMindedness(spread(stats, 93));
            students.put(i, student);
        }
        return students;
    }

    private static int spread(Random random, int mean) {
        return (int) Math.round(mean + random.nextGaussian() * 15);
    }

    private static Student student(int determination, SexualOrientation orientation) {
        Student student = new Student();
        student.studentStatistics.setIntelligence(100);
        student.studentStatistics.setCharisma(50);
        student.studentStatistics.setAgility(50);
        student.studentStatistics.setDetermination(determination);
        student.studentStatistics.setPerception(50);
        student.studentStatistics.setEmpathy(62);
        student.studentStatistics.setResponsibility(62);
        student.studentStatistics.setCuriosity(87);
        student.studentStatistics.setOpenMindedness(93);
        student.studentStatistics.setSexualOrientation(orientation);
        return student;
    }
}
