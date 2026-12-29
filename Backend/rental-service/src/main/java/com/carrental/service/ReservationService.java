package com.carrental.service;

import com.carrental.dto.RentalRequest;
import com.carrental.dto.ReservationRequest;
import com.carrental.dto.RentalOptionResponse;
import com.carrental.dto.ReservationResponse;

import java.util.List;

public interface ReservationService {

    List<RentalOptionResponse> getOptions(RentalRequest request);

    ReservationResponse reserveCar(ReservationRequest request);

    ReservationResponse modifyReservation(Long reservationId,
                                          ReservationRequest request);

    ReservationResponse cancelReservation(Long reservationId);
}