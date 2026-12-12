const color = (score) =>
    score >= 80 ? 'bg-green-100 text-green-800'
        : score >= 60 ? 'bg-lime-100 text-lime-800'
            : score >= 40 ? 'bg-amber-100 text-amber-800'
                : 'bg-red-100 text-red-800'

export default function ScoreBadge({ score, label }) {
    return (
        <span className={'inline-block px-2 py-1 rounded text-xs font-medium ' + color(score)}>
      {score}/100{label ? ' · ' + label : ''}
    </span>
    )
}