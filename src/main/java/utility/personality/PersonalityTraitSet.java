package utility.personality;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The parsed contents of {@code personality_traits.json}: every trait in
 * declaration order plus the base score of each behavior tree branch.
 * Immutable; a new instance is produced whenever the loader cache is reset.
 */
public final class PersonalityTraitSet {

    private final Map<String, PersonalityTrait> traits;
    private final Map<PersonalityBranch, Integer> baseScores;

    PersonalityTraitSet(Map<String, PersonalityTrait> traits,
                        Map<PersonalityBranch, Integer> baseScores) {
        this.traits = Collections.unmodifiableMap(new LinkedHashMap<>(traits));
        this.baseScores = Collections.unmodifiableMap(new EnumMap<>(baseScores));
    }

    /**
     * Looks up a trait by ID.
     *
     * @param id the trait ID
     * @return the trait, or null when the ID is not defined
     */
    public PersonalityTrait get(String id) {
        return id == null ? null : traits.get(id);
    }

    public boolean contains(String id) {
        return id != null && traits.containsKey(id);
    }

    /** Every trait in the order the JSON file declares them. */
    public Collection<PersonalityTrait> all() {
        return traits.values();
    }

    /** Traits of one category in declaration order. */
    public List<PersonalityTrait> ofCategory(PersonalityTrait.Category category) {
        List<PersonalityTrait> result = new ArrayList<>();
        for (PersonalityTrait trait : traits.values()) {
            if (trait.getCategory() == category) {
                result.add(trait);
            }
        }
        return result;
    }

    public int size() {
        return traits.size();
    }

    /**
     * The score a branch has before any trait bias is applied. These are
     * the scores a student without traits is built from.
     *
     * @param branch the behavior tree branch
     * @return the base score
     */
    public int baseScore(PersonalityBranch branch) {
        return baseScores.get(branch);
    }

    /**
     * Sorts trait IDs into declaration order so a student's trait list
     * reads the same no matter which order the traits were rolled in.
     * IDs this set does not define keep their relative order at the end.
     *
     * @param ids the trait IDs to order
     * @return a new list in declaration order
     */
    public List<String> inDeclarationOrder(Collection<String> ids) {
        List<String> ordered = new ArrayList<>();
        for (String id : traits.keySet()) {
            if (ids.contains(id)) {
                ordered.add(id);
            }
        }
        for (String id : ids) {
            if (!traits.containsKey(id) && !ordered.contains(id)) {
                ordered.add(id);
            }
        }
        return ordered;
    }
}
