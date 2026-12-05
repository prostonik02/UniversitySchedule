package schedule;

import schedule.core.Schedule;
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
import schedule.model.TimeSlot;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Небольшой факультет для тестов с известными числами. */
public final class Fixture {
    public final Group g1 = group("G1", "Г-1", 25);
    public final Group g2 = group("G2", "Г-2", 20);
    public final Teacher t1 = new Teacher("T1", "Иванов", 10);
    public final Teacher t2 = new Teacher("T2", "Петров", 10);
    public final Subject math = new Subject("M", "Математика");
    public final Subject phys = new Subject("P", "Физика");

    public final Room hall = new Room("HALL", "Л-1", 60, RoomKind.LECTURE_HALL);
    public final Room r101 = new Room("R101", "101", 30, RoomKind.CLASSROOM);
    public final Room r102 = new Room("R102", "102", 30, RoomKind.CLASSROOM);
    public final Room tiny = new Room("TINY", "10", 10, RoomKind.CLASSROOM);
    public final Room lab = new Room("LAB", "Лаб", 30, RoomKind.LAB);

    /** Лекция потока Г-1 + Г-2, преподаватель T1, 2 пары. */
    public final Load lecture = new Load("LEC", math, t1, LessonType.LECTURE, Set.of(g1, g2), 2);
    /** Практика Г-1, T2, 2 пары. */
    public final Load practiceG1 = new Load("PR1", math, t2, LessonType.PRACTICE, Set.of(g1), 2);
    /** Практика Г-2, T1, 1 пара. */
    public final Load practiceG2 = new Load("PR2", math, t1, LessonType.PRACTICE, Set.of(g2), 1);
    /** Семинар Г-2, T2, 1 пара. */
    public final Load seminarG2 = new Load("SEM2", phys, t2, LessonType.PRACTICE, Set.of(g2), 1);
    /** Лабораторная Г-1, T2, 1 пара. */
    public final Load labG1 = new Load("LAB1", phys, t2, LessonType.LAB, Set.of(g1), 1);

    public final Faculty faculty = new Faculty("Тестовый", TimeGrid.standard(),
            List.of(g1, g2), List.of(t1, t2), List.of(hall, r101, r102, tiny, lab),
            new Curriculum(List.of(lecture, practiceG1, practiceG2, seminarG2, labG1)));

    public Schedule newSchedule() {
        return new Schedule(faculty);
    }

    public static Group group(String id, String name, int size) {
        List<Student> students = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            students.add(new Student(id + "-" + i, "Студент " + i));
        }
        return new Group(id, name, 1, students);
    }

    public static TimeSlot mon(int pair) {
        return new TimeSlot(DayOfWeek.MONDAY, pair);
    }

    public static TimeSlot tue(int pair) {
        return new TimeSlot(DayOfWeek.TUESDAY, pair);
    }
}
