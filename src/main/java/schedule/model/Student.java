package schedule.model;

/**
 * Студент.
 *
 * @param id   уникальный идентификатор
 * @param name имя для отображения
 */
public record Student(String id, String name) {
    public Student {
        Validation.text(id, "id");
        Validation.text(name, "name");
    }
}
