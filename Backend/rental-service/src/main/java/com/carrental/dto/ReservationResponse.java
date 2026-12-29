package com.carrental.dto;

import com.carrental.enums.ReservationStatus;
import com.carrental.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class ReservationResponse {

    private final Long reservationId;
    private final VehicleType vehicleType;
    private final String registrationNumber;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int dailyMileage;
    private final int licenseYears;
    private final BigDecimal totalAmount;
    private final ReservationStatus status;
}