package schedule.model;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Единица учебной нагрузки: преподаватель ведёт предмет определённого вида
 * для одной группы или (для лекции) для потока групп, заданное число пар в неделю.
 *
 * @param id           уникальный идентификатор
 * @param subject      предмет
 * @param teacher      преподаватель
 * @param type         вид занятия
 * @param groups       группы (для не-лекций — ровно одна); хранятся упорядоченно
 * @param pairsPerWeek число пар в неделю
 */
public record Load(String id, Subject subject, Teacher teacher, LessonType type,
                    Set<Group> groups, int pairsPerWeek) {
    public Load {
        Validation.text(id, "id");
        Objects.requireNonNull(subject, "subject");
        Objects.requireNonNull(teacher, "teacher");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(groups, "groups");
        if (groups.isEmpty()) {
            throw new IllegalArgumentException("У нагрузки должна быть хотя бы одна группа");
        }
        if (groups.size() > 1 && !type.allowsStream()) {
            throw new IllegalArgumentException(type.title() + " нельзя проводить для потока групп");
        }
        Validation.positive(pairsPerWeek, "pairsPerWeek");
        groups = Collections.unmodifiableSet(new TreeSet<>(groups));
    }

    /** @return общее число студентов во всех группах нагрузки */
    public int totalStudents() {
        return groups.stream().mapToInt(Group::size).sum();
    }

    /**
     * @param group группа
     * @return {@code true}, если группа входит в нагрузку
     */
    public boolean involves(Group group) {
        return groups.contains(group);
    }

    @Override
    public String toString() {
        return id + ": " + subject + " (" + type.title() + ", " + teacher + ")";
    }
}
