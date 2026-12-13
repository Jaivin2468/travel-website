import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import StatusBadge from '../components/StatusBadge'
import { useAuth } from '../context/AuthContext'
import { fmtDate, fmtDateTime, inr } from '../utils/format'

export default function Invoice() {
    const { kind, id } = useParams()
    const { user } = useAuth()
    const [b, setB] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        client
            .get(`/bookings/${kind}/${id}`)
            .then((res) => setB(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [kind, id])

    if (error) return <p className='text-red-600'>{error}</p>
    if (!b) return <p>Loading...</p>
    const isHotel = kind === 'hotel'

    return (
        <div className='max-w-2xl mx-auto'>
            <div className='flex justify-between mb-4 print:hidden'>
                <Link to='/bookings' className='text-sky-700 underline text-sm'>Back to my bookings</Link>
                <button onClick={() => window.print()} className='bg-sky-700 text-white px-4 py-2 rounded'>
                    Print or save as PDF
                </button>
            </div>

            <div className='bg-white shadow rounded p-8 print:shadow-none'>
                <div className='flex justify-between items-start'>
                    <div>
                        <h2 className='text-2xl font-bold text-sky-800'>TravelWise</h2>
                        <p className='text-sm text-gray-500'>Booking invoice</p>
                    </div>
                    <div className='text-right text-sm space-y-1'>
                        <p>Reference: <b>{b.reference}</b></p>
                        <p>Booked on {fmtDateTime(b.createdAt)}</p>
                        <StatusBadge status={b.status} />
                    </div>
                </div>

                <p className='mt-6 text-sm'>Billed to: <b>{user.fullName}</b> ({user.email})</p>

                <table className='w-full text-sm mt-6'>
                    <thead className='border-b text-left'>
                    <tr>
                        <th className='py-2'>Description</th>
                        <th className='py-2 text-right'>Amount</th>
                    </tr>
                    </thead>
                    <tbody>
                    {isHotel ? (
                        <tr className='border-b align-top'>
                            <td className='py-3'>
                                <p className='font-medium'>{b.hotelName}, {b.destinationName}</p>
                                <p>{b.roomType} · {b.roomsBooked} room(s) · {b.guests} guest(s)</p>
                                <p>{fmtDate(b.checkIn)} to {fmtDate(b.checkOut)} ({b.nights} nights at {inr(b.pricePerNight)})</p>
                            </td>
                            <td className='py-3 text-right'>{inr(b.totalAmount)}</td>
                        </tr>
                    ) : (
                        <tr className='border-b align-top'>
                            <td className='py-3'>
                                <p className='font-medium'>Cab: {b.pickupName} to {b.dropName}</p>
                                <p>{b.destinationName} · {b.cabType} · {b.passengers} passenger(s) · about {b.distanceKm} km</p>
                                <p>Pickup {fmtDateTime(b.pickupTime)}</p>
                            </td>
                            <td className='py-3 text-right'>{inr(b.totalAmount)}</td>
                        </tr>
                    )}
                    </tbody>
                    <tfoot>
                    <tr>
                        <td className='py-3 font-semibold'>Total</td>
                        <td className='py-3 text-right font-semibold'>{inr(b.totalAmount)}</td>
                    </tr>
                    {b.status === 'CANCELLED' && (
                        <tr>
                            <td className='py-1'>Cancelled. Refund issued</td>
                            <td className='py-1 text-right'>{inr(b.refundAmount ?? 0)}</td>
                        </tr>
                    )}
                    </tfoot>
                </table>

                <p className='text-xs text-gray-500 mt-8'>This is a project demo invoice and is not a tax invoice.</p>
            </div>
        </div>
    )
}