package schedule.model;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Учебный план: набор единиц нагрузки факультета и агрегаты по нему. */
public final class Curriculum {
    private final List<Load> loads;
    private final Map<String, Load> byId;

    /**
     * Создаёт учебный план.
     *
     * @param loads нагрузки
     * @throws IllegalArgumentException если идентификаторы нагрузок повторяются
     */
    public Curriculum(Collection<Load> loads) {
        this.loads = List.copyOf(loads);
        Map<String, Load> map = new LinkedHashMap<>();
        for (Load load : this.loads) {
            if (map.put(load.id(), load) != null) {
                throw new IllegalArgumentException("Повторяющийся идентификатор нагрузки: " + load.id());
            }
        }
        this.byId = Collections.unmodifiableMap(map);
    }

    /** @return все нагрузки в порядке добавления */
    public List<Load> loads() {
        return loads;
    }

    /**
     * @param id идентификатор нагрузки
     * @return нагрузка, если найдена
     */
    public Optional<Load> find(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    /**
     * @param load нагрузка
     * @return {@code true}, если именно такая нагрузка есть в плане
     */
    public boolean contains(Load load) {
        return load.equals(byId.get(load.id()));
    }

    /**
     * @param group группа
     * @return нагрузки, в которых участвует группа
     */
    public List<Load> loadsOfGroup(Group group) {
        return loads.stream().filter(l -> l.involves(group)).toList();
    }

    /**
     * @param teacher преподаватель
     * @return нагрузки преподавателя
     */
    public List<Load> loadsOfTeacher(Teacher teacher) {
        return loads.stream().filter(l -> l.teacher().equals(teacher)).toList();
    }

    /**
     * @param group группа
     * @return число пар в неделю у группы (лекции потока считаются каждой группе)
     */
    public int pairsPerWeekOfGroup(Group group) {
        return loadsOfGroup(group).stream().mapToInt(Load::pairsPerWeek).sum();
    }

    /** @return суммарное число пар в неделю по плану (поток считается один раз) */
    public int totalPairs() {
        return loads.stream().mapToInt(Load::pairsPerWeek).sum();
    }

    /** @return недельная нагрузка каждого преподавателя в парах */
    public Map<Teacher, Integer> pairsByTeacher() {
        return loads.stream().collect(Collectors.groupingBy(Load::teacher, LinkedHashMap::new,
                Collectors.summingInt(Load::pairsPerWeek)));
    }

    /** @return преподаватели, у которых нагрузка превышает допустимую */
    public List<Teacher> overloadedTeachers() {
        return pairsByTeacher().entrySet().stream()
                .filter(e -> e.getValue() > e.getKey().maxPairsPerWeek())
                .map(Map.Entry::getKey)
                .toList();
    }
}
