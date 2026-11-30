package utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import behavior.BehaviorContext;
import behavior.BehaviorTree;
import behavior.StudentBehaviorTreeBuilder;
import entity.ActivityType;
import entity.EntityState;
import entity.Rooms.Classroom;
import entity.Staff;
import entity.Student;
import entity.StudentBlock;
import entity.Time;
import entity.academic.AcademicSkill;
import entity.academic.AssessmentType;
import entity.academic.CourseProgress;
import entity.academic.GradeEntry;
import entity.academic.HomeworkAssignment;

@DisplayName("Academic progress service")
class AcademicProgressServiceTest {

    @BeforeEach
    void setUp() {
        GameRandom.initialize(42L);
    }

    @Test
    @DisplayName("Records class learning and drains academic effort pools")
    void recordsClassLearningAndDrainsPools() {
        Student student = createStudentWithStats(120, 70, 65, 20, 20);

        double gained = AcademicProgressService.recordClassLearning(
                student, "Algebra I", 5, ActivityType.ATTENDING_CLASS);

        CourseProgress algebra = student.studentStatistics.getAcademicRecord().getCourse("Algebra I");
        assertTrue(gained > 0.0);
        assertTrue(algebra.getUnderstanding() > 0.0);
        assertTrue(student.studentStatistics.getAcademicRecord().getSkillMastery(AcademicSkill.MATH) > 0.0);
        assertTrue(student.studentStatistics.getInitiative() < 20);
        assertTrue(student.studentStatistics.getResponsibility() < 20);
    }

    @Test
    @DisplayName("Assigns homework on regular intervals instead of every day")
    void assignsHomeworkOnIntervalsOnly() {
        Student student = createStudentWithStats(100, 50, 50, 30, 30);
        addScheduledClass(student, "Biology", "Fall");
        Time time = new Time();

        assertEquals(0, AcademicProgressService.assignHomeworkIfDue(student, time));

        time.incrementDayCounter();

        assertEquals(1, AcademicProgressService.assignHomeworkIfDue(student, time));
        assertEquals(1, student.studentStatistics.getAcademicRecord().getPendingHomeworkCount());
        assertEquals(0, AcademicProgressService.assignHomeworkIfDue(student, time));
    }

    @Test
    @DisplayName("Resolves due homework using prior understanding")
    void resolvesDueHomeworkUsingUnderstanding() {
        Student student = createStudentWithStats(120, 80, 70, 80, 80);
        CourseProgress course = student.studentStatistics.getAcademicRecord().getOrCreateCourse("World History");
        course.addUnderstanding(80.0);
        student.studentStatistics.getAcademicRecord().addHomework(new HomeworkAssignment(
                "world_history", "World History", 12, 5, 1, 1));

        int completed = AcademicProgressService.resolveHomeworkForDay(student, 1);

        assertEquals(1, completed);
        assertEquals(1, course.getCompletedHomework());
        assertTrue(course.getUnderstanding() > 80.0);
        assertTrue(student.studentStatistics.getAcademicRecord().getSkillMastery(AcademicSkill.HISTORY) > 0.0);
    }

    @Test
    @DisplayName("gradeHomework is side-effect free and matches live resolve")
    void gradeHomeworkIsPureAndMatchesResolve() {
        Student student = createStudentWithStats(120, 80, 70, 80, 80);
        CourseProgress course = student.studentStatistics.getAcademicRecord()
                .getOrCreateCourse("World History");
        course.addUnderstanding(80.0);

        GradeEntry preview = AcademicProgressService.gradeHomework(
                student, course, 12, 5, 1, 1, false);

        assertEquals(AssessmentType.HOMEWORK, preview.getType());
        assertFalse(preview.isMissing());
        assertEquals(0, course.getCompletedHomework());
        assertEquals(80.0, course.getUnderstanding(), 0.001);
        assertTrue(course.getGradeBook().isEmpty());

        student.studentStatistics.getAcademicRecord().addHomework(new HomeworkAssignment(
                "world_history", "World History", 12, 5, 1, 1));
        AcademicProgressService.resolveHomeworkForDay(student, 1);

        GradeEntry recorded = course.getGradeBook().getEntries().get(0);
        assertEquals(preview.getScore(), recorded.getScore(), 0.001);
        assertEquals(preview.isMissing(), recorded.isMissing());
    }

    @Test
    @DisplayName("Apathetic students can miss homework")
    void apatheticHomeworkCanBeMissing() {
        Student student = createStudentWithStats(70, 20, 30, 10, 10);
        CourseProgress course = student.studentStatistics.getAcademicRecord()
                .getOrCreateCourse("Algebra I");

        GradeEntry entry = AcademicProgressService.gradeHomework(
                student, course, 22, 12, 3, 4, true);

        assertTrue(entry.isMissing());
        assertTrue(entry.getScore() < 70.0);
    }

