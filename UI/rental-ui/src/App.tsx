import { useState, useEffect } from 'react';
import RentalForm from './components/RentalForm';
import RentalOptions from './components/RentalOptions';
import ManageReservation from './components/ManageReservation';
import { rentalService } from './services/rentalService';

import type {
    RentalRequest,
    RentalOptionResponse,
    ReservationRequest,
    ReservationResponse,
    VehicleType
} from './types/rental';

import './App.css';

export default function App() {

    const [options, setOptions] = useState<RentalOptionResponse[]>([]);
    const [searchData, setSearchData] = useState<RentalRequest | null>(null);
    const [reservation, setReservation] = useState<ReservationResponse | null>(null);

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    // Scroll to the notification after an API operation
    useEffect(() => {
        if (!loading && (message || error)) {
            document.querySelector('.alert')?.scrollIntoView({
                behavior: 'smooth',
                block: 'center'
            });
        }
    }, [message, error, loading]);

    // Common loading and error handling for all API operations
    async function execute(action: () => Promise<void>): Promise<boolean> {
        setLoading(true);
        setError('');
        setMessage('');

        try {
            await action();
            return true;
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong');
            return false;
        } finally {
            setLoading(false);
        }
    }

    function handleSearch(data: RentalRequest) {
        setSearchData(null);
        setOptions([]);

        return execute(async () => {
            const result = await rentalService.getOptions(data);
            setOptions(result);
            setSearchData(data);
        });
    }

    function handleReserve(vehicleType: VehicleType) {
        if (!searchData) return;

        return execute(async () => {
            const result = await rentalService.reserveCar({
                ...searchData,
                vehicleType
            });

            setReservation(result);
            setMessage('Car reserved successfully!');
            setSearchData(null);
            setOptions([]);
        });
    }

    function handleModify(id: number, data: ReservationRequest) {
        return execute(async () => {
            const result = await rentalService.modifyReservation(id, data);

            setReservation(result);
            setMessage('Reservation modified successfully!');
            setSearchData(null);
            setOptions([]);
        });
    }

    function handleCancel(id: number) {
        return execute(async () => {
            const result = await rentalService.cancelReservation(id);

            setReservation(result);
            setMessage('Reservation cancelled successfully!');
            setSearchData(null);
            setOptions([]);
        });
    }

    return (
        <div className="app">

            <header className="header">
                <h1>Car Rental Service</h1>
                <p>Find, reserve and manage your rental car</p>
            </header>

            <main className="container">

                {error && (
                    <div className="alert error" role="alert">{error}</div>
                )}

                {message && (
                    <div className="alert success" role="status">{message}</div>
                )}

                <RentalForm
                    onSearch={handleSearch}
                    loading={loading}
                />

                {searchData && (
                    <RentalOptions
                        options={options}
                        onReserve={handleReserve}
                        loading={loading}
                    />
                )}

                {reservation && (
                    <section className="panel">
                        <h2>Reservation Details</h2>

                        <div className="details-grid">
                            <p><strong>Reservation ID:</strong> {reservation.reservationId}</p>
                            <p><strong>Vehicle:</strong> {reservation.vehicleType.replaceAll('_', ' ')}</p>
                            <p><strong>Registration:</strong> {reservation.registrationNumber}</p>
                            <p><strong>Start Date:</strong> {reservation.startDate}</p>
                            <p><strong>End Date:</strong> {reservation.endDate}</p>
                            <p><strong>Daily Mileage:</strong> {reservation.dailyMileage}</p>
                            <p><strong>Licence Years:</strong> {reservation.licenseYears}</p>
                            <p><strong>Total Amount:</strong> ${reservation.totalAmount.toFixed(2)}</p>
                            <p><strong>Status:</strong> {reservation.status}</p>
                        </div>
                    </section>
                )}

                <ManageReservation
                    onModify={handleModify}
                    onCancel={handleCancel}
                    loading={loading}
                />

            </main>
        </div>
    );
}