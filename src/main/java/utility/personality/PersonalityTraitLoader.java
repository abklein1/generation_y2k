package utility.personality;

import entity.SexualOrientation;
import org.json.simple.parser.ContainerFactory;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import utility.io.ResourceAccess;

import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads and validates {@code personality_traits.json}.
 *
 * <p>The file is the single place traits are tuned, so the loader fails
 * fast on anything it does not recognize (unknown trait IDs in
 * {@code conflicts}/{@code synergies}, unknown branch names, unknown
 * modifier or stat keys) rather than silently ignoring a typo. Conflicts
 * and synergies only need to be written on one side; the loader makes
 * both symmetric.</p>
 *
 * <p>The parsed set is cached; {@link #resetCache()} drops it for tests.</p>
 */
public final class PersonalityTraitLoader {

    /** Classpath location of the trait definitions. */
    public static final String DEFAULT_PATH = "/Resources/Personality/personality_traits.json";

    private static final String KEY_BRANCHES = "branches";
    private static final String KEY_TRAITS = "traits";
    private static final String KEY_NAME = "name";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_CONFLICTS = "conflicts";
    private static final String KEY_SYNERGIES = "synergies";
    private static final String KEY_ROLL_WEIGHT = "rollWeight";
    private static final String KEY_ROLL_BASE = "base";
    private static final String KEY_MODIFIERS = "modifiers";
    private static final String KEY_INELIGIBLE_ORIENTATIONS = "ineligibleOrientations";

    private static final Set<String> TRAIT_KEYS = Set.of(
            KEY_NAME, KEY_CATEGORY, KEY_DESCRIPTION, KEY_CONFLICTS, KEY_SYNERGIES,
            KEY_ROLL_WEIGHT, KEY_MODIFIERS, KEY_INELIGIBLE_ORIENTATIONS,
            PersonalityBranch.Scope.IN_CLASS.getBiasKey(),
            PersonalityBranch.Scope.FREE_TIME.getBiasKey());

    // json-simple's default JSONObject is a HashMap; insertion-ordered
    // containers keep traits in the order the file declares them.
    private static final ContainerFactory ORDERED_CONTAINERS = new ContainerFactory() {
        @Override
        public Map<String, Object> createObjectContainer() {
            return new LinkedHashMap<>();
        }

        @Override
        public List<Object> creatArrayContainer() {
            return new ArrayList<>();
        }
    };

    private static volatile PersonalityTraitSet cached;

    private PersonalityTraitLoader() {
    }

    /**
     * Returns the game's trait definitions, parsing them on first use.
     *
     * @return the validated trait set (never null)
     * @throws IllegalStateException if the file is missing, unreadable, or invalid
     */
    public static PersonalityTraitSet load() {
        PersonalityTraitSet result = cached;
        if (result == null) {
            synchronized (PersonalityTraitLoader.class) {
                result = cached;
                if (result == null) {
                    result = parseResource(DEFAULT_PATH);
                    cached = result;
                }
            }
        }
        return result;
    }

    /**
     * Clears the cached trait set. Intended for tests.
     */
    public static void resetCache() {
        cached = null;
    }

    /**
     * Parses and validates trait definitions from any reader, without
     * touching the cache.
     *
     * @param reader source of the JSON text
     * @param source name used in error messages
     * @return the validated trait set
     * @throws IllegalStateException if the JSON is unreadable or invalid
     */
    public static PersonalityTraitSet parse(Reader reader, String source) {
        Object root;
        try {
            root = new JSONParser().parse(reader, ORDERED_CONTAINERS);
        } catch (IOException | ParseException e) {
            throw new IllegalStateException("Failed to read personality traits: " + source, e);
        }
        return build(asObject(root, source, "the top level"), source);
    }

    private static PersonalityTraitSet parseResource(String path) {
        try (Reader reader = ResourceAccess.reader(path)) {
            return parse(reader, path);
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Failed to read personality traits: " + path, e);
        }
    }

    private static PersonalityTraitSet build(Map<?, ?> root, String source) {
        Map<PersonalityBranch, Integer> baseScores = readBaseScores(
                asObject(require(root, KEY_BRANCHES, source, "the top level"),
                        source, KEY_BRANCHES),
                source);

        Map<?, ?> traitObjects = asObject(require(root, KEY_TRAITS, source, "the top level"),
                source, KEY_TRAITS);
        if (traitObjects.isEmpty()) {
            throw invalid(source, "no traits are defined");
        }

        Set<String> ids = new LinkedHashSet<>();
        for (Object key : traitObjects.keySet()) {
            ids.add(key.toString());
        }

        // First pass: read each side's declared links so they can be mirrored.
        Map<String, Set<String>> conflicts = new LinkedHashMap<>();
        Map<String, Set<String>> synergies = new LinkedHashMap<>();
        for (String id : ids) {
            Map<?, ?> def = asObject(traitObjects.get(id), source, "trait '" + id + "'");
            conflicts.put(id, readTraitLinks(def, KEY_CONFLICTS, id, ids, source));
            synergies.put(id, readTraitLinks(def, KEY_SYNERGIES, id, ids, source));
        }
        makeSymmetric(conflicts);
        makeSymmetric(synergies);
        for (String id : ids) {
            for (String other : synergies.get(id)) {
                if (conflicts.get(id).contains(other)) {
                    throw invalid(source, "traits '" + id + "' and '" + other
                            + "' are listed as both a conflict and a synergy");
                }
            }
        }

        Map<String, PersonalityTrait> traits = new LinkedHashMap<>();
        Set<PersonalityTrait.Category> categoriesSeen =
                EnumSet.noneOf(PersonalityTrait.Category.class);
        for (String id : ids) {
            Map<?, ?> def = asObject(traitObjects.get(id), source, "trait '" + id + "'");
            PersonalityTrait trait = readTrait(id, def, conflicts.get(id),
                    synergies.get(id), source);
            traits.put(id, trait);
            categoriesSeen.add(trait.getCategory());
        }
        for (PersonalityTrait.Category category : PersonalityTrait.Category.values()) {
            if (!categoriesSeen.contains(category)) {
                throw invalid(source, "no trait has category '" + category.getKey()
                        + "'; every student needs one of each category");
            }
        }

        return new PersonalityTraitSet(traits, baseScores);
    }

    private static Map<PersonalityBranch, Integer> readBaseScores(Map<?, ?> branches,
                                                                  String source) {
        Map<PersonalityBranch, Integer> scores = new EnumMap<>(PersonalityBranch.class);
        for (PersonalityBranch.Scope scope : PersonalityBranch.Scope.values()) {
            String where = KEY_BRANCHES + "." + scope.getBaseScoreKey();
            Map<?, ?> scoped = asObject(
                    require(branches, scope.getBaseScoreKey(), source, KEY_BRANCHES),
                    source, where);
            for (Map.Entry<?, ?> entry : scoped.entrySet()) {
                String key = entry.getKey().toString();
                PersonalityBranch branch = PersonalityBranch.fromKey(scope, key);
                if (branch == null) {
                    throw invalid(source, "unknown branch '" + key + "' in " + where);
                }
                scores.put(branch, asInt(entry.getValue(), source, where + "." + key));
            }
        }
        for (Object key : branches.keySet()) {
            boolean known = false;
            for (PersonalityBranch.Scope scope : PersonalityBranch.Scope.values()) {
                known |= scope.getBaseScoreKey().equals(key.toString());
            }
            if (!known) {
                throw invalid(source, "unknown key '" + key + "' in " + KEY_BRANCHES);
            }
        }
        for (PersonalityBranch branch : PersonalityBranch.values()) {
            if (!scores.containsKey(branch)) {
                throw invalid(source, "missing base score for branch '" + branch.getKey()
                        + "' in " + KEY_BRANCHES + "." + branch.getScope().getBaseScoreKey());
            }
        }
        return scores;
    }

    private static Set<String> readTraitLinks(Map<?, ?> def, String key, String id,
                                              Set<String> knownIds, String source) {
        Set<String> links = new LinkedHashSet<>();
        Object value = def.get(key);
        if (value == null) {
            return links;
        }
        String where = "trait '" + id + "' " + key;
        for (Object entry : asArray(value, source, where)) {
            String other = String.valueOf(entry);
            if (!knownIds.contains(other)) {
                throw invalid(source, "unknown trait '" + other + "' in " + where);
            }
            if (other.equals(id)) {
                throw invalid(source, where + " lists the trait itself");
            }
            links.add(other);
        }
        return links;
    }

    private static void makeSymmetric(Map<String, Set<String>> links) {
        for (Map.Entry<String, Set<String>> entry : links.entrySet()) {
            for (String other : new ArrayList<>(entry.getValue())) {
                links.get(other).add(entry.getKey());
            }
        }
    }

    private static PersonalityTrait readTrait(String id, Map<?, ?> def, Set<String> conflicts,
                                              Set<String> synergies, String source) {
        String where = "trait '" + id + "'";
        for (Object key : def.keySet()) {
            if (!TRAIT_KEYS.contains(key.toString())) {
                throw invalid(source, "unknown key '" + key + "' in " + where);
            }
        }

        String name = asText(require(def, KEY_NAME, source, where), source, where + " name");
        String description = asText(require(def, KEY_DESCRIPTION, source, where),
                source, where + " description");
        String categoryKey = asText(require(def, KEY_CATEGORY, source, where),
                source, where + " category");
        PersonalityTrait.Category category = PersonalityTrait.Category.fromKey(categoryKey);
        if (category == null) {
            throw invalid(source, "unknown category '" + categoryKey + "' in " + where);
        }

        double rollBase = 1.0;
        Map<RollStat, Double> coefficients = new EnumMap<>(RollStat.class);
        Object rollWeight = def.get(KEY_ROLL_WEIGHT);
        if (rollWeight != null) {
            String rollWhere = where + " " + KEY_ROLL_WEIGHT;
            for (Map.Entry<?, ?> entry : asObject(rollWeight, source, rollWhere).entrySet()) {
                String key = entry.getKey().toString();
                double value = asDouble(entry.getValue(), source, rollWhere + "." + key);
                if (KEY_ROLL_BASE.equals(key)) {
                    rollBase = value;
                    continue;
                }
                RollStat stat = RollStat.fromKey(key);
                if (stat == null) {
                    throw invalid(source, "unknown stat '" + key + "' in " + rollWhere);
                }
                coefficients.put(stat, value);
            }
        }
        if (rollBase < 0) {
            throw invalid(source, where + " has a negative base roll weight");
        }

        Map<PersonalityBranch, Integer> branchBias = new EnumMap<>(PersonalityBranch.class);
        for (PersonalityBranch.Scope scope : PersonalityBranch.Scope.values()) {
            Object biases = def.get(scope.getBiasKey());
            if (biases == null) {
                continue;
            }
            String biasWhere = where + " " + scope.getBiasKey();
            for (Map.Entry<?, ?> entry : asObject(biases, source, biasWhere).entrySet()) {
                String key = entry.getKey().toString();
                PersonalityBranch branch = PersonalityBranch.fromKey(scope, key);
                if (branch == null) {
                    throw invalid(source, "unknown branch '" + key + "' in " + biasWhere);
                }
                branchBias.put(branch, asInt(entry.getValue(), source, biasWhere + "." + key));
            }
        }

        Map<PersonalityModifier, Double> modifiers = new EnumMap<>(PersonalityModifier.class);
        Object modifierObject = def.get(KEY_MODIFIERS);
        if (modifierObject != null) {
            String modWhere = where + " " + KEY_MODIFIERS;
            for (Map.Entry<?, ?> entry : asObject(modifierObject, source, modWhere).entrySet()) {
                String key = entry.getKey().toString();
                PersonalityModifier modifier = PersonalityModifier.fromKey(key);
                if (modifier == null) {
                    throw invalid(source, "unknown modifier '" + key + "' in " + modWhere);
                }
                Double value = readModifierValue(modifier, entry.getValue(), source,
                        modWhere + "." + key);
                if (value != null) {
                    modifiers.put(modifier, value);
                }
            }
        }

        Set<SexualOrientation> ineligible = EnumSet.noneOf(SexualOrientation.class);
        Object orientations = def.get(KEY_INELIGIBLE_ORIENTATIONS);
        if (orientations != null) {
            String orientationWhere = where + " " + KEY_INELIGIBLE_ORIENTATIONS;
            for (Object entry : asArray(orientations, source, orientationWhere)) {
                try {
                    ineligible.add(SexualOrientation.valueOf(String.valueOf(entry)));
                } catch (IllegalArgumentException e) {
                    throw invalid(source, "unknown orientation '" + entry + "' in "
                            + orientationWhere);
                }
            }
        }

        return new PersonalityTrait(id, name, category, description, conflicts, synergies,
                rollBase, coefficients, branchBias, modifiers, ineligible);
    }

    /**
     * Reads one modifier value, enforcing the JSON type its kind expects.
     * Returns null for a flag set to false, which is the same as omitting it.
     */
    private static Double readModifierValue(PersonalityModifier modifier, Object value,
                                            String source, String where) {
        if (modifier.getKind() == PersonalityModifier.Kind.FLAG) {
            if (!(value instanceof Boolean flag)) {
                throw invalid(source, where + " must be true or false");
            }
            return flag ? 1.0 : null;
        }
        double number = asDouble(value, source, where);
        if (modifier.getKind() == PersonalityModifier.Kind.CHANCE
                && (number < 0.0 || number > 1.0)) {
            throw invalid(source, where + " must be between 0 and 1");
        }
        if (modifier.getKind() == PersonalityModifier.Kind.MAX && number < 0.0) {
            throw invalid(source, where + " must not be negative");
        }
        return number;
    }

    private static Object require(Map<?, ?> object, String key, String source, String where) {
        Object value = object.get(key);
        if (value == null) {
            throw invalid(source, "missing '" + key + "' in " + where);
        }
        return value;
    }

    private static Map<?, ?> asObject(Object value, String source, String where) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw invalid(source, where + " must be an object");
    }

    private static List<?> asArray(Object value, String source, String where) {
        if (value instanceof List<?> list) {
            return list;
        }
        throw invalid(source, where + " must be an array");
    }

    private static String asText(Object value, String source, String where) {
        if (value instanceof String text && !text.isBlank()) {
            return text;
        }
        throw invalid(source, where + " must be a non-empty string");
    }

    private static double asDouble(Object value, String source, String where) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        throw invalid(source, where + " must be a number");
    }

    private static int asInt(Object value, String source, String where) {
        if (value instanceof Number number && number.doubleValue() == Math.rint(number.doubleValue())) {
            return number.intValue();
        }
        throw invalid(source, where + " must be a whole number");
    }

    private static IllegalStateException invalid(String source, String message) {
        return new IllegalStateException("Invalid personality traits (" + source + "): " + message);
    }
}
