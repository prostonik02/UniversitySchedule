package schedule.report;

import org.junit.jupiter.api.Test;
import schedule.Fixture;
import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.TimeSlot;
import schedule.model.LessonType;
import schedule.model.Teacher;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static schedule.Fixture.mon;
import static schedule.Fixture.tue;

class ScheduleStatisticsTest {
    private final Fixture f = new Fixture();
    private final Schedule schedule = f.newSchedule();

    private void add(Load load, TimeSlot slot, Room room) {
        schedule.add(new Lesson(load, slot, room));
    }

    @Test
    void pairsByTeacherAndGroup() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, mon(2), f.hall);
        var stats = new ScheduleStatistics(schedule);
        assertEquals(1L, stats.pairsByTeacher().get(f.t1));
        assertEquals(1L, stats.pairsByTeacher().get(f.t2));
        assertEquals(2L, stats.pairsByGroup().get(f.g1));
        assertEquals(1L, stats.pairsByGroup().get(f.g2));
    }

    @Test
    void lessonsByDayAndBusiestDay() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, tue(1), f.hall);
        add(f.practiceG2, tue(2), f.r101);
        var stats = new ScheduleStatistics(schedule);
        assertEquals(Map.of(DayOfWeek.MONDAY, 1L, DayOfWeek.TUESDAY, 2L), stats.lessonsByDay());
        assertEquals(DayOfWeek.TUESDAY, stats.busiestDay().orElseThrow());
    }

    @Test
    void busiestDayTieGoesToEarlierDay() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, tue(1), f.hall);
        assertEquals(DayOfWeek.MONDAY, new ScheduleStatistics(schedule).busiestDay().orElseThrow());
    }

    @Test
    void emptyScheduleHasNoBusiestDayAndNoOccupancy() {
        var stats = new ScheduleStatistics(schedule);
        assertTrue(stats.busiestDay().isEmpty());
        assertTrue(stats.averageOccupancy().isEmpty());
    }

    @Test
    void unplacedPairsAndFillRatio() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, mon(2), f.hall);
        var stats = new ScheduleStatistics(schedule);
        assertEquals(5, stats.unplacedPairs());
        assertEquals(2.0 / 7.0, stats.fillRatio(), 1e-9);
        assertEquals(1, stats.unplacedByLoad().get(f.practiceG1));
        assertEquals(1, stats.unplacedByLoad().get(f.seminarG2));
    }

    @Test
    void roomUtilizationIsShareOfWeekSlots() {
        add(f.practiceG1, mon(1), f.r101);
        var util = new ScheduleStatistics(schedule).roomUtilization();
        assertEquals(1.0 / 30, util.get(f.r101), 1e-9);
        assertEquals(0.0, util.get(f.hall), 1e-9);
        assertEquals(5, util.size());
    }

    @Test
    void averageOccupancy() {
        add(f.practiceG1, mon(1), f.r101);
        assertEquals(25.0 / 30, new ScheduleStatistics(schedule).averageOccupancy().orElseThrow(), 1e-9);
    }

    @Test
    void topTeachersSortedByLoadThenName() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, mon(2), f.hall);
        List<Map.Entry<Teacher, Long>> top = new ScheduleStatistics(schedule).topTeachers(5);
        assertEquals(2, top.size());
        assertEquals("Иванов", top.get(0).getKey().name());
        add(f.labG1, mon(3), f.lab);
        assertEquals("Петров", new ScheduleStatistics(schedule).topTeachers(1).get(0).getKey().name());
    }

    @Test
    void groupsPartitionedByWindows() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.labG1, mon(3), f.lab);
        var parts = new ScheduleStatistics(schedule).groupsPartitionedByWindows();
        assertEquals(List.of(f.g1), parts.get(true));
        assertEquals(List.of(f.g2), parts.get(false));
        assertEquals(1, new ScheduleStatistics(schedule).windowsByGroup().get(f.g1));
    }

    @Test
    void lessonsByType() {
        add(f.practiceG1, mon(1), f.r101);
        add(f.lecture, mon(2), f.hall);
        add(f.labG1, mon(3), f.lab);
        var byType = new ScheduleStatistics(schedule).lessonsByType();
        assertEquals(1L, byType.get(LessonType.LECTURE));
        assertEquals(1L, byType.get(LessonType.LAB));
    }
}
