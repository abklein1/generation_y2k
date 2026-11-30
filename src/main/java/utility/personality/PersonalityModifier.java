package utility.personality;

/**
 * The modifier keys a personality trait may set in
 * {@code personality_traits.json}. Each key declares how values from a
 * student's several traits combine and what a student without the modifier
 * gets, so adding a new modifier is one constant here plus its consumer.
 */
public enum PersonalityModifier {

    // --- Behavior tree ---
    /** Added to the determination needed for the studious/engaged branches. */
    DETERMINATION_THRESHOLD("determinationThreshold", Kind.SUM, 0.0),
    /** Added to the entertainment level below which the student is bored. */
    BOREDOM_THRESHOLD("boredomThreshold", Kind.SUM, 0.0),
    /** Never talks aloud in class (whispering, notes, and texting remain). */
    QUIET_IN_CLASS("quietInClass", Kind.FLAG, 0.0),
    /** Social branches open when any peer is nearby, not only friends. */
    SOCIALIZE_WITH_ANY_PEER("socializeWithAnyPeer", Kind.FLAG, 0.0),

    // --- Target selection ---
    /** Chance of approaching an unknown/neutral peer even when friends are present. */
    STRANGER_APPROACH_CHANCE("strangerApproachChance", Kind.CHANCE, 0.0),
    /** Chance of choosing a crush or partner when one is in reach. */
    CRUSH_PREFERENCE_CHANCE("crushPreferenceChance", Kind.CHANCE, 0.0),
    /** Weight multiplier for candidates the student is attracted to. */
    ATTRACTION_TARGET_WEIGHT("attractionTargetWeight", Kind.MAX, 1.0),
    /** Only initiates with people the student already likes. */
    FRIENDS_ONLY("friendsOnly", Kind.FLAG, 0.0),
    /** Exponent applied to social scores when weighting liked candidates. */
    CLOSE_FRIEND_WEIGHT_EXPONENT("closeFriendWeightExponent", Kind.MAX, 1.0),

    // --- Interaction conflicts ---
    /** Sorts after every non-yielding initiator when interactions conflict. */
    YIELDS_IN_CONFLICTS("yieldsInConflicts", Kind.FLAG, 0.0),
    /** Added to the determination + charisma conflict priority. */
    INTERACTION_PRIORITY_BONUS("interactionPriorityBonus", Kind.SUM, 0.0);

    /** How a modifier's values from several traits combine. */
    public enum Kind {
        /** Numeric deltas add up. */
        SUM,
        /** The largest value wins. */
        MAX,
        /** A probability in [0, 1]; the largest value wins. */
        CHANCE,
        /** Boolean in the JSON; true if any trait sets it. */
        FLAG
    }

    private final String key;
    private final Kind kind;
    private final double defaultValue;

    PersonalityModifier(String key, Kind kind, double defaultValue) {
        this.key = key;
        this.kind = kind;
        this.defaultValue = defaultValue;
    }

    /** The key used in the JSON file. */
    public String getKey() {
        return key;
    }

    public Kind getKind() {
        return kind;
    }

    /** The value for a student none of whose traits set this modifier. */
    public double getDefaultValue() {
        return defaultValue;
    }

    /**
     * Combines the running value with one more trait's value.
     *
     * @param current the value accumulated so far
     * @param next    the next trait's value
     * @return the combined value
     */
    public double combine(double current, double next) {
        return kind == Kind.SUM ? current + next : Math.max(current, next);
    }

    /**
     * Finds a modifier by its JSON key.
     *
     * @param key the JSON key
     * @return the matching modifier, or null when the key is unknown
     */
    public static PersonalityModifier fromKey(String key) {
        for (PersonalityModifier modifier : values()) {
            if (modifier.key.equals(key)) {
                return modifier;
            }
        }
        return null;
    }
}
