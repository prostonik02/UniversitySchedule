package schedule.rules;

import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Group;
import schedule.model.Load;
import schedule.model.TimeSlot;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Проверка правил расписания: преподаватель, группа, аудитория, вместимость,
 * вид аудитории, превышение нагрузки (жёсткие) и окна групп (мягкие).
 * Класс без состояния и без вывода.
 */
public final class ConflictChecker {

    /**
     * Жёсткие конфликты, которые возникнут при добавлении занятия в расписание.
     * Занятие, которое уже стоит в расписании, считается занятым местом: повторное
     * размещение такого же занятия даёт конфликты. При переносе занятие сначала снимают.
     *
     * @param schedule расписание
     * @param candidate проверяемое занятие
     * @return список конфликтов; пустой, если занятие можно ставить
     */
    public List<Conflict> checkCandidate(Schedule schedule, Lesson candidate) {
        List<Conflict> result = new ArrayList<>(singleConflicts(candidate));
        for (Lesson other : schedule.lessonsAt(candidate.slot())) {
            result.addAll(pairConflicts(other, candidate));
        }
        int placed = schedule.placedCount(candidate.load());
        if (placed >= candidate.load().pairsPerWeek()) {
            result.add(new Conflict(ConflictKind.LOAD_EXCEEDED, candidate.slot(), List.of(candidate),
                    "Все " + candidate.load().pairsPerWeek() + " пар нагрузки " + candidate.load().id() + " уже размещены"));
        }
        return result;
    }

    /**
     * Все конфликты расписания, жёсткие и мягкие.
     *
     * @param schedule расписание
     * @return конфликты в детерминированном порядке
     */
    public List<Conflict> findAll(Schedule schedule) {
        List<Conflict> result = new ArrayList<>();
        List<Lesson> all = schedule.lessons();
        all.forEach(l -> result.addAll(singleConflicts(l)));

        Map<TimeSlot, List<Lesson>> bySlot = all.stream()
                .collect(Collectors.groupingBy(Lesson::slot, TreeMap::new, Collectors.toList()));
        bySlot.values().forEach(list -> {
            for (int i = 0; i < list.size(); i++) {
                for (int j = i + 1; j < list.size(); j++) {
                    result.addAll(pairConflicts(list.get(i), list.get(j)));
                }
            }
        });

        Map<Load, List<Lesson>> byLoad = all.stream()
                .collect(Collectors.groupingBy(Lesson::load, LinkedHashMap::new, Collectors.toList()));
        byLoad.forEach((load, list) -> {
            if (list.size() > load.pairsPerWeek()) {
                result.add(new Conflict(ConflictKind.LOAD_EXCEEDED, list.get(list.size() - 1).slot(), list,
                        "Нагрузка " + load.id() + ": размещено " + list.size() + " пар при плане " + load.pairsPerWeek()));
            }
        });

        for (Group group : schedule.faculty().groups()) {
            result.addAll(windowConflicts(schedule, group));
        }
        return result;
    }

    /**
     * @param schedule расписание
     * @return только жёсткие конфликты
     */
    public List<Conflict> findHard(Schedule schedule) {
        return findAll(schedule).stream().filter(Conflict::isHard).toList();
    }

    /**
     * Окна группы: свободные пары между первой и последней парой одного дня.
     *
     * @param schedule расписание
     * @param group    группа
     * @return по одному мягкому конфликту на каждый день с окнами
     */
    public List<Conflict> windowConflicts(Schedule schedule, Group group) {
        Map<DayOfWeek, List<Lesson>> byDay = schedule.lessonsOfGroup(group).stream()
                .collect(Collectors.groupingBy(l -> l.slot().day(), TreeMap::new, Collectors.toList()));
        List<Conflict> result = new ArrayList<>();
        byDay.forEach((day, lessons) -> {
            TreeSet<Integer> pairs = occupiedPairs(lessons);
            int windows = windows(pairs);
            if (windows > 0) {
                int gap = pairs.first();
                while (pairs.contains(gap)) {
                    gap++;
                }
                result.add(new Conflict(ConflictKind.GROUP_WINDOW, new TimeSlot(day, gap), lessons,
                        "У группы " + group.name() + " в " + TimeSlot.fullDayName(day).toLowerCase() + " окон: " + windows));
            }
        });
        return result;
    }

    /**
     * @param schedule расписание
     * @param group    группа
     * @return общее число окон группы за неделю
     */
    public int countWindows(Schedule schedule, Group group) {
        return schedule.lessonsOfGroup(group).stream()
                .collect(Collectors.groupingBy(l -> l.slot().day(), Collectors.toList()))
                .values().stream()
                .mapToInt(lessons -> windows(occupiedPairs(lessons)))
                .sum();
    }

    private static TreeSet<Integer> occupiedPairs(Collection<Lesson> lessons) {
        return lessons.stream().map(l -> l.slot().pair()).collect(Collectors.toCollection(TreeSet::new));
    }

    private static int windows(TreeSet<Integer> pairs) {
        return pairs.last() - pairs.first() + 1 - pairs.size();
    }

    /** Конфликты, зависящие от одного занятия: вместимость и вид аудитории. */
    private List<Conflict> singleConflicts(Lesson lesson) {
        List<Conflict> result = new ArrayList<>();
        int students = lesson.load().totalStudents();
        if (lesson.room().capacity() < students) {
            result.add(new Conflict(ConflictKind.ROOM_CAPACITY, lesson.slot(), List.of(lesson),
                    "В аудитории " + lesson.room().name() + " " + lesson.room().capacity()
                            + " мест, а студентов " + students));
        }
        if (!lesson.type().suits(lesson.room().kind())) {
            result.add(new Conflict(ConflictKind.ROOM_KIND, lesson.slot(), List.of(lesson),
                    lesson.type().title() + " нельзя проводить в аудитории «" + lesson.room().name()
                            + "» (" + lesson.room().kind().title() + ")"));
        }
        return result;
    }

    /** Конфликты двух занятий в одной ячейке: преподаватель, аудитория, группа. */
    private List<Conflict> pairConflicts(Lesson a, Lesson b) {
        List<Conflict> result = new ArrayList<>();
        List<Lesson> pair = List.of(a, b);
        if (a.teacher().equals(b.teacher())) {
            result.add(new Conflict(ConflictKind.TEACHER_BUSY, a.slot(), pair,
                    "Преподаватель " + a.teacher().name() + " ведёт два занятия одновременно (" + a.slot() + ")"));
        }
        if (a.room().equals(b.room())) {
            result.add(new Conflict(ConflictKind.ROOM_BUSY, a.slot(), pair,
                    "Аудитория " + a.room().name() + " занята двумя занятиями (" + a.slot() + ")"));
        }
        TreeSet<Group> shared = new TreeSet<>(a.groups());
        shared.retainAll(b.groups());
        if (!shared.isEmpty()) {
            String names = shared.stream().map(Group::name).collect(Collectors.joining(", "));
            result.add(new Conflict(ConflictKind.GROUP_BUSY, a.slot(), pair,
                    "У групп(ы) " + names + " два занятия одновременно (" + a.slot() + ")"));
        }
        return result;
    }
}
