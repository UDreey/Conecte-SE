import { useEffect, useState, type FormEvent } from 'react'
import { api, put, type City, type Me } from '../services/api'
import { Avatar } from '../components/Avatar'
import { Notice } from '../components/Notice'
import { message, roleName } from '../utils/display'
import InterestsEditor from '../components/InterestsEditor'
import Experiences from '../components/Experiences'
export default function MyProfile({ me, onUpdate }: { me: Me; onUpdate: (next: Me) => void }) {
  const [editing, setEditing] = useState(false)
  const [cities, setCities] = useState<City[]>([])
  const [name, setName] = useState(me.profile?.displayName || '')
  const [birth, setBirth] = useState(me.profile?.birthDate || '')
  const [city, setCity] = useState(String(me.profile?.cityId || ''))
  const [headline, setHeadline] = useState(me.profile?.headline || '')
  const [bio, setBio] = useState(me.profile?.bio || '')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [editingInterests, setEditingInterests] = useState(false)
  useEffect(() => { if (editing) api<City[]>('/catalog/cities').then(setCities).catch(cause => setError(message(cause))) }, [editing])
  async function save(event: FormEvent) { event.preventDefault(); setBusy(true); setError(''); try { const next = await put<Me>('/me/profile', { displayName: name.trim(), birthDate: birth, cityId: Number(city), headline: headline.trim() || null, bio: bio.trim() || null }); onUpdate(next); setEditing(false) } catch (cause) { setError(message(cause)) } finally { setBusy(false) } }
  return <><div className="page-heading"><span className="eyebrow">SUA HISTÓRIA</span><h1>Meu perfil</h1><p>Veja e atualize as informações apresentadas à comunidade.</p></div><div className="detail-card"><div className="detail-header"><Avatar name={me.profile?.displayName || me.fullName} large/><div><span className="eyebrow">{roleName(me.role)}</span><h2>{me.profile?.displayName || me.fullName}</h2><p>{me.profile?.headline || 'Membro da comunidade'}</p><small>⌖ {me.profile?.city || 'Sergipe'}</small></div><button className="button outline" onClick={() => setEditing(!editing)}>{editing ? 'Cancelar' : 'Editar perfil'}</button></div>{error && <Notice>{error}</Notice>}{editing ? <form className="form-stack profile-edit" onSubmit={save}><label>Nome de exibição<input required maxLength={80} value={name} onChange={e => setName(e.target.value)} /></label><label>Data de nascimento<input required type="date" value={birth} onChange={e => setBirth(e.target.value)} /></label><label>Cidade<select required value={city} onChange={e => setCity(e.target.value)}><option value="">Selecione</option>{cities.map(item => <option key={item.id} value={item.id}>{item.name} — {item.stateCode}</option>)}</select></label><label>Frase de apresentação<input maxLength={120} value={headline} onChange={e => setHeadline(e.target.value)} /></label><label>Sobre você<textarea rows={4} maxLength={300} value={bio} onChange={e => setBio(e.target.value)} /></label><button className="button primary" disabled={busy}>{busy ? 'Salvando...' : 'Salvar alterações'}</button></form> : <div className="profile-body"><h3>Sobre</h3><p>{me.profile?.bio || 'Adicione uma apresentação ao seu perfil.'}</p><div className="section-head"><h3>{me.role === 'PROFISSIONAL' ? 'Áreas e habilidades' : 'Objetivos'}</h3><button className="text-button" onClick={() => setEditingInterests(!editingInterests)}>{editingInterests ? 'Fechar' : 'Editar'}</button></div>{editingInterests ? <InterestsEditor me={me} onUpdate={onUpdate} onClose={() => setEditingInterests(false)} /> : <><div className="chips">{(me.role === 'PROFISSIONAL' ? [...me.areas, ...me.skills] : me.goals).map(item => <span key={item}>{item}</span>)}</div>{me.role === 'CLIENTE' && me.profile?.needsDescription && <p>{me.profile.needsDescription}</p>}</>}{me.role === 'PROFISSIONAL' && <Experiences />}<p className="profile-email">Conta: {me.email}</p></div>}</div></>
}