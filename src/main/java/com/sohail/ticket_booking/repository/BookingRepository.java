package com.sohail.ticket_booking.repository;

import com.sohail.ticket_booking.entity.Booking;
import com.sohail.ticket_booking.entity.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByStatusAndBookedAtBefore(BookingStatus status, LocalDateTime cutoff);
    
    @Query("""
        SELECT b.id FROM Booking b
        WHERE b.status = :status AND b.bookedAt < :cutoff
        ORDER BY b.id
        """)
List<Long> findIdsByStatusAndBookedAtBefore(
        @Param("status") BookingStatus status,
        @Param("cutoff") LocalDateTime cutoff);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}