package com.sk.talenthub.common.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sk.talenthub.common.auditlogs.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

}
