package constants;

public final class SimConstants {
    // TIME
    public static final int STARTING_YEAR = 2004;
    public static final int STARTING_MONTH = 7;
    public static final int STARTING_DATE = 23;
    public static final int STARTING_HOUR = 7;
    public static final int STARTING_MINUTE = 0;

    // GENDER RATES
    public static final int GENDER_SAMPLE_SIZE = 20313;
    public static final int GENDER_MALE_RATE = 10339;

    // NAME SUFFIX RATES
    public static final int SUFFIX_GENERATION_SAMPLE_SIZE = 170;
    public static final int SUFFIX_GENERATION_RATE = 2;

    // STUDENT HYPHEN NAME RATES
    public static final int STUDENT_HYPHEN_GENERATION_SAMPLE_SIZE = 100;
    public static final int STUDENT_HYPHEN_GENERATION_RATE = 3;

    // TEACHER HYPHEN NAME RATES
    public static final int TEACHER_HYPHEN_GENERATION_SAMPLE_SIZE = 100;
    public static final int TEACHER_HYPHEN_GENERATION_RATE = 4;

    // STUDENT HAIR LENGTH
    public static final int STUDENT_HAIR_LENGTH_SAMPLE_SIZE = 10000;

    // TEACHER HAIR LENGTH
    public static final int TEACHER_HAIR_LENGTH_SAMPLE_SIZE = 10000;

    // TEACHER HAIR TYPE
    public static final int TEACHER_HAIR_TYPE_SAMPLE_SIZE = 975;
    public static final int TEACHER_HAIR_SELECTION_SAMPLE_SIZE = 102;

    // TEACHER YEARS OF EXPERIENCE MODIFIER
    public static final int TEACHER_YEARS_OF_EXPERIENCE_MODIFIER = 23;

    // STUDENT INCOME LEVEL
    public static final int STUDENT_INCOME_LEVEL_SAMPLE_SIZE = 100;

    // INCOME DISTRIBUTION (based on original StudentStatistics implementation)
    // These represent cumulative thresholds out of 100: 0-25 Low, 26-85 Middle, 86-100 High
    // Results in: Low 25%, Middle 60%, High 15%
    public static final double INCOME_DISTRIBUTION_LOW = 0.25;
    public static final double INCOME_DISTRIBUTION_MIDDLE = 0.60;
    public static final double INCOME_DISTRIBUTION_HIGH = 0.15;
    // Cumulative thresholds for random selection (out of 100)
    public static final int INCOME_THRESHOLD_LOW = 25;
    public static final int INCOME_THRESHOLD_MIDDLE = 85;  // 25 + 60 = 85

    // GRADE DISTRIBUTION (typical US high school - slightly higher freshman due to dropout)
    public static final double GRADE_DISTRIBUTION_FRESHMAN = 0.28;
    public static final double GRADE_DISTRIBUTION_SOPHOMORE = 0.26;
    public static final double GRADE_DISTRIBUTION_JUNIOR = 0.24;
    public static final double GRADE_DISTRIBUTION_SENIOR = 0.22;

    // GENDER DISTRIBUTION (already have sample size/rate, adding explicit percentages)
    public static final double GENDER_DISTRIBUTION_MALE = 0.51;
    public static final double GENDER_DISTRIBUTION_FEMALE = 0.49;

    // RACE DISTRIBUTION (based on US Census data approximations)
    public static final double RACE_DISTRIBUTION_WHITE = 0.50;
    public static final double RACE_DISTRIBUTION_HISPANIC = 0.25;
    public static final double RACE_DISTRIBUTION_BLACK = 0.13;
    public static final double RACE_DISTRIBUTION_ASIAN = 0.06;
    public static final double RACE_DISTRIBUTION_OTHER = 0.06;

    // STAFF TYPE DISTRIBUTION (core subjects have more teachers)
    public static final double STAFF_TYPE_ENGLISH = 0.12;
    public static final double STAFF_TYPE_MATH = 0.12;
    public static final double STAFF_TYPE_SCIENCE = 0.10;
    public static final double STAFF_TYPE_HISTORY = 0.10;
    public static final double STAFF_TYPE_LANGUAGES = 0.06;
    public static final double STAFF_TYPE_PHYSICAL_ED = 0.06;
    public static final double STAFF_TYPE_VISUAL_ARTS = 0.04;
    public static final double STAFF_TYPE_PERFORMING_ARTS = 0.04;
    public static final double STAFF_TYPE_COMP_SCI = 0.04;
    public static final double STAFF_TYPE_VOCATIONAL = 0.04;
    public static final double STAFF_TYPE_BUSINESS = 0.03;
    public static final double STAFF_TYPE_CONSUMER_SCI = 0.02;
    public static final double STAFF_TYPE_PRINCIPAL = 0.01;
    public static final double STAFF_TYPE_VICE_PRINCIPAL = 0.01;
    public static final double STAFF_TYPE_GUIDANCE = 0.03;
    public static final double STAFF_TYPE_MAINTENANCE = 0.05;
    public static final double STAFF_TYPE_LUNCH = 0.04;
    public static final double STAFF_TYPE_OFFICE = 0.03;
    public static final double STAFF_TYPE_LIBRARY = 0.02;
    public static final double STAFF_TYPE_NURSE = 0.01;
    public static final double STAFF_TYPE_SUB = 0.03;

    // STAFF AGE AND EXPERIENCE BOUNDS
    public static final int STAFF_MIN_AGE = 22;
    public static final int STAFF_MAX_AGE = 70;
    public static final int STAFF_MIN_EXPERIENCE = 0;
    public static final int STAFF_MAX_EXPERIENCE = 40;

    // DEFAULT POPULATION SIZES
    public static final int DEFAULT_STUDENT_POPULATION = 1200;
    public static final int DEFAULT_STAFF_POPULATION = 100;
    public static final double DEFAULT_EXTRA_STUDENT_POOL_PERCENT = 0.15;
    public static final double DEFAULT_EXTRA_STAFF_POOL_PERCENT = 0.20;

    // STUDENT POP STAT DISTRIBUTION
    public static final int STUDENT_POP_INTELLIGENCE_MEAN = 100;
    public static final int STUDENT_POP_INTELLIGENCE_STANDARD_DEVIATION = 15;
    public static final int STUDENT_POP_CHARISMA_MEAN = 50;
    public static final int STUDENT_POP_CHARISMA_STANDARD_DEVIATION = 15;
    public static final int STUDENT_POP_AGILITY_MEAN = 50;
    public static final int STUDENT_POP_AGILITY_STANDARD_DEVIATION = 15;
    public static final int STUDENT_POP_DETERMINATION_MEAN = 50;
    public static final int STUDENT_POP_DETERMINATION_STANDARD_DEVIATION = 15;
    public static final int STUDENT_POP_PERCEPTION_MEAN = 50;
    public static final int STUDENT_POP_PERCEPTION_STANDARD_DEVIATION = 15;
    public static final int STUDENT_POP_LUCK_MEAN = 0;
    public static final int STUDENT_POP_LUCK_STANDARD_DEVIATION = 15;

    // TEACHER POP STAT DISTRIBUTION
    public static final int TEACHER_POP_INTELLIGENCE_MEAN = 100;
    public static final int TEACHER_POP_INTELLIGENCE_STANDARD_DEVIATION = 15;
    public static final int TEACHER_POP_CHARISMA_MEAN = 50;
    public static final int TEACHER_POP_CHARISMA_STANDARD_DEVIATION = 15;
    public static final int TEACHER_POP_AGILITY_MEAN = 50;
    public static final int TEACHER_POP_AGILITY_STANDARD_DEVIATION = 15;
    public static final int TEACHER_POP_DETERMINATION_MEAN = 50;
    public static final int TEACHER_POP_DETERMINATION_STANDARD_DEVIATION = 15;
    public static final int TEACHER_POP_PERCEPTION_MEAN = 50;
    public static final int TEACHER_POP_PERCEPTION_STANDARD_DEVIATION = 15;
    public static final int TEACHER_POP_LUCK_MEAN = 0;
    public static final int TEACHER_POP_LUCK_STANDARD_DEVIATION = 10;

    // TEACHER HAIR COLOR DISTRIBUTION
    public static final int TEACHER_BLACK_HAIR_LOWER_BOUND = 0;
    public static final int TEACHER_BLACK_HAIR_UPPER_BOUND = 21;
    public static final int TEACHER_DARK_BROWN_HAIR_LOWER_BOUND = 22;
    public static final int TEACHER_DARK_BROWN_HAIR_UPPER_BOUND = 37;
    public static final int TEACHER_MEDIUM_BROWN_HAIR_LOWER_BOUND = 38;
    public static final int TEACHER_MEDIUM_BROWN_HAIR_UPPER_BOUND = 48;
    public static final int TEACHER_LIGHT_BROWN_HAIR_LOWER_BOUND = 49;
    public static final int TEACHER_LIGHT_BROWN_HAIR_UPPER_BOUND = 56;
    public static final int TEACHER_BLONDE_HAIR_LOWER_BOUND = 57;
    public static final int TEACHER_BLONDE_HAIR_UPPER_BOUND = 64;
    public static final int TEACHER_CHESTNUT_HAIR_LOWER_BOUND = 65;
    public static final int TEACHER_CHESTNUT_HAIR_UPPER_BOUND = 71;
    public static final int TEACHER_MAHOGANY_HAIR_LOWER_BOUND = 72;
    public static final int TEACHER_MAHOGANY_HAIR_UPPER_BOUND = 78;
    public static final int TEACHER_DIRTY_BLOND_HAIR_LOWER_BOUND = 79;
    public static final int TEACHER_DIRTY_BLOND_HAIR_UPPER_BOUND = 84;
    public static final int TEACHER_GOLDEN_BLOND_HAIR_LOWER_BOUND = 85;
    public static final int TEACHER_GOLDEN_BLOND_HAIR_UPPER_BOUND = 89;
    public static final int TEACHER_LIGHT_BLOND_HAIR_LOWER_BOUND = 90;
    public static final int TEACHER_LIGHT_BLOND_HAIR_UPPER_BOUND = 93;
    public static final int TEACHER_GOLDEN_BROWN_HAIR_LOWER_BOUND = 94;
    public static final int TEACHER_GOLDEN_BROWN_HAIR_UPPER_BOUND = 96;
    public static final int TEACHER_CARAMEL_HAIR_LOWER_BOUND = 97;
    public static final int TEACHER_CARAMEL_HAIR_UPPER_BOUND = 97;
    public static final int TEACHER_STRAWBERRY_BLOND_HAIR_LOWER_BOUND = 98;
    public static final int TEACHER_STRAWBERRY_BLOND_HAIR_UPPER_BOUND = 98;
    public static final int TEACHER_COPPER_HAIR_LOWER_BOUND = 99;
    public static final int TEACHER_COPPER_HAIR_UPPER_BOUND = 99;
    public static final int TEACHER_RED_HAIR_LOWER_BOUND = 100;
    public static final int TEACHER_RED_HAIR_UPPER_BOUND = 100;
    public static final int TEACHER_PLATINUM_BLOND_HAIR_LOWER_BOUND = 101;
    public static final int TEACHER_PLATINUM_BLOND_HAIR_UPPER_BOUND = 101;
    public static final int TEACHER_OTHER_HAIR_SAMPLE_SIZE = 5;
    public static final int TEACHER_YOUNGER_AGE_HAIR_COLOR_THRESHOLD = 37;
    public static final int TEACHER_MIDDLE_AGE_HAIR_COLOR_THRESHOLD = 47;
    public static final int TEACHER_MIDDLE_AGE_GRAY_HAIR_THRESHOLD = 90;
    public static final int TEACHER_MIDDLE_AGE_BLACK_HAIR_LOWER_BOUND = 0;
    public static final int TEACHER_MIDDLE_AGE_BLACK_HAIR_UPPER_BOUND = 21;
    public static final int TEACHER_MIDDLE_AGE_DARK_BROWN_HAIR_LOWER_BOUND = 22;
    public static final int TEACHER_MIDDLE_AGE_DARK_BROWN_HAIR_UPPER_BOUND = 37;
    public static final int TEACHER_MIDDLE_AGE_MEDIUM_BROWN_HAIR_LOWER_BOUND = 38;
    public static final int TEACHER_MIDDLE_AGE_MEDIUM_BROWN_HAIR_UPPER_BOUND = 48;
    public static final int TEACHER_MIDDLE_AGE_LIGHT_BROWN_HAIR_LOWER_BOUND = 49;
    public static final int TEACHER_MIDDLE_AGE_LIGHT_BROWN_HAIR_UPPER_BOUND = 56;
    public static final int TEACHER_MIDDLE_AGE_BLONDE_HAIR_LOWER_BOUND = 57;
    public static final int TEACHER_MIDDLE_AGE_BLONDE_HAIR_UPPER_BOUND = 64;
    public static final int TEACHER_MIDDLE_AGE_CHESTNUT_HAIR_LOWER_BOUND = 65;
    public static final int TEACHER_MIDDLE_AGE_CHESTNUT_HAIR_UPPER_BOUND = 71;
    public static final int TEACHER_MIDDLE_AGE_MAHOGANY_HAIR_LOWER_BOUND = 72;
    public static final int TEACHER_MIDDLE_AGE_MAHOGANY_HAIR_UPPER_BOUND = 78;
    public static final int TEACHER_MIDDLE_AGE_DIRTY_BLOND_HAIR_LOWER_BOUND = 79;
    public static final int TEACHER_MIDDLE_AGE_DIRTY_BLOND_HAIR_UPPER_BOUND = 84;
    public static final int TEACHER_MIDDLE_AGE_GOLDEN_BLOND_HAIR_LOWER_BOUND = 85;
    public static final int TEACHER_MIDDLE_AGE_GOLDEN_BLOND_HAIR_UPPER_BOUND = 89;
    public static final int TEACHER_MIDDLE_AGE_LIGHT_BLOND_HAIR_LOWER_BOUND = 90;
    public static final int TEACHER_MIDDLE_AGE_LIGHT_BLOND_HAIR_UPPER_BOUND = 93;
    public static final int TEACHER_MIDDLE_AGE_GOLDEN_BROWN_HAIR_LOWER_BOUND = 94;
    public static final int TEACHER_MIDDLE_AGE_GOLDEN_BROWN_HAIR_UPPER_BOUND = 96;
    public static final int TEACHER_MIDDLE_AGE_CARAMEL_HAIR_LOWER_BOUND = 97;
    public static final int TEACHER_MIDDLE_AGE_CARAMEL_HAIR_UPPER_BOUND = 97;
    public static final int TEACHER_MIDDLE_AGE_STRAWBERRY_BLOND_HAIR_LOWER_BOUND = 98;
    public static final int TEACHER_MIDDLE_AGE_STRAWBERRY_BLOND_HAIR_UPPER_BOUND = 98;
    public static final int TEACHER_MIDDLE_AGE_COPPER_HAIR_LOWER_BOUND = 99;
    public static final int TEACHER_MIDDLE_AGE_COPPER_HAIR_UPPER_BOUND = 99;
    public static final int TEACHER_MIDDLE_AGE_RED_HAIR_LOWER_BOUND = 100;
    public static final int TEACHER_MIDDLE_AGE_RED_HAIR_UPPER_BOUND = 100;
    public static final int TEACHER_MIDDLE_AGE_PLATINUM_BLOND_HAIR_LOWER_BOUND = 101;
    public static final int TEACHER_MIDDLE_AGE_PLATINUM_BLOND_HAIR_UPPER_BOUND = 101;
    public static final int TEACHER_OLD_AGE_GRAY_HAIR_THRESHOLD = 28;
    public static final int TEACHER_OLD_AGE_BLACK_HAIR_LOWER_BOUND = 0;
    public static final int TEACHER_OLD_AGE_BLACK_HAIR_UPPER_BOUND = 15;
    public static final int TEACHER_OLD_AGE_DARK_BROWN_HAIR_LOWER_BOUND = 16;
    public static final int TEACHER_OLD_AGE_DARK_BROWN_HAIR_UPPER_BOUND = 22;
    public static final int TEACHER_OLD_AGE_MEDIUM_BROWN_HAIR_LOWER_BOUND = 23;
    public static final int TEACHER_OLD_AGE_MEDIUM_BROWN_HAIR_UPPER_BOUND = 29;
    public static final int TEACHER_OLD_AGE_LIGHT_BROWN_HAIR_LOWER_BOUND = 30;
    public static final int TEACHER_OLD_AGE_LIGHT_BROWN_HAIR_UPPER_BOUND = 35;
    public static final int TEACHER_OLD_AGE_BLONDE_HAIR_LOWER_BOUND = 36;
    public static final int TEACHER_OLD_AGE_BLONDE_HAIR_UPPER_BOUND = 40;
    public static final int TEACHER_OLD_AGE_CHESTNUT_HAIR_LOWER_BOUND = 41;
    public static final int TEACHER_OLD_AGE_CHESTNUT_HAIR_UPPER_BOUND = 43;
    public static final int TEACHER_OLD_AGE_MAHOGANY_HAIR_LOWER_BOUND = 44;
    public static final int TEACHER_OLD_AGE_MAHOGANY_HAIR_UPPER_BOUND = 46;
    public static final int TEACHER_OLD_AGE_DIRTY_BLOND_HAIR_LOWER_BOUND = 47;
    public static final int TEACHER_OLD_AGE_DIRTY_BLOND_HAIR_UPPER_BOUND = 50;
    public static final int TEACHER_OLD_AGE_GOLDEN_BLOND_HAIR_LOWER_BOUND = 51;
    public static final int TEACHER_OLD_AGE_GOLDEN_BLOND_HAIR_UPPER_BOUND = 53;
    public static final int TEACHER_OLD_AGE_LIGHT_BLOND_HAIR_LOWER_BOUND = 54;
    public static final int TEACHER_OLD_AGE_LIGHT_BLOND_HAIR_UPPER_BOUND = 56;
    public static final int TEACHER_OLD_AGE_GOLDEN_BROWN_HAIR_LOWER_BOUND = 57;
    public static final int TEACHER_OLD_AGE_GOLDEN_BROWN_HAIR_UPPER_BOUND = 59;
    public static final int TEACHER_OLD_AGE_CARAMEL_HAIR_LOWER_BOUND = 60;
    public static final int TEACHER_OLD_AGE_CARAMEL_HAIR_UPPER_BOUND = 60;
    public static final int TEACHER_OLD_AGE_STRAWBERRY_BLOND_HAIR_LOWER_BOUND = 61;
    public static final int TEACHER_OLD_AGE_STRAWBERRY_BLOND_HAIR_UPPER_BOUND = 61;
    public static final int TEACHER_OLD_AGE_COPPER_HAIR_LOWER_BOUND = 62;
    public static final int TEACHER_OLD_AGE_COPPER_HAIR_UPPER_BOUND = 62;
    public static final int TEACHER_OLD_AGE_RED_HAIR_LOWER_BOUND = 63;
    public static final int TEACHER_OLD_AGE_RED_HAIR_UPPER_BOUND = 63;
    public static final int TEACHER_OLD_AGE_PLATINUM_BLOND_HAIR_LOWER_BOUND = 64;
    public static final int TEACHER_OLD_AGE_PLATINUM_BLOND_HAIR_UPPER_BOUND = 64;

