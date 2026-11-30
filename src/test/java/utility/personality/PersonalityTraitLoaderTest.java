package utility.personality;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Personality trait loader")
class PersonalityTraitLoaderTest {

    private static final String BRANCHES = """
            "branches": {
              "inClass": { "jealousy": 0, "studious": 0, "engaged": 60,
                           "social": 0, "distracted": 40, "bored": 20 },
              "freeTime": { "jealousy": 80, "socialize": 60, "locker": 40, "daydream": 20 }
            }
            """;

    @AfterEach
    void resetCache() {
        PersonalityTraitLoader.resetCache();
    }

    @Test
    @DisplayName("Parses the shipped file into eight classroom and five social traits")
    void parsesShippedFile() {
        PersonalityTraitSet traits = PersonalityTraitLoader.load();

        assertEquals(13, traits.size());
        assertEquals(8, traits.ofCategory(PersonalityTrait.Category.CLASSROOM).size());
        assertEquals(5, traits.ofCategory(PersonalityTrait.Category.SOCIAL).size());
        assertFalse(traits.contains("rebellious"), "Rebellious is reserved for a future stat");

        for (PersonalityTrait trait : traits.all()) {
            assertFalse(trait.getName().isBlank(), trait.getId() + " needs a display name");
            assertFalse(trait.getDescription().isBlank(), trait.getId() + " needs a description");
            assertTrue(trait.getRollBase() > 0, trait.getId() + " needs a positive base weight");
        }
        assertNotNull(traits.get(PersonalityTrait.ID_DAYDREAMER),
                "The trait ID referenced from code must exist in the file");
    }

    @Test
    @DisplayName("Keeps traits in the order the file declares them")
    void keepsDeclarationOrder() {
        List<String> ids = new ArrayList<>();
        for (PersonalityTrait trait : PersonalityTraitLoader.load().all()) {
            ids.add(trait.getId());
        }
        assertEquals(List.of("studious", "chatty", "daydreamer", "shy", "dramatic", "slacker",
                "rule_follower", "restless", "outgoing", "amorous", "permissive", "assertive",
                "loyal"), ids);
    }

    @Test
    @DisplayName("Conflicts and synergies are symmetric and never overlap")
    void conflictsAndSynergiesAreSymmetric() {
        PersonalityTraitSet traits = PersonalityTraitLoader.load();
        for (PersonalityTrait trait : traits.all()) {
            for (String other : trait.getConflicts()) {
                assertTrue(traits.get(other).conflictsWith(trait.getId()),
                        other + " should conflict back with " + trait.getId());
                assertFalse(trait.synergizesWith(other),
                        trait.getId() + " cannot both conflict and synergize with " + other);
            }
            for (String other : trait.getSynergies()) {
                assertTrue(traits.get(other).synergizesWith(trait.getId()),
                        other + " should synergize back with " + trait.getId());
            }
        }
        // Rule-Follower lists no conflicts of its own and Rebellious is gone.
        assertTrue(traits.get("rule_follower").getConflicts().isEmpty());
        // Declared on Shy only; the loader mirrors it onto Outgoing.
        assertTrue(traits.get("outgoing").conflictsWith("shy"));
        assertTrue(traits.get("assertive").conflictsWith("shy"));
    }

    @Test
    @DisplayName("Every trait can be combined with at least two others, one from each category")
    void everyTraitHasCompatiblePartners() {
        PersonalityTraitSet traits = PersonalityTraitLoader.load();
        for (PersonalityTrait trait : traits.all()) {
            int compatible = 0;
            boolean classroomPartner = false;
            boolean socialPartner = false;
            for (PersonalityTrait other : traits.all()) {
                if (other == trait || trait.conflictsWith(other.getId())) {
                    continue;
                }
                compatible++;
                classroomPartner |= other.getCategory() == PersonalityTrait.Category.CLASSROOM;
                socialPartner |= other.getCategory() == PersonalityTrait.Category.SOCIAL;
            }
            assertTrue(compatible >= 2, trait.getId() + " needs at least two compatible partners");
            assertTrue(classroomPartner && socialPartner,
                    trait.getId() + " needs a compatible partner in each category");
        }
    }

    @Test
    @DisplayName("Base scores reproduce the pre-trait tree order")
    void baseScoresMatchBaselineTree() {
        PersonalityTraitSet traits = PersonalityTraitLoader.load();
        // In class: engaged, then distracted, then bored; the rest are off.
        assertTrue(traits.baseScore(PersonalityBranch.CLASS_ENGAGED)
                > traits.baseScore(PersonalityBranch.CLASS_DISTRACTED));
        assertTrue(traits.baseScore(PersonalityBranch.CLASS_DISTRACTED)
                > traits.baseScore(PersonalityBranch.CLASS_BORED));
        assertTrue(traits.baseScore(PersonalityBranch.CLASS_BORED) > 0);
        assertEquals(0, traits.baseScore(PersonalityBranch.CLASS_JEALOUSY));
        assertEquals(0, traits.baseScore(PersonalityBranch.CLASS_STUDIOUS));
        assertEquals(0, traits.baseScore(PersonalityBranch.CLASS_SOCIAL));
        // Free time: jealousy, socialize, locker, daydream.
        assertTrue(traits.baseScore(PersonalityBranch.FREE_JEALOUSY)
                > traits.baseScore(PersonalityBranch.FREE_SOCIALIZE));
        assertTrue(traits.baseScore(PersonalityBranch.FREE_SOCIALIZE)
                > traits.baseScore(PersonalityBranch.FREE_LOCKER));
        assertTrue(traits.baseScore(PersonalityBranch.FREE_LOCKER)
                > traits.baseScore(PersonalityBranch.FREE_DAYDREAM));
        assertTrue(traits.baseScore(PersonalityBranch.FREE_DAYDREAM) > 0);
    }

