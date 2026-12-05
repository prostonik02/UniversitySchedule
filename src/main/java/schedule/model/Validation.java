package schedule.model;

/** Проверки аргументов конструкторов модели (пакетный уровень). */
final class Validation {
    private Validation() {
    }

    static String text(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле «" + field + "» не должно быть пустым");
        }
        return value;
    }

    static int positive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException("Поле «" + field + "» должно быть положительным: " + value);
        }
        return value;
    }
}
