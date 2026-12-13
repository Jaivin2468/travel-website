import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import { useAuth } from '../context/AuthContext'
import ToleranceFields from '../components/ToleranceFields'
import BestMonths from '../components/BestMonths'
import TripResult from '../components/TripResult'
import { buttonClass, inputClass } from '../utils/ui'

export default function PlanTrip() {
    const { user } = useAuth()
    const today = new Date().toISOString().slice(0, 10)
    const [destinations, setDestinations] = useState([])
    const [destinationId, setDestinationId] = useState('')
    const [startDate, setStartDate] = useState('')
    const [endDate, setEndDate] = useState('')
    const [custom, setCustom] = useState(false)
    const [tolerances, setTolerances] = useState({
        heatTolerance: user.heatTolerance,
        coldTolerance: user.coldTolerance,
        humidityTolerance: user.humidityTolerance,
    })
    const [plan, setPlan] = useState(null)
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        client.get('/destinations').then((res) => setDestinations(res.data))
    }, [])

    const submit = async (e) => {
        e.preventDefault()
        setError('')
        setPlan(null)
        setBusy(true)
        try {
            const body = { destinationId: Number(destinationId), startDate, endDate, ...(custom ? tolerances : {}) }
            const res = await client.post('/trips/plan', body)
            setPlan(res.data)
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    return (
        <div>
            <h2 className='text-2xl font-bold mb-4'>Plan a trip</h2>
            <form onSubmit={submit} className='bg-white shadow rounded p-5 space-y-4 max-w-2xl'>
                {error && <p className='text-red-600 text-sm'>{error}</p>}

                <label className='block text-sm'>
                    Where do you want to go?
                    <select className={inputClass} value={destinationId} required
                            onChange={(e) => setDestinationId(e.target.value)}>
                        <option value=''>Choose a destination</option>
                        {destinations.map((d) => (
                            <option key={d.id} value={d.id}>{d.name}, {d.country}</option>
                        ))}
                    </select>
                </label>

                <div className='grid grid-cols-2 gap-4'>
                    <label className='block text-sm'>
                        Start date
                        <input className={inputClass} type='date' min={today} value={startDate} required
                               onChange={(e) => setStartDate(e.target.value)} />
                    </label>
                    <label className='block text-sm'>
                        End date
                        <input className={inputClass} type='date' min={startDate || today} value={endDate} required
                               onChange={(e) => setEndDate(e.target.value)} />
                    </label>
                </div>

                <p className='text-sm text-gray-600'>
                    Your profile says: heat {user.heatTolerance}, cold {user.coldTolerance}, humidity {user.humidityTolerance} (out of 5).
                </p>
                <label className='flex items-center gap-2 text-sm'>
                    <input type='checkbox' checked={custom} onChange={(e) => setCustom(e.target.checked)} />
                    Use different values for this trip only
                </label>
                {custom && <ToleranceFields form={tolerances} setForm={setTolerances} />}

                <button className={buttonClass} disabled={busy}>{busy ? 'Checking the weather...' : 'Plan my trip'}</button>
            </form>

            <BestMonths destinationId={destinationId} tolerances={custom ? tolerances : null} />

            {plan && (
                <div className='mt-6'>
                    <Link
                        to={`/trips?destinationId=${plan.destination.id}&start=${plan.startDate}&end=${plan.endDate}`}
                        className='inline-block bg-sky-700 text-white px-5 py-2 rounded'
                    >
                        Build a day-by-day itinerary for these dates
                    </Link>
                </div>
            )}

            {plan && <TripResult plan={plan} />}
        </div>
    )
}