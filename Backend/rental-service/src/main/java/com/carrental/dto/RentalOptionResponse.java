package com.carrental.dto;

import com.carrental.enums.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class RentalOptionResponse {

    private final VehicleType vehicleType;
    private final BigDecimal totalAmount;
}
