package schedule.rules;

import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.core.ScheduleException;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.TimeSlot;

import java.util.List;
import java.util.Objects;

/**
 * Проверяемые операции над расписанием: размещение, перенос, удаление.
 * Недопустимая операция отклоняется исключением, а расписание остаётся прежним.
 */
public final class ScheduleEditor {
    private final Schedule schedule;
    private final ConflictChecker checker;

    /**
     * @param schedule редактируемое расписание
     */
    public ScheduleEditor(Schedule schedule) {
        this(schedule, new ConflictChecker());
    }

    /**
     * @param schedule редактируемое расписание
     * @param checker  проверяющий правила
     */
    public ScheduleEditor(Schedule schedule, ConflictChecker checker) {
        this.schedule = Objects.requireNonNull(schedule, "schedule");
        this.checker = Objects.requireNonNull(checker, "checker");
    }

    /** @return редактируемое расписание */
    public Schedule schedule() {
        return schedule;
    }

    /**
     * Ставит пару нагрузки в ячейку и аудиторию.
     *
     * @param load нагрузка
     * @param slot ячейка
     * @param room аудитория
     * @return размещённое занятие
     * @throws ScheduleConflictException если возникают жёсткие конфликты
     * @throws ScheduleException         если ячейка, нагрузка или аудитория не принадлежат факультету
     */
    public Lesson place(Load load, TimeSlot slot, Room room) {
        Lesson lesson = new Lesson(load, slot, room);
        schedule.requireValid(lesson);
        List<Conflict> conflicts = checker.checkCandidate(schedule, lesson);
        if (!conflicts.isEmpty()) {
            throw new ScheduleConflictException("Нельзя разместить " + lesson.shortDescription()
                    + " в ячейке " + slot + ": " + conflicts.get(0).message(), conflicts);
        }
        schedule.add(lesson);
        return lesson;
    }

    /**
     * Переносит занятие. При отказе расписание не меняется.
     *
     * @param lesson переносимое занятие
     * @param slot   новая ячейка
     * @param room   новая аудитория
     * @return перенесённое занятие
     * @throws ScheduleException         если занятия нет в расписании или цель вне факультета
     * @throws ScheduleConflictException если в новом месте возникают жёсткие конфликты
     */
    public Lesson move(Lesson lesson, TimeSlot slot, Room room) {
        if (!schedule.contains(lesson)) {
            throw new ScheduleException("Занятия нет в расписании: " + lesson.shortDescription());
        }
        Lesson moved = new Lesson(lesson.load(), slot, room);
        schedule.requireValid(moved);
        schedule.remove(lesson);
        List<Conflict> conflicts = checker.checkCandidate(schedule, moved);
        if (!conflicts.isEmpty()) {
            schedule.add(lesson);
            throw new ScheduleConflictException("Нельзя перенести " + lesson.shortDescription()
                    + " в ячейку " + slot + ": " + conflicts.get(0).message(), conflicts);
        }
        schedule.add(moved);
        return moved;
    }

    /**
     * @param lesson занятие
     * @return {@code true}, если занятие было удалено
     */
    public boolean remove(Lesson lesson) {
        return schedule.remove(lesson);
    }

    /**
     * @param load нагрузка
     * @param slot ячейка
     * @param room аудитория
     * @return жёсткие конфликты, которые возникли бы при размещении (пусто — можно ставить)
     */
    public List<Conflict> explain(Load load, TimeSlot slot, Room room) {
        return checker.checkCandidate(schedule, new Lesson(load, slot, room));
    }

    /**
     * @param load нагрузка
     * @param slot ячейка
     * @param room аудитория
     * @return {@code true}, если размещение не создаёт жёстких конфликтов
     */
    public boolean canPlace(Load load, TimeSlot slot, Room room) {
        return explain(load, slot, room).isEmpty();
    }

    /**
     * @param load нагрузка
     * @param slot ячейка
     * @return аудитории факультета, в которых пару можно поставить без конфликтов
     */
    public List<Room> availableRooms(Load load, TimeSlot slot) {
        return schedule.faculty().rooms().stream().filter(r -> canPlace(load, slot, r)).toList();
    }
}
