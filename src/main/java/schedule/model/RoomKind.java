package schedule.model;

/** Вид аудитории. */
public enum RoomKind {
    LECTURE_HALL("Лекционная"),
    CLASSROOM("Аудитория"),
    LAB("Лаборатория");

    private final String title;

    RoomKind(String title) {
        this.title = title;
    }

    /** @return название вида аудитории для вывода */
    public String title() {
        return title;
    }
}
