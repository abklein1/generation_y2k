package behavior;

import entity.RomanticStatus;
import entity.Student;
import utility.CliqueLoader;
import utility.GameRandom;
import utility.RomanceAssigner;
import utility.RomanceUpdater;
import utility.SocialLinkConnector;
import utility.personality.PersonalityModifier;

import java.util.ArrayList;
import java.util.List;

import static constants.SimConstants.SOCIAL_LINK_TIER_ACQUAINTANCE_THRESHOLD;
import static constants.SimConstants.SOCIAL_LINK_TIER_DISLIKE_THRESHOLD;

/**
 * Shared utility for selecting a social-interaction target from a pool of
 * candidates.
 *
 * <p>When a {@link SocialLinkConnector} is available, selection is driven by
 * the initiator's <i>outgoing</i> social scores (the directed graph):
 * <ol>
 *   <li><b>Positive known contacts</b> &ndash; candidates the initiator
 *       likes (score at or above the acquaintance threshold), picked with
 *       score-proportional weights so close friends are favoured but a
 *       casual acquaintance can still win</li>
 *   <li><b>Unknown/neutral peers</b> &ndash; fall back to the clique and
 *       neighborhood cascade below</li>
 *   <li><b>Disliked peers</b> &ndash; last resort only</li>
 * </ol>
 * The <i>reciprocal</i> score is deliberately ignored: a student happily
 * seeks out someone who does not particularly like them back, producing the
 * asymmetric interactions described in the README.
 *
 * <p>The initiator's personality traits (see {@link PersonalityProfile})
 * adjust that order when a connector is available:
 * <ul>
 *   <li>a crush or partner in reach may be chosen ahead of everyone
 *       ({@code crushPreferenceChance})</li>
 *   <li>an unknown/neutral peer may be chosen even though liked contacts
 *       are present ({@code strangerApproachChance})</li>
 *   <li>candidates the initiator is attracted to carry extra weight
 *       ({@code attractionTargetWeight}), and the closest friends can be
 *       favoured more sharply ({@code closeFriendWeightExponent})</li>
 *   <li>with no liked contact in reach the initiator may decline to pick
 *       anyone, returning {@code null} ({@code friendsOnly})</li>
 * </ul>
 * A student without traits is unaffected.
 *
 * <p>Without a connector (legacy callers, tests), the original tiered
 * preference cascade is used:
 * <ol>
 *   <li><b>Friends</b> &ndash; students in {@code friendsInSchool}</li>
 *   <li><b>Same clique</b> &ndash; same main clique</li>
 *   <li><b>Aligned cliques</b> &ndash; {@code CliqueLoader.getRelationship} returns {@code "Aligns"}</li>
 *   <li><b>Positive cliques</b> &ndash; relationship {@code "Positive"}</li>
 *   <li><b>Neutral cliques</b> &ndash; relationship {@code "Neutral"}</li>
 *   <li><b>Same neighborhood</b> &ndash; matching {@code neighborhoodName}</li>
 *   <li><b>Negative / Hate</b> &ndash; last resort</li>
 * </ol>
 *
 * <p>Within a cascade tier a random candidate is chosen.
 */
public final class TargetSelector {

    /** Attraction weight of a student whose traits do not favor attraction. */
    private static final double NO_ATTRACTION_WEIGHT = 1.0;

    private TargetSelector() {
    }

    /**
     * Legacy entry point without a social graph. Uses the clique cascade.
     *
     * @param student    the initiating student
     * @param candidates other students available for interaction (self excluded)
     * @return a chosen target, or {@code null} if {@code candidates} is empty
     */
    public static Student selectTarget(Student student, List<Student> candidates) {
        return selectTarget(student, candidates, null);
    }

