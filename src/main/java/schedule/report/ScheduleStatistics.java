package schedule.report;

import schedule.core.Lesson;
import schedule.core.Schedule;
import schedule.model.Faculty;
import schedule.model.Group;
import schedule.model.LessonType;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.Teacher;
import schedule.rules.ConflictChecker;

import java.time.DayOfWeek;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Агрегаты по расписанию, посчитанные через Stream API: нагрузка преподавателей,
 * распределение по дням, загрузка аудиторий, окна групп, полнота размещения.
 * Ничего не печатает.
 */
public final class ScheduleStatistics {
    private static final Comparator<Teacher> TEACHER_ORDER =
            Comparator.comparing(Teacher::name).thenComparing(Teacher::id);

    private final Schedule schedule;
    private final Faculty faculty;
    private final ConflictChecker checker = new ConflictChecker();

    /**
     * @param schedule анализируемое расписание
     */
    public ScheduleStatistics(Schedule schedule) {
        this.schedule = schedule;
        this.faculty = schedule.faculty();
    }

    /** @return число размещённых пар у каждого преподавателя, имеющего занятия (по фамилии) */
    public Map<Teacher, Long> pairsByTeacher() {
        return schedule.lessons().stream().collect(Collectors.groupingBy(Lesson::teacher,
                () -> new TreeMap<>(TEACHER_ORDER), Collectors.counting()));
    }

    /** @return число пар у каждой группы, имеющей занятия (поток считается каждой группе) */
    public Map<Group, Long> pairsByGroup() {
        return schedule.lessons().stream().flatMap(l -> l.groups().stream())
                .collect(Collectors.groupingBy(Function.identity(), TreeMap::new, Collectors.counting()));
    }

    /** @return число занятий по дням недели */
    public Map<DayOfWeek, Long> lessonsByDay() {
        return schedule.lessons().stream().collect(Collectors.groupingBy(l -> l.slot().day(),
                TreeMap::new, Collectors.counting()));
    }

    /** @return число занятий по видам */
    public Map<LessonType, Long> lessonsByType() {
        return schedule.lessons().stream().collect(Collectors.groupingBy(Lesson::type,
                () -> new EnumMap<>(LessonType.class), Collectors.counting()));
    }

    /** @return доля занятых ячеек недели для каждой аудитории факультета (0..1) */
    public Map<Room, Double> roomUtilization() {
        Map<Room, Long> counts = schedule.lessons().stream()
                .collect(Collectors.groupingBy(Lesson::room, Collectors.counting()));
        int total = faculty.grid().size();
        return faculty.rooms().stream().collect(Collectors.toMap(Function.identity(),
                r -> counts.getOrDefault(r, 0L) / (double) total, (a, b) -> a, LinkedHashMap::new));
    }

    /** @return число окон за неделю для каждой группы факультета */
    public Map<Group, Integer> windowsByGroup() {
        return faculty.groups().stream().collect(Collectors.toMap(Function.identity(),
                g -> checker.countWindows(schedule, g), (a, b) -> a, LinkedHashMap::new));
    }

    /** @return группы, разбитые на «с окнами» ({@code true}) и «без окон» ({@code false}) */
    public Map<Boolean, List<Group>> groupsPartitionedByWindows() {
        return faculty.groups().stream()
                .collect(Collectors.partitioningBy(g -> checker.countWindows(schedule, g) > 0));
    }

    /**
     * @param n сколько преподавателей вернуть
     * @return n самых загруженных преподавателей; при равенстве — по фамилии
     */
    public List<Map.Entry<Teacher, Long>> topTeachers(int n) {
        Comparator<Map.Entry<Teacher, Long>> byLoad = Map.Entry.comparingByValue(Comparator.reverseOrder());
        return pairsByTeacher().entrySet().stream()
                .sorted(byLoad.thenComparing(e -> e.getKey().name()))
                .limit(n)
                .toList();
    }

    /** @return день с наибольшим числом занятий (при равенстве — более ранний) */
    public Optional<DayOfWeek> busiestDay() {
        Comparator<Map.Entry<DayOfWeek, Long>> cmp = Map.Entry.<DayOfWeek, Long>comparingByValue()
                .thenComparing(Map.Entry.<DayOfWeek, Long>comparingByKey().reversed());
        return lessonsByDay().entrySet().stream().max(cmp).map(Map.Entry::getKey);
    }

    /** @return средняя заполненность аудиторий (студентов / мест) по всем занятиям */
    public OptionalDouble averageOccupancy() {
        return schedule.lessons().stream()
                .mapToDouble(l -> l.load().totalStudents() / (double) l.room().capacity())
                .average();
    }

    /** @return сколько пар ещё не размещено у каждой нагрузки, где остаток положителен */
    public Map<Load, Integer> unplacedByLoad() {
        return faculty.curriculum().loads().stream()
                .filter(l -> schedule.remaining(l) > 0)
                .collect(Collectors.toMap(Function.identity(), schedule::remaining,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** @return общее число неразмещённых пар */
    public int unplacedPairs() {
        return unplacedByLoad().values().stream().mapToInt(Integer::intValue).sum();
    }

    /** @return доля размещённых пар от плана (1.0, если план пуст) */
    public double fillRatio() {
        int planned = faculty.curriculum().totalPairs();
        return planned == 0 ? 1.0 : 1.0 - unplacedPairs() / (double) planned;
    }
}
