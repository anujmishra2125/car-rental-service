package com.carrental.repository;

import com.carrental.entity.Reservation;
import com.carrental.enums.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    boolean existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThan(
            Long vehicleId,
            ReservationStatus status,
            LocalDate endDate,
            LocalDate startDate);

    boolean existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
            Long vehicleId,
            ReservationStatus status,
            LocalDate endDate,
            LocalDate startDate,
            Long reservationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Reservation> findReservationById(Long id);
}