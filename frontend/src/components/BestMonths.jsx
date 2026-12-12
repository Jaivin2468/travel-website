import { useEffect, useState } from 'react'
import client from '../api/client'
import { monthNames } from '../utils/format'

const barColor = (s) =>
    s >= 80 ? 'bg-green-500' : s >= 60 ? 'bg-lime-500' : s >= 40 ? 'bg-amber-500' : 'bg-red-500'

export default function BestMonths({ destinationId, tolerances }) {
    const [months, setMonths] = useState([])
    const heat = tolerances?.heatTolerance
    const cold = tolerances?.coldTolerance
    const humidity = tolerances?.humidityTolerance

    useEffect(() => {
        if (!destinationId) return
        client
            .get('/trips/best-months', { params: { destinationId, heat, cold, humidity } })
            .then((res) => setMonths(res.data))
            .catch(() => setMonths([]))
    }, [destinationId, heat, cold, humidity])

    if (!destinationId || months.length === 0) return null

    const top = [...months]
        .sort((a, b) => b.score - a.score)
        .slice(0, 3)
        .map((m) => monthNames[m.month - 1])

    return (
        <section className='bg-white shadow rounded p-4 mt-6'>
            <h3 className='text-lg font-semibold'>Best months to go, for you</h3>
            <p className='text-sm text-gray-600 mb-3'>Top picks: {top.join(', ')}</p>
            <div className='grid grid-cols-6 md:grid-cols-12 gap-2'>
                {months.map((m) => (
                    <div key={m.month} className='text-center text-xs'>
                        <div className='h-24 flex items-end bg-gray-50 rounded'>
                            <div className={'w-full rounded ' + barColor(m.score)} style={{ height: m.score + '%' }} />
                        </div>
                        <div className='mt-1 font-medium'>{monthNames[m.month - 1]}</div>
                        <div className='text-gray-500'>{m.score}</div>
                    </div>
                ))}
            </div>
        </section>
    )
}