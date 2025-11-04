package com.hashedin.huspark.repository;

import com.hashedin.huspark.model.ServiceOffering;
import com.hashedin.huspark.model.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceOfferingRepository extends JpaRepository<ServiceOffering, Long> {

    Page<ServiceOffering> findByServiceCategoryId(Long categoryId, Pageable pageable);

    Page<ServiceOffering> findByServiceProviderId(Long providerId, Pageable pageable);

    Page<ServiceOffering> findByStatus(ServiceStatus status, Pageable pageable);

    Page<ServiceOffering> findByServiceCategoryIdAndStatus(Long categoryId, ServiceStatus status, Pageable pageable);

    @Query("SELECT s FROM ServiceOffering s WHERE s.serviceCategory.id = :categoryId " +
            "AND s.status = 'APPROVED' AND s.available = true")
    Page<ServiceOffering> findAvailableServicesByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT s FROM ServiceOffering s WHERE s.serviceProvider.id = :providerId " +
            "AND s.status = :status")
    List<ServiceOffering> findByServiceProviderIdAndStatus(@Param("providerId") Long providerId,
                                                           @Param("status") ServiceStatus status);
}