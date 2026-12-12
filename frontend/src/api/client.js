import axios from 'axios'

const client = axios.create({ baseURL: '/api' })

client.interceptors.request.use((config) => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
})

export function errorMessage(err) {
    return err.response?.data?.message || 'Something went wrong. Please try again.'
}

export default client