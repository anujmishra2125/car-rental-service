import { useState } from 'react';
import type { FormEvent } from 'react';
import type {
    ReservationRequest,
    VehicleType
} from '../types/rental';

interface Props {
    onModify: (
        id: number,
        data: ReservationRequest
    ) => Promise<boolean>;

    onCancel: (id: number) => Promise<boolean>;
    loading: boolean;
}

export default function ManageReservation({
    onModify, onCancel, loading
}: Props) {

    const [id, setId] = useState('');
    const [editing, setEditing] = useState(false);

    const [form, setForm] = useState<ReservationRequest>({
        vehicleType: 'SEDAN',
        startDate: '',
        endDate: '',
        dailyMileage: 0,
        licenseYears: 0
    });

    const validId = Number.isSafeInteger(Number(id))
        && Number(id) > 0;

    async function handleModify(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const success = await onModify(Number(id), form);

        if (success) {
            setEditing(false);
        }
    }

    async function handleCancel() {
        if (window.confirm('Cancel this reservation?')) {
            const success = await onCancel(Number(id));

            if (success) {
                setEditing(false);
                setId('');
            }
        }
    }

    return (
        <section className="panel">
            <h2>Manage Reservation</h2>

            <label>
                Reservation ID
                <input
                    type="number"
                    min="1"
                    value={id}
                    disabled={loading}
                    placeholder="Enter reservation ID"
                    onChange={e => setId(e.target.value)}
                />
            </label>

            <div className="button-group">
                <button
                    disabled={!validId || loading}
                    onClick={() => setEditing(!editing)}
                >
                    {editing ? 'Close Modification' : 'Modify Reservation'}
                </button>

                <button
                    className="danger"
                    disabled={!validId || loading}
                    onClick={handleCancel}
                >
                    Cancel Reservation
                </button>
            </div>

            {editing && (
                <form onSubmit={handleModify}>
                    <div className="form-grid">

                        <label>
                            Original Vehicle Type
                            <select
                                value={form.vehicleType}
                                onChange={e => setForm({
                                    ...form,
                                    vehicleType: e.target.value as VehicleType
                                })}
                            >
                                <option value="SEDAN">Sedan</option>
                                <option value="SUV">SUV</option>
                                <option value="VAN">Van</option>
                                <option value="PICKUP_TRUCK">
                                    Pickup Truck
                                </option>
                            </select>
                        </label>

                        <label>
                            Start Date
                            <input
                                type="date"
                                required
                                value={form.startDate}
                                onChange={e => setForm({
                                    ...form,
                                    startDate: e.target.value
                                })}
                            />
                        </label>

                        <label>
                            End Date
                            <input
                                type="date"
                                required
                                min={form.startDate}
                                value={form.endDate}
                                onChange={e => setForm({
                                    ...form,
                                    endDate: e.target.value
                                })}
                            />
                        </label>

                        <label>
                            Daily Mileage
                            <input
                                type="number"
                                min="0"
                                required
                                value={form.dailyMileage}
                                onChange={e => setForm({
                                    ...form,
                                    dailyMileage: Number(e.target.value)
                                })}
                            />
                        </label>

                        <label>
                            Licence Years
                            <input
                                type="number"
                                min="0"
                                required
                                value={form.licenseYears}
                                onChange={e => setForm({
                                    ...form,
                                    licenseYears: Number(e.target.value)
                                })}
                            />
                        </label>

                    </div>

                    <button
                        type="submit"
                        disabled={!validId || loading}
                    >
                        {loading ? 'Processing...' : 'Save Changes'}
                    </button>
                </form>
            )}
        </section>
    );
}