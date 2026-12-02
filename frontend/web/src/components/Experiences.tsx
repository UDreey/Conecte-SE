import { useEffect, useState, type FormEvent } from 'react'
import { api, post, type Experience } from '../services/api'
import { Notice } from './Notice'
import { message } from '../utils/display'
export default function Experiences() {
  const [items, setItems] = useState<Experience[]>([])
  const [role, setRole] = useState('')
  const [organization, setOrganization] = useState('')
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [description, setDescription] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [revision, setRevision] = useState(0)
  useEffect(() => { let active = true; api<Experience[]>('/me/experiences').then(data => { if (active) setItems(data) }).catch(cause => { if (active) setError(message(cause)) }); return () => { active = false } }, [revision])
  async function add(event: FormEvent) { event.preventDefault(); setError(''); setBusy(true); try { await post<Experience>('/me/experiences', { role: role.trim(), organization: organization.trim() || null, startDate, endDate: endDate || null, description: description.trim() || null }); setRole(''); setOrganization(''); setStartDate(''); setEndDate(''); setDescription(''); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } finally { setBusy(false) } }
  async function remove(id: string) { if (!window.confirm('Remover esta experiência do perfil?')) return; setError(''); try { await api<void>(`/me/experiences/${id}`, { method: 'DELETE' }); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } }
  return <section className="experience-section"><h3>Experiências</h3>{error && <Notice>{error}</Notice>}{items.length ? items.map(item => <article className="experience-card" key={item.id}><div><h4>{item.role}</h4><p>{item.organization || 'Experiência independente'} · {item.startDate} {item.endDate ? `– ${item.endDate}` : '– atual'}</p>{item.description && <p>{item.description}</p>}</div><button className="text-button" onClick={() => void remove(item.id)}>Remover</button></article>) : <p className="subtle">Adicione sua trajetória para que outros conheçam sua experiência.</p>}<form className="form-stack experience-form" onSubmit={add}><h4>Adicionar experiência</h4><label>Função ou atividade<input required maxLength={120} value={role} onChange={e => setRole(e.target.value)} /></label><label>Organização <small>(opcional)</small><input maxLength={120} value={organization} onChange={e => setOrganization(e.target.value)} /></label><div className="row-fields"><label>Início<input type="date" required max={new Date().toISOString().slice(0, 10)} value={startDate} onChange={e => setStartDate(e.target.value)} /></label><label>Fim <small>(opcional)</small><input type="date" min={startDate || undefined} max={new Date().toISOString().slice(0, 10)} value={endDate} onChange={e => setEndDate(e.target.value)} /></label></div><label>Descrição <small>(opcional)</small><textarea rows={3} maxLength={500} value={description} onChange={e => setDescription(e.target.value)} /></label><button className="button outline" disabled={busy}>{busy ? 'Salvando...' : 'Adicionar experiência'}</button></form></section>
}