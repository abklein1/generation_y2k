package behavior;

import entity.OrientationDisclosure;
import entity.RomanticStatus;
import entity.SexualOrientation;
import entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utility.GameRandom;
import utility.SocialLinkConnector;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for the social personality traits that change who a student
 * approaches: Outgoing, Amorous, and Loyal.
 */
@DisplayName("Target selection personality traits")
class TargetSelectorTraitTest {

    private static final int PICKS = 4000;

    private SocialLinkConnector connector;
    private int nextId;

    @BeforeEach
    void setUp() {
        GameRandom.reset();
        GameRandom.initialize(20261118L);
        connector = new SocialLinkConnector();
        nextId = 0;
    }

    @Test
    @DisplayName("Outgoing picks unknown peers at roughly the configured rate")
    void outgoingApproachesStrangers() {
        Student focal = student("Male");
        Student friendA = student("Male");
        Student friendB = student("Female");
        Student strangerA = student("Male");
        Student strangerB = student("Female");
        Student strangerC = student("Male");
        connector.modifySocialScore(focal, friendA, 50);
        connector.modifySocialScore(focal, friendB, 50);
        List<Student> candidates = List.of(friendA, friendB, strangerA, strangerB, strangerC);
        Set<Student> strangers = Set.of(strangerA, strangerB, strangerC);

        assertEquals(0.0, share(focal, candidates, strangers),
                "Without the trait, friends in reach always win");

        focal.studentStatistics.setPersonalityTraits(List.of("outgoing"));
        double strangerShare = share(focal, candidates, strangers);
        assertEquals(0.4, strangerShare, 0.04,
                "Outgoing should approach strangers about 40% of the time; was " + strangerShare);
    }

    @Test
    @DisplayName("Amorous seeks out a crush who is in reach")
    void amorousPrefersCrushInReach() {
        Student focal = student("Male");
        Student crush = student("Female");
        Student bestFriend = student("Male");
        Student stranger = student("Female");
        connector.modifySocialScore(focal, crush, 40);
        connector.setRomanticStatus(focal, crush, RomanticStatus.CRUSH);
        connector.modifySocialScore(focal, bestFriend, 80);
        List<Student> candidates = List.of(crush, bestFriend, stranger);

        double baseline = share(focal, candidates, Set.of(crush));
        assertEquals(40.0 / 120.0, baseline, 0.04,
                "Without the trait the crush is just one liked contact; was " + baseline);

        focal.studentStatistics.setPersonalityTraits(List.of("amorous"));
        double amorous = share(focal, candidates, Set.of(crush));
        // 75% straight to the crush; the rest is a weighted pick in which
        // the crush (attracted-to, 40 x 2) ties the best friend (80).
        assertEquals(0.75 + 0.25 * 0.5, amorous, 0.04,
                "Amorous should mostly pick the crush; was " + amorous);
    }

    @Test
    @DisplayName("Amorous otherwise favors the gender the student is attracted to")
    void amorousFavorsAttractedGender() {
        Student focal = student("Male");
        Student girlA = student("Female");
        Student girlB = student("Female");
        Student boyA = student("Male");
        Student boyB = student("Male");
        List<Student> strangers = List.of(girlA, boyA, girlB, boyB);
        Set<Student> girls = Set.of(girlA, girlB);

        assertEquals(0.5, share(focal, strangers, girls), 0.04,
                "Without the trait strangers are picked evenly");

        focal.studentStatistics.setPersonalityTraits(List.of("amorous"));
        assertEquals(2.0 / 3.0, share(focal, strangers, girls), 0.04,
                "Attracted-to strangers carry double weight");

        // The same weighting applies among people the student already likes.
        for (Student peer : strangers) {
            connector.modifySocialScore(focal, peer, 30);
        }
        assertEquals(2.0 / 3.0, share(focal, strangers, girls), 0.04,
                "Attracted-to friends carry double weight");

        // Attraction follows orientation.
        focal.studentStatistics.setSexualOrientation(SexualOrientation.GAY);
        focal.studentStatistics.setOrientationDisclosure(OrientationDisclosure.OPEN);
        assertEquals(1.0 / 3.0, share(focal, strangers, girls), 0.04,
                "An openly gay student favors the same gender instead");
    }

