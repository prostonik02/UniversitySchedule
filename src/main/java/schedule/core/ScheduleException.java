package schedule.core;

/** Нарушение предметной области при работе с расписанием (чужая сущность, ячейка вне сетки и т. п.). */
public class ScheduleException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * @param message описание нарушения
     */
    public ScheduleException(String message) {
        super(message);
    }
}
