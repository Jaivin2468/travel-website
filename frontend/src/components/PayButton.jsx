import { useState } from 'react'
import client, { errorMessage } from '../api/client'
import { useAuth } from '../context/AuthContext'
import { inr } from '../utils/format'

const loadCheckout = () =>
    new Promise((resolve, reject) => {
        if (window.Razorpay) return resolve()
        const script = document.createElement('script')
        script.src = 'https://checkout.razorpay.com/v1/checkout.js'
        script.onload = resolve
        script.onerror = () => reject(new Error('Could not load the payment window'))
        document.body.appendChild(script)
    })

export default function PayButton({ kind, bookingId, amount, onPaid }) {
    const { user } = useAuth()
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [demo, setDemo] = useState(null)

    const verify = async (orderId, paymentId, signature) => {
        try {
            const res = await client.post('/payments/verify', { orderId, paymentId, signature })
            setDemo(null)
            onPaid(res.data)
        } catch (err) {
            setError(errorMessage(err))
        }
    }

    const start = async () => {
        setError('')
        setBusy(true)
        try {
            const res = await client.post('/payments/order', { kind: kind.toUpperCase(), bookingId })
            const order = res.data
            if (order.mode === 'MOCK') {
                setDemo(order)
                return
            }
            await loadCheckout()
            const checkout = new window.Razorpay({
                key: order.keyId,
                amount: order.amountPaise,
                currency: order.currency,
                name: 'TravelWise',
                description: order.description,
                order_id: order.orderId,
                prefill: { name: user.fullName, email: user.email },
                theme: { color: '#0369a1' },
                handler: (response) =>
                    verify(response.razorpay_order_id, response.razorpay_payment_id, response.razorpay_signature),
            })
            checkout.on('payment.failed', (response) => setError(response.error.description))
            checkout.open()
        } catch (err) {
            setError(err.response ? errorMessage(err) : err.message)
        } finally {
            setBusy(false)
        }
    }

    return (
        <div className='space-y-3'>
            {error && <p className='text-red-600 text-sm'>{error}</p>}
            {demo ? (
                <div className='border border-amber-300 bg-amber-50 rounded p-4 space-y-3'>
                    <p className='font-semibold'>Demo payment</p>
                    <p className='text-sm'>No real money is used. Pay {inr(amount)} to confirm this booking.</p>
                    <div className='flex gap-3'>
                        <button
                            onClick={() => verify(demo.orderId, 'mock_pay_' + Date.now(), 'mock_signature')}
                            className='bg-green-700 text-white px-4 py-2 rounded'
                        >
                            Pay {inr(amount)} (demo)
                        </button>
                        <button
                            onClick={() => {
                                setDemo(null)
                                setError('Payment cancelled. You can try again.')
                            }}
                            className='border px-4 py-2 rounded'
                        >
                            Cancel
                        </button>
                    </div>
                </div>
            ) : (
                <button onClick={start} disabled={busy} className='bg-sky-700 text-white px-6 py-2 rounded disabled:opacity-50'>
                    {busy ? 'Please wait...' : 'Pay ' + inr(amount)}
                </button>
            )}
        </div>
    )
}