    /**
     * Selects a target from {@code candidates} relative to {@code student},
     * preferring the initiator's positive outgoing social links when a
     * connector is available.
     *
     * @param student    the initiating student
     * @param candidates other students available for interaction (self excluded)
     * @param connector  the social graph, or {@code null} to use the
     *                   clique cascade only
     * @return a chosen target, or {@code null} if {@code candidates} is empty
     *         or the student only approaches people they like and none is
     *         among the candidates
     */
    public static Student selectTarget(Student student, List<Student> candidates,
                                       SocialLinkConnector connector) {
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        if (connector == null) {
            return cascadeSelect(student, candidates, NO_ATTRACTION_WEIGHT);
        }

        PersonalityProfile profile = PersonalityProfile.of(student);

        // Trait step 1: a crush or partner in reach draws the student first.
        // The roll is only made when it can matter, so students without the
        // trait consume exactly the random draws they always did.
        double crushChance = profile.modifier(PersonalityModifier.CRUSH_PREFERENCE_CHANCE);
        if (crushChance > 0.0) {
            List<Student> romantic = romanticInterestsIn(student, candidates, connector);
            if (!romantic.isEmpty() && GameRandom.nextDouble() < crushChance) {
                return pick(romantic);
            }
        }

        double attractionWeight = profile.modifier(PersonalityModifier.ATTRACTION_TARGET_WEIGHT);
        double closenessExponent = profile.modifier(PersonalityModifier.CLOSE_FRIEND_WEIGHT_EXPONENT);
        boolean friendsOnly = profile.flag(PersonalityModifier.FRIENDS_ONLY);

        List<Student> liked = new ArrayList<>();
        List<Double> likedWeights = new ArrayList<>();
        List<Student> neutral = new ArrayList<>();
        for (Student candidate : candidates) {
            double score = connector.getSocialScore(student, candidate);
            if (score >= SOCIAL_LINK_TIER_ACQUAINTANCE_THRESHOLD) {
                liked.add(candidate);
                likedWeights.add(likedWeight(student, candidate, score,
                        closenessExponent, attractionWeight));
            } else if (score > SOCIAL_LINK_TIER_DISLIKE_THRESHOLD) {
                neutral.add(candidate);
            }
        }

        // Trait step 2: sometimes walk past the friends to someone unknown.
        double strangerChance = profile.modifier(PersonalityModifier.STRANGER_APPROACH_CHANCE);
        if (strangerChance > 0.0 && !friendsOnly && !liked.isEmpty() && !neutral.isEmpty()
                && GameRandom.nextDouble() < strangerChance) {
            return cascadeSelect(student, neutral, attractionWeight);
        }

        // Tier 1: someone the initiator actively likes, weighted by how much
        if (!liked.isEmpty()) {
            return weightedPick(liked, likedWeights);
        }

        // Trait step 4: with nobody they like in reach, they do not initiate.
        if (friendsOnly) {
            return null;
        }

        // Tier 2: unknown/neutral peers via the clique & neighborhood cascade
        if (!neutral.isEmpty()) {
            return cascadeSelect(student, neutral, attractionWeight);
        }

        // Tier 3: only disliked peers remain -- last resort
        return pick(student, candidates, attractionWeight);
    }

    /**
     * Candidates the student holds a romantic perception of (crush, fling,
     * or steady). Same-gender crushes held by a closeted student are left
     * out: those feelings are hidden and never acted on.
     */
    private static List<Student> romanticInterestsIn(Student student, List<Student> candidates,
                                                     SocialLinkConnector connector) {
        List<Student> result = new ArrayList<>();
        for (Student candidate : candidates) {
            if (connector.getRomanticStatus(student, candidate) != RomanticStatus.NONE
                    && !RomanceUpdater.isSecretCrush(student, candidate)) {
                result.add(candidate);
            }
        }
        return result;
    }

    /**
     * The weight of a liked candidate: the social score, sharpened toward
     * the closest friends by the exponent and multiplied for candidates
     * the student is attracted to. With an exponent and attraction weight
     * of 1 this is the plain social score.
     */
    private static double likedWeight(Student student, Student candidate, double score,
                                      double closenessExponent, double attractionWeight) {
        double weight = closenessExponent == 1.0 ? score : Math.pow(score, closenessExponent);
        return weight * attractionFactor(student, candidate, attractionWeight);
    }

