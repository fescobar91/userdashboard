// src/main/java/com/francisco/userapi/service/AuditLogService.java
package com.francisco.userapi.service;

import com.francisco.userapi.model.UserAuditLog;

public interface AuditLogService {
    UserAuditLog save(UserAuditLog log);
}
