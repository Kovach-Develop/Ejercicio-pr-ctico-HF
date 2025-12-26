package com.example.store.controller;

import com.example.store.dto.AuditLogResponse;
import com.example.store.service.AuditService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

  private final AuditService auditService;

  public AuditController(AuditService auditService) {
    this.auditService = auditService;
  }

  @GetMapping("/products")
  public List<AuditLogResponse> latest() {
    return auditService.latest100();
  }

  @GetMapping("/products/{productId}")
  public List<AuditLogResponse> byProduct(@PathVariable Long productId) {
    return auditService.byProductId(productId);
  }

  @GetMapping("/actions/{action}")
  public List<AuditLogResponse> byAction(@PathVariable String action) {
    return auditService.byAction(action);
  }
}
