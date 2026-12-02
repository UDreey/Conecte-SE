import { useState, type FormEvent } from 'react'
import { post, saveSession, type Role, type Session } from '../services/api'
import { Brand } from '../components/Brand'
import { Notice } from '../components/Notice'
import { message } from '../utils/display'
export default function Auth({ onSession }: { onSession: (session: Session) => void }) {
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [confirmation, setConfirmation] = useState('')
  const [role, setRole] = useState<Role>('CLIENTE')
  const [terms, setTerms] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    if (mode === 'register' && password !== confirmation) { setError('As senhas não coincidem.'); return }
    setBusy(true)
    try {
      const session = mode === 'login'
        ? await post<Session>('/auth/login', { email: email.trim(), password })
        : await post<Session>('/auth/register', {
            fullName: fullName.trim(), email: email.trim(), password,
            passwordConfirmation: confirmation, termsAccepted: terms,
            termsVersion: '1.0', role,
          })
      saveSession(session)
      onSession(session)
    } catch (cause) { setError(message(cause)) }
    finally { setBusy(false) }
  }

  return <div className="auth-page">
    <header className="public-header"><Brand /><span>Experiência que conecta. Conhecimento que transforma.</span></header>
    <div className="auth-layout">
      <section className="auth-intro">
        <span className="eyebrow">UM NOVO CAPÍTULO, JUNTOS</span>
        <h1>Sua história pode abrir novas possibilidades.</h1>
        <p>Conheça pessoas em Sergipe, compartilhe o que sabe e encontre apoio para seus próximos projetos.</p>
        <div className="intro-card"><span>✦</span><div><b>No seu tempo. Do seu jeito.</b><small>Uma comunidade para pessoas com 50 anos ou mais.</small></div></div>
      </section>
      <main className="auth-panel">
        <div className="tabs" role="tablist" aria-label="Acesso"><button className={mode === 'login' ? 'active' : ''} onClick={() => { setMode('login'); setError('') }} type="button">Entrar</button><button className={mode === 'register' ? 'active' : ''} onClick={() => { setMode('register'); setError('') }} type="button">Criar conta</button></div>
        <h2>{mode === 'login' ? 'Que bom ter você de volta' : 'Vamos começar?'}</h2>
        <p className="subtle">{mode === 'login' ? 'Acesse sua conta para continuar suas conexões.' : 'Crie sua conta para participar da comunidade.'}</p>
        <form onSubmit={submit} className="form-stack">
          {mode === 'register' && <>
            <label>Nome completo<input autoComplete="name" required maxLength={160} value={fullName} onChange={e => setFullName(e.target.value)} /></label>
            <fieldset className="choice-field"><legend>Como deseja participar?</legend><label className={role === 'CLIENTE' ? 'selected' : ''}><input type="radio" name="role" checked={role === 'CLIENTE'} onChange={() => setRole('CLIENTE')} /><b>Quero encontrar profissionais</b><small>Busco conhecimentos e experiências.</small></label><label className={role === 'PROFISSIONAL' ? 'selected' : ''}><input type="radio" name="role" checked={role === 'PROFISSIONAL'} onChange={() => setRole('PROFISSIONAL')} /><b>Quero compartilhar minha experiência</b><small>Ofereço minhas habilidades à comunidade.</small></label></fieldset>
          </>}
          <label>E-mail<input type="email" autoComplete="email" required value={email} onChange={e => setEmail(e.target.value)} /></label>
          <label>Senha<input type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} minLength={mode === 'register' ? 8 : undefined} required value={password} onChange={e => setPassword(e.target.value)} /></label>
          {mode === 'register' && <><label>Confirmar senha<input type="password" autoComplete="new-password" required value={confirmation} onChange={e => setConfirmation(e.target.value)} /></label><label className="checkbox-line"><input type="checkbox" required checked={terms} onChange={e => setTerms(e.target.checked)} /><span>Li e aceito os termos de uso e a política de privacidade da plataforma.</span></label></>}
          {error && <Notice>{error}</Notice>}
          <button className="button primary" disabled={busy}>{busy ? 'Aguarde...' : mode === 'login' ? 'Entrar' : 'Criar conta'}</button>
        </form>
      </main>
    </div>
  </div>
}