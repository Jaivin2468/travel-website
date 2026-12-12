import { createContext, useContext, useEffect, useState } from 'react'
import client from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
        if (!localStorage.getItem('token')) {
            setLoading(false)
            return
        }
        client
            .get('/auth/me')
            .then((res) => setUser(res.data))
            .catch(() => localStorage.removeItem('token'))
            .finally(() => setLoading(false))
    }, [])

    const saveSession = (data) => {
        localStorage.setItem('token', data.token)
        setUser(data.user)
    }

    const login = async (email, password) => {
        const res = await client.post('/auth/login', { email, password })
        saveSession(res.data)
    }

    const register = async (form) => {
        const res = await client.post('/auth/register', form)
        saveSession(res.data)
    }

    const updateProfile = async (form) => {
        const res = await client.put('/auth/me', form)
        setUser(res.data)
    }

    const logout = () => {
        localStorage.removeItem('token')
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{ user, loading, login, register, updateProfile, logout }}>
            {children}
        </AuthContext.Provider>
    )
}

export const useAuth = () => useContext(AuthContext)