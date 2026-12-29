import { useState } from 'react';
import type { FormEvent } from 'react';
import type { RentalRequest } from '../types/rental';

interface Props {
    onSearch: (data: RentalRequest) => void;
    loading: boolean;
}

export default function RentalForm({ onSearch, loading }: Props) {

    const [form, setForm] = useState<RentalRequest>({
        startDate: '',
        endDate: '',
        dailyMileage: 0,
        licenseYears: 0
    });

    function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        onSearch(form);
    }

    return (
        <section className="panel">
            <h2>Find Your Rental Car</h2>

            <form onSubmit={handleSubmit}>
                <div className="form-grid">

                    <label>
                        Start Date
                        <input
                            type="date"
                            required
                            value={form.startDate}
                            onChange={e => setForm({
                                ...form, startDate: e.target.value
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
                                ...form, endDate: e.target.value
                            })}
                        />
                    </label>

                    <label>
                        Approx. Daily Mileage
                        <input
                            type="number"
                            min="0"
                            required
                            value={form.dailyMileage}
                            onChange={e => setForm({
                                ...form, dailyMileage: Number(e.target.value)
                            })}
                        />
                    </label>

                    <label>
                        Years Holding Driving Licence
                        <input
                            type="number"
                            min="0"
                            required
                            value={form.licenseYears}
                            onChange={e => setForm({
                                ...form, licenseYears: Number(e.target.value)
                            })}
                        />
                    </label>

                </div>

                <button type="submit" disabled={loading}>
                    {loading ? 'Searching...' : 'Get Available Options'}
                </button>
            </form>
        </section>
    );
}