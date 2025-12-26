package com.example.store.dto;

import java.time.Instant;
import java.util.Map;

public class AuditLogResponse {
  private String id;
  private String entity;
  private Long entityId;
  private String action;
  private Instant timestamp;
  private Map<String, Object> metadata;

  public AuditLogResponse() {}

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public String getEntity() { return entity; }
  public void setEntity(String entity) { this.entity = entity; }

  public Long getEntityId() { return entityId; }
  public void setEntityId(Long entityId) { this.entityId = entityId; }

  public String getAction() { return action; }
  public void setAction(String action) { this.action = action; }

  public Instant getTimestamp() { return timestamp; }
  public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

  public Map<String, Object> getMetadata() { return metadata; }
  public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
