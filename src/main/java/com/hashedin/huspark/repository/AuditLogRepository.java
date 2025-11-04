package com.hashedin.huspark.repository;

import com.hashedin.huspark.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByServiceProviderId(Long serviceProviderId, Pageable pageable);

    Page<AuditLog> findByAction(String action, Pageable pageable);
}