    @Test
    @DisplayName("Academic pressure gets class-time priority over social behavior")
    void academicPressureGetsClassPriority() {
        Student student = createStudentWithStats(100, 20, 50, 50, 50);
        student.studentStatistics.setCharisma(90);
        addScheduledClass(student, "Algebra I", "Fall");
        student.studentStatistics.getAcademicRecord().addHomework(new HomeworkAssignment(
                "algebra_i", "Algebra I", 12, 5, 1, 2));

        Classroom classroom = new Classroom();
        EntityState state = student.getEntityState();
        state.setCurrentRoom(classroom);
        state.setExpectedRoom(classroom);

        Time time = new Time();
        time.stepForwardMinutes(81);
        BehaviorTree tree = StudentBehaviorTreeBuilder.buildTree(student);
        tree.tick(new BehaviorContext(student, time, null));

        ActivityType activity = state.getCurrentActivity();
        assertTrue(activity == ActivityType.ATTENDING_CLASS || activity == ActivityType.TAKING_NOTES);
    }

    @Test
    @DisplayName("Experienced teachers improve class learning")
    void experiencedTeachersImproveLearning() {
        Time time = new Time();
        time.stepForwardMinutes(81);

        Student newTeacherStudent = createStudentWithStats(100, 50, 50, 50, 50);
        addScheduledClass(newTeacherStudent, "Chemistry", "Fall",
                createTeacher(0, 100, 50));

        Student experiencedTeacherStudent = createStudentWithStats(100, 50, 50, 50, 50);
        addScheduledClass(experiencedTeacherStudent, "Chemistry", "Fall",
                createTeacher(20, 120, 70));

        double newTeacherLearning = AcademicProgressService.recordCurrentClassLearning(
                newTeacherStudent, time, 5, ActivityType.ATTENDING_CLASS);
        double experiencedTeacherLearning = AcademicProgressService.recordCurrentClassLearning(
                experiencedTeacherStudent, time, 5, ActivityType.ATTENDING_CLASS);

        assertTrue(experiencedTeacherLearning > newTeacherLearning);
    }

    @Test
    @DisplayName("Experienced teachers ramp homework complexity")
    void experiencedTeachersRampHomeworkComplexity() {
        Student student = createStudentWithStats(100, 50, 50, 50, 50);
        addScheduledClass(student, "Geometry", "Fall", createTeacher(20, 120, 70));
        Time time = new Time();

        time.incrementDayCounter();
        assertEquals(1, AcademicProgressService.assignHomeworkIfDue(student, time));
        HomeworkAssignment first = student.studentStatistics.getAcademicRecord()
                .getHomeworkAssignments().get(0);
        first.markCompleted();

        time.incrementDayCounter();
        time.incrementDayCounter();
        assertEquals(1, AcademicProgressService.assignHomeworkIfDue(student, time));
        HomeworkAssignment second = student.studentStatistics.getAcademicRecord()
                .getHomeworkAssignments().get(1);

        assertTrue(second.getEffort() > first.getEffort());
        assertTrue(second.getProblemCount() >= first.getProblemCount());
    }

    @Test
    @DisplayName("Flags students with rock-bottom drive as academically apathetic")
    void detectsAcademicApathy() {
        Student slacker = createStudentWithStats(100, 20, 50, 50, 30);
        assertTrue(AcademicProgressService.isAcademicallyApathetic(slacker));

        Student driven = createStudentWithStats(100, 60, 50, 50, 60);
        assertFalse(AcademicProgressService.isAcademicallyApathetic(driven));
    }

    @Test
    @DisplayName("Upcoming assessments create pressure, but not for apathetic students")
    void upcomingAssessmentsCreatePressure() {
        Time time = new Time();

        Student student = createStudentWithStats(100, 60, 50, 50, 60);
        addClassWithQuizIn2Days(student, time);
        assertTrue(AcademicProgressService.hasAcademicPressure(student, "Algebra I", time));

        Student slacker = createStudentWithStats(100, 20, 50, 50, 30);
        addClassWithQuizIn2Days(slacker, time);
        assertFalse(AcademicProgressService.hasAcademicPressure(slacker, "Algebra I", time));
    }

    @Test
    @DisplayName("No assessment pressure when nothing is scheduled soon")
    void noPressureWithoutNearbyAssessments() {
        Time time = new Time();
        Student student = createStudentWithStats(100, 60, 50, 50, 60);
        addClassWithQuiz(student, time.getDayCounter() + 30);
        assertFalse(AcademicProgressService.hasAcademicPressure(student, "Algebra I", time));
    }

