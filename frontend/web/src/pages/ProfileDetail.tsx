import { useEffect, useState, type FormEvent } from 'react'
import { api, post, type Connection, type Me, type PublicProfile, type ConnectionMessageSuggestion } from '../services/api'
import { Avatar } from '../components/Avatar'
import { Notice } from '../components/Notice'
import { message, roleName } from '../utils/display'
export default function ProfileDetail({ id, me, onBack, onMessage, backLabel }: { id: string; me: Me; onBack: () => void; onMessage: (id: string) => void; backLabel: string }) {
  const [profile, setProfile] = useState<PublicProfile | null>(null)
  const [error, setError] = useState('')
  const [note, setNote] = useState('')
  const [busy, setBusy] = useState(false)
  const [success, setSuccess] = useState('')
  const [suggesting, setSuggesting] = useState(false)
  useEffect(() => { let active = true; api<PublicProfile>(`/users/${id}`).then(data => { if (active) setProfile(data) }).catch(cause => { if (active) setError(message(cause)) }); return () => { active = false } }, [id])
  async function requestConnection(event: FormEvent) {
    event.preventDefault(); setBusy(true); setError('')
    try { await post<Connection>('/connections', { targetUserId: id, message: note.trim() || null }); setSuccess('Solicitação enviada.'); setProfile(current => current ? { ...current, connectionStatus: 'PENDING_SENT' } : current) }
    catch (cause) { setError(message(cause)) } finally { setBusy(false) }
  }
  async function suggestConnectionMessage() {
    setSuggesting(true); setError('')
    try {
      const result = await post<ConnectionMessageSuggestion>('/ai/connection-message-suggestion', { targetUserId: id })
      if (result.suggestions[0]) setNote(result.suggestions[0])
    } catch (cause) { setError(message(cause)) }
    finally { setSuggesting(false) }
  }
  return <><button className="back-button" onClick={onBack}>← Voltar à {backLabel}</button>{error && <Notice>{error}</Notice>}{!profile ? <p className="loading">Carregando perfil...</p> : <div className="detail-card"><div className="detail-header"><Avatar name={profile.displayName} large/><div><span className="eyebrow">{roleName(profile.role)}</span><h1>{profile.displayName}</h1><p>{profile.headline || 'Membro da comunidade'}</p><small>⌖ {profile.city || 'Sergipe'} · {profile.compatibility}% de afinidade</small></div></div>{success && <Notice kind="success">{success}</Notice>}<div className="detail-columns"><section><h2>Sobre</h2><p>{profile.bio || 'Esta pessoa ainda não adicionou uma apresentação.'}</p><h2>Áreas</h2><div className="chips">{profile.areas.map(area => <span key={area}>{area}</span>)}</div><h2>Habilidades</h2><div className="chips">{profile.skills.map(skill => <span key={skill}>{skill}</span>)}</div></section><aside className="action-card"><h2>Vamos nos conectar?</h2>{profile.connectionStatus === 'ACCEPTED' ? <button className="button primary" onClick={() => onMessage(id)}>Enviar mensagem</button> : profile.connectionStatus === 'PENDING_SENT' ? <p>Sua solicitação está pendente.</p> : profile.connectionStatus === 'PENDING_RECEIVED' ? <p>Há uma solicitação recebida aguardando resposta.</p> : me.role === 'CLIENTE' && profile.role === 'PROFISSIONAL' ? <form onSubmit={requestConnection} className="form-stack"><label>Mensagem de apresentação <small>(opcional)</small><textarea maxLength={250} rows={4} value={note} onChange={e => setNote(e.target.value)} placeholder="Conte por que gostaria de se conectar" /></label><button type="button" className="button outline" disabled={suggesting || busy} onClick={() => void suggestConnectionMessage()}>{suggesting ? 'Preparando sugestão...' : 'Sugerir mensagem com IA'}</button><button className="button primary" disabled={busy}>{busy ? 'Enviando...' : 'Solicitar conexão'}</button></form> : <p>Clientes podem solicitar conexões a profissionais. Explore os perfis para saber mais.</p>}</aside></div></div>}</>
}