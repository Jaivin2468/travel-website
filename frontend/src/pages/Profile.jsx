import { useState } from 'react'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'
import ToleranceFields from '../components/ToleranceFields'
import { buttonClass, cardClass, inputClass } from '../utils/ui'

export default function Profile() {
    const { user, updateProfile } = useAuth()
    const [form, setForm] = useState({
        fullName: user.fullName,
        homeCity: user.homeCity || '',
        heatTolerance: user.heatTolerance,
        coldTolerance: user.coldTolerance,
        humidityTolerance: user.humidityTolerance,
    })
    const [message, setMessage] = useState('')
    const [error, setError] = useState('')

    const submit = async (e) => {
        e.preventDefault()
        setMessage('')
        setError('')
        try {
            await updateProfile(form)
            setMessage('Profile saved')
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    return (
        <form onSubmit={submit} className={cardClass + ' space-y-4'}>
            <h2 className='text-2xl font-bold'>My profile</h2>
            <p className='text-sm text-gray-500'>{user.email}</p>
            {message && <p className='text-green-700 text-sm'>{message}</p>}
            {error && <p className='text-red-600 text-sm'>{error}</p>}
            <input className={inputClass} placeholder='Full name' value={form.fullName}
                   onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
            <input className={inputClass} placeholder='Home city' value={form.homeCity}
                   onChange={(e) => setForm({ ...form, homeCity: e.target.value })} required />
            <ToleranceFields form={form} setForm={setForm} />
            <button className={buttonClass}>Save</button>
        </form>
    )
}