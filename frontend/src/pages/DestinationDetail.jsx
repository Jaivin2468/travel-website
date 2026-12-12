import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import HeartButton from '../components/HeartButton'
import { inr, label, monthNames } from '../utils/format'

export default function DestinationDetail() {
    const { id } = useParams()
    const [data, setData] = useState(null)
    const [error, setError] = useState('')

    useEffect(() => {
        Promise.all([
            client.get(`/destinations/${id}`),
            client.get(`/destinations/${id}/climate`),
            client.get('/places', { params: { destinationId: id } }),
            client.get('/hotels', { params: { destinationId: id } }),
        ])
            .then(([d, c, p, h]) => setData({ destination: d.data, climate: c.data, places: p.data, hotels: h.data }))
            .catch((err) => setError(errorMessage(err)))
    }, [id])

    if (error) return <p className='text-red-600'>{error}</p>
    if (!data) return <p>Loading...</p>
    const { destination, climate, places, hotels } = data

    return (
        <div className='space-y-8'>
            <div>
                <h2 className='text-3xl font-bold text-sky-800'>{destination.name}, {destination.country}</h2>
                <p className='text-gray-600 mt-2'>{destination.description}</p>
            </div>

            <section>
                <h3 className='text-xl font-semibold mb-2'>Typical weather by month</h3>
                <div className='overflow-x-auto'>
                    <table className='text-sm bg-white shadow rounded'>
                        <thead className='bg-gray-100'>
                        <tr>
                            <th className='p-2 text-left'></th>
                            {climate.map((c) => (
                                <th key={c.id} className='p-2'>{monthNames[c.month - 1]}</th>
                            ))}
                        </tr>
                        </thead>
                        <tbody>
                        <tr>
                            <td className='p-2 font-medium'>High</td>
                            {climate.map((c) => <td key={c.id} className='p-2 text-center'>{c.avgHighC}°</td>)}
                        </tr>
                        <tr>
                            <td className='p-2 font-medium'>Low</td>
                            {climate.map((c) => <td key={c.id} className='p-2 text-center'>{c.avgLowC}°</td>)}
                        </tr>
                        <tr>
                            <td className='p-2 font-medium'>Humidity</td>
                            {climate.map((c) => <td key={c.id} className='p-2 text-center'>{c.avgHumidity}%</td>)}
                        </tr>
                        </tbody>
                    </table>
                </div>
            </section>

            <section>
                <h3 className='text-xl font-semibold mb-2'>Places to visit</h3>
                <div className='grid gap-4 md:grid-cols-2'>
                    {places.map((p) => (
                        <div key={p.id} className='bg-white shadow rounded p-4'>
                            <div className='flex justify-between items-start'>
                                <h4 className='font-semibold'>{p.name}</h4>
                                <HeartButton type='PLACE' id={p.id} />
                            </div>
                            <p className='text-sm text-gray-600 mt-1'>{p.description}</p>
                            <div className='flex flex-wrap gap-2 mt-3 text-xs'>
                                <span className='bg-sky-100 text-sky-800 px-2 py-1 rounded'>{label(p.category)}</span>
                                <span className='bg-gray-100 px-2 py-1 rounded'>{p.indoor ? 'Indoor' : 'Outdoor'}</span>
                                <span className='bg-gray-100 px-2 py-1 rounded'>Best: {label(p.bestTime)}</span>
                                <span className='bg-gray-100 px-2 py-1 rounded'>{p.ticketPrice === 0 ? 'Free' : inr(p.ticketPrice)}</span>
                            </div>
                        </div>
                    ))}
                </div>
            </section>

            <section>
                <div className='flex justify-between items-center mb-2'>
                    <h3 className='text-xl font-semibold'>Hotels</h3>
                    <Link to={`/hotels?destinationId=${id}`} className='text-sky-700 underline text-sm'>
                        Filter, map and compare hotels
                    </Link>
                </div>
                <div className='grid gap-4 md:grid-cols-2'>
                    {hotels.map((h) => (
                        <Link key={h.id} to={`/hotels/${h.id}`} className='block bg-white shadow rounded p-4 hover:shadow-lg'>
                            <div className='flex justify-between items-start'>
                                <h4 className='font-semibold'>{h.name}</h4>
                                <HeartButton type='HOTEL' id={h.id} />
                            </div>
                            <p className='text-sm text-gray-600 mt-1'>{'★'.repeat(h.stars)} · rated {h.rating}</p>
                            <p className='text-sm mt-2'>From {h.startingPrice ? inr(h.startingPrice) : 'n/a'} per night</p>
                        </Link>
                    ))}
                </div>
            </section>
        </div>
    )
}