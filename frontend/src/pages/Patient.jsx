import { useState } from 'react'; import { api } from '../services/api'; import { usePolling } from '../hooks/usePolling'; import { Badge } from '../components/Common'
const SLOTS = Array.from({ length: 16 }, (_, i) => `${String(9 + Math.floor(i / 2)).padStart(2, '0')}:${i % 2 ? '30' : '00'}`)
export default function Patient() {
  const docs = usePolling('/doctors'); const mine = usePolling('/patient/appointments')
  const [doc, setDoc] = useState(''); const [date, setDate] = useState(new Date().toISOString().slice(0, 10)); const [time, setTime] = useState(''); const [msg, setMsg] = useState('')
  const taken = usePolling(doc ? `/doctors/${doc}/slots?date=${date}` : '/doctors', 5000)
  const takenList = doc && Array.isArray(taken.data) ? taken.data.map(x => x.toString().slice(0, 5)) : []
  const act = async fn => { try { await fn(); setMsg(''); mine.reload(); taken.reload() } catch (e) { setMsg(e.message) } }
  return <div className="grid">
    <div className="card"><h3>Book Appointment</h3>
      <select value={doc} onChange={e => setDoc(e.target.value)}><option value="">Select doctor</option>
        {docs.data?.map(d => <option key={d.id} value={d.id}>{d.name} – {d.department} ({d.waitingNow} waiting, ~{d.avgConsultMinutes} min/patient)</option>)}</select>
      <input type="date" value={date} min={new Date().toISOString().slice(0, 10)} onChange={e => setDate(e.target.value)} />
      <div className="slots">{SLOTS.map(s => <button key={s} disabled={takenList.includes(s)} className={time === s ? 'sel' : 'ghost'} onClick={() => setTime(s)}>{s}</button>)}</div>
      {msg && <p className="err">{msg}</p>}
      <button disabled={!doc || !time} onClick={() => act(() => api('/patient/appointments', 'POST', { doctorId: doc, date, time }))}>Book & get token</button></div>
    <div className="card"><h3>My Appointments & Live Queue</h3>
      {mine.data?.length === 0 && <p>No appointments yet.</p>}
      {mine.data?.map(a => <div className="row" key={a.id}>
        <div className="token">#{a.token}</div>
        <div><b>{a.doctorName}</b> · {a.date} {a.time?.slice(0, 5)} <Badge s={a.status} e={a.emergency} />
          {a.status === 'WAITING' && a.position > 0 && <div className="wait">Position <b>{a.position}</b> · Estimated wait <b>{a.estimatedWaitMinutes} min</b>{a.prioritised && !a.emergency && ' (priority: waited long)'}</div>}
          {a.status === 'IN_CONSULTATION' && <div className="wait">It's your turn – you are in consultation</div>}</div>
        {a.status === 'WAITING' && <div><button className="ghost" onClick={() => act(() => api(`/patient/appointments/${a.id}/cancel`, 'PUT'))}>Cancel</button>
          <button className="ghost" disabled={!time} title="Reschedules to the date/time chosen on the left" onClick={() => act(() => api(`/patient/appointments/${a.id}/reschedule`, 'PUT', { doctorId: doc || 'x', date, time }))}>Reschedule</button></div>}
      </div>)}</div></div>
}
