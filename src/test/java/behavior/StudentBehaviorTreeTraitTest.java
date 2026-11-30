package behavior;

import behavior.composite.CompositeNode;
import entity.ActivityType;
import entity.EntityState;
import entity.Rooms.Classroom;
import entity.Rooms.Hallway;
import entity.Rooms.Room;
import entity.Student;
import entity.Time;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import simulation.InteractionManager;
import utility.GameRandom;
import utility.SocialLinkConnector;
import utility.personality.PersonalityBranch;
import utility.personality.PersonalityModifier;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests that personality traits change which behavior tree branches a
 * student has, the order they are tried in, and the thresholds and
 * actions inside them, while a student without traits keeps the tree
 * every student had before traits existed.
 */
@DisplayName("Student behavior tree personality traits")
class StudentBehaviorTreeTraitTest {

    private static final int TICKS = 200;

    @Test
    @DisplayName("A student without traits gets the baseline tree")
    void traitlessStudentMatchesBaselineTree() {
        World world = new World(new Classroom());
        BehaviorNode root = StudentBehaviorTreeBuilder.buildTree(world.focal).getRoot();

        assertEquals(List.of("HandleUrgentNeeds", "ClassBehavior", "OutOfClassBehavior", "Idle"),
                childNames(root));
        assertEquals(List.of("TakeAssessment", "AcademicPressure", "EngagedBehavior",
                        "DistractedBehavior", "BoredBehavior", "PayAttention"),
                childNames(find(root, "ClassActivities")));
        assertEquals(List.of("HasFriendNearby", "SocialChoice"),
                childNames(find(root, "DistractedBehavior")));
        assertEquals(List.of("PassNote", "Whisper", "Talk", "Text"),
                childNames(find(root, "SocialChoice")));
        assertEquals(List.of("JealousDrama", "OutOfClassSocialize", "HangOutAtLocker",
                        "OutOfClassDaydream", "StandAround"),
                childNames(find(root, "OutOfClassActivities")));
        assertEquals(List.of("HasFriendNearby", "OutOfClassSocialChoice"),
                childNames(find(root, "OutOfClassSocialize")));
        assertEquals(List.of("Talk", "Text"), childNames(find(root, "OutOfClassSocialChoice")));
    }

    @Test
    @DisplayName("Trait biases reorder, add, and drop branches")
    void traitsReorderBranches() {
        assertEquals(List.of(PersonalityBranch.CLASS_ENGAGED, PersonalityBranch.CLASS_DISTRACTED,
                        PersonalityBranch.CLASS_BORED),
                inClass());
        assertEquals(List.of(PersonalityBranch.CLASS_STUDIOUS, PersonalityBranch.CLASS_ENGAGED,
                        PersonalityBranch.CLASS_DISTRACTED, PersonalityBranch.CLASS_BORED),
                inClass("studious"));
        assertEquals(List.of(PersonalityBranch.CLASS_SOCIAL, PersonalityBranch.CLASS_DISTRACTED,
                        PersonalityBranch.CLASS_ENGAGED, PersonalityBranch.CLASS_BORED),
                inClass("chatty"));
        assertEquals(List.of(PersonalityBranch.CLASS_BORED, PersonalityBranch.CLASS_DISTRACTED,
                        PersonalityBranch.CLASS_ENGAGED),
                inClass("daydreamer"));
        assertEquals(PersonalityBranch.CLASS_JEALOUSY, inClass("dramatic").get(0),
                "Dramatic students act on jealousy before anything else in class");
        assertEquals(PersonalityBranch.CLASS_JEALOUSY, inClass("studious", "dramatic").get(0),
                "Even a Studious student puts the drama first");
        assertEquals(List.of(PersonalityBranch.CLASS_ENGAGED, PersonalityBranch.CLASS_SOCIAL,
                        PersonalityBranch.CLASS_DISTRACTED, PersonalityBranch.CLASS_BORED),
                inClass("chatty", "rule_follower"),
                "A Chatty Rule-Follower engages first and chats only when they cannot");
        assertEquals(List.of(PersonalityBranch.CLASS_ENGAGED, PersonalityBranch.CLASS_BORED,
                        PersonalityBranch.CLASS_DISTRACTED),
                inClass("restless"));
        // Together Studious and Rule-Follower push misbehavior out of the tree.
        assertEquals(List.of(PersonalityBranch.CLASS_STUDIOUS, PersonalityBranch.CLASS_ENGAGED,
                        PersonalityBranch.CLASS_BORED),
                inClass("studious", "rule_follower"));

        assertEquals(List.of(PersonalityBranch.FREE_JEALOUSY, PersonalityBranch.FREE_SOCIALIZE,
                        PersonalityBranch.FREE_LOCKER, PersonalityBranch.FREE_DAYDREAM),
                freeTime());
        assertEquals(List.of(PersonalityBranch.FREE_JEALOUSY, PersonalityBranch.FREE_LOCKER,
                        PersonalityBranch.FREE_SOCIALIZE, PersonalityBranch.FREE_DAYDREAM),
                freeTime("shy"));
        assertEquals(List.of(PersonalityBranch.FREE_JEALOUSY, PersonalityBranch.FREE_SOCIALIZE,
                        PersonalityBranch.FREE_DAYDREAM, PersonalityBranch.FREE_LOCKER),
                freeTime("daydreamer"));
    }

