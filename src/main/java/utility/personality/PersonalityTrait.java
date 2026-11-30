package utility.personality;

import entity.SexualOrientation;
import utility.StudentStatistics;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * One personality trait as defined in {@code personality_traits.json}.
 * Immutable; built and validated by {@link PersonalityTraitLoader}.
 */
public final class PersonalityTrait {

    /**
     * ID of the Daydreamer trait, which code outside the behavior tree
     * checks for directly: only exams give a Daydreamer academic pressure.
     */
    public static final String ID_DAYDREAMER = "daydreamer";

    /** Whether a trait mainly shapes class-time or social behavior. */
    public enum Category {
        CLASSROOM("classroom"),
        SOCIAL("social");

        private final String key;

        Category(String key) {
            this.key = key;
        }

        /** The value used for {@code category} in the JSON file. */
        public String getKey() {
            return key;
        }

        /**
         * Finds a category by its JSON value.
         *
         * @param key the JSON value
         * @return the matching category, or null when unknown
         */
        public static Category fromKey(String key) {
            for (Category category : values()) {
                if (category.key.equals(key)) {
                    return category;
                }
            }
            return null;
        }
    }

    private final String id;
    private final String name;
    private final Category category;
    private final String description;
    private final Set<String> conflicts;
    private final Set<String> synergies;
    private final double rollBase;
    private final Map<RollStat, Double> rollCoefficients;
    private final Map<PersonalityBranch, Integer> branchBias;
    private final Map<PersonalityModifier, Double> modifiers;
    private final Set<SexualOrientation> ineligibleOrientations;

    PersonalityTrait(String id, String name, Category category, String description,
                     Set<String> conflicts, Set<String> synergies,
                     double rollBase, Map<RollStat, Double> rollCoefficients,
                     Map<PersonalityBranch, Integer> branchBias,
                     Map<PersonalityModifier, Double> modifiers,
                     Set<SexualOrientation> ineligibleOrientations) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.conflicts = Collections.unmodifiableSet(new LinkedHashSet<>(conflicts));
        this.synergies = Collections.unmodifiableSet(new LinkedHashSet<>(synergies));
        this.rollBase = rollBase;
        this.rollCoefficients = Collections.unmodifiableMap(
                rollCoefficients.isEmpty() ? new EnumMap<>(RollStat.class)
                        : new EnumMap<>(rollCoefficients));
        this.branchBias = Collections.unmodifiableMap(
                branchBias.isEmpty() ? new EnumMap<>(PersonalityBranch.class)
                        : new EnumMap<>(branchBias));
        this.modifiers = Collections.unmodifiableMap(
                modifiers.isEmpty() ? new EnumMap<>(PersonalityModifier.class)
                        : new EnumMap<>(modifiers));
        this.ineligibleOrientations = Collections.unmodifiableSet(
                ineligibleOrientations.isEmpty() ? EnumSet.noneOf(SexualOrientation.class)
                        : EnumSet.copyOf(ineligibleOrientations));
    }

    /** The trait's key in the JSON file, e.g. {@code rule_follower}. */
    public String getId() {
        return id;
    }

    /** The display name, e.g. {@code Rule-Follower}. */
    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    /** A one-sentence description shown in the student stat window. */
    public String getDescription() {
        return description;
    }

    /** IDs of traits that cannot be held together with this one (symmetric). */
    public Set<String> getConflicts() {
        return conflicts;
    }

    /** IDs of traits that become more likely once this one is held (symmetric). */
    public Set<String> getSynergies() {
        return synergies;
    }

    public boolean conflictsWith(String otherTraitId) {
        return conflicts.contains(otherTraitId);
    }

    public boolean synergizesWith(String otherTraitId) {
        return synergies.contains(otherTraitId);
    }

    /** The roll weight for a student with exactly average stats. */
    public double getRollBase() {
        return rollBase;
    }

    /** Weight change per stat point above the population mean. */
    public Map<RollStat, Double> getRollCoefficients() {
        return rollCoefficients;
    }

    /**
     * Computes the unclamped roll weight for a student:
     * {@code base + sum(coefficient * (stat - mean))}.
     *
     * @param stats the student's statistics
     * @return the raw weight, which may be zero or negative
     */
    public double rawRollWeight(StudentStatistics stats) {
        double weight = rollBase;
        for (Map.Entry<RollStat, Double> entry : rollCoefficients.entrySet()) {
            RollStat stat = entry.getKey();
            weight += entry.getValue() * (stat.read(stats) - stat.getMean());
        }
        return weight;
    }

    /**
     * How much this trait raises or lowers a branch's score.
     *
     * @param branch the behavior tree branch
     * @return the bias, zero when the trait does not mention the branch
     */
    public int getBranchBias(PersonalityBranch branch) {
        Integer bias = branchBias.get(branch);
        return bias != null ? bias : 0;
    }

    /** Every branch bias this trait defines. */
    public Map<PersonalityBranch, Integer> getBranchBiases() {
        return branchBias;
    }

    /**
     * Modifier values this trait sets. Flags are stored as 1.0.
     */
    public Map<PersonalityModifier, Double> getModifiers() {
        return modifiers;
    }

    /** Orientations that can never roll this trait. */
    public Set<SexualOrientation> getIneligibleOrientations() {
        return ineligibleOrientations;
    }

    /**
     * Whether a student may roll this trait at all, before conflicts with
     * traits they already hold are considered.
     *
     * @param stats the student's statistics
     * @return true when the student is eligible
     */
    public boolean isEligible(StudentStatistics stats) {
        return !ineligibleOrientations.contains(stats.getSexualOrientation());
    }

    @Override
    public String toString() {
        return name;
    }
}
