import ScoreBadge from './ScoreBadge'
import { inr, label } from '../utils/format'

const dayName = (iso) =>
    new Date(iso + 'T00:00:00').toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short' })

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
                <div className='grid gap-4 md:grid-cols-2'>
                    {places.map((p) => (
                        <div key={p.id} className='bg-white shadow rounded p-4'>
                            <div className='flex justify-between items-start gap-2'>
                                <h4 className='font-semibold'>{p.name}</h4>
                                <ScoreBadge score={p.suitability} />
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