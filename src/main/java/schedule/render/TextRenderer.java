package schedule.render;

import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Group;
import schedule.model.Teacher;
import schedule.model.TimeGrid;
import schedule.model.TimeSlot;
import schedule.report.ScheduleStatistics;
import schedule.rules.Conflict;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Слой вывода: превращает расписание, конфликты и статистику в текст.
 * Методы возвращают строки; печатает их только приложение.
 */
public final class TextRenderer {

    /**
     * @param schedule расписание
     * @param group    группа
     * @return недельное расписание группы
     */
    public String renderGroup(Schedule schedule, Group group) {
        return timetable("Расписание группы " + group.name() + " (" + group.course() + " курс)",
                schedule.faculty().grid(), schedule.lessonsOfGroup(group),
                l -> l.subject().name() + ", " + l.type().title() + ", " + l.teacher().name()
                        + ", ауд. " + l.room().name());
    }

    /**
     * @param schedule расписание
     * @param teacher  преподаватель
     * @return недельное расписание преподавателя
     */
    public String renderTeacher(Schedule schedule, Teacher teacher) {
        return timetable("Расписание преподавателя " + teacher.name(),
                schedule.faculty().grid(), schedule.lessonsOfTeacher(teacher),
                l -> l.subject().name() + ", " + l.type().title() + ", " + l.groupNames()
                        + ", ауд. " + l.room().name());
    }

    /**
     * @param conflicts конфликты
     * @return нумерованный список конфликтов
     */
    public String renderConflicts(List<Conflict> conflicts) {
        if (conflicts.isEmpty()) {
            return "Конфликтов нет.\n";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < conflicts.size(); i++) {
            Conflict c = conflicts.get(i);
            sb.append(i + 1).append(". [").append(c.isHard() ? "ЖЁСТКИЙ" : "мягкий").append("] ")
                    .append(c.kind().title()).append(": ").append(c.message()).append('\n');
        }
        return sb.toString();
    }

    /**
     * @param stats статистика расписания
     * @return сводный отчёт
     */
    public String renderStatistics(ScheduleStatistics stats) {
        StringBuilder sb = new StringBuilder("Сводка по расписанию\n");
        sb.append(String.format(Locale.ROOT, "  Размещено от плана: %.1f%% (не размещено пар: %d)%n",
                stats.fillRatio() * 100, stats.unplacedPairs()));
        sb.append("  Занятий по дням: ").append(stats.lessonsByDay().entrySet().stream()
                .map(e -> TimeSlot.shortDayName(e.getKey()) + " " + e.getValue())
                .collect(Collectors.joining(", "))).append('\n');
        sb.append("  Занятий по видам: ").append(stats.lessonsByType().entrySet().stream()
                .map(e -> e.getKey().title() + " " + e.getValue())
                .collect(Collectors.joining(", "))).append('\n');
        sb.append("  Самые загруженные преподаватели: ").append(stats.topTeachers(3).stream()
                .map(e -> e.getKey().name() + " " + e.getValue())
                .collect(Collectors.joining(", "))).append('\n');
        sb.append("  Окна по группам: ").append(stats.windowsByGroup().entrySet().stream()
                .map(e -> e.getKey().name() + " " + e.getValue())
                .collect(Collectors.joining(", "))).append('\n');
        sb.append("  Загрузка аудиторий: ").append(stats.roomUtilization().entrySet().stream()
                .map(e -> String.format(Locale.ROOT, "%s %.0f%%", e.getKey().name(), e.getValue() * 100))
                .collect(Collectors.joining(", "))).append('\n');
        stats.averageOccupancy().ifPresent(v ->
                sb.append(String.format(Locale.ROOT, "  Средняя заполненность аудиторий: %.0f%%%n", v * 100)));
        return sb.toString();
    }

    private String timetable(String title, TimeGrid grid, List<Lesson> lessons, Function<Lesson, String> describe) {
        Map<TimeSlot, List<Lesson>> bySlot = lessons.stream().collect(Collectors.groupingBy(Lesson::slot));
        StringBuilder sb = new StringBuilder(title).append('\n');
        for (DayOfWeek day : grid.days()) {
            sb.append(TimeSlot.fullDayName(day)).append(":\n");
            boolean any = false;
            for (int p = 1; p <= grid.pairsPerDay(); p++) {
                List<Lesson> at = bySlot.getOrDefault(new TimeSlot(day, p), List.of());
                if (!at.isEmpty()) {
                    any = true;
                    sb.append("  ").append(p).append(" пара: ")
                            .append(at.stream().sorted(Lesson.BY_TIME).map(describe).collect(Collectors.joining(" | ")))
                            .append('\n');
                }
            }
            if (!any) {
                sb.append("  занятий нет\n");
            }
        }
        return sb.toString();
    }
}
