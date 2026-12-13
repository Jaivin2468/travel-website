import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import HeartButton from '../components/HeartButton'
import MapView from '../components/MapView'
import { useAuth } from '../context/AuthContext'
import { inr } from '../utils/format'
import { buttonClass, inputClass } from '../utils/ui'

export default function HotelDetail() {
    const { id } = useParams()
    const { user } = useAuth()
    const navigate = useNavigate()
    const [hotel, setHotel] = useState(null)
    const [rooms, setRooms] = useState([])
    const [error, setError] = useState('')

    const [roomId, setRoomId] = useState('')
    const [checkIn, setCheckIn] = useState('')
    const [checkOut, setCheckOut] = useState('')
    const [guests, setGuests] = useState(2)
    const [roomCount, setRoomCount] = useState(1)
    const [bookError, setBookError] = useState('')
    const [busy, setBusy] = useState(false)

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

    const today = new Date().toISOString().slice(0, 10)
    const room = rooms.find((r) => String(r.id) === String(roomId))
    const nights = checkIn && checkOut ? Math.round((new Date(checkOut) - new Date(checkIn)) / 86400000) : 0
    const total = room && nights > 0 ? room.pricePerNight * nights * roomCount : 0

    const book = async (e) => {
        e.preventDefault()
        setBookError('')
        setBusy(true)
        try {
            const res = await client.post('/bookings/hotel', {
                roomId: Number(roomId),
                checkIn,
                checkOut,
                guests: Number(guests),
                rooms: Number(roomCount),
            })
            navigate(`/pay/hotel/${res.data.id}`)
        } catch (err) {
            setBookError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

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
                <p className='text-sm'>
                    {hotel.freeCancellationHours > 0
                        ? 'Free cancellation up to ' + hotel.freeCancellationHours + ' hours before check-in'
                        : 'No free cancellation'}
                </p>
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
            </div>

            <section className='bg-white shadow rounded p-5'>
                <h3 className='text-xl font-semibold mb-3'>Book this hotel</h3>
                {!user ? (
                    <p className='text-sm'>
                        <Link to='/login' className='text-sky-700 underline'>Log in</Link> to book a room.
                    </p>
                ) : (
                    <form onSubmit={book} className='grid gap-4 md:grid-cols-2'>
                        {bookError && <p className='text-red-600 text-sm md:col-span-2'>{bookError}</p>}
                        <label className='text-sm md:col-span-2'>
                            Room type
                            <select className={inputClass} value={roomId} required onChange={(e) => setRoomId(e.target.value)}>
                                <option value=''>Choose a room</option>
                                {rooms.map((r) => (
                                    <option key={r.id} value={r.id}>{r.roomType} - {inr(r.pricePerNight)} per night (up to {r.capacity} guests)</option>
                                ))}
                            </select>
                        </label>
                        <label className='text-sm'>
                            Check-in
                            <input className={inputClass} type='date' min={today} value={checkIn} required
                                   onChange={(e) => setCheckIn(e.target.value)} />
                        </label>
                        <label className='text-sm'>
                            Check-out
                            <input className={inputClass} type='date' min={checkIn || today} value={checkOut} required
                                   onChange={(e) => setCheckOut(e.target.value)} />
                        </label>
                        <label className='text-sm'>
                            Guests
                            <input className={inputClass} type='number' min='1' value={guests} required
                                   onChange={(e) => setGuests(e.target.value)} />
                        </label>
                        <label className='text-sm'>
                            Number of rooms
                            <input className={inputClass} type='number' min='1' max='5' value={roomCount} required
                                   onChange={(e) => setRoomCount(e.target.value)} />
                        </label>
                        {total > 0 && (
                            <p className='md:col-span-2 text-lg font-semibold'>
                                {nights} night(s) x {roomCount} room(s) = {inr(total)}
                            </p>
                        )}
                        <div className='md:col-span-2'>
                            <button className={buttonClass} disabled={busy}>{busy ? 'Please wait...' : 'Continue to payment'}</button>
                        </div>
                    </form>
                )}
            </section>
        </div>
    )
}