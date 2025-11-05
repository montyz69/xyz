package com.hashedin.huspark.service;

import com.hashedin.huspark.model.AuditLog;
import com.hashedin.huspark.repository.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditService auditService;

    @Test
    void testLogAction_Success() {
        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(new AuditLog());

        auditService.logAction("TEST_ACTION", 1L, 2L, "Test details");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogRepository).save(captor.capture());

        AuditLog savedLog = captor.getValue();
        assertEquals("TEST_ACTION", savedLog.getAction());
        assertEquals(1L, savedLog.getUserId());
        assertEquals(2L, savedLog.getServiceProviderId());
        assertEquals("Test details", savedLog.getDetails());
    }

    @Test
    void testLogAction_WithException() {
        when(auditLogRepository.save(any(AuditLog.class))).thenThrow(new RuntimeException("Database error"));

        assertDoesNotThrow(() -> {
            auditService.logAction("TEST_ACTION", 1L, 2L, "Test details");
        });
    }

    @Test
    void testGetAllAuditLogs() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setAction("TEST_ACTION");

        Page<AuditLog> page = new PageImpl<>(Arrays.asList(log));
        Pageable pageable = PageRequest.of(0, 10);

        when(auditLogRepository.findAll(pageable)).thenReturn(page);

        Page<AuditLog> result = auditService.getAllAuditLogs(pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("TEST_ACTION", result.getContent().get(0).getAction());
    }

    @Test
    void testGetAuditLogsByUserId() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setUserId(1L);

        Page<AuditLog> page = new PageImpl<>(Arrays.asList(log));
        Pageable pageable = PageRequest.of(0, 10);

        when(auditLogRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<AuditLog> result = auditService.getAuditLogsByUserId(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getUserId());
    }

    @Test
    void testGetAuditLogsByServiceProviderId() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setServiceProviderId(1L);

        Page<AuditLog> page = new PageImpl<>(Arrays.asList(log));
        Pageable pageable = PageRequest.of(0, 10);

        when(auditLogRepository.findByServiceProviderId(1L, pageable)).thenReturn(page);

        Page<AuditLog> result = auditService.getAuditLogsByServiceProviderId(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getServiceProviderId());
    }

    @Test
    void testGetAuditLogsByAction() {
        AuditLog log = new AuditLog();
        log.setId(1L);
        log.setAction("USER_LOGIN");

        Page<AuditLog> page = new PageImpl<>(Arrays.asList(log));
        Pageable pageable = PageRequest.of(0, 10);

        when(auditLogRepository.findByAction("USER_LOGIN", pageable)).thenReturn(page);

        Page<AuditLog> result = auditService.getAuditLogsByAction("USER_LOGIN", pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("USER_LOGIN", result.getContent().get(0).getAction());
    }
}