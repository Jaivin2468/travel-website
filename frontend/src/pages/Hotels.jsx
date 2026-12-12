import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import client, { errorMessage } from '../api/client'
import HeartButton from '../components/HeartButton'
import MapView from '../components/MapView'
import { inputClass } from '../utils/ui'
import { inr } from '../utils/format'

const amenityOptions = ['Wi-Fi', 'Pool', 'Breakfast', 'Gym', 'Spa', 'Heater', 'AC', 'Airport shuttle']

export default function Hotels() {
    const [searchParams] = useSearchParams()
    const navigate = useNavigate()
    const [destinations, setDestinations] = useState([])
    const [filters, setFilters] = useState({
        destinationId: searchParams.get('destinationId') || '',
        minStars: '',
        minRating: '',
        maxPrice: '',
        sort: 'price_asc',
    })
    const [amenities, setAmenities] = useState([])
    const [hotels, setHotels] = useState([])
    const [view, setView] = useState('list')
    const [selected, setSelected] = useState([])
    const [error, setError] = useState('')

    useEffect(() => {
        client.get('/destinations').then((res) => setDestinations(res.data))
    }, [])

    useEffect(() => {
        const params = {}
        Object.entries(filters).forEach(([key, value]) => {
            if (value !== '') params[key] = value
        })
        if (amenities.length > 0) params.amenities = amenities.join(',')
        client
            .get('/hotels/search', { params })
            .then((res) => {
                setHotels(res.data)
                setError('')
            })
            .catch((err) => setError(errorMessage(err)))
    }, [filters, amenities])

    const set = (key) => (e) => setFilters({ ...filters, [key]: e.target.value })

    const toggleAmenity = (a) =>
        setAmenities(amenities.includes(a) ? amenities.filter((x) => x !== a) : [...amenities, a])

    const toggleSelect = (id) =>
        setSelected(selected.includes(id) ? selected.filter((x) => x !== id) : [...selected, id])

    const clearFilters = () => {
        setFilters({ destinationId: '', minStars: '', minRating: '', maxPrice: '', sort: 'price_asc' })
        setAmenities([])
    }

    const destinationName = (id) => destinations.find((d) => d.id === id)?.name

    const points = hotels.map((h) => ({
        id: h.id,
        kind: 'hotel',
        lat: h.latitude,
        lng: h.longitude,
        title: h.name,
        subtitle: h.startingPrice ? h.stars + '-star, from ' + inr(h.startingPrice) : h.stars + '-star',
        link: `/hotels/${h.id}`,
    }))

    return (
        <div className='pb-20'>
            <h2 className='text-2xl font-bold mb-4'>Hotels</h2>

            <div className='bg-white shadow rounded p-4 space-y-4'>
                <div className='grid gap-3 md:grid-cols-5'>
                    <label className='text-sm'>
                        Destination
                        <select className={inputClass} value={filters.destinationId} onChange={set('destinationId')}>
                            <option value=''>All destinations</option>
                            {destinations.map((d) => (
                                <option key={d.id} value={d.id}>{d.name}</option>
                            ))}
                        </select>
                    </label>
                    <label className='text-sm'>
                        Stars
                        <select className={inputClass} value={filters.minStars} onChange={set('minStars')}>
                            <option value=''>Any</option>
                            <option value='2'>2 and above</option>
                            <option value='3'>3 and above</option>
                            <option value='4'>4 and above</option>
                            <option value='5'>5 only</option>
                        </select>
                    </label>
                    <label className='text-sm'>
                        Rating
                        <select className={inputClass} value={filters.minRating} onChange={set('minRating')}>
                            <option value=''>Any</option>
                            <option value='3.5'>3.5 and above</option>
                            <option value='4'>4 and above</option>
                            <option value='4.5'>4.5 and above</option>
                        </select>
                    </label>
                    <label className='text-sm'>
                        Max price per night (INR)
                        <input className={inputClass} type='number' min='0' value={filters.maxPrice}
                               onChange={set('maxPrice')} placeholder='No limit' />
                    </label>
                    <label className='text-sm'>
                        Sort by
                        <select className={inputClass} value={filters.sort} onChange={set('sort')}>
                            <option value='price_asc'>Price: low to high</option>
                            <option value='price_desc'>Price: high to low</option>
                            <option value='rating'>Rating</option>
                            <option value='stars'>Stars</option>
                            <option value='name'>Name</option>
                        </select>
                    </label>
                </div>

                <div className='flex flex-wrap items-center gap-4 text-sm'>
                    <span className='font-medium'>Amenities:</span>
                    {amenityOptions.map((a) => (
                        <label key={a} className='flex items-center gap-1'>
                            <input type='checkbox' checked={amenities.includes(a)} onChange={() => toggleAmenity(a)} />
                            {a}
                        </label>
                    ))}
                    <button onClick={clearFilters} className='text-sky-700 underline ml-auto'>Clear filters</button>
                </div>
            </div>

            <div className='flex items-center justify-between mt-6 mb-3'>
                <p className='text-sm text-gray-600'>{hotels.length} hotels found</p>
                <div className='flex gap-2'>
                    {['list', 'map'].map((v) => (
                        <button key={v} onClick={() => setView(v)}
                                className={'px-3 py-1 rounded text-sm ' + (view === v ? 'bg-sky-700 text-white' : 'bg-white shadow')}>
                            {v === 'list' ? 'List' : 'Map'}
                        </button>
                    ))}
                </div>
            </div>

            {error && <p className='text-red-600 text-sm mb-3'>{error}</p>}

            {view === 'map' ? (
                <MapView points={points} height={460} />
            ) : (
                <div className='space-y-3'>
                    {hotels.map((h) => (
                        <div key={h.id} className='bg-white shadow rounded p-4 flex gap-3'>
                            <input type='checkbox' className='mt-1' title='Select to compare'
                                   checked={selected.includes(h.id)}
                                   disabled={!selected.includes(h.id) && selected.length >= 3}
                                   onChange={() => toggleSelect(h.id)} />
                            <div className='flex-1'>
                                <div className='flex justify-between items-start'>
                                    <Link to={`/hotels/${h.id}`} className='font-semibold text-sky-800 hover:underline'>{h.name}</Link>
                                    <HeartButton type='HOTEL' id={h.id} />
                                </div>
                                <p className='text-sm text-gray-600'>
                                    {'★'.repeat(h.stars)} · rated {h.rating} · {destinationName(h.destinationId)}
                                </p>
                                <p className='text-sm mt-1'>{h.amenities}</p>
                                <p className='text-sm mt-2'>
                                    {h.startingPrice ? 'From ' + inr(h.startingPrice) + ' per night' : 'No rooms listed'}
                                    {' · '}free cancellation up to {h.freeCancellationHours} h before
                                </p>
                            </div>
                        </div>
                    ))}
                    {hotels.length === 0 && <p className='text-gray-500'>No hotels match these filters.</p>}
                </div>
            )}

            {selected.length > 0 && (
                <div className='fixed bottom-0 inset-x-0 bg-white border-t shadow p-3 flex justify-center items-center gap-4'>
                    <span className='text-sm'>{selected.length} selected (up to 3)</span>
                    <button disabled={selected.length < 2} onClick={() => navigate('/compare?ids=' + selected.join(','))}
                            className='bg-sky-700 text-white px-4 py-2 rounded disabled:opacity-50'>
                        Compare
                    </button>
                    <button onClick={() => setSelected([])} className='text-sm underline'>Clear</button>
                </div>
            )}
        </div>
    )
}