    @Test
    @DisplayName("Modifiers combine across traits and default when unset")
    void modifiersCombine() {
        PersonalityProfile none = PersonalityProfile.of(List.<String>of());
        assertTrue(none.isEmpty());
        assertEquals(0.0, none.modifier(PersonalityModifier.DETERMINATION_THRESHOLD));
        assertEquals(1.0, none.modifier(PersonalityModifier.ATTRACTION_TARGET_WEIGHT));
        assertEquals(1.0, none.modifier(PersonalityModifier.CLOSE_FRIEND_WEIGHT_EXPONENT));
        assertFalse(none.flag(PersonalityModifier.QUIET_IN_CLASS));

        PersonalityProfile diligent = PersonalityProfile.of(List.of("studious", "rule_follower"));
        assertEquals(-25.0, diligent.modifier(PersonalityModifier.DETERMINATION_THRESHOLD),
                "Threshold deltas add up");
        assertTrue(diligent.hasTrait("studious"));
        assertFalse(diligent.hasTrait("shy"));

        PersonalityProfile stale = PersonalityProfile.of(List.of("removed_trait", "shy"));
        assertFalse(stale.hasTrait("removed_trait"), "Undefined trait IDs are ignored");
        assertTrue(stale.flag(PersonalityModifier.QUIET_IN_CLASS));
        assertEquals(1, stale.getTraits().size());
    }

    @Test
    @DisplayName("With a friend nearby, a Studious student works while a Chatty student socializes")
    void studiousWorksWhileChattySocializes() {
        // Determination 70 would keep a trait-less student paying attention;
        // 45 would leave one socializing. The traits flip both.
        World chattyWorld = new World(new Classroom());
        chattyWorld.focal.studentStatistics.setDetermination(70);
        chattyWorld.focal.studentStatistics.setPersonalityTraits(List.of("chatty"));
        Set<ActivityType> chatty = chattyWorld.runFocal(TICKS);
        assertTrue(EnumSet.of(ActivityType.TALKING, ActivityType.PASSING_NOTE).containsAll(chatty),
                "A Chatty student should socialize in class; did " + chatty);
        assertTrue(chatty.contains(ActivityType.TALKING));

        World baselineDriven = new World(new Classroom());
        baselineDriven.focal.studentStatistics.setDetermination(70);
        assertEquals(EnumSet.of(ActivityType.ATTENDING_CLASS), baselineDriven.runFocal(TICKS));

        World studiousWorld = new World(new Classroom());
        studiousWorld.focal.studentStatistics.setDetermination(45);
        studiousWorld.focal.studentStatistics.setPersonalityTraits(List.of("studious"));
        Set<ActivityType> studious = studiousWorld.runFocal(TICKS);
        assertTrue(EnumSet.of(ActivityType.TAKING_NOTES, ActivityType.ATTENDING_CLASS)
                        .containsAll(studious),
                "A Studious student should take notes or pay attention; did " + studious);
        assertTrue(studious.contains(ActivityType.TAKING_NOTES));

        World baselineUnfocused = new World(new Classroom());
        baselineUnfocused.focal.studentStatistics.setDetermination(45);
        Set<ActivityType> unfocused = baselineUnfocused.runFocal(TICKS);
        assertFalse(unfocused.contains(ActivityType.TAKING_NOTES));
        assertTrue(unfocused.contains(ActivityType.TALKING)
                || unfocused.contains(ActivityType.PASSING_NOTE));
    }

