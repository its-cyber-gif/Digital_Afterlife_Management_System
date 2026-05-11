package com.project.model;

import java.sql.Timestamp;

public class AuditLog {
    private int logId;
    private int actorId;
    private String actorRole;
    private String actionType;
    private String entityName;
    private int entityId;
    private Timestamp timestamp;

    public AuditLog(int logId, int actorId, String actorRole, String actionType, String entityName, int entityId, Timestamp timestamp) {
        this.logId = logId;
        this.actorId = actorId;
        this.actorRole = actorRole;
        this.actionType = actionType;
        this.entityName = entityName;
        this.entityId = entityId;
        this.timestamp = timestamp;
    }

    public int getLogId() { return logId; }
    public int getActorId() { return actorId; }
    public String getActorRole() { return actorRole; }
    public String getActionType() { return actionType; }
    public String getEntityName() { return entityName; }
    public int getEntityId() { return entityId; }
    public Timestamp getTimestamp() { return timestamp; }
}