    // TEACHER EYE COLOR DISTRIBUTION
    public static final int TEACHER_DARK_BROWN_EYE_LOWER_BOUND = 0;
    public static final int TEACHER_DARK_BROWN_EYE_UPPER_BOUND = 52;
    public static final int TEACHER_LIGHT_BROWN_EYE_LOWER_BOUND = 53;
    public static final int TEACHER_LIGHT_BROWN_EYE_UPPER_BOUND = 75;
    public static final int TEACHER_BLUE_EYE_LOWER_BOUND = 76;
    public static final int TEACHER_BLUE_EYE_UPPER_BOUND = 83;
    public static final int TEACHER_LIGHT_BLUE_EYE_LOWER_BOUND = 84;
    public static final int TEACHER_LIGHT_BLUE_EYE_UPPER_BOUND = 90;
    public static final int TEACHER_HAZEL_EYE_LOWER_BOUND = 91;
    public static final int TEACHER_HAZEL_EYE_UPPER_BOUND = 96;
    public static final int TEACHER_AMBER_EYE_LOWER_BOUND = 97;
    public static final int TEACHER_AMBER_EYE_UPPER_BOUND = 102;
    public static final int TEACHER_GREEN_EYE_LOWER_BOUND = 103;
    public static final int TEACHER_GREEN_EYE_UPPER_BOUND = 105;
    public static final int TEACHER_GRAY_EYE_LOWER_BOUND = 106;
    public static final int TEACHER_GRAY_EYE_UPPER_BOUND = 106;
    public static final int TEACHER_VIOLET_EYE_LOWER_BOUND = 107;
    public static final int TEACHER_VIOLET_EYE_UPPER_BOUND = 107;
    public static final int TEACHER_BLACK_EYE_LOWER_BOUND = 108;
    public static final int TEACHER_BLACK_EYE_UPPER_BOUND = 108;

    // TEACHER HAIR TYPE DISTRIBUTION
    public static final int TEACHER_FINE_STRAIGHT_HAIR_LOWER_BOUND = 0;
    public static final int TEACHER_FINE_STRAIGHT_HAIR_UPPER_BOUND = 50;
    public static final int TEACHER_STRAIGHT_HAIR_LOWER_BOUND = 51;
    public static final int TEACHER_STRAIGHT_HAIR_UPPER_BOUND = 250;
    public static final int TEACHER_COARSE_STRAIGHT_HAIR_LOWER_BOUND = 251;
    public static final int TEACHER_COARSE_STRAIGHT_HAIR_UPPER_BOUND = 350;
    public static final int TEACHER_THIN_WAVEY_HAIR_LOWER_BOUND = 351;
    public static final int TEACHER_THIN_WAVEY_HAIR_UPPER_BOUND = 400;
    public static final int TEACHER_WAVEY_HAIR_LOWER_BOUND = 401;
    public static final int TEACHER_WAVEY_HAIR_UPPER_BOUND = 550;
    public static final int TEACHER_THICK_WAVEY_HAIR_LOWER_BOUND = 551;
    public static final int TEACHER_THICK_WAVEY_HAIR_UPPER_BOUND = 650;
    public static final int TEACHER_LOOSE_CURLY_HAIR_LOWER_BOUND = 651;
    public static final int TEACHER_LOOSE_CURLY_HAIR_UPPER_BOUND = 700;
    public static final int TEACHER_CURLY_HAIR_LOWER_BOUND = 701;
    public static final int TEACHER_CURLY_HAIR_UPPER_BOUND = 750;
    public static final int TEACHER_DENSE_CURLY_HAIR_LOWER_BOUND = 751;
    public static final int TEACHER_DENSE_CURLY_HAIR_UPPER_BOUND = 800;
    public static final int TEACHER_TIGHT_COILY_HAIR_LOWER_BOUND = 801;
    public static final int TEACHER_TIGHT_COILY_HAIR_UPPER_BOUND = 850;
    public static final int TEACHER_COILY_HAIR_LOWER_BOUND = 851;
    public static final int TEACHER_COILY_HAIR_UPPER_BOUND = 900;
    public static final int TEACHER_DENSE_COILY_HAIR_LOWER_BOUND = 901;
    public static final int TEACHER_DENSE_COILY_HAIR_UPPER_BOUND = 950;

    // SOCIAL LINK ADJUSTMENT
    // Score range per README: social link scores fall within -100 to 100
    public static final int SOCIAL_LINK_SCORE_MIN = -100;
    public static final int SOCIAL_LINK_SCORE_MAX = 100;

    // Friend capacity (maxBestFriends derived from personality stats)
    public static final int SOCIAL_LINK_FRIEND_MAXIMUM = 10;
    public static final int SOCIAL_LINK_FRIEND_MINIMUM = 1;
    public static final double SOCIAL_LINK_FRIEND_CHARISMA_MODIFIER = 0.8;
    public static final double SOCIAL_LINK_FRIEND_EMPATHY_MODIFIER = 0.5;
    public static final double SOCIAL_LINK_FRIEND_LUCK_MODIFIER = 0.2;
    public static final double SOCIAL_LINK_FRIEND_VARIABILITY_RANGE = 0.2;
    public static final double SOCIAL_LINK_FRIEND_SCALING_FACTOR = 80.0;

    // Friend count bell curve distribution
    // Actual friend count = Gaussian(mean = maxFriends * MEAN_RATIO, std = STD_DEV), clamped [0, max]
    public static final double SOCIAL_LINK_FRIEND_COUNT_MEAN_RATIO = 0.6;
    public static final double SOCIAL_LINK_FRIEND_COUNT_STD_DEV = 1.5;
    public static final int SOCIAL_LINK_FRIEND_MAX_ATTEMPTS_MULTIPLIER = 3;

    // Wider social network capacity. Overall connection capacity is derived
    // from close-friend capacity (maxBestFriends), so both scale with the
    // same charisma/empathy/luck formula:
    // maxSocialConnections = clamp(maxBestFriends * PER_FRIEND, MIN, MAX)
    public static final int SOCIAL_LINK_CONNECTIONS_PER_FRIEND = 6;
    public static final int SOCIAL_LINK_CONNECTIONS_MINIMUM = 12;
    public static final int SOCIAL_LINK_CONNECTIONS_MAXIMUM = 60;
    // Actual generated network size: Gaussian centered at a ratio of capacity
    public static final double SOCIAL_LINK_CONNECTION_COUNT_MEAN_RATIO = 0.75;
    public static final double SOCIAL_LINK_CONNECTION_COUNT_STD_DEV = 4.0;

    // Acquaintance/casual link weights (the weak outer ring of the network).
    // The reciprocal direction is rolled independently and may be neutral or
    // negative, producing asymmetric relationships per the README.
    public static final double SOCIAL_LINK_ACQUAINTANCE_WEIGHT_MEAN = 15.0;
    public static final double SOCIAL_LINK_ACQUAINTANCE_WEIGHT_STD_DEV = 12.0;
    public static final double SOCIAL_LINK_ACQUAINTANCE_WEIGHT_FLOOR = 1.0;
    public static final double SOCIAL_LINK_ACQUAINTANCE_RECIPROCAL_MEAN = 8.0;
    public static final double SOCIAL_LINK_ACQUAINTANCE_RECIPROCAL_STD_DEV = 15.0;

    // Directed score tier thresholds (classification of a single direction)
    public static final double SOCIAL_LINK_TIER_FRIEND_THRESHOLD = 30.0;
    public static final double SOCIAL_LINK_TIER_ACQUAINTANCE_THRESHOLD = 5.0;
    public static final double SOCIAL_LINK_TIER_DISLIKE_THRESHOLD = -5.0;
    public static final double SOCIAL_LINK_TIER_ENEMY_THRESHOLD = -50.0;

    // Clique perception bias (halo effect). Members of "in" cliques are
    // collectively viewed a few points warmer and "out" clique members a bit
    // cooler; applied to incoming friend/acquaintance/reciprocal weights
    // during generation (never to sibling or rival edges). Summed over a
    // student's dozens of incoming links this is what lets in-group students
    // dominate the popularity leaderboards without changing who befriends
    // whom or requiring any clique reassignment.
    public static final double SOCIAL_LINK_IN_GROUP_PERCEPTION_BONUS = 6.0;
    public static final double SOCIAL_LINK_OUT_GROUP_PERCEPTION_PENALTY = -3.0;

    // Whole-school visualizer hides weak edges so the denser graph stays legible
    public static final double SOCIAL_LINK_VISUALIZER_MIN_ABS_WEIGHT = 30.0;

    // Grade preference for friendship formation
    public static final int SOCIAL_LINK_FRIEND_GRADE_CLASSMATE_SAMPLE_SIZE = 100;
    public static final int SOCIAL_LINK_FRIEND_GRADE_CLASSMATE_THRESHOLD = 90;
    public static final int SOCIAL_LINK_FRIEND_ADJACENT_GRADE_SAMPLE_SIZE = 100;
    public static final int SOCIAL_LINK_FRIEND_ADJACENT_GRADE_THRESHOLD = 75;

