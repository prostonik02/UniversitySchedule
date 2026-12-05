package schedule.rules;

import schedule.core.Lesson;
import schedule.model.TimeSlot;

import java.util.List;

/**
 * Найденный конфликт.
 *
 * @param kind    вид
 * @param slot    ячейка, в которой он возник
 * @param lessons занятия, участвующие в конфликте
 * @param message пояснение
 */
public record Conflict(ConflictKind kind, TimeSlot slot, List<Lesson> lessons, String message) {
    public Conflict {
        lessons = List.copyOf(lessons);
    }

    /** @return {@code true}, если конфликт жёсткий */
    public boolean isHard() {
        return kind.isHard();
    }
}
