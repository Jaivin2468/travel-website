import { useEffect, useState } from 'react'
import client, { errorMessage } from '../api/client'
import { inputClass } from '../utils/ui'

const show = (v) => (v === true ? 'Yes' : v === false ? 'No' : (v ?? ''))

export default function CrudTable({ title, loadUrl, createUrl, updateUrl, deleteUrl, fields }) {
    const emptyForm = Object.fromEntries(fields.map((f) => [f.name, f.type === 'checkbox' ? false : '']))
    const [rows, setRows] = useState([])
    const [form, setForm] = useState(emptyForm)
    const [editingId, setEditingId] = useState(null)
    const [error, setError] = useState('')
    const [tick, setTick] = useState(0)

    useEffect(() => {
        client
            .get(loadUrl)
            .then((res) => setRows(res.data))
            .catch((err) => setError(errorMessage(err)))
    }, [loadUrl, tick])

    const reload = () => setTick((t) => t + 1)

    const buildPayload = () =>
        Object.fromEntries(
            fields.map((f) => {
                let value = form[f.name]
                if (f.type === 'number' || f.numeric) value = value === '' || value === null ? null : Number(value)
                if (f.type === 'select' && value === '') value = null
                return [f.name, value]
            }),
        )

    const save = async (e) => {
        e.preventDefault()
        setError('')
        try {
            if (editingId && updateUrl) await client.put(updateUrl(editingId), buildPayload())
            else await client.post(createUrl, buildPayload())
            setForm(emptyForm)
            setEditingId(null)
            reload()
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    const edit = (row) => {
        setEditingId(row.id)
        setForm(Object.fromEntries(fields.map((f) => [f.name, row[f.name] ?? (f.type === 'checkbox' ? false : '')])))
        window.scrollTo({ top: 0, behavior: 'smooth' })
    }

    const remove = async (row) => {
        if (!window.confirm('Delete this record?')) return
        setError('')
        try {
            await client.delete(deleteUrl(row.id))
            reload()
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    const cancel = () => {
        setEditingId(null)
        setForm(emptyForm)
    }

    const setValue = (name, value) => setForm({ ...form, [name]: value })

    const renderInput = (f) => {
        const value = form[f.name]
        if (f.type === 'select') {
            return (
                <select className={inputClass} value={value} required={!f.optional}
                        onChange={(e) => setValue(f.name, e.target.value)}>
                    <option value=''>{f.emptyLabel || 'Select'}</option>
                    {f.options.map((o) => (
                        <option key={o.value} value={o.value}>{o.label}</option>
                    ))}
                </select>
            )
        }
        if (f.type === 'checkbox') {
            return <input type='checkbox' className='ml-2' checked={value} onChange={(e) => setValue(f.name, e.target.checked)} />
        }
        if (f.type === 'textarea') {
            return (
                <textarea className={inputClass} rows='2' value={value} required={!f.optional}
                          onChange={(e) => setValue(f.name, e.target.value)} />
            )
        }
        return (
            <input className={inputClass} type={f.type === 'number' ? 'number' : 'text'} step='any'
                   value={value} required={!f.optional} onChange={(e) => setValue(f.name, e.target.value)} />
        )
    }

    const columns = fields.filter((f) => f.type !== 'textarea')

    return (
        <div>
            <h3 className='text-xl font-semibold mb-3'>{editingId ? 'Edit ' : 'Add '}{title}</h3>
            {error && <p className='text-red-600 text-sm mb-2'>{error}</p>}
            <form onSubmit={save} className='grid gap-3 md:grid-cols-3 bg-white shadow rounded p-4 mb-6'>
                {fields.map((f) => (
                    <label key={f.name} className={'text-sm ' + (f.type === 'textarea' ? 'md:col-span-3' : '')}>
                        {f.label}
                        {renderInput(f)}
                    </label>
                ))}
                <div className='md:col-span-3 flex gap-3'>
                    <button className='bg-sky-700 text-white px-4 py-2 rounded'>{editingId ? 'Update' : 'Add'}</button>
                    {editingId && (
                        <button type='button' onClick={cancel} className='border px-4 py-2 rounded'>Cancel</button>
                    )}
                </div>
            </form>

            <div className='overflow-x-auto'>
                <table className='w-full text-sm bg-white shadow rounded'>
                    <thead className='bg-gray-100 text-left'>
                    <tr>
                        {columns.map((f) => (
                            <th key={f.name} className='p-2'>{f.label}</th>
                        ))}
                        <th className='p-2'></th>
                    </tr>
                    </thead>
                    <tbody>
                    {rows.map((row) => (
                        <tr key={row.id} className='border-t'>
                            {columns.map((f) => {
                                const opt = f.options?.find((o) => String(o.value) === String(row[f.name]))
                                return <td key={f.name} className='p-2'>{show(opt ? opt.label : row[f.name])}</td>
                            })}
                            <td className='p-2 whitespace-nowrap'>
                                <button onClick={() => edit(row)} className='text-sky-700 mr-3'>Edit</button>
                                <button onClick={() => remove(row)} className='text-red-600'>Delete</button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
                {rows.length === 0 && <p className='text-gray-500 text-sm p-3'>Nothing here yet.</p>}
            </div>
        </div>
    )
}