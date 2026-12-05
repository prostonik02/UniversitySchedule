package schedule.rules;

import org.junit.jupiter.api.Test;
import schedule.Fixture;
import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.core.ScheduleException;
import schedule.model.Faculty;
import schedule.model.Room;
import schedule.model.RoomKind;
import schedule.model.TimeSlot;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static schedule.Fixture.mon;
import static schedule.Fixture.tue;

class ScheduleEditorTest {
    private final Fixture f = new Fixture();
    private final Schedule schedule = f.newSchedule();
    private final ScheduleEditor editor = new ScheduleEditor(schedule);

    private Set<ConflictKind> kindsOf(ScheduleConflictException ex) {
        return ex.conflicts().stream().map(Conflict::kind).collect(Collectors.toSet());
    }

    @Test
    void placesValidLesson() {
        Lesson lesson = editor.place(f.practiceG1, mon(1), f.r101);
        assertTrue(schedule.contains(lesson));
        assertEquals(1, schedule.size());
        assertEquals(1, schedule.remaining(f.practiceG1));
    }

    @Test
    void rejectsOnlyTeacherConflict() {
        editor.place(f.practiceG1, mon(1), f.r101);
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.seminarG2, mon(1), f.r102));
        assertEquals(Set.of(ConflictKind.TEACHER_BUSY), kindsOf(ex));
        assertEquals(1, schedule.size());
    }

    @Test
    void rejectsOnlyGroupConflict() {
        editor.place(f.practiceG1, mon(1), f.r101);
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.lecture, mon(1), f.hall));
        assertEquals(Set.of(ConflictKind.GROUP_BUSY), kindsOf(ex));
    }

    @Test
    void rejectsOnlyRoomConflict() {
        editor.place(f.practiceG1, mon(1), f.r101);
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.practiceG2, mon(1), f.r101));
        assertEquals(Set.of(ConflictKind.ROOM_BUSY), kindsOf(ex));
    }

    @Test
    void rejectsRoomTooSmallForStream() {
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.lecture, mon(1), f.r101));
        assertEquals(Set.of(ConflictKind.ROOM_CAPACITY), kindsOf(ex));
    }

    @Test
    void acceptsRoomWithExactCapacity() {
        Room exact = new Room("EX", "точная", 25, RoomKind.CLASSROOM);
        var faculty = new Faculty("F", f.faculty.grid(), f.faculty.groups(), f.faculty.teachers(),
                List.of(exact), f.faculty.curriculum());
        var s = new Schedule(faculty);
        assertDoesNotThrow(() -> new ScheduleEditor(s).place(f.practiceG1, mon(1), exact));
    }

    @Test
    void rejectsWrongRoomKind() {
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.labG1, mon(1), f.r101));
        assertEquals(Set.of(ConflictKind.ROOM_KIND), kindsOf(ex));
    }

    @Test
    void rejectsMorePairsThanLoadAllows() {
        editor.place(f.practiceG2, mon(1), f.r101);
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.practiceG2, tue(1), f.r101));
        assertEquals(Set.of(ConflictKind.LOAD_EXCEEDED), kindsOf(ex));
    }

    @Test
    void slotOutsideGridIsDomainErrorNotConflict() {
        var ex = assertThrows(ScheduleException.class,
                () -> editor.place(f.practiceG1, new TimeSlot(DayOfWeek.SATURDAY, 1), f.r101));
        assertFalse(ex instanceof ScheduleConflictException);
        assertThrows(ScheduleException.class, () -> editor.place(f.practiceG1, mon(7), f.r101));
    }

    @Test
    void unknownRoomIsRejected() {
        Room alien = new Room("ALIEN", "чужая", 100, RoomKind.CLASSROOM);
        assertThrows(ScheduleException.class, () -> editor.place(f.practiceG1, mon(1), alien));
    }

    @Test
    void exceptionCarriesConflictDetails() {
        editor.place(f.practiceG1, mon(3), f.r101);
        var ex = assertThrows(ScheduleConflictException.class, () -> editor.place(f.practiceG2, mon(3), f.r101));
        assertEquals(mon(3), ex.conflicts().get(0).slot());
        assertTrue(ex.conflicts().get(0).isHard());
        assertTrue(ex.getMessage().contains("Физика") || ex.getMessage().contains("Математика"));
    }

    @Test
    void adjacentSlotsDoNotConflict() {
        editor.place(f.practiceG1, mon(1), f.r101);
        assertDoesNotThrow(() -> editor.place(f.lecture, mon(2), f.hall));
    }

    @Test
    void sameSlotDifferentDayDoesNotConflict() {
        editor.place(f.practiceG1, mon(1), f.r101);
        assertDoesNotThrow(() -> editor.place(f.practiceG1, tue(1), f.r101));
    }

    @Test
    void moveChangesSlotAndRoom() {
        Lesson lesson = editor.place(f.practiceG1, mon(1), f.r101);
        Lesson moved = editor.move(lesson, tue(2), f.r102);
        assertFalse(schedule.contains(lesson));
        assertTrue(schedule.contains(moved));
        assertEquals(1, schedule.size());
    }

    @Test
    void failedMoveLeavesScheduleUnchanged() {
        Lesson a = editor.place(f.practiceG1, mon(1), f.r101);
        editor.place(f.lecture, tue(1), f.hall);
        assertThrows(ScheduleConflictException.class, () -> editor.move(a, tue(1), f.r102));
        assertTrue(schedule.contains(a));
        assertEquals(2, schedule.size());
    }

    @Test
    void movingUnknownLessonFails() {
        assertThrows(ScheduleException.class,
                () -> editor.move(new Lesson(f.practiceG1, mon(1), f.r101), mon(2), f.r101));
    }

    @Test
    void removeFreesTheSlot() {
        Lesson lesson = editor.place(f.practiceG1, mon(1), f.r101);
        assertTrue(editor.remove(lesson));
        assertFalse(editor.remove(lesson));
        assertDoesNotThrow(() -> editor.place(f.practiceG2, mon(1), f.r101));
    }

    @Test
    void availableRoomsExcludeBusySmallAndWrongKind() {
        editor.place(f.practiceG1, mon(1), f.r101);
        List<String> ids = editor.availableRooms(f.practiceG2, mon(1)).stream().map(Room::id).toList();
        assertEquals(List.of("R102"), ids);
    }

    @Test
    void editorRejectsSecondPairInSameSlotAndRoom() {
        editor.place(f.lecture, mon(1), f.hall);
        assertThrows(ScheduleConflictException.class, () -> editor.place(f.lecture, mon(1), f.hall));
    }

    @Test
    void duplicateUncheckedAddIsRejected() {
        Lesson lesson = new Lesson(f.practiceG1, mon(1), f.r101);
        schedule.add(lesson);
        assertThrows(ScheduleException.class, () -> schedule.add(lesson));
    }

    @Test
    void copyIsIndependent() {
        editor.place(f.practiceG1, mon(1), f.r101);
        Schedule copy = schedule.copy();
        new ScheduleEditor(copy).place(f.practiceG2, mon(2), f.r101);
        assertEquals(1, schedule.size());
        assertEquals(2, copy.size());
    }
}
