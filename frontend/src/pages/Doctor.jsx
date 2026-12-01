import { useState } from 'react'; import { api } from '../services/api'; import { usePolling } from '../hooks/usePolling'; import { Stat, Badge } from '../components/Common'
export default function Doctor() {
  const { data, error, reload } = usePolling('/doctor/queue', 4000); const [name, setName] = useState(''); const [msg, setMsg] = useState('')
  const act = async (fn) => { try { await fn(); setMsg(''); reload() } catch (e) { setMsg(e.message) } }
  if (!data) return <p>{error || 'Loading…'}</p>
  return <div><div className="stats"><Stat label="Waiting" value={data.queue.length} /><Stat label="Avg consult (min, learned)" value={data.avgConsultMinutes} /></div>
    {msg && <p className="err">{msg}</p>}
    <div className="grid"><div className="card"><h3>Now consulting</h3>
      {data.current ? <div className="row"><div className="token">#{data.current.tokenNumber}</div><b>{data.current.patientName}</b>
        <button onClick={() => act(() => api(`/doctor/appointments/${data.current.id}/complete`, 'PUT'))}>Complete consultation</button></div> : <p>No one in consultation.</p>}
      <h3>Emergency walk-in</h3><input placeholder="Patient name" value={name} onChange={e => setName(e.target.value)} />
      <button className="danger" disabled={!name} onClick={() => act(async () => { await api('/doctor/emergency', 'POST', { patientName: name }); setName('') })}>Add emergency</button></div>
    <div className="card"><h3>Today's queue (priority order)</h3>{data.queue.length === 0 && <p>Queue is empty.</p>}
      {data.queue.map(a => <div className="row" key={a.id}><div className="token">{a.position}</div>
        <div><b>{a.patientName}</b> · token #{a.token} <Badge s={a.status} e={a.emergency} /><div className="wait">Predicted wait {a.estimatedWaitMinutes} min</div></div>
        <button disabled={!!data.current} onClick={() => act(() => api(`/doctor/appointments/${a.id}/start`, 'PUT'))}>Start</button></div>)}</div></div></div>
}
