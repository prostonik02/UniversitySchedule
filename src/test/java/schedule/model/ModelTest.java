package schedule.model;

import org.junit.jupiter.api.Test;
import schedule.Fixture;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {
    private final Fixture f = new Fixture();

    @Test
    void groupSizeEqualsNumberOfStudents() {
        assertEquals(25, f.g1.size());
    }

    @Test
    void groupsWithSameIdAreEqual() {
        assertEquals(f.g1, Fixture.group("G1", "другое имя", 3));
        assertEquals(f.g1.hashCode(), Fixture.group("G1", "x", 1).hashCode());
    }

    @Test
    void groupRejectsCourseOutOfRange() {
        assertThrows(IllegalArgumentException.class, () -> new Group("G", "G", 0, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Group("G", "G", 7, List.of()));
    }

    @Test
    void loadRejectsNonPositivePairs() {
        assertThrows(IllegalArgumentException.class,
                () -> new Load("X", f.math, f.t1, LessonType.PRACTICE, Set.of(f.g1), 0));
    }

    @Test
    void practiceCannotBeGivenToStream() {
        assertThrows(IllegalArgumentException.class,
                () -> new Load("X", f.math, f.t1, LessonType.PRACTICE, Set.of(f.g1, f.g2), 1));
    }

    @Test
    void lectureMayBeGivenToStream() {
        assertEquals(45, f.lecture.totalStudents());
        assertTrue(f.lecture.involves(f.g2));
    }

    @Test
    void loadGroupsAreIterableInStableOrder() {
        assertEquals(List.of(f.g1, f.g2), List.copyOf(f.lecture.groups()));
    }

    @Test
    void timeGridHasAllSlotsInOrder() {
        TimeGrid grid = TimeGrid.standard();
        List<TimeSlot> slots = grid.slots();
        assertEquals(30, slots.size());
        assertEquals(grid.size(), slots.size());
        assertEquals(new TimeSlot(DayOfWeek.MONDAY, 1), slots.get(0));
        assertEquals(new TimeSlot(DayOfWeek.FRIDAY, 6), slots.get(29));
        assertEquals(slots, slots.stream().sorted().toList());
    }

    @Test
    void timeGridBoundaries() {
        TimeGrid grid = TimeGrid.standard();
        assertTrue(grid.contains(new TimeSlot(DayOfWeek.FRIDAY, 6)));
        assertFalse(grid.contains(new TimeSlot(DayOfWeek.FRIDAY, 7)));
        assertFalse(grid.contains(new TimeSlot(DayOfWeek.SATURDAY, 1)));
    }

    @Test
    void timeSlotRejectsPairZero() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(DayOfWeek.MONDAY, 0));
    }

    @Test
    void lessonTypeKnowsSuitableRooms() {
        assertTrue(LessonType.LECTURE.suits(RoomKind.LECTURE_HALL));
        assertTrue(LessonType.LECTURE.suits(RoomKind.CLASSROOM));
        assertFalse(LessonType.PRACTICE.suits(RoomKind.LECTURE_HALL));
        assertTrue(LessonType.LAB.suits(RoomKind.LAB));
        assertFalse(LessonType.LAB.suits(RoomKind.CLASSROOM));
    }

    @Test
    void curriculumCountsPairsPerGroupIncludingStreamLectures() {
        Curriculum c = f.faculty.curriculum();
        assertEquals(2 + 2 + 1, c.pairsPerWeekOfGroup(f.g1));
        assertEquals(2 + 1 + 1, c.pairsPerWeekOfGroup(f.g2));
        assertEquals(7, c.totalPairs());
    }

    @Test
    void curriculumAggregatesTeacherLoad() {
        assertEquals(3, f.faculty.curriculum().pairsByTeacher().get(f.t1));
        assertEquals(4, f.faculty.curriculum().pairsByTeacher().get(f.t2));
    }

    @Test
    void curriculumDetectsOverloadedTeacher() {
        Teacher weak = new Teacher("W", "Слабый", 2);
        Load big = new Load("BIG", f.math, weak, LessonType.PRACTICE, Set.of(f.g1), 3);
        assertEquals(List.of(weak), new Curriculum(List.of(big, f.practiceG1)).overloadedTeachers());
        assertTrue(f.faculty.curriculum().overloadedTeachers().isEmpty());
    }

    @Test
    void curriculumRejectsDuplicateLoadIds() {
        assertThrows(IllegalArgumentException.class, () -> new Curriculum(List.of(f.lecture, f.lecture)));
    }

    @Test
    void facultyRejectsLoadWithForeignGroup() {
        Group stranger = Fixture.group("X", "Чужая", 5);
        Load foreign = new Load("F", f.math, f.t1, LessonType.PRACTICE, Set.of(stranger), 1);
        assertThrows(IllegalArgumentException.class, () -> new Faculty("F", TimeGrid.standard(),
                List.of(f.g1), List.of(f.t1), List.of(f.r101), new Curriculum(List.of(foreign))));
    }

    @Test
    void facultyRejectsLoadWithForeignTeacher() {
        assertThrows(IllegalArgumentException.class, () -> new Faculty("F", TimeGrid.standard(),
                List.of(f.g1, f.g2), List.of(f.t1), List.of(f.r101), new Curriculum(List.of(f.practiceG1))));
    }
}
