package schedule.core;

import schedule.model.Faculty;
import schedule.model.Group;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.Teacher;
import schedule.model.TimeSlot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Расписание факультета: набор размещённых занятий с индексом по ячейкам.
 * Сам класс проверяет только ссылочную целостность (ячейка в сетке, нагрузка и
 * аудитория принадлежат факультету). Конфликты ищет {@code ConflictChecker},
 * а проверяемые операции изменения даёт {@code ScheduleEditor}.
 * Класс ничего не печатает.
 */
public final class Schedule {
    private final Faculty faculty;
    private final Set<Lesson> lessons = new LinkedHashSet<>();
    private final Map<TimeSlot, List<Lesson>> bySlot = new HashMap<>();

    /**
     * @param faculty факультет, для которого составляется расписание
     */
    public Schedule(Faculty faculty) {
        this.faculty = java.util.Objects.requireNonNull(faculty, "faculty");
    }

    /** @return факультет */
    public Faculty faculty() {
        return faculty;
    }

    /**
     * Проверяет ссылочную целостность занятия.
     *
     * @param lesson занятие
     * @throws ScheduleException если ячейка вне сетки, нагрузка или аудитория не принадлежат факультету
     */
    public void requireValid(Lesson lesson) {
        if (!faculty.grid().contains(lesson.slot())) {
            throw new ScheduleException("Ячейка вне сетки занятий: " + lesson.slot());
        }
        if (!faculty.curriculum().contains(lesson.load())) {
            throw new ScheduleException("Нагрузка не входит в учебный план: " + lesson.load().id());
        }
        if (!faculty.rooms().contains(lesson.room())) {
            throw new ScheduleException("Аудитория не принадлежит факультету: " + lesson.room().id());
        }
    }

    /**
     * Добавляет занятие без проверки конфликтов (для загрузки и тестов конфликтов).
     *
     * @param lesson занятие
     * @throws ScheduleException при нарушении ссылочной целостности или повторном добавлении
     */
    public void add(Lesson lesson) {
        requireValid(lesson);
        if (!lessons.add(lesson)) {
            throw new ScheduleException("Занятие уже есть в расписании: " + lesson.shortDescription());
        }
        bySlot.computeIfAbsent(lesson.slot(), k -> new ArrayList<>()).add(lesson);
    }

    /**
     * Удаляет занятие.
     *
     * @param lesson занятие
     * @return {@code true}, если занятие было в расписании
     */
    public boolean remove(Lesson lesson) {
        if (!lessons.remove(lesson)) {
            return false;
        }
        List<Lesson> list = bySlot.get(lesson.slot());
        list.remove(lesson);
        if (list.isEmpty()) {
            bySlot.remove(lesson.slot());
        }
        return true;
    }

    /**
     * @param lesson занятие
     * @return {@code true}, если занятие есть в расписании
     */
    public boolean contains(Lesson lesson) {
        return lessons.contains(lesson);
    }

    /** @return число занятий */
    public int size() {
        return lessons.size();
    }

    /** @return все занятия, упорядоченные по времени */
    public List<Lesson> lessons() {
        return lessons.stream().sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param slot ячейка
     * @return занятия в ячейке
     */
    public List<Lesson> lessonsAt(TimeSlot slot) {
        return bySlot.getOrDefault(slot, List.of()).stream().sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param group группа
     * @return занятия группы по времени
     */
    public List<Lesson> lessonsOfGroup(Group group) {
        return lessons.stream().filter(l -> l.groups().contains(group)).sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param teacher преподаватель
     * @return занятия преподавателя по времени
     */
    public List<Lesson> lessonsOfTeacher(Teacher teacher) {
        return lessons.stream().filter(l -> l.teacher().equals(teacher)).sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param room аудитория
     * @return занятия в аудитории по времени
     */
    public List<Lesson> lessonsInRoom(Room room) {
        return lessons.stream().filter(l -> l.room().equals(room)).sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param load нагрузка
     * @return размещённые занятия этой нагрузки
     */
    public List<Lesson> lessonsOfLoad(Load load) {
        return lessons.stream().filter(l -> l.load().equals(load)).sorted(Lesson.BY_TIME).toList();
    }

    /**
     * @param load нагрузка
     * @return сколько пар нагрузки уже размещено
     */
    public int placedCount(Load load) {
        return (int) lessons.stream().filter(l -> l.load().equals(load)).count();
    }

    /**
     * @param load нагрузка
     * @return сколько пар нагрузки ещё осталось разместить (не меньше нуля)
     */
    public int remaining(Load load) {
        return Math.max(0, load.pairsPerWeek() - placedCount(load));
    }

    /** @return независимая копия расписания */
    public Schedule copy() {
        Schedule copy = new Schedule(faculty);
        lessons.forEach(copy::add);
        return copy;
    }
}