    @Test
    @DisplayName("Amorous does not act on a hidden same-gender crush")
    void amorousSkipsSecretCrush() {
        Student focal = student("Male");
        focal.studentStatistics.setSexualOrientation(SexualOrientation.GAY);
        focal.studentStatistics.setOrientationDisclosure(OrientationDisclosure.CLOSETED);
        focal.studentStatistics.setPersonalityTraits(List.of("amorous"));
        Student secretCrush = student("Male");
        Student friend = student("Female");
        connector.modifySocialScore(focal, secretCrush, 40);
        connector.setRomanticStatus(focal, secretCrush, RomanticStatus.CRUSH);
        connector.modifySocialScore(focal, friend, 40);

        // Presenting as straight, the female friend carries double weight
        // and the hidden crush gets no special pull.
        double crushShare = share(focal, List.of(secretCrush, friend), Set.of(secretCrush));
        assertEquals(1.0 / 3.0, crushShare, 0.04,
                "A closeted student should not seek out a same-gender crush; was " + crushShare);
    }

    @Test
    @DisplayName("Loyal returns no target when no liked contact is present")
    void loyalDeclinesWithoutLikedContact() {
        Student focal = student("Female");
        Student stranger = student("Female");
        Student disliked = student("Male");
        connector.modifySocialScore(focal, disliked, -40);
        List<Student> candidates = List.of(stranger, disliked);

        assertNotNull(TargetSelector.selectTarget(focal, candidates, connector),
                "Without the trait a stranger is an acceptable target");

        focal.studentStatistics.setPersonalityTraits(List.of("loyal"));
        for (int i = 0; i < 50; i++) {
            assertNull(TargetSelector.selectTarget(focal, candidates, connector));
        }
        assertNull(TargetSelector.selectTarget(focal, List.of(disliked), connector));
    }

    @Test
    @DisplayName("Loyal leans harder toward the closest friend")
    void loyalFavorsClosestFriends() {
        Student focal = student("Female");
        Student closeFriend = student("Female");
        Student casualFriend = student("Male");
        Student stranger = student("Male");
        connector.modifySocialScore(focal, closeFriend, 80);
        connector.modifySocialScore(focal, casualFriend, 20);
        List<Student> candidates = List.of(casualFriend, closeFriend, stranger);

        assertEquals(0.8, share(focal, candidates, Set.of(closeFriend)), 0.04,
                "Without the trait weights are proportional to score");

        focal.studentStatistics.setPersonalityTraits(List.of("loyal"));
        assertEquals(6400.0 / 6800.0, share(focal, candidates, Set.of(closeFriend)), 0.03,
                "Loyal squares the scores, sharpening the preference");
        assertEquals(0.0, share(focal, candidates, Set.of(stranger)));
    }

    @Test
    @DisplayName("A student without traits consumes exactly the random draws they always did")
    void traitlessSelectionKeepsRandomStream() {
        Student focal = student("Male");
        Student friend = student("Female");
        Student otherFriend = student("Male");
        Student stranger = student("Female");
        connector.modifySocialScore(focal, friend, 50);
        connector.modifySocialScore(focal, otherFriend, 30);
        List<Student> candidates = List.of(friend, otherFriend, stranger);

        // One weighted pick among liked contacts is a single nextDouble().
        GameRandom.reset();
        GameRandom.initialize(99L);
        GameRandom.nextDouble();
        int expectedNext = GameRandom.nextInt(1_000_000);

        GameRandom.reset();
        GameRandom.initialize(99L);
        TargetSelector.selectTarget(focal, candidates, connector);
        assertEquals(expectedNext, GameRandom.nextInt(1_000_000));

        // A pick among strangers only is a single nextInt(pool size).
        List<Student> strangers = List.of(stranger, student("Male"), student("Female"));
        GameRandom.reset();
        GameRandom.initialize(99L);
        Student expectedPick = strangers.get(GameRandom.nextInt(strangers.size()));
        int expectedAfter = GameRandom.nextInt(1_000_000);

        GameRandom.reset();
        GameRandom.initialize(99L);
        assertEquals(expectedPick, TargetSelector.selectTarget(focal, strangers, connector));
        assertEquals(expectedAfter, GameRandom.nextInt(1_000_000));
    }

    /**
     * The fraction of picks, over many selections, that land in the given
     * group.
     */
    private double share(Student focal, List<Student> candidates, Set<Student> group) {
        int hits = 0;
        for (int i = 0; i < PICKS; i++) {
            Student pick = TargetSelector.selectTarget(focal, candidates, connector);
            assertTrue(pick == null || candidates.contains(pick));
            if (pick != null && group.contains(pick)) {
                hits++;
            }
        }
        return hits / (double) PICKS;
    }

    private Student student(String gender) {
        int id = nextId++;
        Student student = new Student();
        student.studentName.setFirstName("Student" + id);
        student.studentName.setLastName("Target");
        student.studentStatistics.setGradeLevel("Junior");
        student.studentStatistics.setGender(gender);
        student.studentStatistics.setMainClique("NoLife");
        student.studentStatistics.setNeighborhoodName("Oak Hills");
        return student;
    }
}
