import { useEffect, useState } from 'react'
import axios from 'axios'

export default function App() {
  const [message, setMessage] = useState('Connecting...')

  useEffect(() => {
    axios.get('/api/hello')
        .then(res => setMessage(res.data.message))
        .catch(() => setMessage('Backend is not reachable'))
  }, [])

  return <h1 className="text-3xl font-bold p-8">{message}</h1>
}