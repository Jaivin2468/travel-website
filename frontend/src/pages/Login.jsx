import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../api/client'
import { buttonClass, cardClass, inputClass } from '../utils/ui'

export default function Login() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    const submit = async (e) => {
        e.preventDefault()
        setError('')
        setBusy(true)
        try {
            await login(email, password)
            navigate('/')
        } catch (err) {
            setError(errorMessage(err))
        } finally {
            setBusy(false)
        }
    }

    return (
        <form onSubmit={submit} className={cardClass + ' space-y-4'}>
            <h2 className='text-2xl font-bold'>Login</h2>
            {error && <p className='text-red-600 text-sm'>{error}</p>}
            <input className={inputClass} type='email' placeholder='Email' value={email}
                   onChange={(e) => setEmail(e.target.value)} required />
            <input className={inputClass} type='password' placeholder='Password' value={password}
                   onChange={(e) => setPassword(e.target.value)} required />
            <button className={buttonClass} disabled={busy}>{busy ? 'Please wait...' : 'Login'}</button>
            <p className='text-sm'>New here? <Link to='/register' className='text-sky-700 underline'>Create an account</Link></p>
        </form>
    )
}