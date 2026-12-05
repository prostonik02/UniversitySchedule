package schedule.model;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Факультет: все исходные данные для расписания. Неизменяем; при создании
 * проверяет, что нагрузки ссылаются только на известных преподавателей и группы.
 */
public final class Faculty {
    private final String name;
    private final TimeGrid grid;
    private final List<Group> groups;
    private final List<Teacher> teachers;
    private final List<Room> rooms;
    private final Curriculum curriculum;

    /**
     * Создаёт факультет.
     *
     * @param name       название
     * @param grid       сетка занятий
     * @param groups     группы
     * @param teachers   преподаватели
     * @param rooms      аудитории
     * @param curriculum учебный план
     * @throws IllegalArgumentException при повторяющихся идентификаторах или чужих ссылках в плане
     */
    public Faculty(String name, TimeGrid grid, List<Group> groups, List<Teacher> teachers,
                   List<Room> rooms, Curriculum curriculum) {
        this.name = Validation.text(name, "name");
        this.grid = Objects.requireNonNull(grid, "grid");
        this.groups = List.copyOf(groups);
        this.teachers = List.copyOf(teachers);
        this.rooms = List.copyOf(rooms);
        this.curriculum = Objects.requireNonNull(curriculum, "curriculum");
        ensureUnique("групп", this.groups.stream().map(Group::id));
        ensureUnique("преподавателей", this.teachers.stream().map(Teacher::id));
        ensureUnique("аудиторий", this.rooms.stream().map(Room::id));
        Set<Group> groupSet = new HashSet<>(this.groups);
        Set<Teacher> teacherSet = new HashSet<>(this.teachers);
        for (Load load : curriculum.loads()) {
            if (!teacherSet.contains(load.teacher())) {
                throw new IllegalArgumentException("Нагрузка " + load.id() + " ссылается на неизвестного преподавателя");
            }
            if (!groupSet.containsAll(load.groups())) {
                throw new IllegalArgumentException("Нагрузка " + load.id() + " ссылается на неизвестную группу");
            }
        }
    }

    private static void ensureUnique(String what, Stream<String> ids) {
        Set<String> seen = new HashSet<>();
        ids.forEach(id -> {
            if (!seen.add(id)) {
                throw new IllegalArgumentException("Повторяющийся идентификатор среди " + what + ": " + id);
            }
        });
    }

    /** @return название факультета */
    public String name() {
        return name;
    }

    /** @return сетка занятий */
    public TimeGrid grid() {
        return grid;
    }

    /** @return группы */
    public List<Group> groups() {
        return groups;
    }

    /** @return преподаватели */
    public List<Teacher> teachers() {
        return teachers;
    }

    /** @return аудитории */
    public List<Room> rooms() {
        return rooms;
    }

    /** @return учебный план */
    public Curriculum curriculum() {
        return curriculum;
    }
}
