import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import client from '../api/client'
import { useAuth } from './AuthContext'

const WishlistContext = createContext(null)

export function WishlistProvider({ children }) {
    const { user } = useAuth()
    const [entries, setEntries] = useState([])

    const reload = useCallback(() => {
        if (!user) {
            setEntries([])
            return Promise.resolve()
        }
        return client
            .get('/wishlist')
            .then((res) => setEntries(res.data))
            .catch(() => setEntries([]))
    }, [user])

    useEffect(() => {
        reload()
    }, [reload])

    const isSaved = (type, id) => entries.some((e) => e.type === type && e.targetId === id)

    const toggle = async (type, id) => {
        if (isSaved(type, id)) {
            await client.delete('/wishlist', { params: { type, targetId: id } })
        } else {
            await client.post('/wishlist', { type, targetId: id })
        }
        await reload()
    }

    return (
        <WishlistContext.Provider value={{ entries, isSaved, toggle }}>
            {children}
        </WishlistContext.Provider>
    )
}

export const useWishlist = () => useContext(WishlistContext)