    // Same-gender preference, applied as a soft candidate weight multiplier
    // rather than a hard filter. Close friendships skew same-gender strongly
    // (~70% in a balanced pool); casual acquaintances only mildly.
    public static final double SOCIAL_LINK_SAME_GENDER_CLOSE_WEIGHT = 2.33;
    public static final double SOCIAL_LINK_SAME_GENDER_ACQUAINTANCE_WEIGHT = 1.3;

    // Orientation-aware adjustments to the same-gender preference, following
    // studies of sexual-minority youth friendship networks: openly
    // non-heterosexual females participate in *more* close same-gender
    // friendships than their peers, while openly non-heterosexual males show
    // the opposite pattern (more cross-gender than same-gender friends) and
    // are more attached to their best friends. Closeted students deliberately
    // mirror heterosexual friendship patterns to blend in, so they use the
    // base weights unchanged.
    public static final double SOCIAL_LINK_SM_FEMALE_SAME_GENDER_MULTIPLIER = 1.4;
    public static final double SOCIAL_LINK_SM_MALE_SAME_GENDER_CLOSE_WEIGHT = 0.6;
    public static final double SOCIAL_LINK_SM_MALE_SAME_GENDER_ACQUAINTANCE_WEIGHT = 0.8;
    // Flat bonus applied to an openly sexual-minority male's outgoing
    // close-friend scores (heightened best-friend attachment).
    public static final double SOCIAL_LINK_SM_MALE_FRIEND_WEIGHT_BONUS = 8.0;

    // Same-neighborhood preference, applied as a soft candidate weight
    // multiplier on top of clique affinity. Favours kids who already share
    // a commute / hang-out circle without excluding everyone else.
    public static final double SOCIAL_LINK_SAME_NEIGHBORHOOD_WEIGHT = 1.5;

    // Friend weight distribution (positive relationships, score on -100 to 100 scale)
    public static final double SOCIAL_LINK_FRIEND_WEIGHT_MEAN = 50.0;
    public static final double SOCIAL_LINK_FRIEND_WEIGHT_STD_DEV = 20.0;
    public static final double SOCIAL_LINK_FRIEND_WEIGHT_FLOOR = 10.0;

    // Reciprocal friend weight (how the befriended person feels about the initiator)
    // Lower mean because the feeling may not be mutual; can be slightly negative
    public static final double SOCIAL_LINK_RECIPROCAL_WEIGHT_MEAN = 30.0;
    public static final double SOCIAL_LINK_RECIPROCAL_WEIGHT_STD_DEV = 25.0;
    public static final double SOCIAL_LINK_RECIPROCAL_FRIEND_THRESHOLD = 5.0;

    // Sibling relationship weight distribution (can be positive or negative)
    public static final double SOCIAL_LINK_SIBLING_WEIGHT_MEAN = 25.0;
    public static final double SOCIAL_LINK_SIBLING_WEIGHT_STD_DEV = 35.0;

    // Rival/negative relationship parameters
    public static final double SOCIAL_LINK_RIVAL_COUNT_MEAN = 0.5;
    public static final double SOCIAL_LINK_RIVAL_COUNT_STD_DEV = 0.8;
    public static final int SOCIAL_LINK_RIVAL_MAXIMUM = 3;
    public static final double SOCIAL_LINK_RIVAL_WEIGHT_MEAN = -40.0;
    public static final double SOCIAL_LINK_RIVAL_WEIGHT_STD_DEV = 20.0;
    public static final double SOCIAL_LINK_RIVAL_WEIGHT_CEILING = -5.0;

    // Best-friend system: scores can increase through social actions, but crossing
    // the best-friend threshold requires a mutual catalyst event
    public static final double SOCIAL_LINK_BEST_FRIEND_THRESHOLD = 75.0;
    public static final double SOCIAL_LINK_BEST_FRIEND_SOFT_CAP = 74.0;

    // Friendship score gains per social activity type (applied to social graph weights)
    public static final double SOCIAL_LINK_GAIN_TALKING = 3.0;
    public static final double SOCIAL_LINK_GAIN_WHISPERING = 2.0;
    public static final double SOCIAL_LINK_GAIN_PASSING_NOTE = 5.0;
    public static final double SOCIAL_LINK_GAIN_SOCIALIZING = 1.0;

    // Daily relationship decay rates (applied once per simulated day, scores drift toward 0)
    // Standard acquaintances/rivals: score 50 -> neutral in ~100 school days
    public static final double SOCIAL_LINK_DECAY_STANDARD = 0.5;
    // Best friends (with catalyst): slower decay, score 85 -> neutral in ~425 days
    public static final double SOCIAL_LINK_DECAY_BEST_FRIEND = 0.2;
    // Family/siblings: slowest decay, score 50 -> neutral in ~500 days
    public static final double SOCIAL_LINK_DECAY_FAMILY = 0.1;
    // Steady romantic partners: decays slower than a catalyst best-friend
    // bond but not as slowly as family
    public static final double SOCIAL_LINK_DECAY_STEADY = 0.15;
    // Scores within this distance from 0 are snapped to 0 to avoid floating-point noise
    public static final double SOCIAL_LINK_DECAY_NEUTRAL_THRESHOLD = 0.01;

    // STUDENT SCHEDULE ASSIGNMENT
    public static final int LANGUAGE_CHOICE_SAMPLE_SIZE = 4;
    public static final int SENIOR_VOCATIONAL_CLASS_DETERMINATION_THRESHOLD = 35;
    public static final int CLASS_PROBABILITY_LOADER_SAMPLE_SIZE = 100;
    public static final int CLASS_PROBABILITY_LOADER_GIFTED_INTELLIGENCE_THRESHOLD = 135;
    public static final int CLASS_PROBABILITY_LOADER_HIGH_INTELLIGENCE_THRESHOLD = 120;
    public static final int CLASS_PROBABILITY_LOADER_AVERAGE_INTELLIGENCE_THRESHOLD = 100;
    public static final int CLASS_PROBABILITY_LOADER_LOW_INTELLIGENCE_THRESHOLD = 80;
    public static final int CLASS_PROBABILITY_LOADER_GIFTED_AP_PROBABILITY = 80;
    public static final int CLASS_PROBABILITY_LOADER_GIFTED_HONORS_PROBABILITY = 10;
    public static final int CLASS_PROBABILITY_LOADER_GIFTED_ON_LEVEL_PROBABILITY = 10;
    public static final int CLASS_PROBABILITY_LOADER_HIGH_AP_PROBABILITY = 50;
    public static final int CLASS_PROBABILITY_LOADER_HIGH_HONORS_PROBABILITY = 30;
    public static final int CLASS_PROBABILITY_LOADER_HIGH_ON_LEVEL_PROBABILITY = 20;
    public static final int CLASS_PROBABILITY_LOADER_AVERAGE_AP_PROBABILITY = 20;
    public static final int CLASS_PROBABILITY_LOADER_AVERAGE_HONORS_PROBABILITY = 30;
    public static final int CLASS_PROBABILITY_LOADER_AVERAGE_ON_LEVEL_PROBABILITY = 50;
    public static final int CLASS_PROBABILITY_LOADER_LOW_AP_PROBABILITY = 0;
    public static final int CLASS_PROBABILITY_LOADER_LOW_HONORS_PROBABILITY = 2;
    public static final int CLASS_PROBABILITY_LOADER_LOW_ON_LEVEL_PROBABILITY = 98;
    public static final int CLASS_PROBABILITY_LOADER_OTHER_AP_PROBABILITY = 5;
    public static final int CLASS_PROBABILITY_LOADER_OTHER_HONORS_PROBABILITY = 20;
    public static final int CLASS_PROBABILITY_LOADER_OTHER_ON_LEVEL_PROBABILITY = 75;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_HIGH_AP_ADJUSTMENT = 1.2;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_HIGH_HONORS_ADJUSTMENT = 1.1;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_HIGH_ON_LEVEL_ADJUSTMENT = 0.9;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_LOW_AP_ADJUSTMENT = 0.7;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_LOW_HONORS_ADJUSTMENT = 0.9;
    public static final double CLASS_PROBABILITY_LOADER_INCOME_LOW_ON_LEVEL_ADJUSTMENT = 1.2;
    public static final int CLASS_PROBABILITY_LOADER_DETERMINATION_THRESHOLD = 50;
    public static final double CLASS_PROBABILITY_LOADER_DETERMINATION_FACTOR_DIVISOR = 50.0;
    public static final int CLASS_PROBABILITY_LOADER_DETERMINATION_HONORS_ADJUSTMENT = 2;
    public static final int CLASS_PROBABILITY_LOADER_DETERMINATION_ON_LEVEL_ADJUSTMENT = 2;
    public static final int PHYSICAL_ED_MALE_STRENGTH_THRESHOLD = 60;
    public static final int PHYSICAL_ED_MALE_LOW_STRENGTH_THRESHOLD = 29;
    public static final int PHYSICAL_ED_MALE_DETERMINATION_THRESHOLD = 60;
    public static final int PHYSICAL_ED_MALE_LOW_DETERMINATION_THRESHOLD = 30;
    public static final int PHYSICAL_ED_FEMALE_STRENGTH_THRESHOLD = 50;
    public static final int PHYSICAL_ED_FEMALE_LOW_STRENGTH_THRESHOLD = 29;
    public static final int PHYSICAL_ED_FEMALE_DETERMINATION_THRESHOLD = 50;
    public static final int PHYSICAL_ED_FEMALE_LOW_DETERMINATION_THRESHOLD = 29;

    // Student Vocational Decision Values
    public static final int CHARISMA_VOCATIONAL_LOWER_BOUND = 68;
    public static final int DETERMINATION_VOCATIONAL_LOWER_BOUND = 50;
    public static final int PERCEPTION_VOCATIONAL_LOWER_BOUND = 50;
    public static final int CREATIVITY_VOCATIONAL_LOWER_BOUND = 120;
    public static final int DETERMINATION_VOCATIONAL_LOWER_BOUND_BAND = 68;
    public static final int INTELLIGENCE_VOCATIONAL_LOWER_BOUND = 105;
    public static final int CURIOSITY_VOCATIONAL_LOWER_BOUND = 68;
    public static final int LOW_DETERMINATION_VOCATIONAL_UPPER_BOUND = 30;

    // Braces System Constants
    // Treatment duration in months (1-3 years typical)
    public static final int BRACES_MIN_DURATION_MONTHS = 12;
    public static final int BRACES_MAX_DURATION_MONTHS = 36;
    public static final int BRACES_MEAN_DURATION_MONTHS = 24;
    public static final int BRACES_DURATION_STANDARD_DEVIATION = 6;

    // Charisma effects (less than 1 standard deviation of 15)
    // Penalty while wearing braces
    public static final int BRACES_CHARISMA_PENALTY = 10;
    // Boost after removal (net positive benefit)
    public static final int BRACES_CHARISMA_BOOST = 13;

    // Probability of having elastics with braces (approximately 60% of patients)
    public static final int BRACES_ELASTIC_PROBABILITY = 60;
    public static final int BRACES_ELASTIC_SAMPLE_SIZE = 100;

    // Alternating band colors (relatively low chance)
    public static final int BRACES_ALTERNATING_BAND_PROBABILITY = 15;  // 15% chance
    public static final int BRACES_ALTERNATING_BAND_SAMPLE_SIZE = 100;
    // When alternating, higher chance of using school colors
    public static final int BRACES_SCHOOL_COLOR_PROBABILITY = 60;  // 60% chance when alternating
    public static final int BRACES_SCHOOL_COLOR_SAMPLE_SIZE = 100;

    // Past braces rates by race (from 2004 Ohio study - total orthodontic treatment rates)
    // These represent the total who have EVER had braces (current + past)
    // Current braces rates are already defined in TraitSelection
    public static final double BRACES_TOTAL_RATE_WHITE = 0.31;
    public static final double BRACES_TOTAL_RATE_HISPANIC = 0.11;
    public static final double BRACES_TOTAL_RATE_BLACK = 0.08;
    public static final double BRACES_TOTAL_RATE_API = 0.25;
    public static final double BRACES_TOTAL_RATE_AIAN = 0.10;
    public static final double BRACES_TOTAL_RATE_2PRACE = 0.18;
    public static final double BRACES_TOTAL_RATE_DEFAULT = 0.15;

    // Income multipliers for total braces rate
    // Suburban affluent: 50%+ utilization
    // Inner city/low income: less than 10% utilization
    public static final double BRACES_INCOME_MULTIPLIER_HIGH = 1.6;
    public static final double BRACES_INCOME_MULTIPLIER_MIDDLE = 1.0;
    public static final double BRACES_INCOME_MULTIPLIER_LOW = 0.3;

    // Grade-based multipliers for how likely someone is to have ALREADY had braces removed
    // Older students are more likely to have completed treatment in the past
    public static final double BRACES_PAST_RATE_FRESHMAN = 0.15;   // 15% of total eligible already done
    public static final double BRACES_PAST_RATE_SOPHOMORE = 0.30;  // 30% of total eligible already done
    public static final double BRACES_PAST_RATE_JUNIOR = 0.50;     // 50% of total eligible already done
    public static final double BRACES_PAST_RATE_SENIOR = 0.65;     // 65% of total eligible already done

    // Vision Issues Constants (based on 1999-2004 NHANES data)
    // Base prevalence rates for refractive errors in U.S. population aged 20+
    // Note: High school students (14-18) may have slightly different rates

    // Hyperopia (farsightedness) - 3.6% age-standardized prevalence
    public static final double VISION_HYPEROPIA_BASE_RATE = 0.036;

    // Myopia (nearsightedness) - 33.1% age-standardized prevalence
    // Higher in younger populations due to near-work activities
    public static final double VISION_MYOPIA_BASE_RATE = 0.331;

    // Myopia gender differences (among 20-39 year olds)
    public static final double VISION_MYOPIA_FEMALE_RATE = 0.40;  // 40% in females
    public static final double VISION_MYOPIA_MALE_RATE = 0.33;    // 33% in males

    // Myopia rates by race/ethnicity (from NHANES data)
    public static final double VISION_MYOPIA_WHITE_RATE = 0.352;           // 35.2% non-Hispanic whites
    public static final double VISION_MYOPIA_BLACK_RATE = 0.286;           // 28.6% non-Hispanic blacks
    public static final double VISION_MYOPIA_HISPANIC_RATE = 0.251;        // 25.1% Mexican Americans
    public static final double VISION_MYOPIA_API_RATE = 0.40;              // Estimated higher for Asian populations
    public static final double VISION_MYOPIA_AIAN_RATE = 0.28;             // Estimated similar to other minorities
    public static final double VISION_MYOPIA_2PRACE_RATE = 0.32;           // Weighted average

