import { Route, Routes } from 'react-router-dom'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import ProtectedRoute from './components/ProtectedRoute'
import Home from './pages/Home'
import Login from './pages/Login'
import Register from './pages/Register'
import Profile from './pages/Profile'
import Destinations from './pages/Destinations'
import DestinationDetail from './pages/DestinationDetail'
import Hotels from './pages/Hotels'
import HotelDetail from './pages/HotelDetail'
import Compare from './pages/Compare'
import Wishlist from './pages/Wishlist'
import PlanTrip from './pages/PlanTrip'
import MyTrips from './pages/MyTrips'
import Itinerary from './pages/Itinerary'
import CabBooking from './pages/CabBooking'
import Pay from './pages/Pay'
import MyBookings from './pages/MyBookings'
import Invoice from './pages/Invoice'
import Admin from './pages/Admin'
import NotFound from './pages/NotFound'

export default function App() {
    return (
        <div className='min-h-screen flex flex-col'>
            <Navbar />
            <main className='max-w-5xl w-full mx-auto p-6 flex-1'>
                <Routes>
                    <Route path='/' element={<Home />} />
                    <Route path='/login' element={<Login />} />
                    <Route path='/register' element={<Register />} />
                    <Route path='/destinations' element={<Destinations />} />
                    <Route path='/destinations/:id' element={<DestinationDetail />} />
                    <Route path='/hotels' element={<Hotels />} />
                    <Route path='/hotels/:id' element={<HotelDetail />} />
                    <Route path='/compare' element={<Compare />} />
                    <Route path='/profile' element={<ProtectedRoute><Profile /></ProtectedRoute>} />
                    <Route path='/plan' element={<ProtectedRoute><PlanTrip /></ProtectedRoute>} />
                    <Route path='/trips' element={<ProtectedRoute><MyTrips /></ProtectedRoute>} />
                    <Route path='/itinerary/:id' element={<ProtectedRoute><Itinerary /></ProtectedRoute>} />
                    <Route path='/wishlist' element={<ProtectedRoute><Wishlist /></ProtectedRoute>} />
                    <Route path='/cabs' element={<ProtectedRoute><CabBooking /></ProtectedRoute>} />
                    <Route path='/pay/:kind/:id' element={<ProtectedRoute><Pay /></ProtectedRoute>} />
                    <Route path='/bookings' element={<ProtectedRoute><MyBookings /></ProtectedRoute>} />
                    <Route path='/invoice/:kind/:id' element={<ProtectedRoute><Invoice /></ProtectedRoute>} />
                    <Route path='/admin' element={<ProtectedRoute adminOnly><Admin /></ProtectedRoute>} />
                    <Route path='*' element={<NotFound />} />
                </Routes>
            </main>
            <Footer />
        </div>
    )
}