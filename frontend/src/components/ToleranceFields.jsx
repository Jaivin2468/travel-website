const fields = [
    ['heatTolerance', 'Heat'],
    ['coldTolerance', 'Cold'],
    ['humidityTolerance', 'Humidity'],
]

export default function ToleranceFields({ form, setForm }) {
    return (
        <div className='space-y-3'>
            <p className='text-sm text-gray-600'>How well do you handle each? 1 = poorly, 5 = very well</p>
            {fields.map(([key, label]) => (
                <label key={key} className='block text-sm'>
                    {label}: <b>{form[key]}</b>
                    <input
                        type='range'
                        min='1'
                        max='5'
                        value={form[key]}
                        onChange={(e) => setForm({ ...form, [key]: Number(e.target.value) })}
                        className='w-full'
                    />
                </label>
            ))}
        </div>
    )
}