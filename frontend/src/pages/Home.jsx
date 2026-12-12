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
            {user ? (
                <p className='mt-8 text-gray-500'>Trip search arrives in Phase 3.</p>
            ) : (
                <Link to='/register' className='inline-block mt-8 bg-sky-700 text-white px-6 py-2 rounded'>
                    Get started
                </Link>
            )}
        </div>
    )
}