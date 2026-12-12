import { Link } from 'react-router-dom'
import { useWishlist } from '../context/WishlistContext'
import { inr, label } from '../utils/format'

function Row({ entry, onRemove }) {
    const isHotel = entry.type === 'HOTEL'
    const link = isHotel ? `/hotels/${entry.targetId}` : `/destinations/${entry.destinationId}`
    const detail = isHotel
        ? '★'.repeat(entry.stars) + (entry.price ? ' · from ' + inr(entry.price) : '')
        : label(entry.category) + ' · ' + (entry.price === 0 ? 'Free' : inr(entry.price))

    return (
        <div className='bg-white shadow rounded p-4 flex justify-between items-center'>
            <div>
                <Link to={link} className='font-semibold text-sky-800 hover:underline'>{entry.name}</Link>
                <p className='text-sm text-gray-600'>{entry.destinationName} · {detail}</p>
            </div>
            <button onClick={onRemove} className='text-sm text-red-600'>Remove</button>
        </div>
    )
}

export default function Wishlist() {
    const { entries, toggle } = useWishlist()
    const hotels = entries.filter((e) => e.type === 'HOTEL')
    const places = entries.filter((e) => e.type === 'PLACE')

    return (
        <div className='space-y-8'>
            <h2 className='text-2xl font-bold'>My wishlist</h2>
            {entries.length === 0 && (
                <p className='text-gray-600'>
                    Nothing saved yet. Tap the heart on a hotel or a place to save it here.{' '}
                    <Link to='/hotels' className='text-sky-700 underline'>Browse hotels</Link>
                </p>
            )}

            {hotels.length > 0 && (
                <section className='space-y-3'>
                    <h3 className='text-xl font-semibold'>Hotels</h3>
                    {hotels.map((e) => (
                        <Row key={e.id} entry={e} onRemove={() => toggle('HOTEL', e.targetId)} />
                    ))}
                </section>
            )}

            {places.length > 0 && (
                <section className='space-y-3'>
                    <h3 className='text-xl font-semibold'>Places</h3>
                    {places.map((e) => (
                        <Row key={e.id} entry={e} onRemove={() => toggle('PLACE', e.targetId)} />
                    ))}
                </section>
            )}
        </div>
    )
}