    // Astigmatism - 36.2% age-standardized prevalence
    // Can occur alongside myopia or hyperopia
    public static final double VISION_ASTIGMATISM_BASE_RATE = 0.362;

    // Multiplier for high school students (myopia tends to develop/worsen in teen years)
    public static final double VISION_YOUTH_MYOPIA_MULTIPLIER = 1.1;

    // Perception and Agility penalties for uncorrected vision issues
    public static final int VISION_MYOPIA_PERCEPTION_PENALTY = 8;
    public static final int VISION_HYPEROPIA_PERCEPTION_PENALTY = 5;
    public static final int VISION_ASTIGMATISM_PERCEPTION_PENALTY = 4;
    public static final int VISION_MYOPIA_AGILITY_PENALTY = 5;
    public static final int VISION_HYPEROPIA_AGILITY_PENALTY = 3;
    public static final int VISION_ASTIGMATISM_AGILITY_PENALTY = 2;

    // Corrective Lens Constants (based on 1988 Medical Expenditure Panel Survey)
    // 25.4% of children 6-18 had corrective lenses
    // Note: This represents those WITH vision issues who have correction

    // Base rate of having corrective lenses among those with vision issues
    // Majority of people with vision issues have glasses
    public static final double CORRECTIVE_LENS_BASE_RATE = 0.75;

    // Gender odds ratio - girls 1.41x more likely than boys
    public static final double CORRECTIVE_LENS_FEMALE_MULTIPLIER = 1.18;  // sqrt(1.41) to balance
    public static final double CORRECTIVE_LENS_MALE_MULTIPLIER = 0.84;    // 1/1.18

    // Income-based multipliers for corrective lens access
    // Based on survey: uninsured black/Hispanic baseline, others have higher odds
    public static final double CORRECTIVE_LENS_HIGH_INCOME_MULTIPLIER = 1.3;   // Better access
    public static final double CORRECTIVE_LENS_MIDDLE_INCOME_MULTIPLIER = 1.0; // Baseline
    public static final double CORRECTIVE_LENS_LOW_INCOME_MULTIPLIER = 0.6;    // Reduced access

    // Race/ethnicity multipliers (derived from odds ratios in study)
    // Uninsured black/Hispanic = baseline (1.0)
    // Uninsured non-black/non-Hispanic = 2.29x
    // These are applied additively with income effects
    public static final double CORRECTIVE_LENS_WHITE_MULTIPLIER = 1.15;
    public static final double CORRECTIVE_LENS_BLACK_MULTIPLIER = 0.85;
    public static final double CORRECTIVE_LENS_HISPANIC_MULTIPLIER = 0.85;
    public static final double CORRECTIVE_LENS_API_MULTIPLIER = 1.10;
    public static final double CORRECTIVE_LENS_AIAN_MULTIPLIER = 0.90;
    public static final double CORRECTIVE_LENS_2PRACE_MULTIPLIER = 1.0;

    // Contact lens rates (among those with corrective lenses)
    // Higher income = significantly higher chance of contacts
    public static final double CONTACTS_HIGH_INCOME_RATE = 0.35;    // 35% of lens wearers
    public static final double CONTACTS_MIDDLE_INCOME_RATE = 0.18;  // 18% of lens wearers
    public static final double CONTACTS_LOW_INCOME_RATE = 0.05;     // 5% of lens wearers

    // Age effect on corrective lens adoption (higher income families show age effect)
    // Per the study: odds increase with age for families >=200% poverty level
    public static final double CORRECTIVE_LENS_SENIOR_MULTIPLIER = 1.15;
    public static final double CORRECTIVE_LENS_JUNIOR_MULTIPLIER = 1.10;
    public static final double CORRECTIVE_LENS_SOPHOMORE_MULTIPLIER = 1.05;
    public static final double CORRECTIVE_LENS_FRESHMAN_MULTIPLIER = 1.0;

    // ALLOSTATIC LOAD SYSTEM
    // Base tolerance before modifiers from stats (Resilience + Determination scale it up)
    public static final double ALLOSTATIC_BASE_TOLERANCE = 40.0;
    public static final double ALLOSTATIC_RESILIENCE_FACTOR = 0.30;
    public static final double ALLOSTATIC_DETERMINATION_FACTOR = 0.15;
    public static final double ALLOSTATIC_MIN_TOLERANCE = 25.0;
    public static final double ALLOSTATIC_MAX_TOLERANCE = 95.0;

    // Sleep recovery: how much allostatic load is reduced by a full night of sleep
    public static final double ALLOSTATIC_SLEEP_RECOVERY = 30.0;
    // Overload recovery penalty: multiplier applied when person is overloaded (recovery is harder)
    public static final double ALLOSTATIC_OVERLOAD_RECOVERY_PENALTY = 0.6;

    // Relaxation recovery: how much load is reduced by non-stressful activities
    public static final double ALLOSTATIC_RELAXATION_RECOVERY_SOCIALIZING = 1.5;
    public static final double ALLOSTATIC_RELAXATION_RECOVERY_DAYDREAMING = 0.5;

    // Secondary stat drain stress factors: how much each type of drain contributes to load
    // Higher values mean draining that stat is more stressful
    public static final double ALLOSTATIC_STRESS_FACTOR_EMPATHY = 1.2;
    public static final double ALLOSTATIC_STRESS_FACTOR_RESILIENCE = 1.5;
    public static final double ALLOSTATIC_STRESS_FACTOR_CREATIVITY = 0.8;
    public static final double ALLOSTATIC_STRESS_FACTOR_CURIOSITY = 0.7;
    public static final double ALLOSTATIC_STRESS_FACTOR_ADAPTABILITY = 1.0;
    public static final double ALLOSTATIC_STRESS_FACTOR_INITIATIVE = 0.9;
    public static final double ALLOSTATIC_STRESS_FACTOR_RESPONSIBILITY = 1.1;
    public static final double ALLOSTATIC_STRESS_FACTOR_OPENMINDEDNESS = 0.8;

    // Relaxation recovery: talking outside of class (low-stress socializing)
    public static final double ALLOSTATIC_RELAXATION_RECOVERY_TALKING = 2.0;

    // Secondary stat drain amounts per action type
    public static final int STAT_DRAIN_PAY_ATTENTION_CURIOSITY = 1;
    public static final int STAT_DRAIN_PAY_ATTENTION_INITIATIVE = 1;
    public static final int STAT_DRAIN_PAY_ATTENTION_RESPONSIBILITY = 1;
    public static final int STAT_DRAIN_TAKE_NOTES_CREATIVITY = 1;
    public static final int STAT_DRAIN_TAKE_NOTES_INITIATIVE = 1;
    public static final int STAT_DRAIN_TAKE_NOTES_RESPONSIBILITY = 1;
    public static final int STAT_DRAIN_PASS_NOTE_EMPATHY = 2;
    public static final int STAT_DRAIN_PASS_NOTE_RESPONSIBILITY = 1;
    public static final int STAT_DRAIN_WHISPER_EMPATHY = 1;
    public static final int STAT_DRAIN_TALK_EMPATHY = 2;
    public static final int STAT_DRAIN_TALK_RESPONSIBILITY = 2;
    public static final int STAT_DRAIN_CAUGHT_RESILIENCE = 3;
    public static final int STAT_DRAIN_CAUGHT_ADAPTABILITY = 2;
    // Smaller penalty when the whole class is told to settle down (vs. an
    // individual reprimand): shared blame stings less.
    public static final int STAT_DRAIN_SETTLED_RESILIENCE = 1;

    // ==================== Teacher-Driven Classroom Discipline ====================
    // Detection is a contest between teacher stats (perception, experience)
    // and the misbehaving student's concealment stats. Base notice chance
    // per misbehavior type (percent):
    public static final int DISCIPLINE_BASE_NOTICE_TALKING = 40;
    public static final int DISCIPLINE_BASE_NOTICE_PASSING_NOTE = 25;
    public static final int DISCIPLINE_BASE_NOTICE_TEXTING = 20;
    public static final int DISCIPLINE_BASE_NOTICE_WHISPERING = 12;
    public static final int DISCIPLINE_BASE_NOTICE_DAYDREAMING = 15;

    // Teacher awareness: perception / divisor is added to the notice chance
    // (scaled by the experience multiplier).
    public static final int DISCIPLINE_TEACHER_PERCEPTION_DIVISOR = 10;

    // Experienced teachers are better at every action they choose:
    // multiplier = 1.0 + min(years, cap) * bonusPerYear  (up to 1.3x at 20 years)
    public static final int DISCIPLINE_EXPERIENCE_CAP_YEARS = 20;
    public static final double DISCIPLINE_EXPERIENCE_BONUS_PER_YEAR = 0.015;

    // Notice chance clamps so no roll is ever a certainty or an impossibility
    public static final int DISCIPLINE_DETECTION_FLOOR = 5;
    public static final int DISCIPLINE_DETECTION_CEILING = 95;

    // Covert acts (notes, texting, whispering) are easier to hide while the
    // class is loud: subtracted from the notice chance when the room is LOUD.
    public static final int DISCIPLINE_NOISE_COVER_MODIFIER = 10;

    // A busy teacher notices less. Subtracted from the notice chance based on
    // the teacher's activity during the previous tick. The grading penalty is
    // divided by the experience multiplier (veterans grade while still
    // watching the room).
    public static final int DISCIPLINE_BUSY_PENALTY_GRADING = 15;
    public static final int DISCIPLINE_BUSY_PENALTY_SETTLING = 8;

    // Room noise assessment: the room is LOUD when at least
    // max(MIN_TALKERS, ceil(occupants * FRACTION)) students are talking.
    public static final int CLASS_NOISE_LOUD_MIN_TALKERS = 3;
    public static final double CLASS_NOISE_LOUD_FRACTION = 0.25;

    // A student is individually reprimanded once the teacher has noticed them
    // talking this many times in the same period (first notice is a warning).
    public static final int REPRIMAND_REPEAT_THRESHOLD = 2;
    // Reprimanded students stay on-task for this many ticks (scaled up by the
    // teacher's experience multiplier: veteran reprimands stick).
    public static final int REPRIMAND_COOLDOWN_BASE_TICKS = 8;

    // Settling the class suppresses new in-class misbehavior for a calm
    // window: base ticks plus a bonus scaled by the teacher's charisma,
    // determination, and experience.
    public static final int SETTLE_CALM_BASE_TICKS = 5;
    public static final int SETTLE_CALM_MAX_BONUS_TICKS = 10;

    // Chance divisor for a teacher choosing to grade during a well-behaved
    // class: chance% = (responsibility + determination) / divisor per decision.
    public static final int GRADING_CHOICE_STAT_DIVISOR = 8;
    // Once a teacher starts grading they stick with it for this many ticks.
    public static final int GRADING_SESSION_TICKS = 10;

    // Talk in-class catch chance: talking is louder and more obvious than whispering
    public static final int TALK_IN_CLASS_BASE_CATCH_CHANCE = 40;

    // Texting in-class catch chance and phone hardware modifiers
    public static final int TEXT_IN_CLASS_BASE_CATCH_CHANCE = 20;
    public static final int TEXT_PHONE_SIZE_MODIFIER_SMALL = -5;
    public static final int TEXT_PHONE_SIZE_MODIFIER_MEDIUM = 0;
    public static final int TEXT_PHONE_SIZE_MODIFIER_LARGE = 8;
    public static final int TEXT_KEYBOARD_SPEED_MODIFIER = -3;
    public static final int STAT_DRAIN_TEXT_EMPATHY = 1;
    public static final int STAT_DRAIN_TEXT_RESPONSIBILITY = 1;
    public static final double SOCIAL_LINK_GAIN_TEXTING = 2.0;
    public static final double ALLOSTATIC_RELAXATION_RECOVERY_TEXTING = 1.0;
    public static final int TEXT_ENTERTAINMENT_BOOST_IN_CLASS = 3;
    public static final int TEXT_ENTERTAINMENT_BOOST_OUT_OF_CLASS = 5;

    // Lightweight academic framework
    public static final int ACADEMIC_HOMEWORK_ASSIGNMENT_INTERVAL_DAYS = 2;
    public static final int ACADEMIC_HOMEWORK_DUE_DAYS = 1;
    public static final int ACADEMIC_HOMEWORK_MIN_EFFORT = 12;
    public static final int ACADEMIC_HOMEWORK_MAX_EFFORT = 28;
    public static final int ACADEMIC_HOMEWORK_MIN_PROBLEMS = 5;
    public static final int ACADEMIC_HOMEWORK_MAX_PROBLEMS = 18;
    public static final int ACADEMIC_HOMEWORK_INITIATIVE_DRAIN = 2;
    public static final int ACADEMIC_HOMEWORK_RESPONSIBILITY_DRAIN = 2;
    public static final double ACADEMIC_ATTENTION_UNDERSTANDING_SCALE = 0.06;
    public static final double ACADEMIC_HOMEWORK_UNDERSTANDING_GAIN = 2.5;
    public static final double ACADEMIC_HOMEWORK_SKILL_GAIN = 1.5;
    public static final double ACADEMIC_LOW_UNDERSTANDING_THRESHOLD = 35.0;
    public static final int ACADEMIC_TEACHER_EXPERIENCE_CAP_YEARS = 20;
    public static final double ACADEMIC_TEACHER_MAX_LEARNING_BONUS = 0.25;
    public static final double ACADEMIC_TEACHER_MAX_STRESS_REDUCTION = 0.30;
    public static final int ACADEMIC_TEACHER_CURRICULUM_RAMP_STEP = 3;

