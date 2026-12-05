package schedule.core;

import schedule.model.Group;
import schedule.model.LessonType;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.Subject;
import schedule.model.Teacher;
import schedule.model.TimeSlot;

import java.util.Comparator;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Размещённое занятие: одна пара из нагрузки, поставленная в ячейку сетки в аудиторию.
 *
 * @param load нагрузка, к которой относится занятие
 * @param slot ячейка сетки
 * @param room аудитория
 */
public record Lesson(Load load, TimeSlot slot, Room room) {
    /** Порядок по времени, затем по идентификатору нагрузки и аудитории. */
    public static final Comparator<Lesson> BY_TIME = Comparator.comparing(Lesson::slot)
            .thenComparing(l -> l.load().id())
            .thenComparing(l -> l.room().id());

    public Lesson {
        Objects.requireNonNull(load, "load");
        Objects.requireNonNull(slot, "slot");
        Objects.requireNonNull(room, "room");
    }

    /** @return преподаватель */
    public Teacher teacher() {
        return load.teacher();
    }

    /** @return группы занятия */
    public Set<Group> groups() {
        return load.groups();
    }

    /** @return предмет */
    public Subject subject() {
        return load.subject();
    }

    /** @return вид занятия */
    public LessonType type() {
        return load.type();
    }

    /** @return названия групп через запятую */
    public String groupNames() {
        return groups().stream().map(Group::name).collect(Collectors.joining(", "));
    }

    /** @return краткое описание: предмет, вид, группы */
    public String shortDescription() {
        return subject().name() + " (" + type().title() + ", " + groupNames() + ")";
    }
}
