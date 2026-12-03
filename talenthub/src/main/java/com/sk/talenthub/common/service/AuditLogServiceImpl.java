package com.sk.talenthub.common.service;

import org.springframework.data.mapping.AccessOptions.SetOptions.Propagation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sk.talenthub.common.auditlogs.AuditAction;
import com.sk.talenthub.common.auditlogs.AuditLog;
import com.sk.talenthub.common.repositories.AuditLogRepository;
import com.sk.talenthub.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void log(
            User actor,
            AuditAction action,
            String entityType,
            Long entityId,
            String details
    ) {
        AuditLog auditLog = AuditLog.builder()
                .actorUserId(actor.getId())
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .build();

        auditLogRepository.save(auditLog);
    }
}
