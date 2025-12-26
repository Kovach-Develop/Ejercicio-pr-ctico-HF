package com.example.store.model.audit;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Document(collection = "audit_logs")
public class AuditLog {

  @Id
  private String id;

  private String entity;      // e.g. PRODUCT, CATEGORY
  private Long entityId;      // postgres entity id
  private String action;      // CREATE, UPDATE, DELETE, STOCK_UPDATE
  private Instant timestamp;

  // Arbitrary metadata (before/after summaries, fields changed, etc.)
  private Map<String, Object> metadata;

  public AuditLog() {}

  public AuditLog(String entity, Long entityId, String action, Instant timestamp, Map<String, Object> metadata) {
    this.entity = entity;
    this.entityId = entityId;
    this.action = action;
    this.timestamp = timestamp;
    this.metadata = metadata;
  }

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
