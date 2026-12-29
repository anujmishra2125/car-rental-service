package com.carrental.strategy;

import com.carrental.enums.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PickupTruckPricingStrategy implements PricingStrategy {

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.PICKUP_TRUCK;
    }

    @Override
    public BigDecimal calculatePrice(long days, int dailyMileage,
                                     int licenseYears) {

        BigDecimal rentalAmount = BigDecimal.valueOf(30)
                .multiply(BigDecimal.valueOf(days));

        if (licenseYears < 3) {
            BigDecimal surcharge = rentalAmount
                    .multiply(BigDecimal.valueOf(0.10));

            rentalAmount = rentalAmount.add(surcharge);
        }

        return rentalAmount;
    }
}