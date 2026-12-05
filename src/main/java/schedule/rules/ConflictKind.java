package schedule.rules;

/** Вид конфликта. Жёсткие конфликты недопустимы, мягкие ухудшают качество расписания. */
public enum ConflictKind {
    TEACHER_BUSY(true, "Преподаватель занят"),
    GROUP_BUSY(true, "Группа занята"),
    ROOM_BUSY(true, "Аудитория занята"),
    ROOM_CAPACITY(true, "Не хватает мест"),
    ROOM_KIND(true, "Неподходящий вид аудитории"),
    LOAD_EXCEEDED(true, "Превышено число пар нагрузки"),
    GROUP_WINDOW(false, "Окно в расписании группы");

    private final boolean hard;
    private final String title;

    ConflictKind(boolean hard, String title) {
        this.hard = hard;
        this.title = title;
    }

    /** @return {@code true}, если конфликт жёсткий */
    public boolean isHard() {
        return hard;
    }

    /** @return название конфликта */
    public String title() {
        return title;
    }
}
