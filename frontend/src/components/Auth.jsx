import { useState } from 'react'; import { api } from '../services/api'; import { useAuth } from '../context/AuthContext'
export default function Auth() {
  const { login } = useAuth(); const [reg, setReg] = useState(false); const [f, setF] = useState({ name: '', email: '', password: '' }); const [err, setErr] = useState('')
  const set = k => e => setF({ ...f, [k]: e.target.value })
  const submit = async () => { try { login(await api(reg ? '/auth/register' : '/auth/login', 'POST', f)) } catch (e) { setErr(e.message) } }
  return <div className="card auth"><h2>{reg ? 'Patient Registration' : 'Login'}</h2>
    {reg && <input placeholder="Full name" value={f.name} onChange={set('name')} />}
    <input placeholder="Email" value={f.email} onChange={set('email')} />
    <input type="password" placeholder="Password (min 6)" value={f.password} onChange={set('password')} />
    {err && <p className="err">{err}</p>}
    <button onClick={submit}>{reg ? 'Register' : 'Login'}</button>
    <a onClick={() => { setReg(!reg); setErr('') }}>{reg ? 'Have an account? Login' : 'New patient? Register'}</a>
    <small>Demo: patient@hospital.com / patient123 · doctor1@hospital.com / doctor123 · admin@hospital.com / admin123</small></div>
}
