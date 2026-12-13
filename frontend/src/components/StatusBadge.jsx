const styles = {
    PENDING_PAYMENT: 'bg-amber-100 text-amber-800',
    CONFIRMED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-gray-200 text-gray-700',
}

const names = {
    PENDING_PAYMENT: 'Pending payment',
    CONFIRMED: 'Confirmed',
    CANCELLED: 'Cancelled',
}

export default function StatusBadge({ status }) {
    return (
        <span className={'inline-block px-2 py-1 rounded text-xs font-medium ' + styles[status]}>
      {names[status]}
    </span>
    )
}