export type VehicleType = 'SEDAN' | 'SUV' | 'VAN' | 'PICKUP_TRUCK';

export type ReservationStatus = 'RESERVED' | 'CANCELLED';

export interface RentalRequest {
    startDate: string;
    endDate: string;
    dailyMileage: number;
    licenseYears: number;
}

export interface ReservationRequest extends RentalRequest {
    vehicleType: VehicleType;
}

export interface RentalOptionResponse {
    vehicleType: VehicleType;
    totalAmount: number;
}

export interface ReservationResponse extends ReservationRequest {
    reservationId: number;
    registrationNumber: string;
    totalAmount: number;
    status: ReservationStatus;
}