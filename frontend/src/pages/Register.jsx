import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'
import ToleranceFields from '../components/ToleranceFields'
import { buttonClass, cardClass, inputClass } from '../utils/ui'

export default function Register() {
    const { register } = useAuth()
    const navigate = useNavigate()
    const [form, setForm] = useState({
        fullName: '', email: '', password: '', homeCity: '',
        heatTolerance: 3, coldTolerance: 3, humidityTolerance: 3,
    })
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    const set = (key) => (e) => setForm({ ...form, [key]: e.target.value })

    const submit = async (e) => {
        e.preventDefault()
        setError('')
        setBusy(true)
        try {
            await register(form)
            navigate('/')
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    return (
        <form onSubmit={submit} className={cardClass + ' space-y-4'}>
            <h2 className='text-2xl font-bold'>Create account</h2>
            {error && <p className='text-red-600 text-sm'>{error}</p>}
            <input className={inputClass} placeholder='Full name' value={form.fullName} onChange={set('fullName')} required />
            <input className={inputClass} type='email' placeholder='Email' value={form.email} onChange={set('email')} required />
            <input className={inputClass} type='password' placeholder='Password (min 6 characters)' value={form.password} onChange={set('password')} required />
            <input className={inputClass} placeholder='Home city (for example Vadodara)' value={form.homeCity} onChange={set('homeCity')} required />
            <ToleranceFields form={form} setForm={setForm} />
            <button className={buttonClass} disabled={busy}>{busy ? 'Please wait...' : 'Register'}</button>
            <p className='text-sm'>Already have an account? <Link to='/login' className='text-sky-700 underline'>Login</Link></p>
        </form>
    )
}