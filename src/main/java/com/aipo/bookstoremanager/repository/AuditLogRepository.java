package com.aipo.bookstoremanager.repository;

import com.aipo.bookstoremanager.model.AuditLog;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @EntityGraph(attributePaths = "actor")
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();
}
