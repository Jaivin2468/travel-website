import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const features = [
    { title: 'Comfort score', text: 'See how comfortable each day will feel for your own heat, cold and humidity limits.' },
    { title: 'Smart itinerary', text: 'Get a day-by-day plan with outdoor visits in the cooler hours and indoor places in the heat.' },
    { title: 'Weather alerts', text: 'Heat, cold and rain warnings, with an indoor option you can swap in.' },
    { title: 'What to pack', text: 'What to wear, carry and avoid, based on the forecast and the places you will visit.' },
    { title: 'Hotels and cabs', text: 'Filter, compare and book hotels and cabs, with clear refund rules.' },
    { title: 'Wishlist and map', text: 'Save places and hotels, and see everything on a map.' },
]

const steps = [
    'Create an account and set your comfort levels.',
    'Choose a destination and your dates.',
    'Get the weather, your comfort score and a packing guide.',
    'Build an itinerary, then book your hotel and cab.',
]

export default function Home() {
    const { user } = useAuth()
    return (
        <div className='space-y-12'>
            <div className='text-center mt-12'>
                <h1 className='text-4xl font-bold text-sky-800'>Travel where your body feels at home</h1>
                <p className='mt-4 text-gray-600 max-w-2xl mx-auto'>
                    TravelWise compares the weather at your destination with the heat, cold and humidity you are comfortable with,
                    and plans your trip around it.
                </p>
                <div className='mt-8 flex justify-center gap-4'>
                    {user ? (
                        <Link to='/plan' className='bg-sky-700 text-white px-6 py-2 rounded'>Plan a trip</Link>
                    ) : (
                        <Link to='/register' className='bg-sky-700 text-white px-6 py-2 rounded'>Get started</Link>
                    )}
                    <Link to='/destinations' className='border border-sky-700 text-sky-700 px-6 py-2 rounded'>
                        Browse destinations
                    </Link>
                </div>
            </div>

            <div className='grid gap-4 md:grid-cols-3'>
                {features.map((f) => (
                    <div key={f.title} className='bg-white shadow rounded p-5'>
                        <h3 className='font-semibold text-sky-800'>{f.title}</h3>
                        <p className='text-sm text-gray-600 mt-2'>{f.text}</p>
                    </div>
                ))}
            </div>

            <div className='bg-white shadow rounded p-6'>
                <h2 className='text-xl font-semibold mb-3'>How it works</h2>
                <ol className='list-decimal pl-5 space-y-1 text-gray-700'>
                    {steps.map((s) => (
                        <li key={s}>{s}</li>
                    ))}
                </ol>
            </div>
        </div>
    )
}