package com.hashedin.huspark.repository;

import com.hashedin.huspark.model.Booking;
import com.hashedin.huspark.model.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    Page<Booking> findByCustomerId(Long customerId, Pageable pageable);

    Page<Booking> findByServiceOfferingServiceProviderId(Long providerId, Pageable pageable);

    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    Page<Booking> findByCustomerIdAndStatus(Long customerId, BookingStatus status, Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.serviceOffering.serviceProvider.id = :providerId " +
            "AND b.status = :status")
    Page<Booking> findByProviderIdAndStatus(@Param("providerId") Long providerId,
                                            @Param("status") BookingStatus status,
                                            Pageable pageable);

    @Query("SELECT b FROM Booking b WHERE b.status = 'PENDING' " +
            "AND b.scheduledTime < :expiryTime")
    List<Booking> findExpiredBookings(@Param("expiryTime") LocalDateTime expiryTime);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'COMPLETED' " +
            "AND b.serviceOffering.serviceProvider.id = :providerId")
    Long countCompletedBookingsByProviderId(@Param("providerId") Long providerId);
}