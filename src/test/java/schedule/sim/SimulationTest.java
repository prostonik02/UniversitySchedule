package schedule.sim;

import org.junit.jupiter.api.Test;
import schedule.core.Schedule;
import schedule.model.Faculty;
import schedule.render.TextRenderer;
import schedule.report.ScheduleStatistics;
import schedule.rules.ConflictChecker;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    private Schedule run(long seed) {
        Random random = new Random(seed);
        Faculty faculty = new FacultyGenerator(random).generate(FacultyGenerator.Config.defaults());
        return new RandomFiller(random).fill(faculty);
    }

    @Test
    void sameSeedGivesSameFacultyAndSchedule() {
        Schedule a = run(7);
        Schedule b = run(7);
        assertEquals(a.lessons(), b.lessons());
        assertEquals(a.faculty().curriculum().loads(), b.faculty().curriculum().loads());
        TextRenderer r = new TextRenderer();
        assertEquals(r.renderGroup(a, a.faculty().groups().get(0)), r.renderGroup(b, b.faculty().groups().get(0)));
    }

    @Test
    void differentSeedsGiveDifferentSchedules() {
        assertNotEquals(run(1).lessons(), run(2).lessons());
    }

    @Test
    void randomScheduleNeverHasHardConflicts() {
        ConflictChecker checker = new ConflictChecker();
        for (long seed = 1; seed <= 20; seed++) {
            assertTrue(checker.findHard(run(seed)).isEmpty(), "seed " + seed);
        }
    }

    @Test
    void fullRunWritesNothingToConsole() {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));
        try {
            Schedule s = run(99);
            new ConflictChecker().findAll(s);
            new ScheduleStatistics(s).topTeachers(3);
        } finally {
            System.setOut(original);
        }
        assertEquals(0, captured.size());
    }

    @Test
    void generatorRespectsConfig() {
        var cfg = new FacultyGenerator.Config(3, 2, 10, 12, 5, 2, 1, 2, 1);
        Faculty faculty = new FacultyGenerator(new Random(5)).generate(cfg);
        assertEquals(6, faculty.groups().size());
        assertEquals(5, faculty.teachers().size());
        assertEquals(4, faculty.rooms().size());
        assertTrue(faculty.groups().stream().allMatch(g -> g.size() >= 10 && g.size() <= 12));
    }

    @Test
    void generatorRejectsTooManySubjects() {
        var cfg = new FacultyGenerator.Config(1, 1, 5, 6, 3, 99, 1, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> new FacultyGenerator(new Random(1)).generate(cfg));
    }

    @Test
    void configRejectsBadStudentRange() {
        assertThrows(IllegalArgumentException.class, () -> new FacultyGenerator.Config(1, 1, 10, 5, 1, 1, 1, 1, 1));
    }
}
