package schedule.sim;

import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Faculty;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.TimeSlot;
import schedule.rules.ScheduleEditor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Базовая симуляция: расставляет пары случайно среди допустимых вариантов.
 * Служит прогоном механики и точкой сравнения для будущих алгоритмов.
 * Все случайные выборы делаются одним переданным генератором.
 */
public final class RandomFiller {
    private final Random random;

    /**
     * @param random единственный источник случайности
     */
    public RandomFiller(Random random) {
        this.random = random;
    }

    /**
     * Размещает нагрузки в случайном порядке; пара без допустимого места остаётся неразмещённой.
     *
     * @param faculty факультет
     * @return расписание без жёстких конфликтов (возможно, неполное)
     */
    public Schedule fill(Faculty faculty) {
        Schedule schedule = new Schedule(faculty);
        ScheduleEditor editor = new ScheduleEditor(schedule);
        List<Load> order = new ArrayList<>(faculty.curriculum().loads());
        Collections.shuffle(order, random);
        List<TimeSlot> slots = faculty.grid().slots();
        for (Load load : order) {
            for (int i = 0; i < load.pairsPerWeek(); i++) {
                List<Lesson> candidates = new ArrayList<>();
                for (TimeSlot slot : slots) {
                    for (Room room : editor.availableRooms(load, slot)) {
                        candidates.add(new Lesson(load, slot, room));
                    }
                }
                if (candidates.isEmpty()) {
                    break;
                }
                Lesson chosen = candidates.get(random.nextInt(candidates.size()));
                editor.place(chosen.load(), chosen.slot(), chosen.room());
            }
        }
        return schedule;
    }
}
