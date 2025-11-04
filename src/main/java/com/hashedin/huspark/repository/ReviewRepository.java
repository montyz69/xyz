package com.hashedin.huspark.repository;

import com.hashedin.huspark.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    Optional<Review> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    Page<Review> findByServiceProviderId(Long serviceProviderId, Pageable pageable);

    Page<Review> findByCustomerId(Long customerId, Pageable pageable);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.serviceProvider.id = :providerId")
    Double getAverageRatingByProviderId(@Param("providerId") Long providerId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.serviceProvider.id = :providerId")
    Long countReviewsByProviderId(@Param("providerId") Long providerId);
}