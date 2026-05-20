package it.alessiadl.taskode.support;

import it.alessiadl.taskode.entities.enumerations.HistoryAction;
import lombok.Getter;

@Getter
public class HistoryEvent {
    private final String username;
    private final HistoryAction action;
    private final String entityType;
    private final int entityId;
    private final String details;

    public HistoryEvent(String username, HistoryAction action, String entityType, int entityId, String details) {
        this.username = username;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.details = details;
    }
}
