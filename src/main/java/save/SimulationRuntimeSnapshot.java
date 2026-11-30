package save;

import behavior.BehaviorMemory;
import entity.Rooms.Room;
import entity.Student;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The state the simulation engine carries from one tick to the next that is
 * not stored on the people, rooms or town themselves. A loaded game needs
 * all of it to continue exactly like the game that was saved.
 */
public class SimulationRuntimeSnapshot implements Serializable {
    private static final long serialVersionUID = 2L;

    private final boolean paused;
    private final int ticksPerUpdate;
    private final int minutesPerTick;
    private final int currentTick;
    private final int currentTransitionIndex;
    private final int lastProcessedMonth;
    private final int lastHomeworkAssignmentDay;
    private final boolean wasLunchA;
    private final boolean wasLunchB;
    // Classroom discipline carried from one minute to the next: how often
    // each student has been noticed talking this period, and how many more
    // minutes each settled room stays quiet.
    private final LinkedHashMap<Student, Integer> talkingNotices;
    private final LinkedHashMap<Room, Integer> calmTicksByRoom;
    // What each person's behavior tree remembers, keyed by their id in the
    // student / staff map.
    private final LinkedHashMap<Integer, BehaviorMemory> studentBehavior;
    private final LinkedHashMap<Integer, BehaviorMemory> staffBehavior;
    // The students currently able to spark fleeting crushes, and the stat
    // that makes each of them stand out. Worked out at period transitions
    // and used in between.
    private final HashMap<Student, String> crushStandouts;

    public SimulationRuntimeSnapshot(boolean paused, int ticksPerUpdate,
            int minutesPerTick, int currentTick, int currentTransitionIndex,
            int lastProcessedMonth, int lastHomeworkAssignmentDay,
            boolean wasLunchA, boolean wasLunchB) {
        this(paused, ticksPerUpdate, minutesPerTick, currentTick,
                currentTransitionIndex, lastProcessedMonth,
                lastHomeworkAssignmentDay, wasLunchA, wasLunchB,
                null, null, null, null, null);
    }

    public SimulationRuntimeSnapshot(boolean paused, int ticksPerUpdate,
            int minutesPerTick, int currentTick, int currentTransitionIndex,
            int lastProcessedMonth, int lastHomeworkAssignmentDay,
            boolean wasLunchA, boolean wasLunchB,
            Map<Student, Integer> talkingNotices,
            Map<Room, Integer> calmTicksByRoom,
            Map<Integer, BehaviorMemory> studentBehavior,
            Map<Integer, BehaviorMemory> staffBehavior,
            Map<Student, String> crushStandouts) {
        this.crushStandouts = crushStandouts != null
                ? new HashMap<>(crushStandouts) : new HashMap<>();
        this.paused = paused;
        this.ticksPerUpdate = ticksPerUpdate;
        this.minutesPerTick = minutesPerTick;
        this.currentTick = currentTick;
        this.currentTransitionIndex = currentTransitionIndex;
        this.lastProcessedMonth = lastProcessedMonth;
        this.lastHomeworkAssignmentDay = lastHomeworkAssignmentDay;
        this.wasLunchA = wasLunchA;
        this.wasLunchB = wasLunchB;
        this.talkingNotices = copyOf(talkingNotices);
        this.calmTicksByRoom = copyOf(calmTicksByRoom);
        this.studentBehavior = copyOf(studentBehavior);
        this.staffBehavior = copyOf(staffBehavior);
    }

    private static <K, V> LinkedHashMap<K, V> copyOf(Map<K, V> map) {
        return map != null ? new LinkedHashMap<>(map) : new LinkedHashMap<>();
    }

    public boolean isPaused() {
        return paused;
    }

    public int getTicksPerUpdate() {
        return ticksPerUpdate;
    }

    public int getMinutesPerTick() {
        return minutesPerTick;
    }

    public int getCurrentTick() {
        return currentTick;
    }

    public int getCurrentTransitionIndex() {
        return currentTransitionIndex;
    }

    public int getLastProcessedMonth() {
        return lastProcessedMonth;
    }

    public int getLastHomeworkAssignmentDay() {
        return lastHomeworkAssignmentDay;
    }

    public boolean wasLunchA() {
        return wasLunchA;
    }

    public boolean wasLunchB() {
        return wasLunchB;
    }

    public Map<Student, Integer> getTalkingNotices() {
        return talkingNotices;
    }

    public Map<Room, Integer> getCalmTicksByRoom() {
        return calmTicksByRoom;
    }

    public Map<Integer, BehaviorMemory> getStudentBehavior() {
        return studentBehavior;
    }

    public Map<Integer, BehaviorMemory> getStaffBehavior() {
        return staffBehavior;
    }

    public Map<Student, String> getCrushStandouts() {
        return crushStandouts;
    }
}
