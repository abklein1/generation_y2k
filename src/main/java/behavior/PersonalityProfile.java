package behavior;

import entity.Student;
import utility.personality.PersonalityBranch;
import utility.personality.PersonalityModifier;
import utility.personality.PersonalityTrait;
import utility.personality.PersonalityTraitLoader;
import utility.personality.PersonalityTraitSet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The combined effect of a student's personality traits: the score of each
 * behavior tree branch and the value of each modifier.
 *
 * <p>A student with no traits gets the base scores and default modifier
 * values, which reproduce the behavior every student had before traits
 * existed. Trait IDs that are no longer defined in
 * {@code personality_traits.json} are ignored.</p>
 *
 * <p>Profiles are immutable and shared between students with the same
 * trait list.</p>
 */
public final class PersonalityProfile {

    /** Profiles for one loaded trait set, keyed by trait ID list. */
    private static final class Cache {
        private final PersonalityTraitSet traitSet;
        private final Map<List<String>, PersonalityProfile> profiles = new ConcurrentHashMap<>();

        private Cache(PersonalityTraitSet traitSet) {
            this.traitSet = traitSet;
        }
    }

    private static volatile Cache cache;

    private final List<PersonalityTrait> traits;
    private final Map<PersonalityBranch, Integer> branchScores;
    private final Map<PersonalityModifier, Double> modifiers;

    private PersonalityProfile(PersonalityTraitSet traitSet, List<String> traitIds) {
        List<PersonalityTrait> resolved = new ArrayList<>();
        for (String id : traitIds) {
            PersonalityTrait trait = traitSet.get(id);
            if (trait != null && !resolved.contains(trait)) {
                resolved.add(trait);
            }
        }
        this.traits = Collections.unmodifiableList(resolved);

        Map<PersonalityBranch, Integer> scores = new EnumMap<>(PersonalityBranch.class);
        for (PersonalityBranch branch : PersonalityBranch.values()) {
            int score = traitSet.baseScore(branch);
            for (PersonalityTrait trait : resolved) {
                score += trait.getBranchBias(branch);
            }
            scores.put(branch, score);
        }
        this.branchScores = scores;

        Map<PersonalityModifier, Double> values = new EnumMap<>(PersonalityModifier.class);
        for (PersonalityModifier modifier : PersonalityModifier.values()) {
            double value = modifier.getDefaultValue();
            for (PersonalityTrait trait : resolved) {
                Double traitValue = trait.getModifiers().get(modifier);
                if (traitValue != null) {
                    value = modifier.combine(value, traitValue);
                }
            }
            values.put(modifier, value);
        }
        this.modifiers = values;
    }

    /**
     * The profile for a student's stored personality traits.
     *
     * @param student the student (may be null)
     * @return the student's profile; the trait-less profile for null
     */
    public static PersonalityProfile of(Student student) {
        if (student == null || student.studentStatistics == null) {
            return of(Collections.emptyList());
        }
        return of(student.studentStatistics.getPersonalityTraits());
    }

    /**
     * The profile for a list of trait IDs.
     *
     * @param traitIds trait IDs (may be null or empty)
     * @return the combined profile
     */
    public static PersonalityProfile of(List<String> traitIds) {
        PersonalityTraitSet traitSet = PersonalityTraitLoader.load();
        Cache current = cache;
        if (current == null || current.traitSet != traitSet) {
            // The loader cache was reset; profiles built from the old
            // definitions are stale.
            current = new Cache(traitSet);
            cache = current;
        }
        List<String> key = new ArrayList<>();
        if (traitIds != null) {
            for (String id : traitIds) {
                if (id != null) {
                    key.add(id);
                }
            }
        }
        PersonalityProfile profile = current.profiles.get(key);
        if (profile == null) {
            profile = new PersonalityProfile(traitSet, key);
            current.profiles.put(Collections.unmodifiableList(key), profile);
        }
        return profile;
    }

    /**
     * The score of a branch: its base score plus every trait's bias.
     * A branch at or below zero is left out of the tree.
     *
     * @param branch the behavior tree branch
     * @return the combined score
     */
    public int branchScore(PersonalityBranch branch) {
        return branchScores.get(branch);
    }

    /**
     * The branches of one scope that belong in the tree, highest score
     * first. Branches scoring zero or less are dropped; ties keep the
     * declaration order of {@link PersonalityBranch}.
     *
     * @param scope in-class or free-time
     * @return the branches to add, in order
     */
    public List<PersonalityBranch> orderedBranches(PersonalityBranch.Scope scope) {
        List<PersonalityBranch> ordered = new ArrayList<>();
        for (PersonalityBranch branch : PersonalityBranch.values()) {
            if (branch.getScope() == scope && branchScore(branch) > 0) {
                ordered.add(branch);
            }
        }
        // List.sort is stable, so equal scores stay in declaration order.
        ordered.sort(Comparator.comparingInt(this::branchScore).reversed());
        return ordered;
    }

    /**
     * The combined value of a modifier across the student's traits, or
     * the modifier's default when no trait sets it.
     *
     * @param modifier the modifier
     * @return the combined value (1.0 for a set flag, 0.0 for an unset one)
     */
    public double modifier(PersonalityModifier modifier) {
        return modifiers.get(modifier);
    }

    /**
     * Whether any of the student's traits sets a flag modifier.
     *
     * @param modifier a flag modifier
     * @return true when set
     */
    public boolean flag(PersonalityModifier modifier) {
        return modifiers.get(modifier) > 0.0;
    }

    /**
     * Whether the student holds a trait that is defined in the JSON.
     *
     * @param traitId the trait ID
     * @return true when the student has the trait
     */
    public boolean hasTrait(String traitId) {
        for (PersonalityTrait trait : traits) {
            if (trait.getId().equals(traitId)) {
                return true;
            }
        }
        return false;
    }

    /** The student's traits that are defined in the JSON, in stored order. */
    public List<PersonalityTrait> getTraits() {
        return traits;
    }

    public boolean isEmpty() {
        return traits.isEmpty();
    }
}
