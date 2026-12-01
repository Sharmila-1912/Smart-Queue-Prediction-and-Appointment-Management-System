import { useState } from 'react'; import { api } from '../services/api'; import { usePolling } from '../hooks/usePolling'; import { Stat } from '../components/Common'
export default function Admin() {
  const d = usePolling('/admin/dashboard'); const qs = usePolling('/admin/queues'); const ps = usePolling('/admin/patients', 15000)
  const [f, setF] = useState({ name: '', email: '', password: '', department: '' }); const [msg, setMsg] = useState('')
  const set = k => e => setF({ ...f, [k]: e.target.value })
  const add = async () => { try { await api('/admin/doctors', 'POST', f); setMsg('Doctor added'); setF({ name: '', email: '', password: '', department: '' }); qs.reload() } catch (e) { setMsg(e.message) } }
  const x = d.data || {}
  return <div><div className="stats"><Stat label="Appointments today" value={x.totalAppointments} /><Stat label="Waiting now" value={x.waiting} /><Stat label="Avg wait (min)" value={x.avgWaitMinutes} /><Stat label="Completed" value={x.completed} /><Stat label="Emergencies" value={x.emergencies} /></div>
    <div className="grid"><div className="card"><h3>Hospital-wide queues</h3>
      {qs.data?.map((q, i) => <div key={i}><b>{q.doctor}</b> – avg {q.avgConsultMinutes} min/patient
        <div className="bar">{q.queue.map(a => <span key={a.id} className={a.emergency ? 'em' : ''} title={a.patientName}>{a.estimatedWaitMinutes}m</span>)}</div></div>)}
      <h3>Patients registered: {ps.data?.length ?? 0}</h3></div>
    <div className="card"><h3>Add doctor</h3>{['name', 'email', 'password', 'department'].map(k => <input key={k} placeholder={k} type={k === 'password' ? 'password' : 'text'} value={f[k]} onChange={set(k)} />)}
      {msg && <p>{msg}</p>}<button onClick={add}>Add doctor</button></div></div></div>
}
