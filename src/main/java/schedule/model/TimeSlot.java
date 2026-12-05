package schedule.model;

import java.time.DayOfWeek;

/**
 * Ячейка сетки: день недели и номер пары. Упорядочена по дню, затем по номеру пары.
 *
 * @param day  день недели
 * @param pair номер пары в дне, начиная с 1
 */
public record TimeSlot(DayOfWeek day, int pair) implements Comparable<TimeSlot> {
    private static final String[] SHORT = {"Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"};
    private static final String[] FULL = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};

    public TimeSlot {
        java.util.Objects.requireNonNull(day, "day");
        Validation.positive(pair, "pair");
    }

    @Override
    public int compareTo(TimeSlot o) {
        int byDay = day.compareTo(o.day);
        return byDay != 0 ? byDay : Integer.compare(pair, o.pair);
    }

    /**
     * @param day день недели
     * @return сокращённое русское название ("Пн")
     */
    public static String shortDayName(DayOfWeek day) {
        return SHORT[day.ordinal()];
    }

    /**
     * @param day день недели
     * @return полное русское название ("Понедельник")
     */
    public static String fullDayName(DayOfWeek day) {
        return FULL[day.ordinal()];
    }

    @Override
    public String toString() {
        return shortDayName(day) + ", " + pair + " пара";
    }
}
