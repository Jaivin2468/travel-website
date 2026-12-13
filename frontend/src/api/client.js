import axios from 'axios'

const client = axios.create({ baseURL: '/api' })

client.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
})

client.interceptors.response.use(
    (response) => response,
    (error) => {
        const url = error.config?.url || ''
        const loginCall = url.startsWith('/auth/login') || url.startsWith('/auth/register')
        if (error.response?.status === 401 && localStorage.getItem('token') && !loginCall) {
            localStorage.removeItem('token')
            window.location.assign('/login')
        }
        return Promise.reject(error)
    },
)

export function errorMessage(err) {
    if (!err.response) return 'Cannot reach the server. Check that the backend is running.'
    return err.response.data?.message || 'Something went wrong. Please try again.'
}

export default client