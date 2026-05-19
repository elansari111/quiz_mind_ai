import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'
import { LogIn, Brain } from 'lucide-react'

export default function Login() {
  const [form, setForm] = useState({ email: '', password: '' })
  const [loading, setLoading] = useState(false)
  const { login, isProf } = useAuth()
  const navigate = useNavigate()

  const handleSubmit = async e => {
    e.preventDefault()
    setLoading(true)
    try {
      const user = await login(form.email, form.password)
      toast.success(`Bienvenue, ${user.firstName} !`)
      if (user.roles?.includes('ROLE_PROF')) {
        navigate('/dashboard-prof', { state: { tab: 'live' } })
      } else {
        if (form.email.toLowerCase().includes('quizmindai.com')) {
          navigate('/dashboard-etudiant')
        } else {
          navigate('/student-dashboard')
        }
      }
    } catch (err) {
      const msg = err.response?.data
      if (!err.response) {
        toast.error('Impossible de joindre le serveur. Lance le backend (port 8081) et npm run dev.')
      } else if (typeof msg === 'string' && msg.length < 120) {
        toast.error(msg)
      } else {
        toast.error('Email ou mot de passe incorrect')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="auth-logo">🧠 QuizMind AI</div>
        <p className="auth-subtitle">Plateforme intelligente d'évaluation</p>

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Email</label>
            <input id="email" type="email" className="form-input"
              placeholder="votre@email.com"
              value={form.email}
              onChange={e => setForm({ ...form, email: e.target.value })}
              required />
          </div>
          <div className="form-group">
            <label className="form-label">Mot de passe</label>
            <input id="password" type="password" className="form-input"
              placeholder="••••••••"
              value={form.password}
              onChange={e => setForm({ ...form, password: e.target.value })}
              required />
          </div>
          <button id="btn-login" type="submit" className="btn btn-primary btn-full"
            disabled={loading} style={{ marginTop: 8 }}>
            {loading ? 'Connexion...' : <><LogIn size={16} /> Se connecter</>}
          </button>
        </form>

        <div className="divider" />
        <p className="text-center text-muted" style={{ fontSize: 14 }}>
          Pas encore de compte ?{' '}
          <Link to="/register" style={{ color: 'var(--primary)' }}>S'inscrire</Link>
        </p>


      </div>
    </div>
  )
}
