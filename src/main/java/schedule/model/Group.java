package schedule.model;

import java.util.List;

/**
 * Учебная группа со списком студентов. Равенство и порядок определяются
 * идентификатором, поэтому группу безопасно использовать как ключ словаря
 * и элемент множества.
 */
public final class Group implements Comparable<Group> {
    private final String id;
    private final String name;
    private final int course;
    private final List<Student> students;

    /**
     * Создаёт группу.
     *
     * @param id       уникальный идентификатор
     * @param name     название группы
     * @param course   курс (1–6)
     * @param students студенты группы
     * @throws IllegalArgumentException если курс вне диапазона или поля пустые
     */
    public Group(String id, String name, int course, List<Student> students) {
        this.id = Validation.text(id, "id");
        this.name = Validation.text(name, "name");
        if (course < 1 || course > 6) {
            throw new IllegalArgumentException("Курс должен быть от 1 до 6: " + course);
        }
        this.course = course;
        this.students = List.copyOf(students);
    }

    /** @return идентификатор */
    public String id() {
        return id;
    }

    /** @return название */
    public String name() {
        return name;
    }

    /** @return курс */
    public int course() {
        return course;
    }

    /** @return неизменяемый список студентов */
    public List<Student> students() {
        return students;
    }

    /** @return число студентов */
    public int size() {
        return students.size();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Group g && g.id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public int compareTo(Group other) {
        return id.compareTo(other.id);
    }

    @Override
    public String toString() {
        return name;
    }
}
