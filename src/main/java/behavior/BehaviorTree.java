package behavior;

import behavior.composite.CompositeNode;
import behavior.decorator.DecoratorNode;

/**
 * Represents a complete behavior tree with a root node.
 * Manages the execution of the tree through ticks.
 */
public class BehaviorTree {
    
    private final BehaviorNode root;
    private final String name;
    private BehaviorStatus lastStatus;
    private int tickCount;
    
    /**
     * Creates a behavior tree with a root node.
     *
     * @param name the name of this tree
     * @param root the root node
     */
    public BehaviorTree(String name, BehaviorNode root) {
        this.name = name;
        this.root = root;
        this.lastStatus = null;
        this.tickCount = 0;
    }
    
    /**
     * Creates a behavior tree with just a root node.
     *
     * @param root the root node
     */
    public BehaviorTree(BehaviorNode root) {
        this("BehaviorTree", root);
    }
    
    /**
     * Executes one tick of the behavior tree.
     *
     * @param context the behavior context
     * @return the status after this tick
     */
    public BehaviorStatus tick(BehaviorContext context) {
        if (root == null) {
            return BehaviorStatus.FAILURE;
        }
        
        tickCount++;
        lastStatus = root.tick(context);
        
        // If the tree completed (success or failure), reset for next run
        if (lastStatus != BehaviorStatus.RUNNING) {
            root.reset();
        }
        
        return lastStatus;
    }
    
    /**
     * Resets the entire behavior tree.
     */
    public void reset() {
        if (root != null) {
            root.reset();
        }
        lastStatus = null;
        tickCount = 0;
    }
    
    /**
     * A number that identifies the layout of this tree: which kinds of nodes
     * it has and how they are nested. Two trees built the same way give the
     * same number, so saved progress can be checked against the tree it is
     * about to be put into.
     *
     * @return the layout number
     */
    public int shape() {
        StringBuilder text = new StringBuilder();
        describe(root, text);
        return text.toString().hashCode();
    }

    private static void describe(BehaviorNode node, StringBuilder text) {
        if (node == null) {
            text.append("-");
            return;
        }
        text.append(node.getClass().getName()).append(':').append(node.getName());
        if (node instanceof CompositeNode composite) {
            text.append('[');
            for (BehaviorNode child : composite.getChildren()) {
                describe(child, text);
                text.append(',');
            }
            text.append(']');
        } else if (node instanceof DecoratorNode decorator) {
            text.append('(');
            describe(decorator.getChild(), text);
            text.append(')');
        }
    }

    /**
     * Restores the bookkeeping kept by the tree itself (not its nodes) from
     * a save.
     *
     * @param lastStatus the status of the last tick, or null if never ticked
     * @param tickCount  the number of ticks executed so far
     */
    void restoreCounters(BehaviorStatus lastStatus, int tickCount) {
        this.lastStatus = lastStatus;
        this.tickCount = tickCount;
    }

    /**
     * Gets the root node of this tree.
     *
     * @return the root node
     */
    public BehaviorNode getRoot() {
        return root;
    }
    
    /**
     * Gets the name of this tree.
     *
     * @return the tree name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Gets the status from the last tick.
     *
     * @return the last status, or null if never ticked
     */
    public BehaviorStatus getLastStatus() {
        return lastStatus;
    }
    
    /**
     * Gets the total number of ticks executed.
     *
     * @return the tick count
     */
    public int getTickCount() {
        return tickCount;
    }
    
    @Override
    public String toString() {
        return name + " [root=" + (root != null ? root.getName() : "null") + 
               ", lastStatus=" + lastStatus + ", ticks=" + tickCount + "]";
    }
}
