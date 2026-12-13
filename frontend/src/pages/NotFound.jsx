import { Link } from 'react-router-dom'

export default function NotFound() {
    return (
        <div className='text-center mt-16'>
            <h2 className='text-3xl font-bold text-sky-800'>Page not found</h2>
            <p className='mt-2 text-gray-600'>The page you are looking for does not exist.</p>
            <Link to='/' className='inline-block mt-6 bg-sky-700 text-white px-5 py-2 rounded'>
                Go to the home page
            </Link>
        </div>
    )
}