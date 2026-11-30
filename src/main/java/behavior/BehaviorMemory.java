package behavior;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * What one person's behavior tree remembers between ticks, in a form that
 * can go into a save file: how far each node has got (an action that takes
 * several ticks, the order a random choice was shuffled into) and the
 * variables in the person's {@link BehaviorContext} (a teacher's grading
 * session, the last activity that was logged, ...).
 *
 * <p>The trees themselves are not saved. They are built again on load from
 * the person's traits, which gives the same tree, and this memory is then
 * put back into it. Without it a loaded game makes different decisions from
 * the game that was saved.</p>
 */
public final class BehaviorMemory implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int shape;
    private final int[] progress;
    private final BehaviorStatus lastStatus;
    private final int tickCount;
    /** Null when the person had no context yet (their tree has never been ticked). */
    private final HashMap<String, Object> variables;

    private BehaviorMemory(int shape, int[] progress, BehaviorStatus lastStatus,
            int tickCount, HashMap<String, Object> variables) {
        this.shape = shape;
        this.progress = progress;
        this.lastStatus = lastStatus;
        this.tickCount = tickCount;
        this.variables = variables;
    }

    /**
     * Records the current memory of a tree and its context.
     *
     * @param tree    the person's behavior tree
     * @param context the person's context, or null if they have none yet
     * @return the memory to save
     */
    public static BehaviorMemory capture(BehaviorTree tree, BehaviorContext context) {
        List<Integer> values = new ArrayList<>();
        if (tree.getRoot() != null) {
            tree.getRoot().saveProgress(values);
        }
        int[] progress = new int[values.size()];
        for (int i = 0; i < progress.length; i++) {
            progress[i] = values.get(i);
        }
        return new BehaviorMemory(tree.shape(), progress, tree.getLastStatus(),
                tree.getTickCount(), context != null ? context.copyVariables() : null);
    }

    /**
     * Puts the saved node progress back into a tree.
     *
     * @param tree a freshly built tree for the same person
     * @return false if the tree is laid out differently from the one that
     *         was saved (the game's trees changed since); the tree is then
     *         left as built and simply starts over
     */
    public boolean restoreInto(BehaviorTree tree) {
        if (tree.getRoot() == null || tree.shape() != shape) {
            return false;
        }
        List<Integer> values = new ArrayList<>(progress.length);
        for (int value : progress) {
            values.add(value);
        }
        Iterator<Integer> in = values.iterator();
        try {
            tree.getRoot().restoreProgress(in);
        } catch (RuntimeException e) {
            // Same layout but the values do not fit it: start the tree over.
            tree.reset();
            return false;
        }
        if (in.hasNext()) {
            tree.reset();
            return false;
        }
        tree.restoreCounters(lastStatus, tickCount);
        return true;
    }

    /**
     * @return true if the person had a context when the game was saved
     */
    public boolean hasContext() {
        return variables != null;
    }

    /**
     * Puts the saved variables back into a context.
     *
     * @param context the context to fill
     */
    public void restoreInto(BehaviorContext context) {
        context.restoreVariables(variables);
    }
}
