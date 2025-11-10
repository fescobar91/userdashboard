
package com.francisco.userapi.service.impl;

import org.springframework.stereotype.Service;

import com.francisco.userapi.model.UserAuditLog;
import com.francisco.userapi.repository.UserAuditLogRepository;
import com.francisco.userapi.service.AuditLogService;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final UserAuditLogRepository repo;

    public AuditLogServiceImpl(UserAuditLogRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserAuditLog save(UserAuditLog log) {
        return repo.save(log);
    }
}
