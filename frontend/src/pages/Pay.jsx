import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import PayButton from '../components/PayButton'
import StatusBadge from '../components/StatusBadge'
import { fmtDate, fmtDateTime, inr } from '../utils/format'

export default function Pay() {
    const { kind, id } = useParams()
    const [booking, setBooking] = useState(null)
    const [error, setError] = useState('')
    const [paid, setPaid] = useState(null)

    useEffect(() => {
        client
            .get(`/bookings/${kind}/${id}`)
            .then((res) => setBooking(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [kind, id, paid])

    if (error) return <p className='text-red-600'>{error}</p>
    if (!booking) return <p>Loading...</p>

    const isHotel = kind === 'hotel'

    return (
        <div className='max-w-xl mx-auto bg-white shadow rounded p-6 space-y-4'>
            <div className='flex justify-between items-start'>
                <h2 className='text-2xl font-bold'>Complete your booking</h2>
                <StatusBadge status={booking.status} />
            </div>
            <p className='text-sm text-gray-500'>Reference {booking.reference}</p>

            {isHotel ? (
                <div className='text-sm space-y-1'>
                    <p className='font-semibold text-lg'>{booking.hotelName}, {booking.destinationName}</p>
                    <p>{booking.roomType} · {booking.roomsBooked} room(s) · {booking.guests} guest(s)</p>
                    <p>{fmtDate(booking.checkIn)} to {fmtDate(booking.checkOut)} ({booking.nights} nights)</p>
                    <p>{inr(booking.pricePerNight)} per night</p>
                    <p className='text-gray-600'>
                        {booking.freeCancellationHours > 0
                            ? 'Free cancellation up to ' + booking.freeCancellationHours + ' hours before check-in.'
                            : 'No free cancellation.'}
                    </p>
                </div>
            ) : (
                <div className='text-sm space-y-1'>
                    <p className='font-semibold text-lg'>{booking.pickupName} to {booking.dropName}</p>
                    <p>{booking.destinationName} · {booking.cabType} · {booking.passengers} passenger(s)</p>
                    <p>Pickup {fmtDateTime(booking.pickupTime)} · about {booking.distanceKm} km</p>
                </div>
            )}

            <p className='text-xl font-semibold'>Total: {inr(booking.totalAmount)}</p>

            {paid ? (
                <div className='bg-green-50 border border-green-200 rounded p-4 space-y-2'>
                    <p className='text-green-800 font-medium'>{paid.message}</p>
                    <Link to='/bookings' className='text-sky-700 underline'>Go to my bookings</Link>
                </div>
            ) : booking.status === 'PENDING_PAYMENT' ? (
                <PayButton kind={kind} bookingId={booking.id} amount={booking.totalAmount} onPaid={setPaid} />
            ) : (
                <p className='text-sm text-gray-600'>
                    This booking is already {booking.status === 'CONFIRMED' ? 'paid' : 'cancelled'}.{' '}
                    <Link to='/bookings' className='text-sky-700 underline'>Go to my bookings</Link>
                </p>
            )}
        </div>
    )
}