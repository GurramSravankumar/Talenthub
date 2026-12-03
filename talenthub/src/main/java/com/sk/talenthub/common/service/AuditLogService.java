package com.sk.talenthub.common.service;

import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.user.entity.User;

public interface AuditLogService {

    void log(
            User actor,
            AuditAction action,
            String entityType,
            Long entityId,
            String details
    );
}