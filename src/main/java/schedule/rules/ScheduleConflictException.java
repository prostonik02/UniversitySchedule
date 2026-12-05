package schedule.rules;

import schedule.core.ScheduleException;

import java.util.List;

/** Операция отклонена из-за жёстких конфликтов; список конфликтов доступен через {@link #conflicts()}. */
public class ScheduleConflictException extends ScheduleException {
    private static final long serialVersionUID = 1L;

    private final transient List<Conflict> conflicts;

    /**
     * @param message   описание операции
     * @param conflicts причины отказа
     */
    public ScheduleConflictException(String message, List<Conflict> conflicts) {
        super(message);
        this.conflicts = List.copyOf(conflicts);
    }

    /** @return причины отказа */
    public List<Conflict> conflicts() {
        return conflicts;
    }
}
