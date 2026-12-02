import { useEffect, useState, type FormEvent } from 'react'
import { api, put, type CatalogItem, type City, type Me } from '../services/api'
import { Brand } from '../components/Brand'
import { Notice } from '../components/Notice'
import { message } from '../utils/display'
export default function Onboarding({ me, onUpdate }: { me: Me; onUpdate: (next: Me) => void }) {
  const [cities, setCities] = useState<City[]>([])
  const [areas, setAreas] = useState<CatalogItem[]>([])
  const [skills, setSkills] = useState<CatalogItem[]>([])
  const [goals, setGoals] = useState<CatalogItem[]>([])
  const [displayName, setDisplayName] = useState(me.profile?.displayName || me.fullName)
  const [birthDate, setBirthDate] = useState(me.profile?.birthDate || '')
  const [cityId, setCityId] = useState(me.profile?.cityId ? String(me.profile.cityId) : '')
  const [headline, setHeadline] = useState(me.profile?.headline || '')
  const [bio, setBio] = useState(me.profile?.bio || '')
  const [areaIds, setAreaIds] = useState<number[]>([])
  const [skillIds, setSkillIds] = useState<number[]>([])
  const [goalIds, setGoalIds] = useState<number[]>([])
  const [customSkills, setCustomSkills] = useState('')
  const [needs, setNeeds] = useState(me.profile?.needsDescription || '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [catalogError, setCatalogError] = useState('')
  const profileStep = me.onboardingStep < 2

  useEffect(() => {
    let active = true
    Promise.all([
      api<City[]>('/catalog/cities'), api<CatalogItem[]>('/catalog/areas'),
      api<CatalogItem[]>('/catalog/skills'), api<CatalogItem[]>('/catalog/goals'),
    ]).then(([c, a, s, g]) => { if (active) { setCities(c); setAreas(a); setSkills(s); setGoals(g) } })
      .catch(cause => { if (active) setCatalogError(message(cause)) })
    return () => { active = false }
  }, [])

  async function submit(event: FormEvent) {
    event.preventDefault()
    setError('')
    if (!profileStep && me.role === 'PROFISSIONAL' && areaIds.length === 0) { setError('Selecione pelo menos uma área.'); return }
    if (!profileStep && me.role === 'CLIENTE' && goalIds.length === 0) { setError('Selecione pelo menos um objetivo.'); return }
    setBusy(true)
    try {
      const next = profileStep
        ? await put<Me>('/me/profile', { displayName: displayName.trim(), birthDate, cityId: Number(cityId), headline: headline.trim() || null, bio: bio.trim() || null })
        : me.role === 'PROFISSIONAL'
          ? await put<Me>('/me/skills', { areaIds, skillIds, customSkills: customSkills.split(',').map(s => s.trim()).filter(Boolean) })
          : await put<Me>('/me/needs', { goalIds, needsDescription: needs.trim() || null })
      onUpdate(next)
    } catch (cause) { setError(message(cause)) }
    finally { setBusy(false) }
  }

  const toggle = (value: number, selected: number[], set: (values: number[]) => void) => set(selected.includes(value) ? selected.filter(id => id !== value) : [...selected, value])
  return <div className="onboarding-page"><header className="public-header"><Brand /><span>Seu espaço de novas possibilidades</span></header><div className="onboarding-layout"><aside className="onboarding-aside"><span className="eyebrow">SEU PERFIL</span><h1>Vamos mostrar o que torna você único.</h1><p>Informações reais ajudam a criar conexões que fazem sentido.</p><div className="progress"><span className="complete">1. Conta</span><span className={profileStep ? 'current' : 'complete'}>2. Perfil</span><span className={!profileStep ? 'current' : ''}>3. {me.role === 'PROFISSIONAL' ? 'Habilidades' : 'Objetivos'}</span></div></aside><main className="onboarding-main"><span className="eyebrow">ETAPA {profileStep ? '2' : '3'} DE 3</span><h2>{profileStep ? 'Conte um pouco sobre você' : me.role === 'PROFISSIONAL' ? 'O que você gostaria de compartilhar?' : 'O que você busca neste momento?'}</h2><p className="subtle">{profileStep ? 'Esses dados ajudam outras pessoas a conhecer você.' : 'Selecione as opções que combinam com você.'}</p><form onSubmit={submit} className="form-stack">
    {profileStep ? <><label>Como gostaria de ser chamado(a)?<input required maxLength={80} value={displayName} onChange={e => setDisplayName(e.target.value)} /></label><label>Data de nascimento<input required type="date" max={new Date().toISOString().slice(0, 10)} value={birthDate} onChange={e => setBirthDate(e.target.value)} /></label><label>Cidade em Sergipe<select required value={cityId} onChange={e => setCityId(e.target.value)}><option value="">Selecione sua cidade</option>{cities.map(city => <option key={city.id} value={city.id}>{city.name} — {city.stateCode}</option>)}</select></label><label>Uma frase sobre você <small>(opcional)</small><input maxLength={120} value={headline} onChange={e => setHeadline(e.target.value)} placeholder="Ex.: Educadora com experiência em projetos sociais" /></label><label>Apresentação <small>(opcional)</small><textarea maxLength={300} rows={4} value={bio} onChange={e => setBio(e.target.value)} placeholder="Conte um pouco da sua trajetória" /></label></> : me.role === 'PROFISSIONAL' ? <><fieldset className="catalog-choice"><legend>Áreas de atuação <small>(até 6)</small></legend><div className="chip-grid">{areas.map(item => <label key={item.id} className={areaIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={areaIds.includes(item.id)} disabled={!areaIds.includes(item.id) && areaIds.length >= 6} onChange={() => toggle(item.id, areaIds, setAreaIds)} />{item.name}</label>)}</div></fieldset><fieldset className="catalog-choice"><legend>Habilidades <small>(opcional)</small></legend><div className="chip-grid">{skills.map(item => <label key={item.id} className={skillIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={skillIds.includes(item.id)} disabled={!skillIds.includes(item.id) && skillIds.length >= 30} onChange={() => toggle(item.id, skillIds, setSkillIds)} />{item.name}</label>)}</div></fieldset><label>Outras habilidades <small>(separe por vírgulas)</small><input value={customSkills} onChange={e => setCustomSkills(e.target.value)} placeholder="Ex.: mentoria, organização" /></label></> : <><fieldset className="catalog-choice"><legend>Objetivos <small>(até 4)</small></legend><div className="chip-grid">{goals.map(item => <label key={item.id} className={goalIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={goalIds.includes(item.id)} disabled={!goalIds.includes(item.id) && goalIds.length >= 4} onChange={() => toggle(item.id, goalIds, setGoalIds)} />{item.name}</label>)}</div></fieldset><label>Conte mais sobre o que procura <small>(opcional)</small><textarea rows={4} maxLength={400} value={needs} onChange={e => setNeeds(e.target.value)} /></label></>}
    {catalogError && <Notice>{catalogError}</Notice>}{error && <Notice>{error}</Notice>}<button className="button primary" disabled={busy || !!catalogError}>{busy ? 'Salvando...' : profileStep ? 'Salvar e continuar' : 'Concluir perfil'}</button>
  </form></main></div></div>
}