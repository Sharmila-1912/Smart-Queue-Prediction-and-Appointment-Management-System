import { useEffect, useState, useCallback } from 'react'
import { api } from '../services/api'
// Live updates: refetches every 5s (WebSocket alternative).
export function usePolling(path, ms = 5000) {
  const [data, setData] = useState(null); const [error, setError] = useState('')
  const load = useCallback(() => api(path).then(d => { setData(d); setError('') }).catch(e => setError(e.message)), [path])
  useEffect(() => { load(); const i = setInterval(load, ms); return () => clearInterval(i) }, [load, ms])
  return { data, error, reload: load }
}
