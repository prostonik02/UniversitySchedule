package schedule.model;

/**
 * Преподаватель.
 *
 * @param id               уникальный идентификатор
 * @param name             ФИО (или фамилия) для отображения
 * @param maxPairsPerWeek  максимальная недельная нагрузка в парах
 */
public record Teacher(String id, String name, int maxPairsPerWeek) {
    public Teacher {
        Validation.text(id, "id");
        Validation.text(name, "name");
        Validation.positive(maxPairsPerWeek, "maxPairsPerWeek");
    }

    @Override
    public String toString() {
        return name;
    }
}
