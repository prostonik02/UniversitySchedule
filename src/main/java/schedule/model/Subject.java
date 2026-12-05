package schedule.model;

/**
 * Учебный предмет.
 *
 * @param id   уникальный идентификатор
 * @param name название предмета
 */
public record Subject(String id, String name) {
    public Subject {
        Validation.text(id, "id");
        Validation.text(name, "name");
    }

    @Override
    public String toString() {
        return name;
    }
}
