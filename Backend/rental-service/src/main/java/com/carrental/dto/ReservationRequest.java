package com.carrental.dto;

import com.carrental.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservationRequest extends RentalRequest {

    @NotNull
    private VehicleType vehicleType;
}