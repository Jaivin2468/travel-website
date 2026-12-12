import { useEffect } from 'react'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import { MapContainer, Marker, Popup, TileLayer, useMap } from 'react-leaflet'
import { Link } from 'react-router-dom'

const pin = (text, color) =>
    L.divIcon({
        className: '',
        html: `<div style='background:${color};color:#fff;border-radius:9999px;width:28px;height:28px;display:flex;align-items:center;justify-content:center;font:600 13px sans-serif;border:2px solid #fff;box-shadow:0 1px 4px rgba(0,0,0,.45)'>${text}</div>`,
        iconSize: [28, 28],
        iconAnchor: [14, 14],
        popupAnchor: [0, -14],
    })

function FitBounds({ points }) {
    const map = useMap()
    const key = points.map((p) => p.kind + p.id).join(',')
    useEffect(() => {
        map.fitBounds(points.map((p) => [p.lat, p.lng]), { padding: [30, 30], maxZoom: 15 })
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [map, key])
    return null
}

export default function MapView({ points, height = 380 }) {
    const valid = points.filter((p) => p.lat != null && p.lng != null)
    if (valid.length === 0) return <p className='text-sm text-gray-500'>No map locations to show.</p>

    return (
        <div style={{ height }} className='rounded overflow-hidden shadow'>
            <MapContainer center={[valid[0].lat, valid[0].lng]} zoom={12} scrollWheelZoom={false}
                          style={{ height: '100%', width: '100%' }}>
                <TileLayer
                    attribution='&copy; OpenStreetMap contributors'
                    url='https://tile.openstreetmap.org/{z}/{x}/{y}.png'
                />
                <FitBounds points={valid} />
                {valid.map((p) => (
                    <Marker key={p.kind + p.id} position={[p.lat, p.lng]}
                            icon={pin(p.kind === 'hotel' ? 'H' : 'P', p.kind === 'hotel' ? '#0369a1' : '#15803d')}>
                        <Popup>
                            <b>{p.title}</b>
                            <br />
                            {p.subtitle}
                            {p.link && (
                                <>
                                    <br />
                                    <Link to={p.link}>View details</Link>
                                </>
                            )}
                        </Popup>
                    </Marker>
                ))}
            </MapContainer>
        </div>
    )
}