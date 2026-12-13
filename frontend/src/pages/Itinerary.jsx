import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import MapView from '../components/MapView'
import ScoreBadge from '../components/ScoreBadge'
import { fmtDate, inr, label } from '../utils/format'
import { inputClass } from '../utils/ui'

const slots = ['MORNING', 'AFTERNOON', 'EVENING']

const levelStyle = {
    SEVERE: 'bg-red-50 border-red-300 text-red-800',
    WARNING: 'bg-amber-50 border-amber-300 text-amber-800',
    INFO: 'bg-sky-50 border-sky-300 text-sky-800',
}

function ItemRow({ item, date, dates, indoorOptions, onRemove, onMove, onSwap }) {
    const [moving, setMoving] = useState(false)
    const [moveDate, setMoveDate] = useState(date)
    const [moveSlot, setMoveSlot] = useState(item.slot)

    return (
        <div className={'rounded p-3 border ' + (item.weatherWarning ? 'border-amber-300 bg-amber-50' : 'border-gray-200 bg-white')}>
            <div className='flex justify-between gap-2'>
                <div>
                    <p className='font-medium'>{item.name}</p>
                    <p className='text-xs text-gray-600'>
                        {label(item.category)} · {item.indoor ? 'Indoor' : 'Outdoor'} · about {item.visitHours} h ·{' '}
                        {item.ticketPrice === 0 ? 'Free' : inr(item.ticketPrice)}
                    </p>
                </div>
                <div className='flex gap-3 text-xs whitespace-nowrap'>
                    <button onClick={() => setMoving(!moving)} className='text-sky-700'>Move</button>
                    <button onClick={() => onRemove(item.id)} className='text-red-600'>Remove</button>
                </div>
            </div>

            {item.weatherWarning && (
                <div className='mt-2 text-xs text-amber-800 space-y-2'>
                    <p>{item.warning}</p>
                    {indoorOptions.length > 0 && (
                        <select className={inputClass} defaultValue=''
                                onChange={(e) => e.target.value && onSwap(item.id, Number(e.target.value))}>
                            <option value=''>Swap for an indoor place...</option>
                            {indoorOptions.map((o) => (
                                <option key={o.id} value={o.id}>{o.name}</option>
                            ))}
                        </select>
                    )}
                </div>
            )}

            {moving && (
                <div className='mt-2 flex flex-wrap items-center gap-2 text-sm'>
                    <select className='border rounded px-2 py-1' value={moveDate} onChange={(e) => setMoveDate(e.target.value)}>
                        {dates.map((d) => (
                            <option key={d} value={d}>{fmtDate(d)}</option>
                        ))}
                    </select>
                    <select className='border rounded px-2 py-1' value={moveSlot} onChange={(e) => setMoveSlot(e.target.value)}>
                        {slots.map((s) => (
                            <option key={s} value={s}>{label(s)}</option>
                        ))}
                    </select>
                    <button onClick={() => { onMove(item.id, moveDate, moveSlot); setMoving(false) }}
                            className='bg-sky-700 text-white px-3 py-1 rounded'>
                        Save
                    </button>
                </div>
            )}
        </div>
    )
}

function DayCard({ day, dates, places, usedIds, onAdd, onRemove, onMove, onSwap }) {
    const w = day.weather
    const available = places.filter((p) => !usedIds.has(p.id))

    return (
        <section className='bg-white shadow rounded p-4 space-y-3'>
            <div className='flex flex-wrap justify-between items-center gap-2'>
                <h3 className='text-lg font-semibold'>{fmtDate(day.date)}</h3>
                <div className='flex flex-wrap items-center gap-2 text-sm text-gray-600'>
                    <span>{w.highC}° / {w.lowC}°C · feels up to {w.feelsHighC}°C · rain {w.rainChance}%</span>
                    <span className='text-xs'>{w.source === 'FORECAST' ? 'Forecast' : 'Typical'}</span>
                    <ScoreBadge score={w.comfortScore} />
                </div>
            </div>

            {day.stay && <p className='text-sm bg-sky-50 rounded p-2'>Your stay: <b>{day.stay}</b></p>}
            {day.cabs.map((c) => (
                <p key={c} className='text-sm bg-sky-50 rounded p-2'>Cab booked: {c}</p>
            ))}

            {day.alerts.map((a) => (
                <div key={a.type + a.level} className={'border rounded p-3 text-sm ' + levelStyle[a.level]}>
                    <p className='font-semibold'>{a.level === 'SEVERE' ? 'Alert: ' : 'Heads up: '}{a.message}</p>
                    <p>{a.advice}</p>
                </div>
            ))}
            {day.indoorOptions.length > 0 && (
                <p className='text-xs text-gray-600'>
                    Indoor options for this day: {day.indoorOptions.map((o) => o.name).join(', ')}
                </p>
            )}

            {slots.map((slot) => {
                const here = day.items.filter((i) => i.slot === slot)
                return (
                    <div key={slot}>
                        <p className='text-sm font-medium text-gray-700 mb-1'>{label(slot)}</p>
                        <div className='space-y-2'>
                            {here.map((item) => (
                                <ItemRow key={item.id} item={item} date={day.date} dates={dates}
                                         indoorOptions={day.indoorOptions} onRemove={onRemove} onMove={onMove} onSwap={onSwap} />
                            ))}
                            <select className={inputClass} defaultValue=''
                                    onChange={(e) => {
                                        if (e.target.value) {
                                            onAdd(day.date, slot, Number(e.target.value))
                                            e.target.value = ''
                                        }
                                    }}>
                                <option value=''>{here.length === 0 ? 'Free time. Add a place...' : 'Add another place...'}</option>
                                {available.map((p) => (
                                    <option key={p.id} value={p.id}>{p.name}</option>
                                ))}
                            </select>
                        </div>
                    </div>
                )
            })}
        </section>
    )
}

