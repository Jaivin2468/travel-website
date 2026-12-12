import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Home() {
    const { user } = useAuth()
    return (
        <div className='text-center mt-16'>
            <h1 className='text-4xl font-bold text-sky-800'>Travel where your body feels at home</h1>
            <p className='mt-4 text-gray-600'>
                Get destination suggestions based on the weather and what you can comfortably handle.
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
    )
}