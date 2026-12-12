import { useEffect, useState } from 'react'
import client from '../api/client'
import CrudTable from '../components/CrudTable'
import { inputClass } from '../utils/ui'
import { label } from '../utils/format'

const categories = ['LANDMARK', 'MUSEUM', 'MALL', 'BEACH', 'PARK', 'DESERT', 'THEME_PARK', 'MARKET', 'MOUNTAIN', 'TEMPLE', 'ADVENTURE']
const times = ['MORNING', 'AFTERNOON', 'EVENING', 'NIGHT', 'ANYTIME']
const kinds = ['WEAR', 'CARRY', 'AVOID']
const metrics = ['ALWAYS', 'HIGH', 'LOW', 'HUMIDITY', 'RAIN', 'PLACE_CATEGORY']
const asOptions = (list) => list.map((v) => ({ value: v, label: label(v) }))
const tabs = ['Destinations', 'Places', 'Hotels', 'Rooms', 'Climate', 'Packing rules']

export default function Admin() {
    const [tab, setTab] = useState('Destinations')
    const [destinations, setDestinations] = useState([])
    const [hotels, setHotels] = useState([])
    const [destId, setDestId] = useState('')
    const [hotelId, setHotelId] = useState('')

    useEffect(() => {
        client.get('/destinations').then((res) => setDestinations(res.data))
        client.get('/hotels').then((res) => setHotels(res.data))
    }, [tab])

    const destOptions = destinations.map((d) => ({ value: d.id, label: d.name }))

    const destinationFields = [
        { name: 'name', label: 'Name' },
        { name: 'country', label: 'Country' },
        { name: 'currencyCode', label: 'Currency code', optional: true },
        { name: 'latitude', label: 'Latitude', type: 'number', optional: true },
        { name: 'longitude', label: 'Longitude', type: 'number', optional: true },
        { name: 'description', label: 'Description', type: 'textarea', optional: true },
    ]

    const placeFields = [
        { name: 'destinationId', label: 'Destination', type: 'select', numeric: true, options: destOptions },
        { name: 'name', label: 'Name' },
        { name: 'category', label: 'Category', type: 'select', options: asOptions(categories) },
        { name: 'indoor', label: 'Indoor', type: 'checkbox' },
        { name: 'bestTime', label: 'Best time', type: 'select', options: asOptions(times) },
        { name: 'ticketPrice', label: 'Ticket price (INR)', type: 'number' },
        { name: 'visitHours', label: 'Hours needed', type: 'number' },
        { name: 'latitude', label: 'Latitude', type: 'number', optional: true },
        { name: 'longitude', label: 'Longitude', type: 'number', optional: true },
        { name: 'description', label: 'Description', type: 'textarea', optional: true },
    ]

    const hotelFields = [
        { name: 'destinationId', label: 'Destination', type: 'select', numeric: true, options: destOptions },
        { name: 'name', label: 'Name' },
        { name: 'address', label: 'Address', optional: true },
        { name: 'stars', label: 'Stars (1-5)', type: 'number' },
        { name: 'rating', label: 'Rating (0-5)', type: 'number' },
        { name: 'freeCancellationHours', label: 'Free cancellation (hours)', type: 'number' },
        { name: 'amenities', label: 'Amenities (comma separated)', optional: true },
        { name: 'latitude', label: 'Latitude', type: 'number', optional: true },
        { name: 'longitude', label: 'Longitude', type: 'number', optional: true },
        { name: 'description', label: 'Description', type: 'textarea', optional: true },
    ]

    const roomFields = [
        { name: 'roomType', label: 'Room type' },
        { name: 'capacity', label: 'Guests', type: 'number' },
        { name: 'pricePerNight', label: 'Price per night (INR)', type: 'number' },
        { name: 'totalRooms', label: 'Rooms available', type: 'number' },
    ]

    const climateFields = [
        { name: 'month', label: 'Month (1-12)', type: 'number' },
        { name: 'avgHighC', label: 'Average high (C)', type: 'number' },
        { name: 'avgLowC', label: 'Average low (C)', type: 'number' },
        { name: 'avgHumidity', label: 'Humidity (%)', type: 'number' },
    ]

    const packingFields = [
        { name: 'destinationId', label: 'Destination', type: 'select', numeric: true, optional: true, emptyLabel: 'All destinations', options: destOptions },
        { name: 'kind', label: 'Type', type: 'select', options: asOptions(kinds) },
        { name: 'metric', label: 'Applies when', type: 'select', options: asOptions(metrics) },
        { name: 'minValue', label: 'Minimum value', type: 'number', optional: true },
        { name: 'maxValue', label: 'Maximum value', type: 'number', optional: true },
        { name: 'placeCategory', label: 'Place category', type: 'select', optional: true, emptyLabel: 'Not needed', options: asOptions(categories) },
        { name: 'text', label: 'Advice text', type: 'textarea' },
    ]

    return (
        <div>
            <h2 className='text-2xl font-bold mb-4'>Admin panel</h2>
            <div className='flex flex-wrap gap-2 mb-6'>
                {tabs.map((t) => (
                    <button key={t} onClick={() => setTab(t)}
                            className={'px-4 py-2 rounded ' + (tab === t ? 'bg-sky-700 text-white' : 'bg-white shadow')}>
                        {t}
                    </button>
                ))}
            </div>

            {tab === 'Destinations' && (
                <CrudTable title='destination' loadUrl='/destinations' createUrl='/admin/destinations'
                           updateUrl={(id) => `/admin/destinations/${id}`} deleteUrl={(id) => `/admin/destinations/${id}`}
                           fields={destinationFields} />
            )}

            {tab === 'Places' && (
                <CrudTable title='place' loadUrl='/places' createUrl='/admin/places'
                           updateUrl={(id) => `/admin/places/${id}`} deleteUrl={(id) => `/admin/places/${id}`}
                           fields={placeFields} />
            )}

            {tab === 'Hotels' && (
                <CrudTable title='hotel' loadUrl='/hotels' createUrl='/admin/hotels'
                           updateUrl={(id) => `/admin/hotels/${id}`} deleteUrl={(id) => `/admin/hotels/${id}`}
                           fields={hotelFields} />
            )}

            {tab === 'Rooms' && (
                <div>
                    <select className={inputClass + ' max-w-xs mb-4'} value={hotelId} onChange={(e) => setHotelId(e.target.value)}>
                        <option value=''>Choose a hotel</option>
                        {hotels.map((h) => (
                            <option key={h.id} value={h.id}>{h.name}</option>
                        ))}
                    </select>
                    {hotelId && (
                        <CrudTable key={hotelId} title='room' loadUrl={`/hotels/${hotelId}/rooms`}
                                   createUrl={`/admin/hotels/${hotelId}/rooms`}
                                   updateUrl={(id) => `/admin/rooms/${id}`} deleteUrl={(id) => `/admin/rooms/${id}`}
                                   fields={roomFields} />
                    )}
                </div>
            )}

            {tab === 'Climate' && (
                <div>
                    <select className={inputClass + ' max-w-xs mb-4'} value={destId} onChange={(e) => setDestId(e.target.value)}>
                        <option value=''>Choose a destination</option>
                        {destinations.map((d) => (
                            <option key={d.id} value={d.id}>{d.name}</option>
                        ))}
                    </select>
                    <p className='text-sm text-gray-500 mb-3'>Saving a month that already exists replaces it.</p>
                    {destId && (
                        <CrudTable key={destId} title='climate month' loadUrl={`/destinations/${destId}/climate`}
                                   createUrl={`/admin/destinations/${destId}/climate`}
                                   deleteUrl={(id) => `/admin/climate/${id}`} fields={climateFields} />
                    )}
                </div>
            )}

            {tab === 'Packing rules' && (
                <div>
                    <p className='text-sm text-gray-600 mb-3'>
                        High is the hottest feels-like temperature of the trip, Low is the coldest night, Humidity is the average percent,
                        and Rain is the highest chance of rain. Leave minimum or maximum empty to ignore that limit.
                        For Place category rules, choose the category.
                    </p>
                    <CrudTable title='packing rule' loadUrl='/admin/packing-rules' createUrl='/admin/packing-rules'
                               updateUrl={(id) => `/admin/packing-rules/${id}`} deleteUrl={(id) => `/admin/packing-rules/${id}`}
                               fields={packingFields} />
                </div>
            )}
        </div>
    )
}