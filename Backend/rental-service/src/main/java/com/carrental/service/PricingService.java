package com.carrental.service;

import com.carrental.enums.VehicleType;
import com.carrental.strategy.PricingStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class PricingService {

    private final Map<VehicleType, PricingStrategy> pricingStrategies;

    public PricingService(List<PricingStrategy> strategies) {

        pricingStrategies = new EnumMap<>(VehicleType.class);

        for (PricingStrategy strategy : strategies) {
            pricingStrategies.put(strategy.getVehicleType(), strategy);
        }
    }

    public BigDecimal calculatePrice(VehicleType vehicleType, long days,
                                     int dailyMileage, int licenseYears) {

        PricingStrategy strategy = pricingStrategies.get(vehicleType);

        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported vehicle type");
        }

        return strategy.calculatePrice(days, dailyMileage, licenseYears)
                .setScale(2, RoundingMode.HALF_UP);
    }
}