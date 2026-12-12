import { useAuth } from '../context/AuthContext'
import { useWishlist } from '../context/WishlistContext'

export default function HeartButton({ type, id }) {
    const { user } = useAuth()
    const { isSaved, toggle } = useWishlist()
    if (!user) return null
    const saved = isSaved(type, id)

    return (
        <button
            type='button'
            title={saved ? 'Remove from wishlist' : 'Save to wishlist'}
            aria-label={saved ? 'Remove from wishlist' : 'Save to wishlist'}
            onClick={(e) => {
                e.preventDefault()
                e.stopPropagation()
                toggle(type, id)
            }}
            className={'text-2xl leading-none ' + (saved ? 'text-red-600' : 'text-gray-400 hover:text-red-500')}
        >
            {saved ? '♥' : '♡'}
        </button>
    )
}