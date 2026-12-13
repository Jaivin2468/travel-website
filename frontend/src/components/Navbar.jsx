import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()

    const handleLogout = () => {
        logout()
        navigate('/login')
    }

    return (
        <nav className='bg-sky-700 text-white print:hidden'>
            <div className='max-w-5xl mx-auto flex flex-wrap items-center justify-between gap-3 p-4'>
                <div className='flex flex-wrap items-center gap-5'>
                    <Link to='/' className='font-bold text-xl'>TravelWise</Link>
                    <Link to='/destinations' className='hover:underline'>Destinations</Link>
                    <Link to='/hotels' className='hover:underline'>Hotels</Link>
                    {user && <Link to='/cabs' className='hover:underline'>Cabs</Link>}
                    {user && <Link to='/plan' className='hover:underline'>Plan a trip</Link>}
                    {user && <Link to='/trips' className='hover:underline'>My trips</Link>}
                    {user && <Link to='/bookings' className='hover:underline'>My bookings</Link>}
                    {user && <Link to='/wishlist' className='hover:underline'>Wishlist</Link>}
                    {user?.role === 'ADMIN' && <Link to='/admin' className='hover:underline'>Admin</Link>}
                </div>
                <div className='flex items-center gap-4'>
                    {user ? (
                        <>
                            <span className='text-sm'>Hi, {user.fullName}</span>
                            <Link to='/profile' className='hover:underline'>Profile</Link>
                            <button onClick={handleLogout} className='bg-white text-sky-700 px-3 py-1 rounded'>
                                Logout
                            </button>
                        </>
                    ) : (
                        <>
                            <Link to='/login' className='hover:underline'>Login</Link>
                            <Link to='/register' className='bg-white text-sky-700 px-3 py-1 rounded'>Register</Link>
                        </>
                    )}
                </div>
            </div>
        </nav>
    )
}