export default function Itinerary() {
    const { id } = useParams()
    const navigate = useNavigate()
    const [plan, setPlan] = useState(null)
    const [places, setPlaces] = useState([])
    const [view, setView] = useState('days')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        client
            .get(`/itineraries/${id}`)
            .then((res) => setPlan(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [id])

    const destinationId = plan?.destination.id
    useEffect(() => {
        if (!destinationId) return
        client.get('/places', { params: { destinationId } }).then((res) => setPlaces(res.data))
    }, [destinationId])

    const run = async (request) => {
        setError('')
        setBusy(true)
        try {
            const res = await request()
            setPlan(res.data)
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    const add = (date, slot, placeId) => run(() => client.post(`/itineraries/${id}/items`, { placeId, date, slot }))
    const remove = (itemId) => run(() => client.delete(`/itineraries/${id}/items/${itemId}`))
    const move = (itemId, date, slot) => run(() => client.put(`/itineraries/${id}/items/${itemId}`, { date, slot }))
    const swap = (itemId, placeId) => run(() => client.put(`/itineraries/${id}/items/${itemId}`, { placeId }))

    const deleteTrip = async () => {
        if (!window.confirm('Delete this itinerary?')) return
        await client.delete(`/itineraries/${id}`)
        navigate('/trips')
    }

    if (!plan) return <p className={error ? 'text-red-600' : ''}>{error || 'Loading...'}</p>

    const dates = plan.days.map((d) => d.date)
    const usedIds = new Set(plan.days.flatMap((d) => d.items.map((i) => i.placeId)))
    const points = plan.days.flatMap((d) =>
        d.items.map((i) => ({
            id: i.id,
            kind: 'place',
            lat: i.latitude,
            lng: i.longitude,
            title: i.name,
            subtitle: fmtDate(d.date) + ', ' + label(i.slot),
        })),
    )

    return (
        <div className='space-y-6'>
            <Link to='/trips' className='text-sky-700 underline text-sm'>Back to my trips</Link>

            <div className='flex flex-wrap justify-between items-start gap-3'>
                <div>
                    <h2 className='text-2xl font-bold text-sky-800'>{plan.title}</h2>
                    <p className='text-sm text-gray-600'>
                        {label(plan.pace)} pace · your comfort range feels like {plan.limits.coldLimitC}°C to {plan.limits.heatLimitC}°C
                    </p>
                    {plan.alertCount > 0 && (
                        <p className='text-sm text-amber-800 mt-1'>{plan.alertCount} weather alert(s) on this trip</p>
                    )}
                </div>
                <div className='flex gap-2'>
                    {['days', 'map'].map((v) => (
                        <button key={v} onClick={() => setView(v)}
                                className={'px-3 py-1 rounded text-sm ' + (view === v ? 'bg-sky-700 text-white' : 'bg-white shadow')}>
                            {v === 'days' ? 'Days' : 'Map'}
                        </button>
                    ))}
                    <button onClick={deleteTrip} className='px-3 py-1 rounded text-sm text-red-600 bg-white shadow'>Delete</button>
                </div>
            </div>

            {error && <p className='text-red-600 text-sm'>{error}</p>}
            {busy && <p className='text-sm text-gray-500'>Updating...</p>}
            {plan.notes.length > 0 && (
                <div className='bg-amber-50 border border-amber-200 rounded p-3 text-sm'>
                    {plan.notes.map((n) => (
                        <p key={n}>{n} The weather and alerts refresh each time you open this page.</p>
                    ))}
                </div>
            )}

            {view === 'map' ? (
                <MapView points={points} height={480} />
            ) : (
                <div className='space-y-4'>
                    {plan.days.map((day) => (
                        <DayCard key={day.date} day={day} dates={dates} places={places} usedIds={usedIds}
                                 onAdd={add} onRemove={remove} onMove={move} onSwap={swap} />
                    ))}
                </div>
            )}
        </div>
    )
}