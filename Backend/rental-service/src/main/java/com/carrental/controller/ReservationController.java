package com.carrental.controller;

import com.carrental.dto.*;
import com.carrental.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/options")
    public ResponseEntity<List<RentalOptionResponse>> getOptions(
            @Valid @RequestBody RentalRequest request) {

        return ResponseEntity.ok(reservationService.getOptions(request));
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> reserveCar(
            @Valid @RequestBody ReservationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserveCar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> modifyReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservationRequest request) {

        return ResponseEntity.ok(
                reservationService.modifyReservation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservationService.cancelReservation(id));
    }
}