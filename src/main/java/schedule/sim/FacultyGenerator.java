package schedule.sim;

import schedule.model.Curriculum;
import schedule.model.Faculty;
import schedule.model.Group;
import schedule.model.LessonType;
import schedule.model.Load;
import schedule.model.Room;
import schedule.model.RoomKind;
import schedule.model.Student;
import schedule.model.Subject;
import schedule.model.Teacher;
import schedule.model.TimeGrid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Генератор исходных данных факультета. Все случайные величины берутся из
 * одного переданного генератора, поэтому один и тот же посев даёт один и тот же факультет.
 */
public final class FacultyGenerator {
    private static final List<String> SURNAMES = List.of("Иванов", "Петров", "Сидоров", "Кузнецов",
            "Смирнов", "Попов", "Васильев", "Соколов", "Михайлов", "Новиков", "Фёдоров", "Морозов");
    private static final List<String> FIRST_NAMES = List.of("Алексей", "Мария", "Дмитрий", "Анна",
            "Сергей", "Елена", "Иван", "Ольга", "Андрей", "Наталья");
    private static final List<Subject> SUBJECTS;

    static {
        List<String> names = List.of("Математический анализ", "Алгебра", "Программирование", "Физика",
                "Базы данных", "Алгоритмы", "Английский язык", "Дискретная математика",
                "Операционные системы", "Теория вероятностей");
        List<Subject> list = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            list.add(new Subject("SUB" + (i + 1), names.get(i)));
        }
        SUBJECTS = List.copyOf(list);
    }

    /**
     * Параметры генерации.
     *
     * @param courses           число курсов
     * @param groupsPerCourse   групп на курсе
     * @param minStudents       минимум студентов в группе
     * @param maxStudents       максимум студентов в группе
     * @param teachers          число преподавателей
     * @param subjectsPerCourse предметов на курсе
     * @param lectureHalls      лекционных аудиторий
     * @param classrooms        обычных аудиторий
     * @param labs              лабораторий
     */
    public record Config(int courses, int groupsPerCourse, int minStudents, int maxStudents,
                         int teachers, int subjectsPerCourse, int lectureHalls, int classrooms, int labs) {
        public Config {
            if (courses < 1 || groupsPerCourse < 1 || teachers < 1 || subjectsPerCourse < 1
                    || lectureHalls < 1 || classrooms < 1 || labs < 1) {
                throw new IllegalArgumentException("Все количества должны быть положительными");
            }
            if (minStudents < 1 || maxStudents < minStudents) {
                throw new IllegalArgumentException("Некорректный диапазон числа студентов");
            }
        }

        /** @return небольшой факультет: 2 курса по 2 группы */
        public static Config defaults() {
            return new Config(2, 2, 18, 28, 8, 3, 2, 4, 2);
        }
    }

    private final Random random;

    /**
     * @param random единственный источник случайности
     */
    public FacultyGenerator(Random random) {
        this.random = random;
    }

    /**
     * Генерирует факультет.
     *
     * @param cfg параметры
     * @return факультет с группами, преподавателями, аудиториями и учебным планом
     * @throws IllegalArgumentException если предметов на курсе больше, чем есть в справочнике
     */
    public Faculty generate(Config cfg) {
        if (cfg.subjectsPerCourse() > SUBJECTS.size()) {
            throw new IllegalArgumentException("Предметов в справочнике всего " + SUBJECTS.size());
        }
        List<Teacher> teachers = new ArrayList<>();
        for (int i = 0; i < cfg.teachers(); i++) {
            String name = SURNAMES.get(i % SURNAMES.size()) + (i >= SURNAMES.size() ? " " + (i / SURNAMES.size() + 1) : "");
            teachers.add(new Teacher("T" + (i + 1), name, 16 + random.nextInt(7)));
        }

        List<Group> groups = new ArrayList<>();
        Map<Integer, List<Group>> byCourse = new LinkedHashMap<>();
        int studentSeq = 0;
        for (int c = 1; c <= cfg.courses(); c++) {
            for (int g = 1; g <= cfg.groupsPerCourse(); g++) {
                int size = cfg.minStudents() + random.nextInt(cfg.maxStudents() - cfg.minStudents() + 1);
                List<Student> students = new ArrayList<>();
                for (int k = 0; k < size; k++) {
                    String name = FIRST_NAMES.get(random.nextInt(FIRST_NAMES.size())) + " "
                            + SURNAMES.get(random.nextInt(SURNAMES.size()));
                    students.add(new Student("S" + (++studentSeq), name));
                }
                Group group = new Group("G" + c + g, "ИВТ-" + c + g, c, students);
                groups.add(group);
                byCourse.computeIfAbsent(c, k -> new ArrayList<>()).add(group);
            }
        }

        List<Room> rooms = new ArrayList<>();
        int hallCapacity = cfg.groupsPerCourse() * cfg.maxStudents() + 10;
        for (int i = 1; i <= cfg.lectureHalls(); i++) {
            rooms.add(new Room("H" + i, "Л-" + i, hallCapacity, RoomKind.LECTURE_HALL));
        }
        for (int i = 1; i <= cfg.classrooms(); i++) {
            rooms.add(new Room("A" + i, "А-" + (100 + i), cfg.maxStudents() + 5, RoomKind.CLASSROOM));
        }
        for (int i = 1; i <= cfg.labs(); i++) {
            rooms.add(new Room("B" + i, "Лаб-" + i, cfg.maxStudents() + 5, RoomKind.LAB));
        }

        List<Load> loads = new ArrayList<>();
        int seq = 0;
        for (List<Group> courseGroups : byCourse.values()) {
            List<Subject> pool = new ArrayList<>(SUBJECTS);
            Collections.shuffle(pool, random);
            for (int s = 0; s < cfg.subjectsPerCourse(); s++) {
                Subject subject = pool.get(s);
                loads.add(new Load("L" + (++seq), subject, pickTeacher(teachers), LessonType.LECTURE,
                        new HashSet<>(courseGroups), 1 + random.nextInt(2)));
                for (Group group : courseGroups) {
                    loads.add(new Load("L" + (++seq), subject, pickTeacher(teachers), LessonType.PRACTICE,
                            new HashSet<>(List.of(group)), 1 + random.nextInt(2)));
                    if (s % 2 == 0) {
                        loads.add(new Load("L" + (++seq), subject, pickTeacher(teachers), LessonType.LAB,
                                new HashSet<>(List.of(group)), 1));
                    }
                }
            }
        }
        return new Faculty("Факультет информатики", TimeGrid.standard(), groups, teachers, rooms,
                new Curriculum(loads));
    }

    private Teacher pickTeacher(List<Teacher> teachers) {
        return teachers.get(random.nextInt(teachers.size()));
    }
}
