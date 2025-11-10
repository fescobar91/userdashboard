
package com.francisco.userapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.francisco.userapi.model.UserAuditLog;

public interface UserAuditLogRepository extends JpaRepository<UserAuditLog, Long> { }
