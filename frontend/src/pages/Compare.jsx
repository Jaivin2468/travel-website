import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import { inr } from '../utils/format'

const best = 'text-green-700 font-semibold'

export default function Compare() {
    const [params] = useSearchParams()
    const ids = params.get('ids') || ''
    const [items, setItems] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        client
            .get('/hotels/compare', { params: { ids } })
            .then((res) => setItems(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [ids])

    if (error) {
        return (
            <div>
                <p className='text-red-600'>{error}</p>
                <Link to='/hotels' className='text-sky-700 underline'>Back to hotels</Link>
            </div>
        )
    }
    if (!items) return <p>Loading...</p>

    const bestPrice = Math.min(...items.map((i) => i.hotel.startingPrice ?? Infinity))
    const bestRating = Math.max(...items.map((i) => i.hotel.rating))
    const bestDistance = Math.min(...items.map((i) => i.distanceFromCentreKm ?? Infinity))
    const bestCancel = Math.max(...items.map((i) => i.hotel.freeCancellationHours))

    const list = (text) => (text || '').split(',').map((a) => a.trim()).filter(Boolean)
    const allAmenities = [...new Set(items.flatMap((i) => list(i.hotel.amenities)))]
    const has = (item, a) => list(item.hotel.amenities).some((x) => x.toLowerCase() === a.toLowerCase())

    return (
        <div>
            <h2 className='text-2xl font-bold mb-4'>Compare hotels</h2>
            <div className='overflow-x-auto'>
                <table className='w-full text-sm bg-white shadow rounded'>
                    <thead className='bg-gray-100 text-left'>
                    <tr>
                        <th className='p-3'></th>
                        {items.map((i) => (
                            <th key={i.hotel.id} className='p-3'>
                                <Link to={`/hotels/${i.hotel.id}`} className='text-sky-800 hover:underline'>{i.hotel.name}</Link>
                            </th>
                        ))}
                    </tr>
                    </thead>
                    <tbody>
                    <tr className='border-t'>
                        <td className='p-3 font-medium'>Stars</td>
                        {items.map((i) => <td key={i.hotel.id} className='p-3'>{'★'.repeat(i.hotel.stars)}</td>)}
                    </tr>
                    <tr className='border-t'>
                        <td className='p-3 font-medium'>Rating</td>
                        {items.map((i) => (
                            <td key={i.hotel.id} className={'p-3 ' + (i.hotel.rating === bestRating ? best : '')}>{i.hotel.rating}</td>
                        ))}
                    </tr>
                    <tr className='border-t'>
                        <td className='p-3 font-medium'>Cheapest room per night</td>
                        {items.map((i) => (
                            <td key={i.hotel.id} className={'p-3 ' + (i.hotel.startingPrice === bestPrice ? best : '')}>
                                {i.hotel.startingPrice ? inr(i.hotel.startingPrice) : 'n/a'}
                            </td>
                        ))}
                    </tr>
                    <tr className='border-t'>
                        <td className='p-3 font-medium'>Free cancellation</td>
                        {items.map((i) => (
                            <td key={i.hotel.id} className={'p-3 ' + (i.hotel.freeCancellationHours === bestCancel ? best : '')}>
                                {i.hotel.freeCancellationHours === 0 ? 'Not offered' : 'Up to ' + i.hotel.freeCancellationHours + ' h before'}
                            </td>
                        ))}
                    </tr>
                    <tr className='border-t'>
                        <td className='p-3 font-medium'>Distance from city centre</td>
                        {items.map((i) => (
                            <td key={i.hotel.id} className={'p-3 ' + (i.distanceFromCentreKm === bestDistance ? best : '')}>
                                {i.distanceFromCentreKm != null ? i.distanceFromCentreKm + ' km' : 'n/a'}
                            </td>
                        ))}
                    </tr>
                    {allAmenities.map((a) => (
                        <tr key={a} className='border-t'>
                            <td className='p-3 font-medium'>{a}</td>
                            {items.map((i) => (
                                <td key={i.hotel.id} className='p-3'>{has(i, a) ? 'Yes' : '-'}</td>
                            ))}
                        </tr>
                    ))}
                    <tr className='border-t align-top'>
                        <td className='p-3 font-medium'>Rooms</td>
                        {items.map((i) => (
                            <td key={i.hotel.id} className='p-3'>
                                {i.rooms.map((r) => (
                                    <p key={r.id}>{r.roomType}: {inr(r.pricePerNight)} ({r.capacity} guests)</p>
                                ))}
                            </td>
                        ))}
                    </tr>
                    </tbody>
                </table>
            </div>
            <p className='text-xs text-gray-500 mt-2'>Green marks the best value in each row.</p>
            <Link to='/hotels' className='text-sky-700 underline text-sm'>Back to hotels</Link>
        </div>
    )
}