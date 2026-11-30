package behavior;

import behavior.composite.RandomSelector;
import behavior.composite.Selector;
import behavior.composite.Sequence;
import behavior.decorator.Repeater;
import behavior.leaf.ActionNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import utility.GameRandom;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("BehaviorMemory")
class BehaviorMemoryTest {

    /** A three-tick action that writes its name to a log every tick it runs. */
    private static final class Step extends ActionNode {
        private final List<String> log;

        Step(String name, int durationTicks, List<String> log) {
            super(name, durationTicks);
            this.log = log;
        }

        @Override
        public BehaviorStatus execute(BehaviorContext context) {
            log.add(getName());
            return ticksElapsed + 1 >= durationTicks ? BehaviorStatus.SUCCESS : BehaviorStatus.RUNNING;
        }
    }

    /** One quick step, then a randomly ordered choice of slow steps, done twice. */
    private static BehaviorTree buildTree(List<String> log) {
        RandomSelector choice = new RandomSelector("Choice");
        choice.addChild(new Step("a", 3, log));
        choice.addChild(new Step("b", 3, log));
        choice.addChild(new Step("c", 3, log));
        choice.addChild(new Step("d", 3, log));

        Sequence root = new Sequence("Root");
        root.addChild(new Step("first", 1, log));
        root.addChild(new Repeater("Twice", choice, 2, true));
        return new BehaviorTree("test tree", root);
    }

    @BeforeEach
    void seedRandom() {
        GameRandom.reset();
        GameRandom.initialize(20040823L);
    }

    @Test
    @DisplayName("A rebuilt tree given the saved memory carries on like the original")
    void testRestoredTreeContinuesLikeTheOriginal() throws Exception {
        List<String> originalLog = new ArrayList<>();
        BehaviorTree original = buildTree(originalLog);
        BehaviorContext context = new BehaviorContext();
        context.setVariable("grading_ticks_remaining", 4);

        // Two ticks in: the quick step is done, the choice has been shuffled
        // and its first pick is one tick into a three-tick action.
        original.tick(context);
        assertEquals(BehaviorStatus.RUNNING, original.tick(context));
        BehaviorMemory memory = throughSaveFile(BehaviorMemory.capture(original, context));
        GameRandom.RandomState randomAtSave = GameRandom.captureState();

        originalLog.clear();
        List<BehaviorStatus> originalStatuses = tick(original, context, 6);

        List<String> restoredLog = new ArrayList<>();
        BehaviorTree restored = buildTree(restoredLog);
        assertTrue(memory.restoreInto(restored), "The memory should fit a tree built the same way");
        assertEquals(2, restored.getTickCount());
        assertEquals(BehaviorStatus.RUNNING, restored.getLastStatus());
        BehaviorContext restoredContext = new BehaviorContext();
        assertTrue(memory.hasContext());
        memory.restoreInto(restoredContext);
        assertEquals(4, restoredContext.getIntVariable("grading_ticks_remaining", 0));

        GameRandom.restoreState(randomAtSave);
        List<BehaviorStatus> restoredStatuses = tick(restored, restoredContext, 6);

        assertEquals(originalStatuses, restoredStatuses);
        assertEquals(originalLog, restoredLog,
                "The restored tree should finish the action it was in and make the same choices after");

        // The same tree without its memory starts over instead.
        List<String> freshLog = new ArrayList<>();
        BehaviorTree fresh = buildTree(freshLog);
        GameRandom.restoreState(randomAtSave);
        tick(fresh, new BehaviorContext(), 6);
        assertNotEquals(originalLog, freshLog);
        assertEquals("first", freshLog.get(0));
    }

    @Test
    @DisplayName("Memory from a differently built tree is refused and the tree starts over")
    void testMemoryFromAnotherLayoutIsRefused() {
        BehaviorTree original = buildTree(new ArrayList<>());
        BehaviorContext context = new BehaviorContext();
        original.tick(context);
        original.tick(context);
        BehaviorMemory memory = BehaviorMemory.capture(original, context);

        List<String> log = new ArrayList<>();
        Selector root = new Selector("Root");
        root.addChild(new Step("only", 2, log));
        BehaviorTree other = new BehaviorTree("other tree", root);

        assertFalse(memory.restoreInto(other));
        assertEquals(0, other.getTickCount());
        assertEquals(BehaviorStatus.RUNNING, other.tick(new BehaviorContext()));
        assertEquals(List.of("only"), log);
    }

    @Test
    @DisplayName("A person whose tree never ran has no context to restore")
    void testNoContextBeforeFirstTick() {
        BehaviorMemory memory = BehaviorMemory.capture(buildTree(new ArrayList<>()), null);

        assertFalse(memory.hasContext());
        assertTrue(memory.restoreInto(buildTree(new ArrayList<>())));
    }

    private static List<BehaviorStatus> tick(BehaviorTree tree, BehaviorContext context, int times) {
        List<BehaviorStatus> statuses = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            statuses.add(tree.tick(context));
        }
        return statuses;
    }

    private static BehaviorMemory throughSaveFile(BehaviorMemory memory) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(memory);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return (BehaviorMemory) in.readObject();
        }
    }
}
