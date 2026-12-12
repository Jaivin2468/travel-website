import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import HeartButton from '../components/HeartButton'
import MapView from '../components/MapView'
import { inr } from '../utils/format'

export default function HotelDetail() {
    const { id } = useParams()
    const [hotel, setHotel] = useState(null)
    const [rooms, setRooms] = useState([])
    const [error, setError] = useState('')

    useEffect(() => {
        Promise.all([client.get(`/hotels/${id}`), client.get(`/hotels/${id}/rooms`)])
            .then(([h, r]) => {
                setHotel(h.data)
                setRooms(r.data)
            })
            .catch((err) => setError(errorMessage(err)))
    }, [id])

    if (error) return <p className='text-red-600'>{error}</p>
    if (!hotel) return <p>Loading...</p>

    return (
        <div className='space-y-6'>
            <Link to={`/hotels?destinationId=${hotel.destinationId}`} className='text-sky-700 underline text-sm'>
                Back to hotels
            </Link>
            <div>
                <div className='flex items-center gap-3'>
                    <h2 className='text-3xl font-bold text-sky-800'>{hotel.name}</h2>
                    <HeartButton type='HOTEL' id={hotel.id} />
                </div>
                <p className='text-gray-600'>{'★'.repeat(hotel.stars)} · rated {hotel.rating}</p>
                <p className='mt-2'>{hotel.description}</p>
                <p className='text-sm mt-2'>Amenities: {hotel.amenities}</p>
                <p className='text-sm'>Free cancellation up to {hotel.freeCancellationHours} hours before check-in</p>
            </div>

            {hotel.latitude != null && hotel.longitude != null && (
                <MapView height={260} points={[{
                    id: hotel.id, kind: 'hotel', lat: hotel.latitude, lng: hotel.longitude,
                    title: hotel.name, subtitle: hotel.address,
                }]} />
            )}

            <div>
                <h3 className='text-xl font-semibold mb-2'>Rooms</h3>
                <table className='w-full text-sm bg-white shadow rounded'>
                    <thead className='bg-gray-100 text-left'>
                    <tr>
                        <th className='p-2'>Type</th>
                        <th className='p-2'>Guests</th>
                        <th className='p-2'>Price per night</th>
                    </tr>
                    </thead>
                    <tbody>
                    {rooms.map((r) => (
                        <tr key={r.id} className='border-t'>
                            <td className='p-2'>{r.roomType}</td>
                            <td className='p-2'>{r.capacity}</td>
                            <td className='p-2'>{inr(r.pricePerNight)}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
                <p className='text-sm text-gray-500 mt-3'>Booking arrives in Phase 5.</p>
            </div>
        </div>
    )
}