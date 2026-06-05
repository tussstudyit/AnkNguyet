package com.aipo.bookstoremanager.viewmodel;

public record AuditLogViewModel(
        String createdAtDisplay,
        String actorEmail,
        String action,
        String entityType,
        String entityId,
        String details
) {
}