    // ACADEMIC CALENDAR (semester/quarter anchors; month values are 0-based
    // to match java.util.Calendar). The school year starts Aug 23 2004.
    public static final int ACADEMIC_CALENDAR_FALL_START_MONTH = 7; // August
    public static final int ACADEMIC_CALENDAR_FALL_START_DAY = 23;
    public static final int ACADEMIC_CALENDAR_FALL_END_MONTH = 11; // December
    public static final int ACADEMIC_CALENDAR_FALL_END_DAY = 17;
    public static final int ACADEMIC_CALENDAR_Q1_END_MONTH = 9; // October
    public static final int ACADEMIC_CALENDAR_Q1_END_DAY = 15;
    public static final int ACADEMIC_CALENDAR_FALL_FINALS_START_MONTH = 11;
    public static final int ACADEMIC_CALENDAR_FALL_FINALS_START_DAY = 13;
    public static final int ACADEMIC_CALENDAR_SPRING_START_MONTH = 0; // January
    public static final int ACADEMIC_CALENDAR_SPRING_START_DAY = 3;
    public static final int ACADEMIC_CALENDAR_SPRING_END_MONTH = 4; // May
    public static final int ACADEMIC_CALENDAR_SPRING_END_DAY = 27;
    public static final int ACADEMIC_CALENDAR_Q3_END_MONTH = 2; // March
    public static final int ACADEMIC_CALENDAR_Q3_END_DAY = 11;
    public static final int ACADEMIC_CALENDAR_SPRING_FINALS_START_MONTH = 4;
    public static final int ACADEMIC_CALENDAR_SPRING_FINALS_START_DAY = 23;

    // ASSESSMENTS (lesson plans, scheduling, in-class windows)
    public static final int ASSESSMENT_QUIZ_MINUTES = 25;
    public static final int ASSESSMENT_TEST_MINUTES = 60;
    public static final int ASSESSMENT_EXAM_MINUTES = 85; // full block
    public static final int ASSESSMENT_PROJECT_MINUTES = 85; // presentation day
    public static final int ASSESSMENT_SKILLS_EVAL_MINUTES = 85;
    // Days before an assessment during which academic pressure kicks in
    public static final int ASSESSMENT_PRESSURE_DAYS_QUIZ = 2;
    public static final int ASSESSMENT_PRESSURE_DAYS_TEST = 4;
    public static final int ASSESSMENT_PRESSURE_DAYS_EXAM = 7;
    public static final int ASSESSMENT_PRESSURE_DAYS_PROJECT = 5;
    // Fraction of the assessment window a student must sit to receive a score
    public static final double ASSESSMENT_MIN_ATTENDANCE_FRACTION = 0.5;
    // Scheduling jitter (days) for inexperienced teachers; erratic adds more
    public static final int ASSESSMENT_MAX_DATE_JITTER_DAYS = 4;
    public static final int ASSESSMENT_ERRATIC_EXTRA_JITTER_DAYS = 3;
    // Per-assessment secondary stat drains while sitting the assessment
    public static final int ASSESSMENT_INITIATIVE_DRAIN = 1;
    public static final int ASSESSMENT_RESPONSIBILITY_DRAIN = 1;
    public static final int ASSESSMENT_ENTERTAINMENT_DRAIN = 3;
    // Testing effect: small understanding/skill bump from taking a graded test
    public static final double ASSESSMENT_UNDERSTANDING_BUMP = 1.5;
    public static final double ASSESSMENT_SKILL_BUMP = 1.0;

    // GRADING (score computation)
    public static final double GRADING_KNOWLEDGE_BASE = 35.0;
    public static final double GRADING_UNDERSTANDING_WEIGHT = 0.45;
    public static final double GRADING_SKILL_WEIGHT = 0.15;
    public static final double GRADING_DIFFICULTY_SLOPE = 0.25;
    public static final double GRADING_PREP_BONUS_MAX = 10.0;
    public static final int GRADING_PREP_ATTENTION_POINTS_FOR_MAX = 200;
    public static final double GRADING_LOW_ENERGY_THRESHOLD = 35.0;
    public static final double GRADING_LOW_ENERGY_MAX_PENALTY = 8.0;
    public static final double GRADING_STRESS_MAX_PENALTY = 6.0;
    public static final double GRADING_BASE_NOISE_STD_DEV = 7.0;
    // Teacher grading noise: +-6 at 0 years experience down to +-2 at cap
    public static final double GRADING_TEACHER_NOISE_MAX = 6.0;
    public static final double GRADING_TEACHER_NOISE_MIN = 2.0;
    public static final double GRADING_TEACHER_PARTIAL_CREDIT_MAX = 4.0;
    // Apathetic students put less into homework and assessments
    public static final double GRADING_APATHY_HOMEWORK_PENALTY = 15.0;
    public static final int GRADING_APATHY_DETERMINATION_MAX = 35;
    public static final int GRADING_APATHY_RESPONSIBILITY_MAX = 40;
    public static final int GRADING_APATHY_COMBINED_MAX = 35;

    // TRANSCRIPT (finalized semester courses)
    // 4x4 block schedule: one semester block equals one full credit
    public static final double TRANSCRIPT_CREDIT_PER_SEMESTER_COURSE = 1.0;

    // ACADEMIC HISTORY GENERATOR (world-gen backfill of prior school years)
    // Synthesized semester-end understanding: base plus trait-driven terms
    public static final double HISTORY_UNDERSTANDING_BASE = 90.0;
    public static final double HISTORY_UNDERSTANDING_INTELLIGENCE_WEIGHT = 0.30;
    public static final double HISTORY_UNDERSTANDING_DETERMINATION_WEIGHT = 0.22;
    public static final double HISTORY_UNDERSTANDING_RESPONSIBILITY_WEIGHT = 0.10;
    public static final double HISTORY_UNDERSTANDING_INITIATIVE_WEIGHT = 0.08;
    // Persistent per-student academic arc (slumps/improvers), per-year drift,
    // and per-course variation
    public static final double HISTORY_STUDENT_ARC_STD_DEV = 6.0;
    public static final double HISTORY_YEAR_NOISE_STD_DEV = 3.0;
    public static final double HISTORY_COURSE_NOISE_STD_DEV = 4.0;
    // Earlier years score slightly lower than recent ones (maturity ramp)
    public static final double HISTORY_MATURITY_GAIN_PER_YEAR = 2.0;
    // Synthesized attention points from determination/responsibility
    public static final int HISTORY_ATTENTION_STAT_FLOOR = 30;
    public static final int HISTORY_ATTENTION_DETERMINATION_SCALE = 4;
    public static final int HISTORY_ATTENTION_RESPONSIBILITY_SCALE = 3;
    public static final int HISTORY_ATTENTION_MAX = 400;
    // Cap on synthesized homework entries per course-semester
    public static final int HISTORY_MAX_HOMEWORK_PER_COURSE = 40;
    // Real skill mastery seeded per completed historical course, scaled by
    // that course's synthesized understanding (0-100)
    public static final double HISTORY_SKILL_MASTERY_GAIN_SCALE = 0.06;

    // Secondary stat sleep replenishment: percentage of max to restore
    public static final double SECONDARY_STAT_SLEEP_REPLENISH_RATE = 1.0; // 100% restored on sleep

    // Ear Piercing System Constants (based on 2004 survey data)
    // From a 2004 survey of 500 people aged 18-50: 34% had ear lobe piercings
    // A 2005 UK survey of 10,000+ aged 16+ found 10% had non-ear body piercings
    // Of those, 46% were female aged 16-24
    // Rates adjusted below for U.S. high school population (14-18)

    // Base piercing rates by gender
    // Females: ear piercing is culturally normative by high school age
    // Males: less common but growing in popularity through 2000s
    public static final double PIERCING_EAR_FEMALE_BASE_RATE = 0.48;
    public static final double PIERCING_EAR_MALE_BASE_RATE = 0.12;

    // Male grade multipliers for piercing probability
    // Younger males are significantly less likely to have piercings;
    // piercing likelihood increases as they get older and more independent
    public static final double PIERCING_MALE_GRADE_FRESHMAN = 0.55;
    public static final double PIERCING_MALE_GRADE_SOPHOMORE = 0.75;
    public static final double PIERCING_MALE_GRADE_JUNIOR = 1.15;
    public static final double PIERCING_MALE_GRADE_SENIOR = 1.40;

    // Both ears vs single ear (proportion of those with piercings)
    // Females almost always pierce both ears; males often pierce just one
    public static final double PIERCING_BOTH_EARS_FEMALE_RATE = 0.97;
    public static final double PIERCING_BOTH_EARS_MALE_RATE = 0.35;

    // Base rates for multiple piercings per ear (proportion of those with piercings)
    public static final double PIERCING_DOUBLE_PER_EAR_RATE = 0.10;
    public static final double PIERCING_TRIPLE_PER_EAR_RATE = 0.03;

    // Grade multipliers for multiple piercings per ear
    // Older students have had more time/opportunity to accumulate additional piercings
    public static final double PIERCING_MULTI_GRADE_FRESHMAN = 0.40;
    public static final double PIERCING_MULTI_GRADE_SOPHOMORE = 0.70;
    public static final double PIERCING_MULTI_GRADE_JUNIOR = 1.30;
    public static final double PIERCING_MULTI_GRADE_SENIOR = 1.80;

    // Gauge rate among those with piercings (subcultural in 2004, increases over years)
    // In 2004, gauges were part of punk/alternative subcultures and not yet mainstream
    public static final double PIERCING_GAUGE_RATE_2004 = 0.05;

    // Non-ear piercing rates (2004 era)
    // These rates apply ONLY when the student's clique defines options for the slot.
    // Nose: popular among alternative subcultures, female-skewed
    public static final double PIERCING_NOSE_FEMALE_RATE = 0.12;
    public static final double PIERCING_NOSE_MALE_RATE = 0.06;
    // Lip piercings (snakebites, labret, etc.): subcultural in 2004
    public static final double PIERCING_LIP_FEMALE_RATE = 0.08;
    public static final double PIERCING_LIP_MALE_RATE = 0.06;
    // Eyebrow: peaked in early 2000s alt culture
    public static final double PIERCING_EYEBROW_FEMALE_RATE = 0.05;
    public static final double PIERCING_EYEBROW_MALE_RATE = 0.04;
    // Tongue: surprisingly popular in early 2000s
    public static final double PIERCING_TONGUE_FEMALE_RATE = 0.07;
    public static final double PIERCING_TONGUE_MALE_RATE = 0.04;
    // Navel: very popular for females in early 2000s, rare for males
    public static final double PIERCING_NAVEL_FEMALE_RATE = 0.18;
    public static final double PIERCING_NAVEL_MALE_RATE = 0.01;

    // When both ears are pierced, probability that each right-ear piercing
    // mirrors the corresponding left-ear piercing (type, material, color).
    // The remainder of the time a fresh random piercing is rolled instead.
    public static final double PIERCING_EAR_MATCH_RATE = 0.75;

    // When a student has exactly one piercing per ear (a simple matched
    // pair), people overwhelmingly wear identical earrings on each side.
    // Females treat matched pairs as the strong default; males trend the
    // same way but slightly less consistently.
    public static final double PIERCING_EAR_PAIR_MATCH_FEMALE_RATE = 0.95;
    public static final double PIERCING_EAR_PAIR_MATCH_MALE_RATE = 0.85;

    // Gauges are a strong stylistic commitment, so when one ear is gauged
    // the other ear is almost always gauged too (in matching size). The
    // rare remainder leaves room for asymmetric / single-ear styles.
    public static final double PIERCING_GAUGE_MATCH_RATE = 0.95;

    // Hoop earrings in the early 2000s were predominantly plain metal;
    // jewel-set hoops (huggies with stones, etc.) existed but were a
    // minority style. This caps how often a clique's jewel palette is
    // applied to a hoop, even when the clique would otherwise use jewels.
    public static final double PIERCING_HOOP_JEWEL_RATE = 0.12;

    // Charisma boost from wearing jewelry (minor stat improvement)
    public static final int PIERCING_EARRING_CHARISMA_BOOST = 2;

    // Clique hair dye/highlight probability (out of 100)
    public static final int CLIQUE_HAIR_DYE_CHANCE = 40;
    public static final int CLIQUE_HAIR_HIGHLIGHT_CHANCE = 25;
    public static final int CLIQUE_HAIR_HIGHLIGHT_ONLY_CHANCE = 35;

    // Chance that one appearance modifier draws from the student's
    // secondary clique instead of their main clique when data exists.
    public static final double CLIQUE_SECONDARY_APPEARANCE_CHANCE = 0.15;

    // Clique clothing probabilities (all values out of 100)
    // Optional layers beyond the recipe's required set are rolled per
    // layer. Outerwear/jacket optional layers add a coat or hoodie on
    // top of the base outfit; accessories add hats, belts, jewelry,
    // etc. and are gated more generously because most cliques wear
    // some kind of accessory by default.
    public static final int CLIQUE_CLOTHING_OPTIONAL_LAYER_CHANCE = 35;
    public static final int CLIQUE_CLOTHING_OPTIONAL_ACCESSORY_CHANCE = 65;
    // Pattern qualifier (plaid, striped, etc.) chance per garment when
    // the clique defines a pattern palette. Plain solids are the more
    // common default so this stays moderate.
    public static final int CLIQUE_CLOTHING_PATTERN_CHANCE = 30;
    // Brand qualifier (Vans, DC, etc.) chance per garment when that
    // specific garment lists allowed brands. Generous because branded
    // merch is a defining feature of many cliques' looks.
    public static final int CLIQUE_CLOTHING_BRAND_CHANCE = 60;

    // Default warmth contribution per clothing category. Individual
    // garments may override via "warmth" in clique_clothing.json (e.g.
    // shorts and tank tops drop to 1). A typical top+bottom+shoes outfit
    // totals 4; adding outerwear reaches 7.
    public static final int CLOTHING_WARMTH_OUTERWEAR = 3;
    public static final int CLOTHING_WARMTH_TOPS = 2;
    public static final int CLOTHING_WARMTH_BOTTOMS = 2;
    public static final int CLOTHING_WARMTH_ONE_PIECE = 2;
    public static final int CLOTHING_WARMTH_SHOES = 0;
    public static final int CLOTHING_WARMTH_ACCESSORIES = 0;

