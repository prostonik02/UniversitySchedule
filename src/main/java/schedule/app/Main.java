package schedule.app;

import schedule.core.Schedule;
import schedule.model.Faculty;
import schedule.render.TextRenderer;
import schedule.report.ScheduleStatistics;
import schedule.rules.ConflictChecker;
import schedule.sim.FacultyGenerator;
import schedule.sim.RandomFiller;

import java.util.Random;

/**
 * Консольное приложение: генерирует факультет, случайно заполняет расписание
 * и печатает журнал прогона. Единственное место, где есть вывод в консоль.
 */
public final class Main {
    private Main() {
    }

    /**
     * @param args необязательный аргумент: посев генератора (по умолчанию 42)
     */
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 42L;
        Random random = new Random(seed);
        Faculty faculty = new FacultyGenerator(random).generate(FacultyGenerator.Config.defaults());
        Schedule schedule = new RandomFiller(random).fill(faculty);

        TextRenderer out = new TextRenderer();
        ConflictChecker checker = new ConflictChecker();
        System.out.println("Посев: " + seed + ", групп: " + faculty.groups().size()
                + ", нагрузок: " + faculty.curriculum().loads().size()
                + ", размещено занятий: " + schedule.size());
        System.out.println();
        System.out.println(out.renderGroup(schedule, faculty.groups().get(0)));
        System.out.println(out.renderTeacher(schedule, faculty.teachers().get(0)));
        System.out.println("Конфликты:");
        System.out.print(out.renderConflicts(checker.findAll(schedule)));
        System.out.println();
        System.out.print(out.renderStatistics(new ScheduleStatistics(schedule)));
    }
}
