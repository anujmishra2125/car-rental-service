package com.carrental.service.impl;

import com.carrental.dto.*;
import com.carrental.entity.Reservation;
import com.carrental.entity.Vehicle;
import com.carrental.enums.ReservationStatus;
import com.carrental.enums.VehicleType;
import com.carrental.repository.ReservationRepository;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.PricingService;
import com.carrental.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final VehicleRepository vehicleRepository;
    private final ReservationRepository reservationRepository;
    private final PricingService pricingService;

    @Override
    @Transactional(readOnly = true)
    public List<RentalOptionResponse> getOptions(RentalRequest request) {

        validateDates(request);
        List<RentalOptionResponse> options = new ArrayList<>();

        for (VehicleType type : VehicleType.values()) {
            List<Vehicle> vehicles = vehicleRepository.findByVehicleType(type);

            for (Vehicle vehicle : vehicles) {
                if (isAvailable(vehicle, request, null)) {
                    BigDecimal price = calculatePrice(type, request);
                    options.add(new RentalOptionResponse(type, price));
                    break;
                }
            }
        }

        options.sort(Comparator.comparing(RentalOptionResponse::getTotalAmount));
        return options;
    }

    @Override
    @Transactional
    public ReservationResponse reserveCar(ReservationRequest request) {

        validateDates(request);

        List<Vehicle> vehicles = vehicleRepository
                .findByVehicleTypeOrderByIdAsc(request.getVehicleType());

        for (Vehicle vehicle : vehicles) {
            if (isAvailable(vehicle, request, null)) {
                Reservation reservation = new Reservation();
                reservation.setVehicle(vehicle);
                reservation.setStatus(ReservationStatus.RESERVED);

                updateDetails(reservation, request);
                reservationRepository.save(reservation);

                return toResponse(reservation);
            }
        }

        throw new IllegalStateException("No vehicle available");
    }

    @Override
    @Transactional
    public ReservationResponse modifyReservation(Long reservationId,
                                                 ReservationRequest request) {

        validateDates(request);

        Reservation reservation = getActiveReservation(reservationId);
        Vehicle vehicle = reservation.getVehicle();

        if (vehicle.getVehicleType() != request.getVehicleType()) {
            throw new IllegalArgumentException("Vehicle type cannot be changed");
        }

        vehicleRepository.findByVehicleTypeOrderByIdAsc(vehicle.getVehicleType());

        if (!isAvailable(vehicle, request, reservationId)) {
            throw new IllegalStateException("Vehicle unavailable for modified dates");
        }

        updateDetails(reservation, request);
        reservationRepository.save(reservation);

        return toResponse(reservation);
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(Long reservationId) {

        Reservation reservation = getActiveReservation(reservationId);

        vehicleRepository.findByVehicleTypeOrderByIdAsc(
                reservation.getVehicle().getVehicleType());

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        return toResponse(reservation);
    }

    private boolean isAvailable(Vehicle vehicle, RentalRequest request,
                                Long excludeId) {

        if (excludeId == null) {
            return !reservationRepository
                    .existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThan(
                            vehicle.getId(),
                            ReservationStatus.RESERVED,
                            request.getEndDate(),
                            request.getStartDate());
        }

        return !reservationRepository
                .existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThanAndIdNot(
                        vehicle.getId(),
                        ReservationStatus.RESERVED,
                        request.getEndDate(),
                        request.getStartDate(),
                        excludeId);
    }

    private void validateDates(RentalRequest request) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    private BigDecimal calculatePrice(VehicleType type, RentalRequest request) {

        long days = ChronoUnit.DAYS.between(
                request.getStartDate(), request.getEndDate());

        return pricingService.calculatePrice(type, days,
                request.getDailyMileage(), request.getLicenseYears());
    }

    private Reservation getActiveReservation(Long id) {

        Reservation reservation = reservationRepository.findReservationById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found"));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation already cancelled");
        }

        return reservation;
    }

    private void updateDetails(Reservation reservation, RentalRequest request) {

        reservation.setStartDate(request.getStartDate());
        reservation.setEndDate(request.getEndDate());
        reservation.setDailyMileage(request.getDailyMileage());
        reservation.setLicenseYears(request.getLicenseYears());
        reservation.setTotalAmount(
                calculatePrice(reservation.getVehicle().getVehicleType(), request));
    }

    private ReservationResponse toResponse(Reservation reservation) {

        Vehicle vehicle = reservation.getVehicle();

        return new ReservationResponse(
                reservation.getId(),
                vehicle.getVehicleType(),
                vehicle.getRegistrationNumber(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getDailyMileage(),
                reservation.getLicenseYears(),
                reservation.getTotalAmount(),
                reservation.getStatus());
    }
}