package schedule.rules;

import org.junit.jupiter.api.Test;
import schedule.Fixture;
import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.TimeSlot;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static schedule.Fixture.mon;
import static schedule.Fixture.tue;

class ConflictCheckerTest {
    private final Fixture f = new Fixture();
    private final Schedule schedule = f.newSchedule();
    private final ConflictChecker checker = new ConflictChecker();

    private void add(Load load, TimeSlot slot, Room room) {
        schedule.add(new Lesson(load, slot, room));
    }

    private Set<ConflictKind> kinds(List<Conflict> conflicts) {
        return conflicts.stream().map(Conflict::kind).collect(Collectors.toSet());
    }

    @Test
    void emptyScheduleHasNoConflicts() {
        assertTrue(checker.findAll(schedule).isEmpty());
    }

    @Test
    void findAllDetectsClashesAddedWithoutChecks() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.seminarG2, mon(1), f.r101);
        assertEquals(Set.of(ConflictKind.TEACHER_BUSY, ConflictKind.ROOM_BUSY), kinds(checker.findAll(schedule)));
    }

    @Test
    void eachClashingPairIsReportedOnce() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.seminarG2, mon(1), f.r102);
        long teacherConflicts = checker.findAll(schedule).stream()
                .filter(c -> c.kind() == ConflictKind.TEACHER_BUSY).count();
        assertEquals(1, teacherConflicts);
    }

    @Test
    void findAllDetectsCapacityAndKind() {
        add(f.lecture, mon(1), f.r101);
        add(f.labG1, tue(1), f.r102);
        assertEquals(Set.of(ConflictKind.ROOM_CAPACITY, ConflictKind.ROOM_KIND), kinds(checker.findAll(schedule)));
    }

    @Test
    void findAllDetectsLoadExceeded() {
        add(f.practiceG2, mon(1), f.r101);
        add(f.practiceG2, tue(1), f.r101);
        assertEquals(Set.of(ConflictKind.LOAD_EXCEEDED), kinds(checker.findAll(schedule)));
    }

    @Test
    void oneWindowBetweenFirstAndThirdPair() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, mon(3), f.lab);
        assertEquals(1, checker.countWindows(schedule, f.g1));
        List<Conflict> windows = checker.windowConflicts(schedule, f.g1);
        assertEquals(1, windows.size());
        assertEquals(mon(2), windows.get(0).slot());
    }

    @Test
    void consecutivePairsHaveNoWindow() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, mon(2), f.lab);
        assertEquals(0, checker.countWindows(schedule, f.g1));
    }

    @Test
    void lessonsOnDifferentDaysAreNotWindows() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, tue(4), f.lab);
        assertEquals(0, checker.countWindows(schedule, f.g1));
    }

    @Test
    void windowsAreSummedWithinDay() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, mon(4), f.lab);
        assertEquals(2, checker.countWindows(schedule, f.g1));
    }

    @Test
    void windowIsSoftConflictAndNotInHardList() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, mon(3), f.lab);
        assertEquals(1, checker.findAll(schedule).size());
        assertFalse(checker.findAll(schedule).get(0).isHard());
        assertTrue(checker.findHard(schedule).isEmpty());
    }

    @Test
    void streamLectureCreatesWindowOnlyForGroupsInIt() {
        add(f.lecture, mon(1), f.hall);
        add(f.practiceG2, mon(3), f.r101);
        assertEquals(1, checker.countWindows(schedule, f.g2));
        assertEquals(0, checker.countWindows(schedule, f.g1));
    }

    @Test
    void identicalLessonCannotBePlacedTwice() {
        Lesson lesson = new Lesson(f.practiceG1, mon(1), f.r101);
        schedule.add(lesson);
        assertEquals(Set.of(ConflictKind.TEACHER_BUSY, ConflictKind.GROUP_BUSY, ConflictKind.ROOM_BUSY),
                kinds(checker.checkCandidate(schedule, lesson)));
    }
}
