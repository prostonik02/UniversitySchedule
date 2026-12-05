package schedule.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Вид занятия. Поведение вида (можно ли объединять группы в поток и в каких
 * аудиториях проводится) хранится в самом перечислении, а не в {@code switch}
 * по месту использования.
 */
public enum LessonType {
    LECTURE("Лекция", true, EnumSet.of(RoomKind.LECTURE_HALL, RoomKind.CLASSROOM)),
    PRACTICE("Практика", false, EnumSet.of(RoomKind.CLASSROOM)),
    LAB("Лабораторная работа", false, EnumSet.of(RoomKind.LAB));

    private final String title;
    private final boolean allowsStream;
    private final Set<RoomKind> suitableRooms;

    LessonType(String title, boolean allowsStream, Set<RoomKind> suitableRooms) {
        this.title = title;
        this.allowsStream = allowsStream;
        this.suitableRooms = suitableRooms;
    }

    /** @return название вида занятия */
    public String title() {
        return title;
    }

    /** @return {@code true}, если занятие можно вести сразу для нескольких групп (поток) */
    public boolean allowsStream() {
        return allowsStream;
    }

    /**
     * Проверяет, можно ли проводить занятие этого вида в аудитории заданного вида.
     *
     * @param kind вид аудитории
     * @return {@code true}, если аудитория подходит
     */
    public boolean suits(RoomKind kind) {
        return suitableRooms.contains(kind);
    }
}
