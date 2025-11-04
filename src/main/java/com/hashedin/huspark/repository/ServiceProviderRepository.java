package com.hashedin.huspark.repository;

import com.hashedin.huspark.model.ProviderStatus;
import com.hashedin.huspark.model.ServiceProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {

    Optional<ServiceProvider> findByUserId(Long userId);

    Page<ServiceProvider> findByProviderStatus(ProviderStatus status, Pageable pageable);

    boolean existsByUserId(Long userId);
}