package com.carrental.strategy;

import com.carrental.enums.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class VanPricingStrategy implements PricingStrategy {

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.VAN;
    }

    @Override
    public BigDecimal calculatePrice(long days, int dailyMileage,
                                     int licenseYears) {

        BigDecimal rentalAmount = BigDecimal.valueOf(22)
                .multiply(BigDecimal.valueOf(days));

        BigDecimal cleaningFee = rentalAmount
                .multiply(BigDecimal.valueOf(0.10));

        return rentalAmount.add(cleaningFee);
    }
}