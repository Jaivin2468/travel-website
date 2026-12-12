import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client, { errorMessage } from '../api/client'

export default function Destinations() {
    const [items, setItems] = useState([])
    const [error, setError] = useState('')

    useEffect(() => {
        client
            .get('/destinations')
            .then((res) => setItems(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [])

    return (
        <div>
            <h2 className='text-2xl font-bold mb-4'>Destinations</h2>
            {error && <p className='text-red-600'>{error}</p>}
            <div className='grid gap-4 md:grid-cols-2'>
                {items.map((d) => (
                    <Link key={d.id} to={`/destinations/${d.id}`} className='block bg-white shadow rounded p-5 hover:shadow-lg'>
                        <h3 className='text-xl font-semibold text-sky-800'>{d.name}, {d.country}</h3>
                        <p className='text-sm text-gray-600 mt-2'>{d.description}</p>
                    </Link>
                ))}
            </div>
        </div>
    )
}