    // Outdoor temperature bands (F, based on the day's TMAX/TMIN average)
    // mapped to the total outfit warmth that keeps a student comfortable.
    public static final int CLOTHING_TEMP_COLD_MAX_F = 40;
    public static final int CLOTHING_TEMP_COOL_MAX_F = 55;
    public static final int CLOTHING_TEMP_MILD_MAX_F = 70;
    public static final int CLOTHING_TEMP_WARM_MAX_F = 80;
    public static final int CLOTHING_IDEAL_WARMTH_COLD = 7;
    public static final int CLOTHING_IDEAL_WARMTH_COOL = 6;
    public static final int CLOTHING_IDEAL_WARMTH_MILD = 5;
    public static final int CLOTHING_IDEAL_WARMTH_WARM = 4;
    public static final int CLOTHING_IDEAL_WARMTH_HOT = 3;
    // Mild fallback used when weather data is unavailable for a date.
    public static final int CLOTHING_DEFAULT_TEMP_F = 65;

    // Number of distinct outfits pre-generated into each student's
    // wardrobe at school generation (one per day of the first week).
    public static final int WARDROBE_INITIAL_OUTFITS = 7;
    // After the pre-generated outfits run out, daily outfits are
    // recombined from owned pieces: this many random candidates are
    // built and the one whose warmth best fits the weather is worn.
    public static final int OUTFIT_RECOMBINATION_CANDIDATES = 4;

    // Body temperature drift (per tick, per unit of outfit warmth
    // mismatch). EntityState.temperature sits at 50 = comfortable;
    // overdressed students drift toward 100 (too hot), underdressed
    // toward 0 (freezing).
    public static final double NEED_TEMPERATURE_DRIFT_PER_WARMTH_UNIT = 0.05;

    // Comfort band on the body temperature meter. Outside of it the
    // entity is in temperature distress and debuffs apply: energy
    // drains faster and allostatic load builds each tick.
    public static final double NEED_TEMPERATURE_COLD_THRESHOLD = 20.0;
    public static final double NEED_TEMPERATURE_HOT_THRESHOLD = 80.0;
    // Staff have no generated wardrobe, so for body-temperature drift
    // they are modeled as dressed for a comfortable indoor day (the
    // mild band). They only drift hot or cold when the room they
    // occupy strays from that -- freezing portables, sweltering upper
    // floors -- rather than from the outdoor forecast.
    public static final int STAFF_ASSUMED_OUTFIT_WARMTH =
            CLOTHING_IDEAL_WARMTH_MILD;
    public static final double NEED_TEMPERATURE_ENERGY_DECAY_MULTIPLIER = 1.5;
    public static final double NEED_TEMPERATURE_ALLOSTATIC_STRESS = 0.10;
    // Edge-triggered status messages (same pattern as the critical-need
    // messages below): fired once when the meter leaves the comfort
    // band, re-fires only after recovering back inside it.
    public static final String NEED_TEMPERATURE_HOT_CRITICAL_MESSAGE =
            "%s is overheating and can't concentrate!";
    public static final String NEED_TEMPERATURE_COLD_CRITICAL_MESSAGE =
            "%s is shivering from the cold!";

    // Central HVAC (indoor room temperature) constants. Conditioned air
    // originates in utility rooms and spreads through the room graph;
    // rooms drift toward the outdoor temperature the farther they are
    // from a utility room.
    // Setpoints: heat toward 70F when it's colder outside, cool toward
    // 74F when it's hotter. Between the two, the system idles and rooms
    // simply track the outdoor temperature.
    public static final int HVAC_HEAT_SETPOINT_F = 70;
    public static final int HVAC_COOL_SETPOINT_F = 74;
    // Fraction of the setpoint-to-outdoor gap lost per hop away from
    // the nearest utility room (a room 3 hops out is ~82% conditioned).
    public static final double HVAC_DECAY_PER_HOP = 0.06;
    // Ceiling on how much of the setpoint-to-outdoor gap a serviced
    // room can lose, no matter how many hops out it is. The building
    // envelope itself holds the rest: even the farthest serviced room
    // stays at least 70% conditioned instead of drifting all the way
    // to the outdoor temperature.
    public static final double HVAC_MAX_OUTDOOR_BLEND = 0.3;
    // Chance per edge that conditioned air spreads cleanly to the next
    // room on each recompute; a failed roll costs one extra hop.
    public static final double HVAC_SPREAD_CHANCE = 0.9;
    // Portables and rooms cut off from the central system run their own
    // weak wall units and insulation: they close this fraction of the
    // gap between the outdoor temperature and the comfort setpoint
    // (matching the worst-case serviced room, i.e. 1 - max blend).
    public static final double HVAC_PORTABLE_INSULATION = 0.7;
    // Heat rises: degrees F added per floor above the first.
    public static final int HVAC_UPPER_FLOOR_HEAT_F = 3;
    // Hour (24h clock) when room temperatures switch from tracking the
    // day's low (TMIN, morning) to the day's high (TMAX, afternoon).
    public static final int HVAC_PM_SWITCH_HOUR = 12;

    // Adult/Teacher Vision Constants
    // Older adults have higher rates of vision issues, especially hyperopia and astigmatism
    // Adults are much more likely to have corrective lenses if needed

    // Age multipliers for vision issues in adults
    // Under 40: baseline rates similar to general population
    // 40-59: increased rates (presbyopia onset around 40)
    // 60+: significantly increased rates
    public static final double ADULT_VISION_UNDER_40_MULTIPLIER = 1.0;
    public static final double ADULT_VISION_40_TO_59_MULTIPLIER = 1.4;
    public static final double ADULT_VISION_60_PLUS_MULTIPLIER = 1.8;

    // Hyperopia increases significantly with age (presbyopia)
    public static final double ADULT_HYPEROPIA_UNDER_40_RATE = 0.05;
    public static final double ADULT_HYPEROPIA_40_TO_59_RATE = 0.25;
    public static final double ADULT_HYPEROPIA_60_PLUS_RATE = 0.50;

    // Astigmatism also increases with age
    public static final double ADULT_ASTIGMATISM_UNDER_40_MULTIPLIER = 0.9;
    public static final double ADULT_ASTIGMATISM_40_TO_59_MULTIPLIER = 1.1;
    public static final double ADULT_ASTIGMATISM_60_PLUS_MULTIPLIER = 1.3;

    // Adults with vision issues almost always have corrective lenses
    // Working professionals especially need functional vision
    public static final double ADULT_CORRECTIVE_LENS_RATE = 0.95;

    // Contact lens rates for adults (decreases with age due to dry eye issues)
    public static final double ADULT_CONTACTS_UNDER_40_RATE = 0.30;
    public static final double ADULT_CONTACTS_40_TO_59_RATE = 0.15;
    public static final double ADULT_CONTACTS_60_PLUS_RATE = 0.05;

    // Cell Phone Ownership (2004 baseline rates by grade level)
    // Based on research: 43% of 14yo, 48% of 15yo, 59% of 16yo, 64% of 17yo
    public static final double CELLPHONE_OWNERSHIP_FRESHMAN = 0.43;
    public static final double CELLPHONE_OWNERSHIP_SOPHOMORE = 0.48;
    public static final double CELLPHONE_OWNERSHIP_JUNIOR = 0.59;
    public static final double CELLPHONE_OWNERSHIP_SENIOR = 0.64;
    public static final double CELLPHONE_OWNERSHIP_STAFF = 0.80;

    // Year-over-year compound growth rate (~11.7% annual, 45% -> ~70% from 2004-2008)
    public static final double CELLPHONE_YEARLY_GROWTH_RATE = 0.117;
    // Ownership cap to prevent exceeding realistic saturation
    public static final double CELLPHONE_OWNERSHIP_MAX_RATE = 0.95;

    // Cell phone plan tiers (2004-era monthly allowances)
    public static final int CELLPHONE_PLAN_BASIC_MINUTES = 300;
    public static final int CELLPHONE_PLAN_BASIC_TEXTS = 100;
    public static final int CELLPHONE_PLAN_STANDARD_MINUTES = 600;
    public static final int CELLPHONE_PLAN_STANDARD_TEXTS = 500;
    public static final int CELLPHONE_PLAN_PREMIUM_MINUTES = 1000;
    public static final int CELLPHONE_PLAN_PREMIUM_TEXTS = 1500;

    // Plan tier distribution (out of 100)
    // Students skew toward basic plans; staff toward standard/premium
    public static final int CELLPHONE_PLAN_BASIC_THRESHOLD = 50;
    public static final int CELLPHONE_PLAN_STANDARD_THRESHOLD = 85;

    // Phone contact list population
    // Probability that a student saves a peer's phone number when both own
    // phones, tiered by how the owner feels about the peer (their outgoing
    // social-link score).  The barrier to a contact-list entry is low in
    // 2004 -- even loose acquaintances often swap numbers -- so contact
    // lists are wider than close friendship circles.  Family / siblings
    // always exchange numbers and bypass these probability checks.
    public static final double PHONE_CONTACT_CLOSE_FRIEND_SCORE = 50.0;
    public static final double PHONE_CONTACT_CASUAL_FRIEND_SCORE = 20.0;
    public static final double PHONE_CONTACT_ACQUAINTANCE_SCORE = 5.0;
    public static final double PHONE_CONTACT_CLOSE_FRIEND_PROBABILITY = 0.92;
    public static final double PHONE_CONTACT_CASUAL_FRIEND_PROBABILITY = 0.70;
    public static final double PHONE_CONTACT_ACQUAINTANCE_PROBABILITY = 0.40;

    // STUDENT ORIENTATION DEMOGRAPHICS (2004 simulation parameters)
    // Roughly 1% of the student body is openly non-heterosexual and up to
    // ~5% more are closeted (presenting as heterosexual and not acting on
    // romantic feelings), reflecting mid-2000s self-identification rates.
    // These are simulation parameters, not modern population estimates.
    public static final double ORIENTATION_OPEN_NON_HETERO_RATE = 0.01;
    public static final double ORIENTATION_CLOSETED_NON_HETERO_RATE = 0.05;
    // Relative weights among non-heterosexual orientations
    public static final double ORIENTATION_GAY_WEIGHT = 0.40;
    public static final double ORIENTATION_BISEXUAL_WEIGHT = 0.50;
    public static final double ORIENTATION_ASEXUAL_WEIGHT = 0.10;
    // Members of out-group cliques are proportionally more likely to be
    // selected into the non-heterosexual cohort. The school-wide cohort size
    // is preserved; only the concentration shifts.
    public static final double ORIENTATION_OUT_GROUP_SELECTION_WEIGHT = 3.0;
    // Disclosure is conditioned on where a student landed socially rather
    // than on fixed school-wide open/closeted totals. In-group cliques are
    // conservative and less accepting of sexual-minority behavior, so
    // non-heterosexual members there almost always stay closeted; out-group
    // cliques tolerate openness far more. Students are never moved between
    // cliques for this -- only the closeted/open state adapts. Calibrated so
    // the school-wide average still lands near the historical ~1% open /
    // ~5% closeted split.
    public static final double ORIENTATION_CLOSETED_CHANCE_IN_GROUP = 0.95;
    public static final double ORIENTATION_CLOSETED_CHANCE_NEUTRAL = 0.80;
    public static final double ORIENTATION_CLOSETED_CHANCE_OUT_GROUP = 0.55;

    // ROMANTIC RELATIONSHIP GENERATION (2004 sim parameters)
    // Roughly half the student body is in "some form" of romantic
    // entanglement (crush, fling, or steady relationship), per adolescent
    // relationship survey data. Participation scales mildly with grade level
    // (older students date more).
    public static final double ROMANCE_PARTICIPATION_RATE = 0.50;
    public static final double ROMANCE_GRADE_FACTOR_FRESHMAN = 0.70;
    public static final double ROMANCE_GRADE_FACTOR_SOPHOMORE = 0.90;
    public static final double ROMANCE_GRADE_FACTOR_JUNIOR = 1.10;
    public static final double ROMANCE_GRADE_FACTOR_SENIOR = 1.25;
    // Relative mix of romance forms among students who participate
    public static final double ROMANCE_TYPE_CRUSH_WEIGHT = 0.40;
    public static final double ROMANCE_TYPE_FLING_WEIGHT = 0.20;
    public static final double ROMANCE_TYPE_STEADY_WEIGHT = 0.40;
    // ~70% of cross-gender friendships initiated by male students carry a
    // hope of romance, so crush-holding skews male: the crush type weight is
    // multiplied by 2*share for males and 2*(1-share) for females.
    public static final double ROMANCE_MALE_CRUSH_SHARE = 0.70;
    // Chance that the partner in a fling/steady pairing perceives the
    // relationship differently (steady -> fling, fling -> nothing),
    // reflecting the asymmetry surveys found when both parties were asked.
    public static final double ROMANCE_PERCEPTION_MISMATCH_CHANCE = 0.18;
    // Asexual students participate far less often and never in flings
    public static final double ROMANCE_ASEXUAL_PARTICIPATION_MULTIPLIER = 0.25;
    // Chance a closeted non-heterosexual student quietly holds a hidden
    // same-gender crush (never mutual, never acted on) in addition to any
    // opposite-gender cover relationship
    public static final double ROMANCE_CLOSETED_HIDDEN_CRUSH_CHANCE = 0.15;
    // Chance a student already in a fling/steady relationship also holds an
    // unrequited crush on someone else. Small on purpose: most partnered
    // students are exclusive at generation, but wandering attention happens.
    public static final double ROMANCE_PARTNERED_CRUSH_CHANCE = 0.08;
    // Chance a student whose romantic life is crush-only picks up an
    // additional crush. Deliberately much higher than the partnered rate:
    // adolescent crushes come in bunches, and nothing anchors an
    // uncommitted daydreamer to a single target.
    public static final double ROMANCE_MULTI_CRUSH_CHANCE = 0.22;
    // Every extra crush a student gains multiplies their next extra-crush
    // roll by this decay, so double crushes are uncommon and triple crushes
    // are rare.
    public static final double ROMANCE_EXTRA_CRUSH_CHANCE_DECAY = 0.45;
    // Hard cap on simultaneous outgoing crushes assigned by the
    // wandering-heart pass (hidden closeted crushes are exempt).
    public static final int ROMANCE_MAX_SIMULTANEOUS_CRUSHES = 3;
    // Minimum outgoing social score for a friendship to be promoted
    public static final double ROMANCE_MUTUAL_MIN_SCORE = SOCIAL_LINK_TIER_FRIEND_THRESHOLD;
    public static final double ROMANCE_CRUSH_MIN_SCORE = SOCIAL_LINK_TIER_ACQUAINTANCE_THRESHOLD;

