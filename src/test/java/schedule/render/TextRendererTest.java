package schedule.render;

import org.junit.jupiter.api.Test;
import schedule.Fixture;
import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.report.ScheduleStatistics;
import schedule.rules.ConflictChecker;
import schedule.rules.ScheduleEditor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static schedule.Fixture.mon;

class TextRendererTest {
    private final Fixture f = new Fixture();
    private final Schedule schedule = f.newSchedule();
    private final TextRenderer renderer = new TextRenderer();

    @Test
    void groupTimetableMentionsLessonTeacherAndRoom() {
        new ScheduleEditor(schedule).place(f.practiceG1, mon(2), f.r101);
        String text = renderer.renderGroup(schedule, f.g1);
        assertTrue(text.contains("Г-1"));
        assertTrue(text.contains("2 пара: Математика, Практика, Петров, ауд. 101"));
        assertTrue(text.contains("Вторник:\n  занятий нет"));
    }

    @Test
    void teacherTimetableListsGroups() {
        new ScheduleEditor(schedule).place(f.lecture, mon(1), f.hall);
        assertTrue(renderer.renderTeacher(schedule, f.t1).contains("Г-1, Г-2"));
    }

    @Test
    void noConflictsMessage() {
        assertEquals("Конфликтов нет.\n", renderer.renderConflicts(List.of()));
    }

    @Test
    void conflictsAreNumberedAndMarkedHardOrSoft() {
        new ScheduleEditor(schedule).place(f.practiceG1, mon(1), f.r101);
        schedule.add(new Lesson(f.labG1, mon(3), f.lab));
        String text = renderer.renderConflicts(new ConflictChecker().findAll(schedule));
        assertTrue(text.startsWith("1. [мягкий] Окно"));
    }

    @Test
    void statisticsReportRendersWithoutErrorsOnEmptySchedule() {
        String text = renderer.renderStatistics(new ScheduleStatistics(schedule));
        assertTrue(text.contains("Размещено от плана: 0.0% (не размещено пар: 7)"));
    }
}