    @Test
    @DisplayName("Caches the parsed set until the cache is reset")
    void cachesUntilReset() {
        PersonalityTraitSet first = PersonalityTraitLoader.load();
        assertSame(first, PersonalityTraitLoader.load());

        PersonalityTraitLoader.resetCache();
        assertNotSame(first, PersonalityTraitLoader.load());
    }

    @Test
    @DisplayName("Mirrors a conflict that is written on one side only")
    void mirrorsOneSidedLinks() {
        PersonalityTraitSet traits = parse("""
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "conflicts": ["loud"], "synergies": ["kind"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d" },
                "kind":  { "name": "Kind", "category": "social", "description": "d",
                           "modifiers": { "yieldsInConflicts": true, "friendsOnly": false } }
                """);

        assertTrue(traits.get("loud").conflictsWith("quiet"));
        assertTrue(traits.get("kind").synergizesWith("quiet"));
        assertEquals(1.0, traits.get("loud").getRollBase(), "Base weight defaults to 1");
        assertEquals(1.0, traits.get("kind").getModifiers()
                .get(PersonalityModifier.YIELDS_IN_CONFLICTS));
        assertFalse(traits.get("kind").getModifiers().containsKey(PersonalityModifier.FRIENDS_ONLY),
                "A flag set to false is the same as leaving it out");
    }

    @Test
    @DisplayName("Fails fast on an unknown trait ID in conflicts or synergies")
    void rejectsUnknownTraitReference() {
        assertInvalid("unknown trait 'nobody'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "conflicts": ["nobody"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("unknown trait 'nobody'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "synergies": ["nobody"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
    }

    @Test
    @DisplayName("Fails fast on an unknown branch name")
    void rejectsUnknownBranch() {
        assertInvalid("unknown branch 'napping'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "branchBias": { "napping": 10 } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        // A free-time branch name is not valid among the in-class biases.
        assertInvalid("unknown branch 'locker'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "branchBias": { "locker": 10 } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
    }

    @Test
    @DisplayName("Fails fast on an unknown modifier, stat, category, or trait key")
    void rejectsUnknownKeys() {
        assertInvalid("unknown modifier 'superSpeed'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "modifiers": { "superSpeed": 2 } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("unknown stat 'swagger'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "rollWeight": { "base": 1.0, "swagger": 0.5 } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("unknown category 'athletic'", """
                "quiet": { "name": "Quiet", "category": "athletic", "description": "d" },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("unknown key 'conflict'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "conflict": ["loud"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("unknown orientation 'ROBOT'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "ineligibleOrientations": ["ROBOT"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
    }

    @Test
    @DisplayName("Rejects modifier values of the wrong type or range")
    void rejectsBadModifierValues() {
        assertInvalid("must be true or false", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "modifiers": { "quietInClass": 1 } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
        assertInvalid("must be between 0 and 1", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d" },
                "loud":  { "name": "Loud", "category": "social", "description": "d",
                           "modifiers": { "strangerApproachChance": 40 } }
                """);
        assertInvalid("must be a number", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "modifiers": { "determinationThreshold": "low" } },
                "loud":  { "name": "Loud", "category": "social", "description": "d" }
                """);
    }

    @Test
    @DisplayName("Rejects a trait set that cannot give every student one trait per category")
    void rejectsMissingCategory() {
        assertInvalid("no trait has category 'social'", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d" }
                """);
    }

    @Test
    @DisplayName("Rejects a pair listed as both a conflict and a synergy")
    void rejectsConflictingSynergy() {
        assertInvalid("both a conflict and a synergy", """
                "quiet": { "name": "Quiet", "category": "classroom", "description": "d",
                           "conflicts": ["loud"] },
                "loud":  { "name": "Loud", "category": "social", "description": "d",
                           "synergies": ["quiet"] }
                """);
    }

    @Test
    @DisplayName("Rejects a file with a missing branch base score")
    void rejectsMissingBaseScore() {
        String json = """
                { "branches": {
                    "inClass": { "jealousy": 0, "studious": 0, "engaged": 60,
                                 "social": 0, "distracted": 40 },
                    "freeTime": { "jealousy": 80, "socialize": 60, "locker": 40, "daydream": 20 }
                  },
                  "traits": {
                    "quiet": { "name": "Quiet", "category": "classroom", "description": "d" },
                    "loud":  { "name": "Loud", "category": "social", "description": "d" }
                  } }
                """;
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> PersonalityTraitLoader.parse(new StringReader(json), "test"));
        assertTrue(thrown.getMessage().contains("missing base score for branch 'bored'"),
                thrown.getMessage());
    }

    private static PersonalityTraitSet parse(String traitsBody) {
        return PersonalityTraitLoader.parse(new StringReader(wrap(traitsBody)), "test");
    }

    private static void assertInvalid(String expectedMessagePart, String traitsBody) {
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> parse(traitsBody));
        assertTrue(thrown.getMessage().contains(expectedMessagePart),
                "Expected message containing \"" + expectedMessagePart + "\" but was: "
                        + thrown.getMessage());
    }

    private static String wrap(String traitsBody) {
        return "{ " + BRANCHES + ", \"traits\": { " + traitsBody + " } }";
    }
}
