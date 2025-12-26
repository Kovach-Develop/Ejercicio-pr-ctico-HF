package com.example.store.service;

import com.example.store.dto.AuditLogResponse;
import com.example.store.model.audit.AuditLog;
import com.example.store.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AuditService {

  private final AuditRepository auditRepository;

  public AuditService(AuditRepository auditRepository) {
    this.auditRepository = auditRepository;
  }

  public void record(String entity, Long entityId, String action, Map<String, Object> metadata) {
    AuditLog log = new AuditLog(entity, entityId, action, Instant.now(), metadata);
    auditRepository.save(log);
  }

  public List<AuditLogResponse> latest100() {
    return auditRepository.findTop100ByOrderByTimestampDesc().stream().map(this::toDto).collect(Collectors.toList());
  }

  public List<AuditLogResponse> byProductId(Long productId) {
    return auditRepository.findByEntityAndEntityIdOrderByTimestampDesc("PRODUCT", productId)
        .stream().map(this::toDto).collect(Collectors.toList());
  }

  public List<AuditLogResponse> byAction(String action) {
    return auditRepository.findByActionOrderByTimestampDesc(action.toUpperCase())
        .stream().map(this::toDto).collect(Collectors.toList());
  }

  private AuditLogResponse toDto(AuditLog a) {
    AuditLogResponse dto = new AuditLogResponse();
    dto.setId(a.getId());
    dto.setEntity(a.getEntity());
    dto.setEntityId(a.getEntityId());
    dto.setAction(a.getAction());
    dto.setTimestamp(a.getTimestamp());
    dto.setMetadata(a.getMetadata());
    return dto;
  }
}
