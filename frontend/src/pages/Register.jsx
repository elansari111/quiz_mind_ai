import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import toast from 'react-hot-toast'
import { UserPlus } from 'lucide-react'

export default function Register() {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '', role: 'ROLE_ETUDIANT' })
  const [loading, setLoading] = useState(false)
  const { register } = useAuth()
  const navigate = useNavigate()

  const handleSubmit = async e => {
    e.preventDefault()
    setLoading(true)
    try {
      await register(form)
      toast.success('Compte créé ! Connectez-vous.')
      navigate('/login')
    } catch (err) {
      if (!err.response) {
        toast.error('Impossible de joindre le serveur. Lance le backend (port 8081) et npm run dev.')
      } else {
        const msg = err.response?.data
        toast.error(typeof msg === 'string' ? msg : 'Erreur lors de l\'inscription')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-container">
      <div className="auth-card">
        <div className="auth-logo">🧠 QuizMind AI</div>
        <p className="auth-subtitle">Créer votre compte</p>

        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <div className="form-group">
              <label className="form-label">Prénom</label>
              <input id="firstName" type="text" className="form-input" placeholder="Jean"
                value={form.firstName} onChange={e => setForm({ ...form, firstName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label className="form-label">Nom</label>
              <input id="lastName" type="text" className="form-input" placeholder="Dupont"
                value={form.lastName} onChange={e => setForm({ ...form, lastName: e.target.value })} required />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Email</label>
            <input id="reg-email" type="email" className="form-input" placeholder="votre@email.com"
              value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} required />
          </div>

          <div className="form-group">
            <label className="form-label">Mot de passe</label>
            <input id="reg-password" type="password" className="form-input" placeholder="Min. 6 caractères"
              value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} required />
          </div>

          <div className="form-group">
            <label className="form-label">Rôle</label>
            <select id="role" className="form-select"
              value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}>
              <option value="ROLE_ETUDIANT">👨‍🎓 Étudiant</option>
              <option value="ROLE_PROF">👨‍🏫 Professeur</option>
            </select>
          </div>

          <button id="btn-register" type="submit" className="btn btn-primary btn-full"
            disabled={loading} style={{ marginTop: 8 }}>
            {loading ? 'Inscription...' : <><UserPlus size={16} /> Créer mon compte</>}
          </button>
        </form>

        <div className="divider" />
        <p className="text-center text-muted" style={{ fontSize: 14 }}>
          Déjà un compte ?{' '}
          <Link to="/login" style={{ color: 'var(--primary)' }}>Se connecter</Link>
        </p>
      </div>
    </div>
  )
}
