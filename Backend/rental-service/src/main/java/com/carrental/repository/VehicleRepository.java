package com.carrental.repository;

import com.carrental.entity.Vehicle;
import com.carrental.enums.VehicleType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByVehicleType(VehicleType vehicleType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Vehicle> findByVehicleTypeOrderByIdAsc(VehicleType vehicleType);
}