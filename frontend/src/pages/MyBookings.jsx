import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import StatusBadge from '../components/StatusBadge'
import { fmtDate, fmtDateTime, inr } from '../utils/format'

function Card({ kind, b, title, lines, onCancel }) {
    return (
        <div className='bg-white shadow rounded p-4'>
            <div className='flex justify-between items-start gap-3'>
                <div>
                    <p className='font-semibold'>{title}</p>
                    <p className='text-xs text-gray-500'>Reference {b.reference}</p>
                </div>
                <StatusBadge status={b.status} />
            </div>
            <div className='text-sm text-gray-700 mt-2 space-y-1'>
                {lines.map((line, i) => (
                    <p key={i}>{line}</p>
                ))}
            </div>
            <p className='font-semibold mt-2'>
                {inr(b.totalAmount)}
                {b.status === 'CANCELLED' && b.refundAmount != null && (
                    <span className='font-normal text-sm text-gray-600'> · refunded {inr(b.refundAmount)}</span>
                )}
            </p>
            <div className='flex gap-4 mt-3 text-sm'>
                {b.status === 'PENDING_PAYMENT' && (
                    <Link to={`/pay/${kind}/${b.id}`} className='text-sky-700 underline'>Pay now</Link>
                )}
                {b.status !== 'CANCELLED' && (
                    <button onClick={() => onCancel(kind, b.id)} className='text-red-600'>Cancel</button>
                )}
                {b.status !== 'PENDING_PAYMENT' && (
                    <Link to={`/invoice/${kind}/${b.id}`} className='text-sky-700 underline'>Invoice</Link>
                )}
            </div>
        </div>
    )
}

export default function MyBookings() {
    const [data, setData] = useState(null)
    const [error, setError] = useState('')
    const [cancelling, setCancelling] = useState(null)
    const [tick, setTick] = useState(0)

    useEffect(() => {
        client
            .get('/bookings')
            .then((res) => setData(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [tick])

    const askCancel = async (kind, id) => {
        setError('')
        try {
            const res = await client.get(`/bookings/${kind}/${id}/refund-preview`)
            setCancelling({ kind, id, preview: res.data })
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    const confirmCancel = async () => {
        try {
            await client.post(`/bookings/${cancelling.kind}/${cancelling.id}/cancel`)
            setCancelling(null)
            setTick((t) => t + 1)
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    if (!data) return <p>{error || 'Loading...'}</p>
    const { hotels, cabs } = data

    return (
        <div className='space-y-8'>
            <h2 className='text-2xl font-bold'>My bookings</h2>
            {error && <p className='text-red-600 text-sm'>{error}</p>}

            {cancelling && (
                <div className='border border-amber-300 bg-amber-50 rounded p-4 space-y-3'>
                    <p className='font-semibold'>Cancel this booking?</p>
                    <p className='text-sm'>{cancelling.preview.message}</p>
                    <p className='text-sm'>
                        Refund: <b>{inr(cancelling.preview.refundAmount)}</b> of {inr(cancelling.preview.totalAmount)}
                    </p>
                    <div className='flex gap-3'>
                        <button onClick={confirmCancel} className='bg-red-600 text-white px-4 py-2 rounded'>
                            Yes, cancel booking
                        </button>
                        <button onClick={() => setCancelling(null)} className='border px-4 py-2 rounded'>Keep booking</button>
                    </div>
                </div>
            )}

            {hotels.length === 0 && cabs.length === 0 && (
                <p className='text-gray-600'>
                    You have no bookings yet. <Link to='/hotels' className='text-sky-700 underline'>Find a hotel</Link> or{' '}
                    <Link to='/cabs' className='text-sky-700 underline'>book a cab</Link>.
                </p>
            )}

            {hotels.length > 0 && (
                <section className='space-y-3'>
                    <h3 className='text-xl font-semibold'>Hotel stays</h3>
                    {hotels.map((b) => (
                        <Card key={b.id} kind='hotel' b={b} onCancel={askCancel}
                              title={b.hotelName + ', ' + b.destinationName}
                              lines={[
                                  b.roomType + ' · ' + b.roomsBooked + ' room(s) · ' + b.guests + ' guest(s)',
                                  fmtDate(b.checkIn) + ' to ' + fmtDate(b.checkOut) + ' (' + b.nights + ' nights)',
                              ]} />
                    ))}
                </section>
            )}

            {cabs.length > 0 && (
                <section className='space-y-3'>
                    <h3 className='text-xl font-semibold'>Cab rides</h3>
                    {cabs.map((b) => (
                        <Card key={b.id} kind='cab' b={b} onCancel={askCancel}
                              title={b.pickupName + ' to ' + b.dropName}
                              lines={[
                                  b.cabType + ' · ' + b.passengers + ' passenger(s) · about ' + b.distanceKm + ' km',
                                  'Pickup ' + fmtDateTime(b.pickupTime),
                              ]} />
                    ))}
                </section>
            )}
        </div>
    )
}