package com.aipo.bookstoremanager.service;

import com.aipo.bookstoremanager.model.AuditLog;
import com.aipo.bookstoremanager.model.UserAccount;
import com.aipo.bookstoremanager.repository.AuditLogRepository;
import com.aipo.bookstoremanager.viewmodel.AuditLogViewModel;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AuditService {

    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void record(UserAccount actor, String action, String entityType,
                       Object entityId, String details) {
        AuditLog log = new AuditLog();
        log.setActor(actor);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId == null ? null : entityId.toString());
        log.setDetails(details);
        auditLogRepository.save(log);
    }

    public List<AuditLogViewModel> recentLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(log -> new AuditLogViewModel(
                        log.getCreatedAt().format(DATE_TIME),
                        log.getActor() == null ? "SYSTEM" : log.getActor().getEmail(),
                        log.getAction(),
                        log.getEntityType(),
                        log.getEntityId(),
                        log.getDetails()))
                .toList();
    }
}
