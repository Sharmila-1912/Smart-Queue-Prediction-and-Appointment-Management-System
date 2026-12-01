import { useAuth } from '../context/AuthContext'; import Auth from '../components/Auth'; import Patient from './Patient'; import Doctor from './Doctor'; import Admin from './Admin'
export default function App() {
  const { user, logout } = useAuth()
  return <><header><h1>🏥 Smart Queue</h1>{user && <span>{user.name} ({user.role}) <button className="ghost" onClick={logout}>Logout</button></span>}</header>
    <main>{!user ? <Auth /> : user.role === 'PATIENT' ? <Patient /> : user.role === 'DOCTOR' ? <Doctor /> : <Admin />}</main></>
}
