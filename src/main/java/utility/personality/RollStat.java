package utility.personality;

import constants.SimConstants;
import utility.StudentStatistics;

import java.util.function.ToIntFunction;

/**
 * The student stats that can weight a personality trait roll. Each stat
 * carries the population mean the roll formula centers on, so a
 * coefficient in {@code personality_traits.json} reads as "weight change
 * per point above average".
 *
 * <p>Secondary stats drain during the day, so they are read from their
 * max caps (falling back to the current value when no cap was set). The
 * means for secondary stats come from their initialization formulas in
 * {@link StudentStatistics} applied to the base-stat means.</p>
 */
public enum RollStat {

    INTELLIGENCE("intelligence", SimConstants.STUDENT_POP_INTELLIGENCE_MEAN,
            StudentStatistics::getIntelligence),
    CHARISMA("charisma", SimConstants.STUDENT_POP_CHARISMA_MEAN,
            StudentStatistics::getCharisma),
    AGILITY("agility", SimConstants.STUDENT_POP_AGILITY_MEAN,
            StudentStatistics::getAgility),
    DETERMINATION("determination", SimConstants.STUDENT_POP_DETERMINATION_MEAN,
            StudentStatistics::getDetermination),
    PERCEPTION("perception", SimConstants.STUDENT_POP_PERCEPTION_MEAN,
            StudentStatistics::getPerception),
    LUCK("luck", SimConstants.STUDENT_POP_LUCK_MEAN,
            StudentStatistics::getLuck),
    CREATIVITY("creativity", 100.0,
            stats -> capOrCurrent(stats.getMaxCreativity(), stats.getCreativity())),
    EMPATHY("empathy", 62.5,
            stats -> capOrCurrent(stats.getMaxEmpathy(), stats.getEmpathy())),
    ADAPTABILITY("adaptability", 81.0,
            stats -> capOrCurrent(stats.getMaxAdaptability(), stats.getAdaptability())),
    INITIATIVE("initiative", 62.5,
            stats -> capOrCurrent(stats.getMaxInitiative(), stats.getInitiative())),
    RESILIENCE("resilience", 66.0,
            stats -> capOrCurrent(stats.getMaxResilience(), stats.getResilience())),
    CURIOSITY("curiosity", 87.5,
            stats -> capOrCurrent(stats.getMaxCuriosity(), stats.getCuriosity())),
    RESPONSIBILITY("responsibility", 62.5,
            stats -> capOrCurrent(stats.getMaxResponsibility(), stats.getResponsibility())),
    OPEN_MINDEDNESS("openmindedness", 93.75,
            stats -> capOrCurrent(stats.getMaxOpenMindedness(), stats.getOpenMindedness()));

    private final String key;
    private final double mean;
    private final ToIntFunction<StudentStatistics> reader;

    RollStat(String key, double mean, ToIntFunction<StudentStatistics> reader) {
        this.key = key;
        this.mean = mean;
        this.reader = reader;
    }

    /** The key used under {@code rollWeight} in the JSON file. */
    public String getKey() {
        return key;
    }

    /** The population mean this stat's coefficient is centered on. */
    public double getMean() {
        return mean;
    }

    /**
     * Reads this stat from a student.
     *
     * @param stats the student's statistics
     * @return the stat value
     */
    public int read(StudentStatistics stats) {
        return reader.applyAsInt(stats);
    }

    /**
     * Finds a stat by its JSON key.
     *
     * @param key the JSON key
     * @return the matching stat, or null when the key is unknown
     */
    public static RollStat fromKey(String key) {
        for (RollStat stat : values()) {
            if (stat.key.equals(key)) {
                return stat;
            }
        }
        return null;
    }

    private static int capOrCurrent(int cap, int current) {
        return cap > 0 ? cap : current;
    }
}
