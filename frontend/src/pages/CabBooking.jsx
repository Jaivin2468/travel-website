import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import { inr } from '../utils/format'
import { buttonClass, inputClass } from '../utils/ui'

const groupLabels = { LOCATION: 'Airports and stations', HOTEL: 'Hotels', PLACE: 'Places' }

const toRef = (value) => {
    const [kind, id] = value.split(':')
    return { kind, id: Number(id) }
}

const minPickup = () => {
    const d = new Date(Date.now() + 60 * 60 * 1000)
    d.setMinutes(d.getMinutes() - d.getTimezoneOffset())
    return d.toISOString().slice(0, 16)
}

function PointOptions({ points }) {
    return Object.entries(groupLabels).map(([kind, text]) => {
        const items = points.filter((p) => p.kind === kind)
        if (items.length === 0) return null
        return (
            <optgroup key={kind} label={text}>
                {items.map((p) => (
                    <option key={kind + p.id} value={kind + ':' + p.id}>{p.name}</option>
                ))}
            </optgroup>
        )
    })
}

export default function CabBooking() {
    const navigate = useNavigate()
    const [destinations, setDestinations] = useState([])
    const [rates, setRates] = useState([])
    const [points, setPoints] = useState([])
    const [destinationId, setDestinationId] = useState('')
    const [pickup, setPickup] = useState('')
    const [drop, setDrop] = useState('')
    const [rateId, setRateId] = useState('')
    const [pickupTime, setPickupTime] = useState('')
    const [passengers, setPassengers] = useState(2)
    const [quote, setQuote] = useState(null)
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        client.get('/destinations').then((res) => setDestinations(res.data))
        client.get('/cabs/rates').then((res) => setRates(res.data))
    }, [])

    useEffect(() => {
        if (!destinationId) return
        client.get('/cabs/points', { params: { destinationId } }).then((res) => setPoints(res.data))
    }, [destinationId])

    const key = [destinationId, pickup, drop, rateId].join('|')
    const quoteValid = quote && quote.key === key

    const changeDestination = (value) => {
        setDestinationId(value)
        setPoints([])
        setPickup('')
        setDrop('')
        setQuote(null)
    }

    const baseBody = () => ({
        destinationId: Number(destinationId),
        pickup: toRef(pickup),
        drop: toRef(drop),
        cabRateId: Number(rateId),
    })

    const getFare = async () => {
        setError('')
        if (!destinationId || !pickup || !drop || !rateId) {
            setError('Choose a destination, pickup, drop and cab type first')
            return
        }
        try {
            const res = await client.post('/cabs/quote', baseBody())
            setQuote({ ...res.data, key })
        } catch (err) {
            setQuote(null)
            setError(errorMessage(err))
        }
    }

    const book = async () => {
        setError('')
        if (!pickupTime) {
            setError('Choose the pickup date and time')
            return
        }
        setBusy(true)
        try {
            const res = await client.post('/bookings/cab', {
                ...baseBody(),
                pickupTime,
                passengers: Number(passengers),
            })
            navigate(`/pay/cab/${res.data.id}`)
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    return (
        <div className='max-w-2xl'>
            <h2 className='text-2xl font-bold mb-4'>Book a cab</h2>
            <div className='bg-white shadow rounded p-5 space-y-4'>
                {error && <p className='text-red-600 text-sm'>{error}</p>}

                <label className='block text-sm'>
                    Destination
                    <select className={inputClass} value={destinationId} onChange={(e) => changeDestination(e.target.value)}>
                        <option value=''>Choose a destination</option>
                        {destinations.map((d) => (
                            <option key={d.id} value={d.id}>{d.name}</option>
                        ))}
                    </select>
                </label>

                <div className='grid gap-4 md:grid-cols-2'>
                    <label className='block text-sm'>
                        Pickup
                        <select className={inputClass} value={pickup} onChange={(e) => setPickup(e.target.value)}>
                            <option value=''>Choose pickup</option>
                            <PointOptions points={points} />
                        </select>
                    </label>
                    <label className='block text-sm'>
                        Drop
                        <select className={inputClass} value={drop} onChange={(e) => setDrop(e.target.value)}>
                            <option value=''>Choose drop</option>
                            <PointOptions points={points} />
                        </select>
                    </label>
                </div>

                <label className='block text-sm'>
                    Cab type
                    <select className={inputClass} value={rateId} onChange={(e) => setRateId(e.target.value)}>
                        <option value=''>Choose a cab</option>
                        {rates.map((r) => (
                            <option key={r.id} value={r.id}>{r.name} (up to {r.capacity} passengers)</option>
                        ))}
                    </select>
                </label>

                <button type='button' onClick={getFare} className='border border-sky-700 text-sky-700 px-4 py-2 rounded'>
                    Get fare
                </button>

                {quoteValid && (
                    <div className='bg-sky-50 rounded p-4'>
                        <p className='font-semibold'>{quote.pickupName} to {quote.dropName}</p>
                        <p className='text-sm text-gray-600'>About {quote.distanceKm} km · {quote.cabType}</p>
                        <p className='text-xl font-semibold mt-1'>Fare: {inr(quote.fare)}</p>
                    </div>
                )}

                {quoteValid && (
                    <div className='grid gap-4 md:grid-cols-2'>
                        <label className='block text-sm'>
                            Pickup date and time
                            <input className={inputClass} type='datetime-local' min={minPickup()} value={pickupTime}
                                   onChange={(e) => setPickupTime(e.target.value)} />
                        </label>
                        <label className='block text-sm'>
                            Passengers
                            <input className={inputClass} type='number' min='1' value={passengers}
                                   onChange={(e) => setPassengers(e.target.value)} />
                        </label>
                        <div className='md:col-span-2'>
                            <button onClick={book} disabled={busy} className={buttonClass}>
                                {busy ? 'Please wait...' : 'Book and continue to payment'}
                            </button>
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}