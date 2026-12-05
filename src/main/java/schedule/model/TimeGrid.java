package schedule.model;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

/**
 * Сетка занятий: учебные дни и число пар в день.
 *
 * @param days        учебные дни (хранятся без повторов, по возрастанию)
 * @param pairsPerDay число пар в день
 */
public record TimeGrid(List<DayOfWeek> days, int pairsPerDay) {
    public TimeGrid {
        if (days == null || days.isEmpty()) {
            throw new IllegalArgumentException("Нужен хотя бы один учебный день");
        }
        Validation.positive(pairsPerDay, "pairsPerDay");
        days = days.stream().distinct().sorted().toList();
    }

    /** @return стандартная сетка: пять дней (Пн–Пт), шесть пар в день */
    public static TimeGrid standard() {
        return new TimeGrid(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY), 6);
    }

    /** @return все ячейки сетки по порядку */
    public List<TimeSlot> slots() {
        List<TimeSlot> result = new ArrayList<>();
        for (DayOfWeek day : days) {
            for (int p = 1; p <= pairsPerDay; p++) {
                result.add(new TimeSlot(day, p));
            }
        }
        return result;
    }

    /** @return число ячеек в неделе */
    public int size() {
        return days.size() * pairsPerDay;
    }

    /**
     * @param slot ячейка
     * @return {@code true}, если ячейка принадлежит сетке
     */
    public boolean contains(TimeSlot slot) {
        return days.contains(slot.day()) && slot.pair() <= pairsPerDay;
    }
}
