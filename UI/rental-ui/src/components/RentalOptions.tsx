import type {
    RentalOptionResponse,
    VehicleType
} from '../types/rental';

interface Props {
    options: RentalOptionResponse[];
    onReserve: (vehicleType: VehicleType) => void;
    loading: boolean;
}

export default function RentalOptions({
    options, onReserve, loading
}: Props) {

    return (
        <section className="panel">
            <h2>Available Vehicles</h2>

            {options.length === 0 ? (
                <p>No vehicles available.</p>
            ) : (
                <div className="vehicle-grid">
                    {options.map(option => (
                        <div
                            className="vehicle-card"
                            key={option.vehicleType}
                        >
                            <h3>
                                {option.vehicleType.replaceAll('_', ' ')}
                            </h3>

                            <p className="price">
                                ${option.totalAmount.toFixed(2)}
                            </p>

                            <p>Total rental amount</p>

                            <button
                                disabled={loading}
                                onClick={() => onReserve(option.vehicleType)}
                            >
                                Reserve
                            </button>
                        </div>
                    ))}
                </div>
            )}
        </section>
    );
}