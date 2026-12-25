package com.nestorria.server.modules.booking;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.nestorria.server.common.datasource.ReadFromReplica;
import com.nestorria.server.modules.properties.Property;

import jakarta.persistence.LockModeType;

public interface BookingRepository extends JpaRepository<Booking, String> {

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.property.id = :propertyId
        AND b.status <> :excludedStatus
        AND b.checkInDate < :checkOutDate
        AND b.checkOutDate > :checkInDate
        """)

    boolean existsOverlappingBooking(
        @Param("propertyId") String propertyId,
        @Param("checkInDate") LocalDate checkInDate,
        @Param("checkOutDate") LocalDate checkOutDate,
        @Param("excludedStatus") BookingStatus excludedStatus
    );

    @Query("SELECT b FROM Booking b JOIN FETCH b.property JOIN FETCH b.agency WHERE b.user.id = :userId ORDER BY b.createdAt DESC")
    List<Booking> findByUserId(@Param("userId") String userId);

    @Query("SELECT b FROM Booking b JOIN FETCH b.property JOIN FETCH b.agency WHERE b.agency.id = :agencyId ORDER BY b.createdAt DESC")
    List<Booking> findByAgencyId(@Param("agencyId") String agencyId);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.property WHERE b.status = 'CONFIRMED'")
    List<Booking> findAllConfirmed();

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.property WHERE b.property.id = :propertyId AND b.status = 'CONFIRMED'")
    List<Booking> findByPropertyIdAndConfirmedStatus(@Param("propertyId") String propertyId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Property p WHERE p.id = :id")
    Optional<Property> findPropertyForUpdate(@Param("id") String id);

    @Query("SELECT b FROM Booking b JOIN FETCH b.property JOIN FETCH b.agency JOIN FETCH b.user " +
           "WHERE b.agency.id = :agencyId " +
           "AND b.createdAt >= :startDate " +
           "AND b.createdAt < :endDate " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findByAgencyIdAndDateRange(
        @Param("agencyId") String agencyId,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );

    @ReadFromReplica
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    long countByStatus(@Param("status") BookingStatus status);

    @ReadFromReplica
    @Query("SELECT COALESCE(SUM(b.totalPrice), 0) FROM Booking b WHERE b.isPaid = true AND b.status = 'CONFIRMED'")
    long sumRevenueByPaidConfirmed();

    @Query("SELECT b FROM Booking b JOIN FETCH b.property JOIN FETCH b.agency ORDER BY b.createdAt DESC")
    List<Booking> findAllWithDetails();

    @Query("SELECT b FROM Booking b JOIN FETCH b.property JOIN FETCH b.agency JOIN FETCH b.user " +
           "WHERE b.createdAt >= :startDate AND b.createdAt < :endDate ORDER BY b.createdAt DESC")
    List<Booking> findAllWithDetailsByDateRange(
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate
    );
}
