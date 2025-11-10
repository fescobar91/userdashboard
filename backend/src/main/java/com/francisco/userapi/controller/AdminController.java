package com.francisco.userapi.controller;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.francisco.userapi.model.UserAuditLog;
import com.francisco.userapi.repository.UserAuditLogRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Administrative operations")
public class AdminController {

    private final UserAuditLogRepository auditLogRepository;

    public AdminController(UserAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping("/test")
    @Operation(summary = "Test admin access", description = "Test endpoint to verify admin permissions")
    public ResponseEntity<String> testAdminEndpoint() {
        return ResponseEntity.ok("Admin access confirmed! You have administrative privileges.");
    }

    @GetMapping("/status")
    @Operation(summary = "Admin status", description = "Get admin system status")
    public ResponseEntity<String> getAdminStatus() {
        return ResponseEntity.ok("Admin Panel Active - System Status: Operational");
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "Get audit logs", description = "Retrieve Kafka audit logs")
    public ResponseEntity<List<UserAuditLog>> getAuditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("timestamp").descending());
        List<UserAuditLog> logs = auditLogRepository.findAll(pageRequest).getContent();
        
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/audit-logs/recent")
    @Operation(summary = "Get recent audit logs", description = "Get the latest 20 audit logs")
    public ResponseEntity<List<UserAuditLog>> getRecentAuditLogs() {
        PageRequest pageRequest = PageRequest.of(0, 20, Sort.by("timestamp").descending());
        List<UserAuditLog> logs = auditLogRepository.findAll(pageRequest).getContent();
        
        return ResponseEntity.ok(logs);
    }
}