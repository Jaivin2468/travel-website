import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import { buttonClass, inputClass } from '../utils/ui'
import { label } from '../utils/format'

const paces = [
    { value: 'RELAXED', text: 'Relaxed (2 activities a day)' },
    { value: 'NORMAL', text: 'Normal (3 activities a day)' },
    { value: 'PACKED', text: 'Packed (4 activities a day)' },
]

export default function MyTrips() {
    const [params] = useSearchParams()
    const navigate = useNavigate()
    const today = new Date().toISOString().slice(0, 10)
    const [destinations, setDestinations] = useState([])
    const [trips, setTrips] = useState([])
    const [destinationId, setDestinationId] = useState(params.get('destinationId') || '')
    const [startDate, setStartDate] = useState(params.get('start') || '')
    const [endDate, setEndDate] = useState(params.get('end') || '')
    const [pace, setPace] = useState('NORMAL')
    const [useWishlist, setUseWishlist] = useState(true)
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)
    const [tick, setTick] = useState(0)

    useEffect(() => {
        client.get('/destinations').then((res) => setDestinations(res.data))
    }, [])

    useEffect(() => {
        client.get('/itineraries').then((res) => setTrips(res.data))
    }, [tick])

    const create = async (e) => {
        e.preventDefault()
        setError('')
        setBusy(true)
        try {
            const res = await client.post('/itineraries/generate', {
                destinationId: Number(destinationId),
                startDate,
                endDate,
                pace,
                useWishlist,
            })
            navigate(`/itinerary/${res.data.id}`)
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    const remove = async (id) => {
        if (!window.confirm('Delete this itinerary?')) return
        await client.delete(`/itineraries/${id}`)
        setTick((t) => t + 1)
    }

    return (
        <div className='space-y-8'>
            <div>
                <h2 className='text-2xl font-bold mb-4'>My trips</h2>
                <form onSubmit={create} className='bg-white shadow rounded p-5 space-y-4 max-w-2xl'>
                    <h3 className='font-semibold'>Create a day-by-day itinerary</h3>
                    {error && <p className='text-red-600 text-sm'>{error}</p>}

                    <label className='block text-sm'>
                        Destination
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

                    <label className='block text-sm'>
                        Pace
                        <select className={inputClass} value={pace} onChange={(e) => setPace(e.target.value)}>
                            {paces.map((p) => (
                                <option key={p.value} value={p.value}>{p.text}</option>
                            ))}
                        </select>
                    </label>

                    <label className='flex items-center gap-2 text-sm'>
                        <input type='checkbox' checked={useWishlist} onChange={(e) => setUseWishlist(e.target.checked)} />
                        Prefer the places in my wishlist
                    </label>

                    <button className={buttonClass} disabled={busy}>{busy ? 'Planning your days...' : 'Create itinerary'}</button>
                </form>
            </div>

            <section className='space-y-3'>
                <h3 className='text-xl font-semibold'>Saved itineraries</h3>
                {trips.length === 0 && <p className='text-gray-600 text-sm'>You have not created an itinerary yet.</p>}
                {trips.map((t) => (
                    <div key={t.id} className='bg-white shadow rounded p-4 flex justify-between items-center'>
                        <div>
                            <Link to={`/itinerary/${t.id}`} className='font-semibold text-sky-800 hover:underline'>{t.title}</Link>
                            <p className='text-sm text-gray-600'>{label(t.pace)} pace · {t.itemCount} activities</p>
                        </div>
                        <button onClick={() => remove(t.id)} className='text-sm text-red-600'>Delete</button>
                    </div>
                ))}
            </section>
        </div>
    )
}