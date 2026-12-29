package com.carrental.strategy;

import com.carrental.enums.VehicleType;

import java.math.BigDecimal;

public interface PricingStrategy {

    VehicleType getVehicleType();

    BigDecimal calculatePrice(long days, int dailyMileage, int licenseYears);
}