    // CRUSH TARGETING (decoupled from the friendship graph)
    // Unlike flings/steady pairs (which promote existing mutual friendships),
    // crushes are picked from the whole orientation-compatible student body:
    // even a student nobody likes can pine for someone, and desirable
    // students collect many admirers. Candidate weight =
    //   gradeProximity * familiarity * desirability^exponent
    // where familiarity favors (but does not require) an existing positive
    // outgoing link, and desirability grows with the target's school-wide
    // popularity (total incoming score) and clique standing. The exponent
    // (>1) concentrates crushes on the most desirable students, so the
    // crushed-on leaderboard shows real "crush magnet" variation instead of
    // a flat cap set by network degree.
    public static final double ROMANCE_CRUSH_ADJACENT_GRADE_FACTOR = 0.35;
    public static final double ROMANCE_CRUSH_DISTANT_GRADE_FACTOR = 0.08;
    // familiarity = 1 + max(0, outgoing score) / divisor
    public static final double ROMANCE_CRUSH_FAMILIARITY_DIVISOR = 40.0;
    // Desirability popularity term is RANK-based:
    //   1 + range * percentile^curve
    // where percentile is the target's position (0..1) in the school-wide
    // popularity ordering. Using rank instead of raw incoming-score totals
    // makes the magnet effect independent of how compressed a generation's
    // scores happen to be (real populations roll stats from a narrow
    // Gaussian, so raw-score ratios stay near 1 and would flatten the
    // curve). The high curve power concentrates nearly all of the bonus in
    // the top decile: the school's handful of "it" kids.
    public static final double ROMANCE_CRUSH_MAGNET_RANGE = 9.0;
    public static final double ROMANCE_CRUSH_MAGNET_CURVE = 6.0;
    public static final double ROMANCE_CRUSH_IN_GROUP_DESIRABILITY = 1.6;
    public static final double ROMANCE_CRUSH_OUT_GROUP_DESIRABILITY = 0.75;
    public static final double ROMANCE_CRUSH_DESIRABILITY_EXPONENT = 3.0;
    // Holding a crush means liking the target: assigning one creates/raises
    // the outgoing link to at least ROMANCE_CRUSH_MIN_SCORE plus a random
    // extra below this cap, so crush persistence/decay mechanics work even
    // for crushes on near-strangers.
    public static final double ROMANCE_CRUSH_NEW_LINK_EXTRA_MAX = 20.0;
    // Holder-relative clique affinity for crush targets, deliberately much
    // flatter than the friendship affinity (Hate 0.35 vs 0.1): romance keeps
    // real crossover between in- and out-groups (the jock/goth trope) even
    // though friendships mostly stay within a social stratum. Neutral
    // relationships use an implicit 1.0.
    public static final double ROMANCE_CRUSH_CLIQUE_SAME = 1.6;
    public static final double ROMANCE_CRUSH_CLIQUE_ALIGNS = 1.4;
    public static final double ROMANCE_CRUSH_CLIQUE_POSITIVE = 1.2;
    public static final double ROMANCE_CRUSH_CLIQUE_NEGATIVE = 0.6;
    public static final double ROMANCE_CRUSH_CLIQUE_HATE = 0.35;
    // Social score bump each partner in a steady relationship applies toward
    // the other. Openly sexual-minority males are less attached to romantic
    // partners than heterosexual males, so their bump is smaller.
    public static final double ROMANCE_STEADY_SCORE_BONUS = 12.0;
    public static final double ROMANCE_STEADY_SCORE_BONUS_SM_MALE = 6.0;

    // ROMANCE UPDATE PASS (in-day pulses + end-of-day maintenance)
    // Escalation/de-escalation rolls happen at each period transition
    // (roughly 7 per school day) so relationship changes land throughout the
    // day instead of only at midnight. Chances below are per pulse; the
    // rough per-day chance is ~7x each value. End-of-day maintenance is
    // deterministic housekeeping: statuses whose underlying scores decayed
    // below their entry thresholds dissolve.
    //
    // Chance per pulse that a crush holder (or the one-sided half of an
    // unreciprocated hookup) makes a move. Succeeds -- both start hooking
    // up -- only if the target is attracted back and warm enough
    // (>= ROMANCE_MUTUAL_MIN_SCORE); otherwise the holder is shot down and
    // sours on the target. Hidden same-gender crushes held by closeted
    // students are never acted on. Partnered holders only escalate a side
    // crush when it is mutual (see partnered-escalation constants below).
    public static final double ROMANCE_PULSE_CRUSH_ACT_CHANCE = 0.04;
    // NEW CRUSH DEVELOPMENT (runtime, after generation)
    // Two paths create brand-new crushes during the simulation:
    //
    // 1) Friendship-grown: each period pulse, a student may realize they
    //    have feelings for an existing warm friend (outgoing score at
    //    friend tier or better, attraction-gated, weighted toward the
    //    warmest links). Per-pulse chance is per student; ~7 pulses/day
    //    puts the daily chance around 7x this value.
    public static final double ROMANCE_PULSE_FRIENDSHIP_CRUSH_CHANCE = 0.002;
    // 2) Fleeting: interacting with one of the school's rare stat
    //    standouts (intelligence, charisma, or strength well above the
    //    school mean) can spark a shallow crush on the spot. The crush
    //    link is seeded barely above the crush floor, so unless it is
    //    reinforced it decays and fades within days.
    public static final double ROMANCE_FLEETING_CRUSH_CHANCE = 0.01;
    // Random extra above ROMANCE_CRUSH_MIN_SCORE for a fleeting crush's
    // link. Deliberately small (vs ROMANCE_CRUSH_NEW_LINK_EXTRA_MAX = 20)
    // so fleeting crushes are weak and short-lived by construction.
    public static final double ROMANCE_FLEETING_CRUSH_EXTRA_MAX = 6.0;
    // A student is a stat standout when intelligence, charisma, or
    // strength sits at least this many standard deviations above the
    // school-wide mean (~2.3% per stat on a normal curve). The standout
    // pool is additionally hard-capped at ROMANCE_STANDOUT_MAX_SHARE of
    // the student body so overlapping tails can never push the "truly
    // dazzling" group past ~5% and have everyone crushing on everyone.
    public static final double ROMANCE_STANDOUT_SD_MULTIPLIER = 2.0;
    public static final double ROMANCE_STANDOUT_MAX_SHARE = 0.05;
    // Outgoing score penalty the rejected party applies toward whoever
    // turned them down
    public static final double ROMANCE_REJECTION_SCORE_PENALTY = 10.0;
    // Finite romantic-feelings pool: investing in a crush/second relationship
    // cools every other fling/steady the student already holds. "Drain" is
    // the holder's outgoing score toward each other partner; "echo" is a
    // smaller reciprocal dip so the bond cools without modeling discovery
    // drama yet. Generation assigns the one-time side-crush hit; pulses
    // apply the smaller split-attention drip; successfully starting a
    // second relationship applies the larger second-relationship hit.
    public static final double ROMANCE_SIDE_CRUSH_PARTNER_DRAIN = 8.0;
    public static final double ROMANCE_SIDE_CRUSH_PARTNER_ECHO = 3.0;
    public static final double ROMANCE_SPLIT_ATTENTION_DRAIN = 0.5;
    public static final double ROMANCE_SPLIT_ATTENTION_ECHO = 0.15;
    public static final double ROMANCE_SECOND_RELATIONSHIP_PARTNER_DRAIN = 18.0;
    public static final double ROMANCE_SECOND_RELATIONSHIP_PARTNER_ECHO = 8.0;
    // Partnered mutual-crush escalation chance is
    //   baseMutualChance * (MIN + (MAX - MIN) * crushShare)
    // where crushShare = crushWarmth / (crushWarmth + partnerWarmth).
    // Strong existing bonds suppress straying; a hotter mutual crush
    // overcomes that. Unpartnered mutual crushes still use the flat
    // 2x ROMANCE_PULSE_CRUSH_ACT_CHANCE roll.
    public static final double ROMANCE_PARTNERED_ESCALATE_CHANCE_MIN = 0.35;
    public static final double ROMANCE_PARTNERED_ESCALATE_CHANCE_MAX = 1.60;
    // Chance per pulse a mutual hookup (FWB) becomes official, provided both
    // outgoing scores are at least ROMANCE_FLING_OFFICIAL_MIN_SCORE
    public static final double ROMANCE_PULSE_FLING_OFFICIAL_CHANCE = 0.03;
    public static final double ROMANCE_FLING_OFFICIAL_MIN_SCORE = 50.0;
    // Chance per pulse a hookup simply fizzles out (doubled when it's
    // one-sided)
    public static final double ROMANCE_PULSE_FLING_FIZZLE_CHANCE = 0.02;
    // Asymmetric serious pairs (one sees "going out", the other something
    // less): chance per pulse the partner comes around (pair becomes
    // official) vs. the mismatch surfacing and ending it
    public static final double ROMANCE_PULSE_ASYM_CONVERGE_CHANCE = 0.03;
    public static final double ROMANCE_PULSE_ASYM_BREAKUP_CHANCE = 0.02;
    // Baseline per-pulse breakup chance for mutual official couples;
    // multiplied by ROMANCE_STEADY_UNHEALTHY_BREAKUP_MULTIPLIER when either
    // side's score has slipped below the friend threshold
    public static final double ROMANCE_PULSE_STEADY_BREAKUP_CHANCE = 0.003;
    public static final double ROMANCE_STEADY_UNHEALTHY_BREAKUP_MULTIPLIER = 8.0;
    // Mutual outgoing-score penalty applied to both ex-partners on a breakup
    public static final double ROMANCE_BREAKUP_SCORE_PENALTY = 15.0;

    // JEALOUSY / RIVAL SECONDARY EFFECTS
    // A student holding an unrequited crush can notice their crush is in an
    // observable couple (both directions fling-or-steady). Noticing is rolled
    // once per pulse per (crusher, couple):
    //   chance = BASE * visibility * (0.5 + perception / 100), capped at MAX.
    // Steady couples are fully visible (1.0); fling-level couples are
    // sneakier and use the reduced visibility factor below.
    public static final double ROMANCE_NOTICE_BASE_CHANCE = 0.20;
    public static final double ROMANCE_NOTICE_FLING_VISIBILITY = 0.5;
    public static final double ROMANCE_NOTICE_CHANCE_MAX = 0.60;
    // Immediate outgoing-score hit toward the rival when the couple is first
    // noticed, then a smaller per-pulse drip while the crush stays active.
    // The drip scales with crush warmth (see RomanceUpdater.dripJealousy):
    // stronger crushes breed stronger resentment of the rival.
    public static final double ROMANCE_JEALOUSY_DISCOVERY_STING = 8.0;
    public static final double ROMANCE_JEALOUSY_DRIP = 0.75;
    // Per-decision chance gate for acting on jealousy in the behavior tree,
    // scaled by initiative: actChance = ACT_CHANCE * (0.5 + initiative/100).
    // Driven students scheme constantly; passive students mostly stew.
    public static final double ROMANCE_JEALOUSY_ACT_CHANCE = 0.35;
    // Sabotage disposition: a jealous student whose (drainable) empathy and
    // responsibility are both below these caps badmouths the rival instead
    // of vying for the crush's attention. Because the stats drain during the
    // day, a worn-down student can turn mean by last period.
    public static final int JEALOUSY_SABOTAGE_EMPATHY_MAX = 40;
    public static final int JEALOUSY_SABOTAGE_RESPONSIBILITY_MAX = 45;
    // Badmouthing the rival to the crush: on success the crush's outgoing
    // score toward their partner drops by the drain and the badmouther gets
    // a small conspiratorial gain toward the crush. A loyal crush (score
    // toward partner >= threshold) may snap back at the badmouther instead.
    public static final double SOCIAL_LINK_DRAIN_BADMOUTH = 4.0;
    public static final double SOCIAL_LINK_GAIN_BADMOUTH = 1.0;
    public static final double BADMOUTH_BACKFIRE_LOYALTY_THRESHOLD = 60.0;
    public static final double BADMOUTH_BACKFIRE_CHANCE = 0.5;
    public static final double BADMOUTH_BACKFIRE_PENALTY = 6.0;
    // Vying for the crush's attention: the initiator gains the usual
    // talking-level score toward the crush, and the crush warms by
    // BASE + charisma / DIVISOR -- unless a low-charisma attempt flops,
    // which dings the crush's view of the initiator instead.
    public static final double SOCIAL_LINK_GAIN_IMPRESS = 3.0;
    public static final double IMPRESS_TARGET_GAIN_BASE = 1.0;
    public static final double IMPRESS_CHARISMA_DIVISOR = 25.0;
    public static final int IMPRESS_FLOP_CHARISMA_THRESHOLD = 35;
    public static final double IMPRESS_FLOP_CHANCE = 0.15;
    public static final double IMPRESS_FLOP_PENALTY = 2.0;
    // Secondary stat drains for the jealousy-driven social actions
    public static final int STAT_DRAIN_BADMOUTH_EMPATHY = 2;
    public static final int STAT_DRAIN_BADMOUTH_RESPONSIBILITY = 1;
    public static final int STAT_DRAIN_IMPRESS_EMPATHY = 1;

    // CELL PHONE DECORATION RATES
    // Per-slot probability that a student whose clique declares decoration
    // options for a given slot will actually accessorize that slot.  Cases
    // are by far the most common form of phone customization (almost
    // everyone has one), accessories like lanyards/charms are a strong
    // second among certain cliques, while screen and front/back stickers
    // are rarer and stylistically loaded.  Slots whose clique catalog is
    // empty are skipped regardless of these rates.
    public static final double DECORATION_PHONE_CASE_RATE = 0.70;
    public static final double DECORATION_PHONE_ACCESSORIES_RATE = 0.45;
    public static final double DECORATION_PHONE_BACK_RATE = 0.30;
    public static final double DECORATION_PHONE_FRONT_RATE = 0.15;
    public static final double DECORATION_PHONE_SCREEN_RATE = 0.10;

