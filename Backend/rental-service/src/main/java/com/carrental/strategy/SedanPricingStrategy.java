package com.carrental.strategy;

import com.carrental.enums.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SedanPricingStrategy implements PricingStrategy {

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.SEDAN;
    }

    @Override
    public BigDecimal calculatePrice(long days, int dailyMileage,
                                     int licenseYears) {

        int dailyRate = days < 10 ? 20 : 15;

        return BigDecimal.valueOf(dailyRate)
                .multiply(BigDecimal.valueOf(days));
    }
}