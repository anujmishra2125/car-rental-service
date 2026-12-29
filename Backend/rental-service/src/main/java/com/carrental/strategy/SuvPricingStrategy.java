package com.carrental.strategy;

import com.carrental.enums.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SuvPricingStrategy implements PricingStrategy {

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.SUV;
    }

    @Override
    public BigDecimal calculatePrice(long days, int dailyMileage,
                                     int licenseYears) {

        BigDecimal dailyRate = BigDecimal.valueOf(15);

        BigDecimal mileageCost = BigDecimal.valueOf(dailyMileage)
                .multiply(BigDecimal.valueOf(0.50));

        return dailyRate.add(mileageCost)
                .multiply(BigDecimal.valueOf(days));
    }
}