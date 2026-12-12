import { useState } from 'react'
import HeartButton from './HeartButton'
import MapView from './MapView'
import ScoreBadge from './ScoreBadge'
import { inr, label } from '../utils/format'
import { inputClass } from '../utils/ui'

const dayName = (iso) =>
    new Date(iso + 'T00:00:00').toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' })

const sorters = {
    best: (a, b) => b.suitability - a.suitability,
    price: (a, b) => a.ticketPrice - b.ticketPrice,
    time: (a, b) => a.visitHours - b.visitHours,
}

function PackingColumn({ title, items, tone }) {
    return (
        <div className={'rounded p-4 ' + tone}>
            <h4 className='font-semibold mb-2'>{title}</h4>
            <ul className='list-disc pl-5 space-y-1 text-sm'>
                {items.map((item) => (
                    <li key={item}>{item}</li>
                ))}
            </ul>
            {items.length === 0 && <p className='text-sm text-gray-500'>Nothing special.</p>}
        </div>
    )
}

export default function TripResult({ plan }) {
    const { destination, limits, days, places, packing, notes, overallScore, overallLabel } = plan
    const [indoorFilter, setIndoorFilter] = useState('all')
    const [categoryFilter, setCategoryFilter] = useState('all')
    const [freeOnly, setFreeOnly] = useState(false)
    const [sort, setSort] = useState('best')
    const [view, setView] = useState('list')

    const categories = [...new Set(places.map((p) => p.category))]
    const visible = places
        .filter((p) => indoorFilter === 'all' || (indoorFilter === 'indoor') === p.indoor)
        .filter((p) => categoryFilter === 'all' || p.category === categoryFilter)
        .filter((p) => !freeOnly || p.ticketPrice === 0)
        .sort(sorters[sort])

    const points = visible.map((p) => ({
        id: p.id,
        kind: 'place',
        lat: p.latitude,
        lng: p.longitude,
        title: p.name,
        subtitle: 'Best time: ' + label(p.recommendedTime) + '. ' + p.verdict,
    }))

    return (
        <div className='space-y-8 mt-8'>
            <section className='bg-white shadow rounded p-5'>
                <h2 className='text-2xl font-bold text-sky-800'>Your trip to {destination.name}</h2>
                <p className='text-sm text-gray-600 mt-1'>{dayName(plan.startDate)} to {dayName(plan.endDate)}</p>
                <div className='mt-3'>
                    <ScoreBadge score={overallScore} label={overallLabel} />
                </div>
                <p className='text-sm text-gray-600 mt-3'>
                    Your comfort range: feels like {limits.coldLimitC}°C to {limits.heatLimitC}°C, humidity up to {limits.humidityLimit}%.
                    Change it in your profile.
                </p>
            </section>

            {notes.length > 0 && (
                <div className='bg-amber-50 border border-amber-200 rounded p-3 text-sm'>
                    {notes.map((n) => (
                        <p key={n}>{n}</p>
                    ))}
                </div>
            )}

            <section>
                <h3 className='text-xl font-semibold mb-3'>Day by day weather</h3>
                <div className='grid gap-3 sm:grid-cols-2 md:grid-cols-4'>
                    {days.map((d) => (
                        <div key={d.date} className='bg-white shadow rounded p-3 text-sm'>
                            <div className='flex justify-between items-center'>
                                <span className='font-semibold'>{dayName(d.date)}</span>
                                <span className='text-xs text-gray-500'>{d.source === 'FORECAST' ? 'Forecast' : 'Typical'}</span>
                            </div>
                            <p className='mt-2'>{d.highC}° / {d.lowC}°C</p>
                            <p className='text-gray-600'>Feels up to {d.feelsHighC}°C</p>
                            <p className='text-gray-600'>Humidity {d.humidity}% · Rain {d.rainChance}%</p>
                            <div className='mt-2'>
                                <ScoreBadge score={d.comfortScore} />
                            </div>
                        </div>
                    ))}
                </div>
            </section>

            <section>
                <h3 className='text-xl font-semibold mb-1'>Places, ranked for you</h3>
                <p className='text-sm text-gray-600 mb-3'>Each place shows the time of day that suits your comfort range best.</p>

                <div className='bg-white shadow rounded p-3 mb-4 flex flex-wrap items-end gap-4 text-sm'>
                    <label>
                        Type
                        <select className={inputClass} value={indoorFilter} onChange={(e) => setIndoorFilter(e.target.value)}>
                            <option value='all'>Indoor and outdoor</option>
                            <option value='indoor'>Indoor only</option>
                            <option value='outdoor'>Outdoor only</option>
                        </select>
                    </label>
                    <label>
                        Category
                        <select className={inputClass} value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
                            <option value='all'>All categories</option>
                            {categories.map((c) => (
                                <option key={c} value={c}>{label(c)}</option>
                            ))}
                        </select>
                    </label>
                    <label>
                        Sort by
                        <select className={inputClass} value={sort} onChange={(e) => setSort(e.target.value)}>
                            <option value='best'>Best for you</option>
                            <option value='price'>Ticket price</option>
                            <option value='time'>Shortest visit</option>
                        </select>
                    </label>
                    <label className='flex items-center gap-2 pb-2'>
                        <input type='checkbox' checked={freeOnly} onChange={(e) => setFreeOnly(e.target.checked)} />
                        Free only
                    </label>
                    <div className='flex gap-2 ml-auto'>
                        {['list', 'map'].map((v) => (
                            <button key={v} onClick={() => setView(v)}
                                    className={'px-3 py-1 rounded ' + (view === v ? 'bg-sky-700 text-white' : 'bg-gray-100')}>
                                {v === 'list' ? 'List' : 'Map'}
                            </button>
                        ))}
                    </div>
                </div>

                {view === 'map' ? (
                    <MapView points={points} height={440} />
                ) : (
                    <div className='grid gap-4 md:grid-cols-2'>
                        {visible.map((p) => (
                            <div key={p.id} className='bg-white shadow rounded p-4'>
                                <div className='flex justify-between items-start gap-2'>
                                    <h4 className='font-semibold'>{p.name}</h4>
                                    <div className='flex items-center gap-2'>
                                        <ScoreBadge score={p.suitability} />
                                        <HeartButton type='PLACE' id={p.id} />
                                    </div>
                                </div>
                                <p className='text-sm font-medium text-sky-800 mt-1'>{p.verdict}</p>
                                <p className='text-sm text-gray-600 mt-1'>{p.reason}</p>
                                <div className='flex flex-wrap gap-2 mt-3 text-xs'>
                                    <span className='bg-sky-100 text-sky-800 px-2 py-1 rounded'>Best time: {label(p.recommendedTime)}</span>
                                    <span className='bg-gray-100 px-2 py-1 rounded'>{p.indoor ? 'Indoor' : 'Outdoor'}</span>
                                    <span className='bg-gray-100 px-2 py-1 rounded'>{label(p.category)}</span>
                                    <span className='bg-gray-100 px-2 py-1 rounded'>{p.ticketPrice === 0 ? 'Free' : inr(p.ticketPrice)}</span>
                                    <span className='bg-gray-100 px-2 py-1 rounded'>About {p.visitHours} h</span>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
                {visible.length === 0 && <p className='text-gray-500 text-sm mt-3'>No places match these filters.</p>}
            </section>

            <section>
                <h3 className='text-xl font-semibold mb-3'>Packing guide for this trip</h3>
                <div className='grid gap-4 md:grid-cols-3'>
                    <PackingColumn title='What to wear' items={packing.wear} tone='bg-green-50' />
                    <PackingColumn title='What to carry' items={packing.carry} tone='bg-sky-50' />
                    <PackingColumn title='What to avoid' items={packing.avoid} tone='bg-red-50' />
                </div>
                <p className='text-xs text-gray-500 mt-3'>
                    These are general tips. Always check visa, medicine and customs rules on the official government website of your destination.
                </p>
            </section>
        </div>
    )
}