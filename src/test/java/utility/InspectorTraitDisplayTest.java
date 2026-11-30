package utility;

import entity.Student;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utility.personality.PersonalityTrait;
import utility.personality.PersonalityTraitLoader;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Inspector personality trait display")
class InspectorTraitDisplayTest {

    @Test
    @DisplayName("The Stats tab lists each trait with its name and description")
    void statsTextListsTraitsWithDescriptions() {
        Student student = student("Kayla");
        student.studentStatistics.setPersonalityTraits(List.of("studious", "outgoing"));

        String stats = Inspector.buildStudentStatsText(student);

        assertTrue(stats.contains("Personality Traits:\n"
                        + "   Studious - Prefers paying attention in class over socializing.\n"
                        + "   Outgoing - Approaches people they do not know.\n"),
                stats);
        assertFalse(stats.contains("(none)"));
    }

    @Test
    @DisplayName("The section sits between Secondary Stats and Needs")
    void statsSectionIsPlacedAfterSecondaryStats() {
        Student student = student("Kayla");
        student.studentStatistics.setPersonalityTraits(List.of("shy", "loyal"));

        String stats = Inspector.buildStudentStatsText(student);

        int secondary = stats.indexOf("Secondary Stats:");
        int traits = stats.indexOf("Personality Traits:");
        int needs = stats.indexOf("Needs:");
        int status = stats.indexOf("Status Effects:");
        assertTrue(secondary >= 0 && traits > secondary, stats);
        assertTrue(needs > traits, stats);
        assertTrue(status > needs, stats);
    }

    @Test
    @DisplayName("Every trait in the file shows its own name and description")
    void everyDefinedTraitIsDisplayed() {
        for (PersonalityTrait trait : PersonalityTraitLoader.load().all()) {
            Student student = student("Kayla");
            student.studentStatistics.setPersonalityTraits(List.of(trait.getId()));

            String stats = Inspector.buildStudentStatsText(student);

            assertTrue(stats.contains("   " + trait.getName() + " - " + trait.getDescription() + "\n"),
                    "Missing line for " + trait.getId() + " in:\n" + stats);
        }
    }

    @Test
    @DisplayName("A student without traits reads (none) rather than hiding the section")
    void statsTextShowsNoneForTraitlessStudent() {
        Student fresh = student("Kayla");
        assertTrue(Inspector.buildStudentStatsText(fresh).contains("Personality Traits:\n   (none)\n"));

        // A save made before traits existed deserializes the field as null.
        Student legacy = student("Kayla");
        legacy.studentStatistics.setPersonalityTraits(null);
        assertTrue(Inspector.buildStudentStatsText(legacy).contains("Personality Traits:\n   (none)\n"));
    }

    @Test
    @DisplayName("A trait that is no longer defined is shown by its raw ID")
    void statsTextFallsBackToRawIdForUnknownTrait() {
        Student student = student("Kayla");
        student.studentStatistics.setPersonalityTraits(List.of("studious", "rebellious"));

        String stats = Inspector.buildStudentStatsText(student);

        assertTrue(stats.contains("   Studious - Prefers paying attention in class over socializing.\n"
                + "   rebellious\n"), stats);
    }

    @Test
    @DisplayName("The description sentence names the traits in prose")
    void descriptionSentenceNamesTraits() {
        Student student = student("Kayla");
        assertNull(Inspector.buildPersonalitySentence(student));

        student.studentStatistics.setPersonalityTraits(List.of("studious", "outgoing"));
        assertEquals("Kayla's personality traits are Studious and Outgoing.",
                Inspector.buildPersonalitySentence(student));

        student.studentStatistics.setPersonalityTraits(List.of("rule_follower", "shy", "loyal"));
        assertEquals("Kayla's personality traits are Rule-Follower, Shy, and Loyal.",
                Inspector.buildPersonalitySentence(student));

        student.studentStatistics.setPersonalityTraits(List.of("rebellious"));
        assertEquals("Kayla's personality trait is rebellious.",
                Inspector.buildPersonalitySentence(student));
    }

    private static Student student(String firstName) {
        Student student = new Student();
        student.studentName.setFirstName(firstName);
        student.studentName.setLastName("Inspect");
        student.studentStatistics.setIntelligence(100);
        student.studentStatistics.setCharisma(50);
        student.studentStatistics.setAgility(50);
        student.studentStatistics.setDetermination(50);
        student.studentStatistics.setPerception(50);
        return student;
    }
}
