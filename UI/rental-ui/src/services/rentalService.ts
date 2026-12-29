import type {
    RentalRequest,
    ReservationRequest,
    RentalOptionResponse,
    ReservationResponse
} from '../types/rental';

const BASE_URL = 'http://localhost:8080/api/reservations';

async function request<T>(
    url: string,
    method: string,
    body?: RentalRequest | ReservationRequest
): Promise<T> {

    const response = await fetch(url, {
        method,
        headers: {
            'Content-Type': 'application/json'
        },
        body: body ? JSON.stringify(body) : undefined
    });

    if (!response.ok) {
        const error = await response.json().catch(() => null);
        throw new Error(error?.message || 'Request failed');
    }

    return response.json();
}

export const rentalService = {

    getOptions(data: RentalRequest) {
        return request<RentalOptionResponse[]>(
            `${BASE_URL}/options`, 'POST', data
        );
    },

    reserveCar(data: ReservationRequest) {
        return request<ReservationResponse>(
            BASE_URL, 'POST', data
        );
    },

    modifyReservation(id: number, data: ReservationRequest) {
        return request<ReservationResponse>(
            `${BASE_URL}/${id}`, 'PUT', data
        );
    },

    cancelReservation(id: number) {
        return request<ReservationResponse>(
            `${BASE_URL}/${id}`, 'DELETE'
        );
    }
};