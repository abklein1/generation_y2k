package behavior.leaf.student;

import behavior.BehaviorContext;
import behavior.StudentBehaviorTreeBuilder;
import behavior.leaf.ConditionNode;
import entity.EntityState;
import entity.Student;

/**
 * Condition that checks whether anyone at all is in reach: another student
 * in the same room, or a co-traveler during transit.
 *
 * <p>This is the social gate for students whose traits let them approach
 * people they do not know. {@link HasFriendNearbyCondition} mostly passes
 * on campus because the student already has friends at school, so a
 * friendless student rarely gets past it; this one only asks whether
 * there is somebody to talk to.</p>
 */
public class HasPeerNearbyCondition extends ConditionNode {

    public HasPeerNearbyCondition() {
        super("HasPeerNearby");
    }

    @Override
    public boolean check(BehaviorContext context) {
        Student student = context.getStudent();
        if (student == null) {
            return false;
        }
        EntityState state = student.getEntityState();
        if (state == null) {
            return false;
        }
        return !StudentBehaviorTreeBuilder.collectCoLocatedPeers(student, state).isEmpty();
    }
}