    @Test
    @DisplayName("A Shy student never talks aloud in class but still passes notes")
    void shyStudentNeverTalksInClass() {
        World shyWorld = new World(new Classroom());
        shyWorld.focal.studentStatistics.setDetermination(20);
        shyWorld.focal.studentStatistics.setPersonalityTraits(List.of("shy"));
        BehaviorNode root = StudentBehaviorTreeBuilder.buildTree(shyWorld.focal).getRoot();
        assertEquals(List.of("PassNote", "Whisper", "Text"), childNames(find(root, "SocialChoice")));

        Set<ActivityType> shy = shyWorld.runFocal(TICKS);
        assertFalse(shy.contains(ActivityType.TALKING), "Shy students stay quiet; did " + shy);
        assertTrue(shy.contains(ActivityType.PASSING_NOTE));

        World baseline = new World(new Classroom());
        baseline.focal.studentStatistics.setDetermination(20);
        assertTrue(baseline.runFocal(TICKS).contains(ActivityType.TALKING),
                "The same student without the trait does talk in class");
    }

    @Test
    @DisplayName("Traits shift the determination and boredom thresholds")
    void traitsShiftThresholds() {
        // Rule-Follower engages 15 points sooner than the baseline 60.
        assertEquals(EnumSet.of(ActivityType.ATTENDING_CLASS),
                inClassActivities(45, 100.0, "rule_follower"));
        assertFalse(inClassActivities(45, 100.0).contains(ActivityType.ATTENDING_CLASS));

        // Slacker needs 20 points more.
        assertFalse(inClassActivities(75, 100.0, "slacker").contains(ActivityType.ATTENDING_CLASS));
        assertEquals(EnumSet.of(ActivityType.ATTENDING_CLASS),
                inClassActivities(80, 100.0, "slacker"));
        assertEquals(EnumSet.of(ActivityType.ATTENDING_CLASS), inClassActivities(75, 100.0));

        // Restless is bored at an entertainment level others shrug off.
        World restless = new World(new Classroom());
        restless.focal.studentStatistics.setDetermination(20);
        restless.focal.studentStatistics.setPersonalityTraits(List.of("restless"));
        restless.focal.getEntityState().setEntertainment(60.0);
        assertEquals(ActivityType.DAYDREAMING, restless.tickFocalOnce());

        World baseline = new World(new Classroom());
        baseline.focal.studentStatistics.setDetermination(20);
        baseline.focal.getEntityState().setEntertainment(60.0);
        assertFalse(baseline.tickFocalOnce() == ActivityType.DAYDREAMING);
    }

    @Test
    @DisplayName("An Outgoing student with no friends still socializes in a hallway with peers")
    void outgoingStudentSocializesWithoutFriends() {
        World outgoing = new World(new Hallway());
        outgoing.removeFriendship();
        outgoing.focal.studentStatistics.setPersonalityTraits(List.of("outgoing"));
        BehaviorNode root = StudentBehaviorTreeBuilder.buildTree(outgoing.focal).getRoot();
        assertEquals(List.of("HasPeerNearby", "OutOfClassSocialChoice"),
                childNames(find(root, "OutOfClassSocialize")));
        assertEquals(ActivityType.TALKING, outgoing.tickFocalOnce());

        World baseline = new World(new Hallway());
        baseline.removeFriendship();
        assertEquals(ActivityType.AT_LOCKER, baseline.tickFocalOnce(),
                "Without the trait a friendless student does not approach anyone");
    }

    @Test
    @DisplayName("A Loyal student with no liked contact in reach does not initiate")
    void loyalStudentFallsThroughWithoutLikedContact() {
        World loyal = new World(new Hallway());
        loyal.moveFriendAway();
        loyal.focal.studentStatistics.setPersonalityTraits(List.of("loyal"));
        assertEquals(EnumSet.of(ActivityType.AT_LOCKER), loyal.runFocal(50));

        World loyalWithFriend = new World(new Hallway());
        loyalWithFriend.focal.studentStatistics.setPersonalityTraits(List.of("loyal"));
        assertEquals(EnumSet.of(ActivityType.TALKING), loyalWithFriend.runFocal(50));
        assertEquals(loyalWithFriend.friend,
                loyalWithFriend.context.getVariable("interaction_target"));

        World baseline = new World(new Hallway());
        baseline.moveFriendAway();
        assertEquals(EnumSet.of(ActivityType.TALKING), baseline.runFocal(50),
                "Without the trait the student talks to whoever is there");
    }

    @Test
    @DisplayName("A Shy student keeps to their locker between classes")
    void shyStudentPrefersLockerBetweenClasses() {
        World shy = new World(new Hallway());
        shy.focal.studentStatistics.setPersonalityTraits(List.of("shy"));
        assertEquals(EnumSet.of(ActivityType.AT_LOCKER), shy.runFocal(50));
    }

    private static List<PersonalityBranch> inClass(String... traitIds) {
        return PersonalityProfile.of(List.of(traitIds))
                .orderedBranches(PersonalityBranch.Scope.IN_CLASS);
    }