    // CLIQUE DISTRIBUTION WEIGHTS
    // Relative weights used to distribute students across cliques during generation.
    // NoLife absorbs the majority; in-groups are mainstream, out-groups are niche.
    public static final double CLIQUE_WEIGHT_NOLIFE = 42.0;
    public static final double CLIQUE_WEIGHT_IN_GROUP = 4.5;
    public static final double CLIQUE_WEIGHT_NEUTRAL = 3.0;
    public static final double CLIQUE_WEIGHT_OUT_GROUP = 2.0;
    public static final double CLIQUE_SECONDARY_CHANCE = 0.35;
    public static final double CLIQUE_DECLINING_SUBGROUP_WEIGHT = 0.3;
    public static final double CLIQUE_RISING_SUBGROUP_WEIGHT = 0.5;

    // CLIQUE SOCIAL LINK AFFINITY (friend selection bias)
    // Own clique dominates everything; the relationship matrix then carries
    // the category cohesion (in-group cliques mostly Align with / are
    // Positive toward other in-groups, likewise out-groups with each other,
    // while in<->out pairs are overwhelmingly Negative/Hate), so students
    // naturally seek friends inside their own social stratum. Negative/Hate
    // weights are small but nonzero: unlikely cross-strata friendships stay
    // possible.
    public static final double CLIQUE_AFFINITY_SAME = 8.0;
    public static final double CLIQUE_AFFINITY_ALIGNS = 4.0;
    public static final double CLIQUE_AFFINITY_POSITIVE = 3.0;
    public static final double CLIQUE_AFFINITY_NEUTRAL = 2.0;
    public static final double CLIQUE_AFFINITY_NEGATIVE = 0.5;
    public static final double CLIQUE_AFFINITY_HATE = 0.1;

    // CLIQUE SOCIAL LINK AFFINITY (rival selection bias -- inverted)
    public static final double CLIQUE_RIVAL_AFFINITY_HATE = 5.0;
    public static final double CLIQUE_RIVAL_AFFINITY_NEGATIVE = 3.0;
    public static final double CLIQUE_RIVAL_AFFINITY_NEUTRAL = 1.0;
    public static final double CLIQUE_RIVAL_AFFINITY_POSITIVE = 0.3;
    public static final double CLIQUE_RIVAL_AFFINITY_ALIGNS = 0.1;
    public static final double CLIQUE_RIVAL_AFFINITY_SAME = 0.05;

    // PHYSIOLOGICAL NEEDS (per-tick decay on a 0-100 scale)
    // Hunger is tuned so a student starting the day at full hunger first
    // reaches the critical threshold (30) around 1:00 PM if they skip lunch:
    // 100 - 280 minutes * 0.25/min = 30. Block 1 ends at ~77, Lunch A starts
    // at ~50 -- mild hunger pressure that lunch meaningfully relieves.
    public static final double NEED_HUNGER_DECAY_PER_TICK = 0.25;
    public static final double NEED_THIRST_DECAY_PER_TICK = 0.10;
    public static final double NEED_THIRST_START_MIN = 70.0;
    public static final double NEED_THIRST_START_MAX = 100.0;
    public static final double NEED_THIRST_DECAY_MULTIPLIER_MIN = 0.65;
    public static final double NEED_THIRST_DECAY_MULTIPLIER_MAX = 1.65;
    public static final double NEED_BLADDER_DECAY_PER_TICK = 0.08;
    public static final double NEED_BLADDER_POST_MEAL_DECAY_PER_TICK = 0.35;
    public static final double NEED_BLADDER_START_MIN = 70.0;
    public static final double NEED_BLADDER_START_MAX = 100.0;
    public static final double NEED_BLADDER_RELIEF_MIN = 88.0;
    public static final double NEED_BLADDER_RELIEF_MAX = 100.0;
    public static final double NEED_BLADDER_DECAY_MULTIPLIER_MIN = 0.60;
    public static final double NEED_BLADDER_DECAY_MULTIPLIER_MAX = 1.60;
    public static final double NEED_CRITICAL_THRESHOLD = 30.0;

    // Allostatic load increase per tick while a need is below the critical threshold.
    // Hunger and thirst are the most physically stressful; bladder is moderate.
    public static final double NEED_HUNGER_ALLOSTATIC_STRESS = 0.15;
    public static final double NEED_THIRST_ALLOSTATIC_STRESS = 0.15;
    public static final double NEED_BLADDER_ALLOSTATIC_STRESS = 0.10;

    // Hunger/thirst refill while eating lunch (per-tick, 0-100 scale).
    // Lunch lasts 40 minutes; these rates restore ~80 points over that window.
    public static final double NEED_HUNGER_REFILL_PER_TICK = 2.0;
    public static final double NEED_THIRST_REFILL_PER_TICK = 2.0;

    // A need at or above this level counts as fully satisfied. Students stop
    // eating lunch (and go socialize) once hunger reaches this level.
    public static final double NEED_FULL_LEVEL = 100.0;

    // Entertainment and energy decay (per-tick, 0-100 scale). Entertainment is
    // a slow background need; individual boring actions apply their own drains.
    public static final double NEED_ENTERTAINMENT_DECAY_PER_TICK = 0.20;
    public static final double NEED_ENTERTAINMENT_DECAY_BORING_ACTIVITY = 0.50;
    public static final double NEED_ENERGY_DECAY_PER_TICK = 0.25;
    public static final double NEED_ENERGY_DECAY_WHEN_BORED = 0.75;
    public static final double NEED_ENERGY_ASLEEP_THRESHOLD = 0.0;

    public static final double NEED_ENTERTAINMENT_ALLOSTATIC_STRESS = 0.10;

    // Energy decay scales linearly with determination around a neutral point of 50:
    //   effectiveDecay = baseDecay * (BASE - SLOPE * determination)
    //   determination = 0   -> 1.4x decay (drains fast)
    //   determination = 50  -> 1.0x decay (neutral)
    //   determination = 100 -> 0.6x decay (drains slowly)
    public static final double NEED_ENERGY_DETERMINATION_BASE = 1.4;
    public static final double NEED_ENERGY_DETERMINATION_SLOPE = 0.008;

    // Energy refill while eating (per-tick). 40-minute lunch tops off ~20 points --
    // a meaningful but partial recharge so sleep is still the main restorer.
    public static final double NEED_ENERGY_REFILL_PER_TICK_EATING = 0.5;
    // While SOCIALIZING / TALKING, energy decay is reduced by this multiplier.
    public static final double NEED_ENERGY_DECAY_SOCIAL_MULTIPLIER = 0.5;

    // Exhaustion cascade: once energy hits 0, all eight secondary stats drain by
    // this many points per tick until every secondary stat is 0, at which point
    // the entity falls asleep.
    public static final int EXHAUSTION_SECONDARY_STAT_DRAIN_PER_TICK = 1;
    public static final double EXHAUSTION_DRAIN_STRESS_FACTOR = 1.5;

    // ===== STAFF NEED DECAY MULTIPLIERS =====
    // Adults handle most physiological self-care off-screen: coffee mugs at
    // their desk, quick faculty-lounge runs during planning periods,
    // bathroom trips between bells, snacks in the desk drawer. The
    // simulation does not model any of these explicitly, so staff need
    // decay rates are scaled down from the student baselines to keep
    // teachers functional through a normal school day instead of
    // collapsing into "exhausted and barely functional" by 9 AM.
    //
    // Values are multiplicative against the corresponding NEED_*_DECAY_PER_TICK
    // constants above. Tuned so that a typical teacher (determination ~50)
    // never crosses any need's critical threshold during regular school
    // hours unless something abnormal happens.
    public static final double STAFF_HUNGER_DECAY_MULTIPLIER = 0.40;
    public static final double STAFF_THIRST_DECAY_MULTIPLIER = 0.30;
    public static final double STAFF_BLADDER_DECAY_MULTIPLIER = 0.40;
    public static final double STAFF_ENTERTAINMENT_DECAY_MULTIPLIER = 0.50;
    public static final double STAFF_ENERGY_DECAY_MULTIPLIER = 0.55;

    // ===== STAFF AUTO-REFILLS DURING NATURAL BREAKS =====
    // Staff don't have behavior trees that drive them to eat lunch, hit
    // the restroom, or grab water. To keep parity with what students get
    // through their behavior tree, staff are silently topped up during
    // bell transitions (a sip of coffee, a quick restroom trip, a chat
    // in the hallway) and during the school's lunch windows (lounge
    // lunch, however brief). These per-tick refill amounts are applied
    // on top of decay, so the net effect is a partial recovery rather
    // than a hard cap.
    public static final double STAFF_TRANSITION_HUNGER_REFILL = 0.5;
    public static final double STAFF_TRANSITION_THIRST_REFILL = 1.5;
    public static final double STAFF_TRANSITION_BLADDER_REFILL = 4.0;
    public static final double STAFF_TRANSITION_ENTERTAINMENT_REFILL = 1.5;
    public static final double STAFF_TRANSITION_ENERGY_REFILL = 0.3;

    // During either student lunch period (A or B) staff get the same
    // hunger/thirst/energy refills students get when EATING_LUNCH —
    // teachers eat too, even if we don't simulate them sitting in the
    // lunchroom. Bladder also gets a small bump for the same reason.
    public static final double STAFF_LUNCH_HUNGER_REFILL = 1.5;
    public static final double STAFF_LUNCH_THIRST_REFILL = 1.5;
    public static final double STAFF_LUNCH_BLADDER_REFILL = 1.0;
    public static final double STAFF_LUNCH_ENTERTAINMENT_REFILL = 1.0;
    public static final double STAFF_LUNCH_ENERGY_REFILL = 0.5;

    // Critical-need status messages (edge-triggered: fired once when a need crosses
    // below NEED_CRITICAL_THRESHOLD, re-fires only after recovering above it).
    // The leading "%s " is filled with the entity's first + last name.
    public static final String NEED_HUNGER_CRITICAL_MESSAGE =
            "%s is feeling very hungry!";
    public static final String NEED_THIRST_CRITICAL_MESSAGE =
            "%s is parched.";
    public static final String NEED_BLADDER_CRITICAL_MESSAGE =
            "%s desperately needs the bathroom.";
    public static final String NEED_ENTERTAINMENT_CRITICAL_MESSAGE =
            "%s is bored out of their mind.";
    public static final String NEED_ENERGY_CRITICAL_MESSAGE =
            "%s is exhausted and barely functional.";
    public static final String NEED_FELL_ASLEEP_MESSAGE =
            "%s has run out of steam and fallen asleep.";

    // RADIO STATIONS
    // FM radio stations are procedurally generated per game using the
    // Billboard Hot 100 dataset for song selection. Frequencies follow
    // the U.S. FCC odd-tenths grid (88.1, 88.3, ..., 107.9).
    // With a genre system in place we run a wider dial of 5-8 stations,
    // mixing broad formats with genre-targeted stations.
    public static final int RADIO_MIN_STATIONS = 7;
    public static final int RADIO_MAX_STATIONS = 10;
    public static final double RADIO_FREQ_MIN = 88.1;
    public static final double RADIO_FREQ_MAX = 107.9;
    public static final double RADIO_FREQ_STEP = 0.2;
    // Sim-minutes between automatic song changes per station.
    public static final int RADIO_SONG_MINUTES = 4;
    // Top-N focus window used by TOP_40 selection weighting.
    public static final int RADIO_TOPN_WEIGHTED = 40;
    // Chart weeks back a GENRE_ROTATION station samples to build its
    // genre-filtered candidate pool (~2 years of charts).
    public static final int RADIO_GENRE_WEEKS = 104;
    // Minimum age (in years) for a song to qualify as "oldies". The
    // OLDIES_RANDOM format only samples chart weeks older than
    // (now - this many years), so the format never plays recent hits just
    // because they predate the sim date. At the 2004 start this floors the
    // format at pre-1979 material (classic 60s/70s oldies).
    public static final int RADIO_OLDIES_MIN_AGE_YEARS = 25;
    // No-repeat recency window: a station will not replay a song (matched by
    // title + performer) that it has played within this many of its most
    // recent selections. Songs rotate every RADIO_SONG_MINUTES, so the
    // default of 15 is roughly the last hour of programming.
    public static final int RADIO_NO_REPEAT_WINDOW = 15;
    // Top 40's small, high-rotation library leans on a short window so its
    // most popular hits can legitimately recur several times across a day.
    public static final int RADIO_NO_REPEAT_WINDOW_TOP_40 = 5;
    // Oldies draws on decades of charts, so it keeps a long memory to stay
    // fresh and avoid replaying the same track within a single commute day.
    public static final int RADIO_NO_REPEAT_WINDOW_OLDIES = 60;
    // Commute station-pick weights: car riders strongly avoid oldies stations.
    public static final int RADIO_COMMUTE_STATION_WEIGHT = 10;
    public static final int RADIO_COMMUTE_OLDIES_WEIGHT_CAR = 1;

    // ==================== Commute radio music reactions ====================
    // When a commuting student hears a song, its genre(s) are scored against
    // the student's (blended primary + secondary clique) music taste on the
    // [-1.0, 1.0] weight scale. A score at/above the like threshold is a small
    // mood lift; at/below the dislike threshold is a small mood dip. Dislike is
    // damped by the listener's openness so open-minded students mind less.
    public static final double RADIO_REACTION_LIKE_THRESHOLD = 0.3;
    public static final double RADIO_REACTION_DISLIKE_THRESHOLD = -0.3;
    public static final double RADIO_REACTION_ENTERTAINMENT_BOOST = 5.0;
    public static final double RADIO_REACTION_ENTERTAINMENT_PENALTY = 4.0;
    // A liked song is a small relaxing moment on the way to school.
    public static final double RADIO_REACTION_RELAXATION_RECOVERY = 0.5;
    // Reaction flavor templates live in Resources/Radio/reaction_messages.json.

    // ==================== Personality traits ====================
    // Trait definitions (conflicts, roll weights, branch biases, modifiers)
    // live in Resources/Personality/personality_traits.json. Every student
    // rolls one classroom trait and one social trait; this is the chance of
    // a third trait from either category.
    public static final double PERSONALITY_TRAIT_THIRD_TRAIT_CHANCE = 0.4;
    // Roll-weight multiplier for a trait that synergizes with one the
    // student already holds.
    public static final double PERSONALITY_TRAIT_SYNERGY_MULTIPLIER = 1.5;
    // Floor for a stat-driven roll weight, so stats make a trait unlikely
    // but never impossible.
    public static final double PERSONALITY_TRAIT_MIN_ROLL_WEIGHT = 0.1;

    private SimConstants() {
    }
}
