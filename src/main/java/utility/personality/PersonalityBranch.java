package utility.personality;

/**
 * The behavior tree branches whose order a student's personality traits
 * can change. Each branch has a base score in
 * {@code personality_traits.json}; traits add or subtract from it, branches
 * at or below zero are dropped, and the rest are tried in descending score
 * order. Ties keep the declaration order below.
 */
public enum PersonalityBranch {

    CLASS_JEALOUSY(Scope.IN_CLASS, "jealousy"),
    CLASS_STUDIOUS(Scope.IN_CLASS, "studious"),
    CLASS_ENGAGED(Scope.IN_CLASS, "engaged"),
    CLASS_SOCIAL(Scope.IN_CLASS, "social"),
    CLASS_DISTRACTED(Scope.IN_CLASS, "distracted"),
    CLASS_BORED(Scope.IN_CLASS, "bored"),

    FREE_JEALOUSY(Scope.FREE_TIME, "jealousy"),
    FREE_SOCIALIZE(Scope.FREE_TIME, "socialize"),
    FREE_LOCKER(Scope.FREE_TIME, "locker"),
    FREE_DAYDREAM(Scope.FREE_TIME, "daydream");

    /** Which part of the tree a branch belongs to. */
    public enum Scope {
        /** Class-time activities; JSON keys {@code inClass} / {@code branchBias}. */
        IN_CLASS("inClass", "branchBias"),
        /** Hallways, lunch, before/after school; JSON keys {@code freeTime} / {@code freeTimeBias}. */
        FREE_TIME("freeTime", "freeTimeBias");

        private final String baseScoreKey;
        private final String biasKey;

        Scope(String baseScoreKey, String biasKey) {
            this.baseScoreKey = baseScoreKey;
            this.biasKey = biasKey;
        }

        /** Key of this scope's base-score object under {@code branches}. */
        public String getBaseScoreKey() {
            return baseScoreKey;
        }

        /** Key of this scope's bias object inside a trait definition. */
        public String getBiasKey() {
            return biasKey;
        }
    }

    private final Scope scope;
    private final String key;

    PersonalityBranch(Scope scope, String key) {
        this.scope = scope;
        this.key = key;
    }

    public Scope getScope() {
        return scope;
    }

    /** The branch name used in the JSON file (unique within its scope). */
    public String getKey() {
        return key;
    }

    /**
     * Finds a branch by scope and JSON key.
     *
     * @param scope the scope the key appears in
     * @param key   the JSON branch name
     * @return the matching branch, or null when the name is unknown
     */
    public static PersonalityBranch fromKey(Scope scope, String key) {
        for (PersonalityBranch branch : values()) {
            if (branch.scope == scope && branch.key.equals(key)) {
                return branch;
            }
        }
        return null;
    }
}