    @Test
    @DisplayName("Only exams create pressure for students with the Daydreamer trait")
    void daydreamerTraitOnlyReactsToExams() {
        Time time = new Time();

        Student daydreamer = createStudentWithStats(100, 60, 50, 50, 60);
        daydreamer.studentStatistics.setPersonalityTraits(java.util.List.of("daydreamer", "loyal"));
        addClassWithQuizIn2Days(daydreamer, time);
        assertFalse(AcademicProgressService.hasAcademicPressure(daydreamer, "Algebra I", time),
                "A quiz should not register for a Daydreamer");

        Student daydreamerBeforeExam = createStudentWithStats(100, 60, 50, 50, 60);
        daydreamerBeforeExam.studentStatistics.setPersonalityTraits(java.util.List.of("daydreamer"));
        addClassWithAssessment(daydreamerBeforeExam, AssessmentType.MIDTERM,
                time.getDayCounter() + 2);
        assertTrue(AcademicProgressService.hasAcademicPressure(daydreamerBeforeExam, "Algebra I", time),
                "An exam should still register for a Daydreamer");
    }

    @Test
    @DisplayName("Daydreamer-like stats without the trait still feel quiz pressure")
    void daydreamerStatsAloneNoLongerSuppressPressure() {
        Time time = new Time();

        // High curiosity and determination under 45: the stat profile the
        // old inline check treated as a daydreamer. Responsibility keeps
        // the student out of the separate apathy check.
        Student curious = createStudentWithStats(100, 40, 50, 50, 70);
        curious.studentStatistics.setCuriosity(90);
        assertFalse(AcademicProgressService.isAcademicallyApathetic(curious));
        addClassWithQuizIn2Days(curious, time);

        assertTrue(AcademicProgressService.hasAcademicPressure(curious, "Algebra I", time),
                "The Daydreamer trait, not stats, decides who ignores quizzes");
    }

    private void addClassWithQuizIn2Days(Student student, Time time) {
        addClassWithQuiz(student, time.getDayCounter() + 2);
    }

    private void addClassWithQuiz(Student student, int quizDay) {
        addClassWithAssessment(student, AssessmentType.QUIZ, quizDay);
    }

    private void addClassWithAssessment(Student student, AssessmentType type, int day) {
        Staff teacher = createTeacher(10, 100, 50);
        entity.TeacherBlock teacherBlock = new entity.TeacherBlock();
        teacherBlock.setBlockNumber(1);
        teacherBlock.setClassName("Algebra I");
        teacherBlock.setSemester("Fall");
        teacherBlock.setLessonPlan(new entity.academic.LessonPlan(
                entity.academic.CourseCategory.CORE_ACADEMIC,
                entity.academic.LessonPlanTemplate
                        .forCategory(entity.academic.CourseCategory.CORE_ACADEMIC).getWeights(),
                2,
                java.util.List.of(new entity.academic.ScheduledAssessment("assessment_p",
                        type, "Assessment 1", day, 50))));
        teacher.teacherStatistics.addTeacherSchedule(teacherBlock);
        addScheduledClass(student, "Algebra I", "Fall", teacher);
    }

    @Test
    @DisplayName("Does not record general study learning outside scheduled class time")
    void ignoresCurrentClassLearningOutsideScheduledPeriod() {
        Student student = createStudentWithStats(100, 50, 50, 50, 50);
        Time time = new Time();

        double gained = AcademicProgressService.recordCurrentClassLearning(
                student, time, 5, ActivityType.ATTENDING_CLASS);

        assertEquals(0.0, gained);
        assertTrue(student.studentStatistics.getAcademicRecord().getCourseProgressByKey().isEmpty());
    }

    private Student createStudentWithStats(int intelligence, int determination, int perception,
                                           int initiative, int responsibility) {
        Student student = new Student();
        student.studentStatistics.setIntelligence(intelligence);
        student.studentStatistics.setDetermination(determination);
        student.studentStatistics.setPerception(perception);
        student.studentStatistics.setInitiative(initiative);
        student.studentStatistics.setResponsibility(responsibility);
        return student;
    }

    private void addScheduledClass(Student student, String className, String semester) {
        addScheduledClass(student, className, semester, null);
    }

    private void addScheduledClass(Student student, String className, String semester, Staff teacher) {
        StudentBlock block = new StudentBlock();
        block.setBlockNumber(1);
        block.setClassName(className);
        block.setSemester(semester);
        block.setLunch(false);
        block.setTeacher(teacher);
        student.studentStatistics.addStudentSchedule(block);
    }

    private Staff createTeacher(int yearsOfExperience, int intelligence, int perception) {
        Staff teacher = new Staff();
        teacher.teacherStatistics.setYearsOfExperience(yearsOfExperience);
        teacher.teacherStatistics.setIntelligence(intelligence);
        teacher.teacherStatistics.setPerception(perception);
        return teacher;
    }
}