    private static double attractionFactor(Student student, Student candidate,
                                           double attractionWeight) {
        if (attractionWeight == NO_ATTRACTION_WEIGHT) {
            return 1.0;
        }
        return RomanceAssigner.attractedTo(student, candidate) ? attractionWeight : 1.0;
    }

    /**
     * The clique/neighborhood preference cascade (see class docs).
     */
    private static Student cascadeSelect(Student student, List<Student> candidates,
                                         double attractionWeight) {
        ArrayList<Student> friends = student.studentStatistics.getFriendsInSchool();
        String myClique = student.studentStatistics.getMainClique();
        String myNeighborhood = student.studentStatistics.getNeighborhoodName();

        // Tier 1: friends present in the candidate pool
        List<Student> tier = filterFriends(friends, candidates);
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 2: same clique
        tier = filterByClique(myClique, candidates, null);
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 3: aligned cliques
        tier = filterByRelationship(myClique, candidates, "Aligns");
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 4: positive cliques
        tier = filterByRelationship(myClique, candidates, "Positive");
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 5: neutral cliques
        tier = filterByRelationship(myClique, candidates, "Neutral");
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 6: same neighborhood
        tier = filterByNeighborhood(myNeighborhood, candidates);
        if (!tier.isEmpty()) {
            return pick(student, tier, attractionWeight);
        }

        // Tier 7: negative / hate (last resort -- anyone remaining)
        return pick(student, candidates, attractionWeight);
    }

    private static List<Student> filterFriends(List<Student> friends, List<Student> candidates) {
        List<Student> result = new ArrayList<>();
        for (Student c : candidates) {
            if (friends.contains(c)) {
                result.add(c);
            }
        }
        return result;
    }

    private static List<Student> filterByClique(String myClique, List<Student> candidates,
                                                 @SuppressWarnings("unused") Void ignored) {
        if (myClique == null) {
            return List.of();
        }
        List<Student> result = new ArrayList<>();
        for (Student c : candidates) {
            if (myClique.equals(c.studentStatistics.getMainClique())) {
                result.add(c);
            }
        }
        return result;
    }

    private static List<Student> filterByRelationship(String myClique, List<Student> candidates,
                                                       String relationship) {
        if (myClique == null) {
            return List.of();
        }
        List<Student> result = new ArrayList<>();
        for (Student c : candidates) {
            String theirClique = c.studentStatistics.getMainClique();
            if (theirClique != null && !theirClique.equals(myClique)
                    && relationship.equals(CliqueLoader.getRelationship(myClique, theirClique))) {
                result.add(c);
            }
        }
        return result;
    }

    private static List<Student> filterByNeighborhood(String myNeighborhood, List<Student> candidates) {
        if (myNeighborhood == null) {
            return List.of();
        }
        List<Student> result = new ArrayList<>();
        for (Student c : candidates) {
            if (myNeighborhood.equals(c.studentStatistics.getNeighborhoodName())) {
                result.add(c);
            }
        }
        return result;
    }

    private static Student pick(List<Student> pool) {
        return pool.get(GameRandom.nextInt(pool.size()));
    }

    /**
     * Picks from a pool of otherwise equal candidates. The pick is uniform
     * unless the student's traits weight candidates they are attracted to.
     */
    private static Student pick(Student student, List<Student> pool, double attractionWeight) {
        if (attractionWeight == NO_ATTRACTION_WEIGHT) {
            return pick(pool);
        }
        List<Double> weights = new ArrayList<>(pool.size());
        for (Student candidate : pool) {
            weights.add(attractionFactor(student, candidate, attractionWeight));
        }
        return weightedPick(pool, weights);
    }

    /**
     * Weighted random pick where each candidate's chance is proportional to
     * its (positive) weight.
     */
    private static Student weightedPick(List<Student> pool, List<Double> weights) {
        double total = 0;
        for (double w : weights) {
            total += w;
        }
        double roll = GameRandom.nextDouble() * total;
        double cumulative = 0;
        for (int i = 0; i < pool.size(); i++) {
            cumulative += weights.get(i);
            if (roll < cumulative) {
                return pool.get(i);
            }
        }
        return pool.get(pool.size() - 1);
    }
}
