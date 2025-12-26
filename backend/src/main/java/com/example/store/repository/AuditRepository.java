package com.example.store.repository;

import com.example.store.model.audit.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuditRepository extends MongoRepository<AuditLog, String> {

  List<AuditLog> findTop100ByOrderByTimestampDesc();

  List<AuditLog> findByEntityAndEntityIdOrderByTimestampDesc(String entity, Long entityId);

  List<AuditLog> findByActionOrderByTimestampDesc(String action);
}