    private static List<PersonalityBranch> freeTime(String... traitIds) {
        return PersonalityProfile.of(List.of(traitIds))
                .orderedBranches(PersonalityBranch.Scope.FREE_TIME);
    }

    private static Set<ActivityType> inClassActivities(int determination, double entertainment,
                                                       String... traitIds) {
        World world = new World(new Classroom());
        world.focal.studentStatistics.setDetermination(determination);
        world.focal.studentStatistics.setPersonalityTraits(List.of(traitIds));
        world.focal.getEntityState().setEntertainment(entertainment);
        Set<ActivityType> seen = EnumSet.noneOf(ActivityType.class);
        // Entertainment is topped back up so only determination is in play.
        for (int i = 0; i < 40; i++) {
            seen.add(world.tickFocalOnce());
            world.focal.getEntityState().setEntertainment(entertainment);
        }
        return seen;
    }

    private static List<String> childNames(BehaviorNode node) {
        assertNotNull(node, "Expected node was not found in the tree");
        List<String> names = new ArrayList<>();
        for (BehaviorNode child : ((CompositeNode) node).getChildren()) {
            names.add(child.getName());
        }
        return names;
    }

    private static BehaviorNode find(BehaviorNode node, String name) {
        if (name.equals(node.getName())) {
            return node;
        }
        if (node instanceof CompositeNode composite) {
            for (BehaviorNode child : composite.getChildren()) {
                BehaviorNode found = find(child, name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * A room holding the focal student, one friend they like, and two
     * strangers, wired to a social graph and an interaction manager.
     */
    private static final class World {
        final Room room;
        final Student focal = namedStudent(0);
        final Student friend = namedStudent(1);
        final Student strangerA = namedStudent(2);
        final Student strangerB = namedStudent(3);
        final SocialLinkConnector connector = new SocialLinkConnector();
        final InteractionManager manager = new InteractionManager();
        final Time time = new Time();
        BehaviorContext context;
        private BehaviorTree tree;

        World(Room room) {
            GameRandom.reset();
            GameRandom.initialize(8675309L);
            this.room = room;
            HashMap<Integer, Student> students = new HashMap<>();
            int id = 0;
            for (Student student : List.of(focal, friend, strangerA, strangerB)) {
                students.put(id++, student);
                room.getStudents().add(student);
                EntityState state = student.getEntityState();
                state.setCurrentRoom(room);
                state.setExpectedRoom(room);
                student.setBehaviorContext(new BehaviorContext());
            }
            connector.restoreFromSnapshot(students, null);
            connector.modifySocialScore(focal, friend, 50);
            manager.setSocialLinkConnector(connector);
            time.stepForwardMinutes(81);
        }

        /** Leaves the focal student with no friends at school at all. */
        void removeFriendship() {
            connector.modifySocialScore(focal, friend, -50);
            assertTrue(focal.studentStatistics.getFriendsInSchool().isEmpty());
        }

        /** Keeps the friendship but takes the friend out of the room. */
        void moveFriendAway() {
            room.getStudents().remove(friend);
            friend.getEntityState().setCurrentRoom(null);
            friend.getEntityState().setExpectedRoom(null);
        }

        ActivityType tickFocalOnce() {
            if (tree == null) {
                tree = StudentBehaviorTreeBuilder.buildTree(focal);
                context = new BehaviorContext(focal, time, null);
                context.setInteractionManager(manager);
                focal.setBehaviorContext(context);
            }
            manager.clearTick();
            tree.tick(context);
            return focal.getEntityState().getCurrentActivity();
        }

        Set<ActivityType> runFocal(int ticks) {
            Set<ActivityType> seen = EnumSet.noneOf(ActivityType.class);
            for (int i = 0; i < ticks; i++) {
                seen.add(tickFocalOnce());
            }
            return seen;
        }

        private static Student namedStudent(int id) {
            Student student = new Student();
            student.studentName.setFirstName("Student" + id);
            student.studentName.setLastName("Trait");
            student.studentStatistics.setGradeLevel("Junior");
            student.studentStatistics.setGender(id % 2 == 0 ? "Male" : "Female");
            student.studentStatistics.setIntelligence(100);
            student.studentStatistics.setDetermination(50);
            student.studentStatistics.setCharisma(50);
            student.studentStatistics.setPerception(50);
            student.studentStatistics.setEmpathy(60);
            student.studentStatistics.setResponsibility(60);
            student.studentStatistics.setMainClique("NoLife");
            student.studentStatistics.setNeighborhoodName("Oak Hills");
            return student;
        }
    }
}
