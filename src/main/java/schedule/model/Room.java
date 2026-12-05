package schedule.model;

/**
 * Аудитория.
 *
 * @param id       уникальный идентификатор
 * @param name     номер или название
 * @param capacity вместимость (число мест)
 * @param kind     вид аудитории
 */
public record Room(String id, String name, int capacity, RoomKind kind) {
    public Room {
        Validation.text(id, "id");
        Validation.text(name, "name");
        Validation.positive(capacity, "capacity");
        java.util.Objects.requireNonNull(kind, "kind");
    }

    @Override
    public String toString() {
        return name;
    }
}
