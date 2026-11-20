import { useCallback, useEffect, useState, type FormEvent, type ReactNode } from 'react'
import IntelligentSearchPage from './IntelligentSearch'
import {
  api, getSession, logout, patch, post, put, saveSession,
  type CatalogItem, type City, type Connection, type Conversation,
  type Experience, type Me, type MessagePage, type PublicProfile, type Role,
  type Session, type UserCard, type UserPage, type ConnectionMessageSuggestion,
} from './services/api'

type Page = 'discover' | 'connections' | 'messages' | 'profile' | 'intelligent-search'
const message = (error: unknown) => {
  const raw = error instanceof Error ? error.message : ''
  if (/randomuuid|crypto/i.test(raw)) return 'Não foi possível registrar esta ação. Tente novamente.'
  if (/conectar|network|fetch|failed|servidor/i.test(raw)) return 'Não conseguimos falar com o servidor agora. Verifique sua conexão e tente novamente.'
  if (/401|sessão expirou|autentic/i.test(raw)) return 'Sua sessão expirou. Entre novamente para continuar.'
  if (/403|permissão|permitido/i.test(raw)) return 'Você não tem permissão para realizar esta ação.'
  if (/404|não encontrado/i.test(raw)) return 'Não encontramos o conteúdo solicitado.'
  if (/409|já existe|conflito/i.test(raw)) return 'Essa ação não pode ser concluída porque os dados já foram atualizados.'
  if (/429|limite/i.test(raw)) return 'Você atingiu o limite por enquanto. Tente novamente mais tarde.'
  if (/api key|chave de api|provedor|provider/i.test(raw)) return 'O assistente está indisponível no momento. Tente novamente mais tarde.'
  if (/400|500|502|503|erro \d+|http|status/i.test(raw)) return 'Não foi possível concluir agora. Tente novamente em instantes.'
  return raw && !/exception|stack|undefined|null/i.test(raw) ? raw : 'Ocorreu um erro. Tente novamente.'
}
const roleName = (role: Role) => role === 'PROFISSIONAL' ? 'Profissional' : 'Cliente'
const initials = (name: string) => name.split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase()

function Brand() {
  return <span className="brand"><img className="brand-logo" src="/app-icon-square.png" alt="" width="44" height="44" /><strong>Conecte-<b>SE</b> <em>50+</em></strong></span>
}

type NavIconName = 'people' | 'search' | 'connections' | 'messages' | 'profile'
const navIconPaths: Record<NavIconName, string> = {
  people: 'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M22 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75',
  search: 'M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16 M21 21l-4.35-4.35 M8 11h6 M11 8v6',
  connections: 'M8 12h8 M12 8l4 4-4 4 M19 5a3 3 0 1 0 0 6 M5 13a3 3 0 1 0 0 6',
  messages: 'M21 15a4 4 0 0 1-4 4H8l-5 3V7a4 4 0 0 1 4-4h10a4 4 0 0 1 4 4z M8 9h8 M8 13h5',
  profile: 'M20 21a8 8 0 0 0-16 0 M12 13a5 5 0 1 0 0-10 5 5 0 0 0 0 10',
}

function NavIcon({ name }: { name: NavIconName }) {
  return <svg className="nav-icon" viewBox="0 0 24 24" aria-hidden="true"><path d={navIconPaths[name]} /></svg>
}

function Avatar({ name, large = false }: { name: string; large?: boolean }) {
  return <span className={`avatar ${large ? 'avatar-large' : ''}`} aria-hidden="true">{initials(name)}</span>
}

function Notice({ children, kind = 'error' }: { children: ReactNode; kind?: 'error' | 'success' }) {
  const [open, setOpen] = useState(true)
  useEffect(() => {
    if (kind !== 'success') return
    const timer = window.setTimeout(() => setOpen(false), 4200)
    return () => window.clearTimeout(timer)
  }, [kind])
  if (!open) return null
  if (kind === 'success') return <div className="notice success snackbar" role="status">{children}</div>
  return <div className="notice-dialog-backdrop"><div className="notice-dialog" role="alertdialog" aria-modal="true" aria-labelledby="notice-dialog-title"><h2 id="notice-dialog-title">Não foi possível concluir</h2><p>{children}</p><button type="button" className="button primary" onClick={() => setOpen(false)}>Entendi</button></div></div>
}

function Empty({ title, detail }: { title: string; detail: string }) {
  return <div className="empty"><span className="empty-icon" aria-hidden="true">✦</span><h3>{title}</h3><p>{detail}</p></div>
}

function Auth({ onSession }: { onSession: (session: Session) => void }) {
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

function Onboarding({ me, onUpdate }: { me: Me; onUpdate: (next: Me) => void }) {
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

function Discover({ me, onOpen }: { me: Me; onOpen: (id: string) => void }) {
  const [query, setQuery] = useState('')
  const [submitted, setSubmitted] = useState('')
  const [page, setPage] = useState(0)
  const [result, setResult] = useState<UserPage | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)
  useEffect(() => {
    let active = true
    setLoading(true); setError('')
    const path = submitted ? `/users?q=${encodeURIComponent(submitted)}&page=${page}&size=12` : `/recommendations?page=${page}&size=12`
    api<UserPage>(path).then(data => { if (active) setResult(data) }).catch(cause => { if (active) setError(message(cause)) }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [submitted, page, revision])
  return <><div className="page-heading"><span className="eyebrow">DESCUBRA NOVAS CONEXÕES</span><h1>Olá, {me.profile?.displayName || me.fullName.split(' ')[0]}!</h1><p>Encontre pessoas e experiências que combinam com seus interesses.</p></div><form className="search-form" onSubmit={e => { e.preventDefault(); setPage(0); setSubmitted(query.trim()) }}><label className="sr-only" htmlFor="search-people">Buscar pessoas</label><input id="search-people" value={query} onChange={e => setQuery(e.target.value)} placeholder="Busque por nome, habilidade ou interesse" /><button className="button primary">Buscar</button></form><div className="section-head"><div><h2>{submitted ? `Resultados para “${submitted}”` : 'Recomendados para você'}</h2><p>{result ? `${result.totalElements} pessoa${result.totalElements === 1 ? '' : 's'} encontrada${result.totalElements === 1 ? '' : 's'}` : 'Explore a comunidade'}</p></div><button className="text-button" onClick={() => setRevision(n => n + 1)}>Atualizar</button></div>{error && <Notice>{error}</Notice>}{loading ? <p className="loading">Carregando pessoas...</p> : result?.content.length ? <><div className="people-grid">{result.content.map(person => <article className="person-card" key={person.id}><div className="person-top"><Avatar name={person.displayName}/><span className="score">{person.compatibility}% de afinidade</span></div><h3>{person.displayName}</h3><p className="person-headline">{person.headline || 'Conheça esta pessoa'}</p><p className="person-city">⌖ {person.city || 'Sergipe'}</p><p className="person-bio">{person.miniBio || 'Veja o perfil para saber mais sobre sua trajetória.'}</p><div className="chips">{person.featuredSkills.slice(0, 3).map(skill => <span key={skill}>{skill}</span>)}</div><button className="button outline" onClick={() => onOpen(person.id)}>Ver perfil</button></article>)}</div><div className="pagination"><button className="button outline" disabled={page === 0} onClick={() => setPage(page - 1)}>Anterior</button><span>Página {page + 1}</span><button className="button outline" disabled={(page + 1) * result.size >= result.totalElements} onClick={() => setPage(page + 1)}>Próxima</button></div></> : !error && <Empty title="Ainda não há pessoas por aqui" detail={submitted ? 'Tente outro termo de busca.' : 'Novas pessoas aparecerão conforme a comunidade crescer.'} />}</>
}

function ProfileDetail({ id, me, onBack, onMessage, backLabel }: { id: string; me: Me; onBack: () => void; onMessage: (id: string) => void; backLabel: string }) {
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

function Connections({ me, onMessage }: { me: Me; onMessage: (id: string) => void }) {
  const [accepted, setAccepted] = useState<Connection[]>([])
  const [pending, setPending] = useState<Connection[]>([])
  const [error, setError] = useState('')
  const [busyId, setBusyId] = useState('')
  const [revision, setRevision] = useState(0)
  useEffect(() => { let active = true; Promise.all([api<Connection[]>('/connections'), api<Connection[]>(`/connections/requests?direction=${me.role === 'PROFISSIONAL' ? 'received' : 'sent'}`)]).then(([a, p]) => { if (active) { setAccepted(a); setPending(p) } }).catch(cause => { if (active) setError(message(cause)) }); return () => { active = false } }, [me.role, revision])
  async function action(id: string, verb: 'accept' | 'reject' | 'cancel') { setBusyId(id); setError(''); try { await patch<Connection>(`/connections/${id}/${verb}`); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } finally { setBusyId('') } }
  return <><div className="page-heading"><span className="eyebrow">SUA REDE</span><h1>Conexões</h1><p>Acompanhe solicitações e pessoas com quem você se conectou.</p></div>{error && <Notice>{error}</Notice>}<section className="list-section"><h2>{me.role === 'PROFISSIONAL' ? 'Solicitações recebidas' : 'Solicitações enviadas'}</h2>{pending.length ? pending.map(connection => <article className="list-card" key={connection.id}><Avatar name={connection.person.displayName}/><div className="list-content"><h3>{connection.person.displayName}</h3><p>{connection.person.headline || connection.person.city || 'Membro da comunidade'}</p>{connection.message && <blockquote>“{connection.message}”</blockquote>}</div><div className="list-actions">{me.role === 'PROFISSIONAL' ? <><button className="button primary" disabled={busyId === connection.id} onClick={() => action(connection.id, 'accept')}>Aceitar</button><button className="button outline" disabled={busyId === connection.id} onClick={() => action(connection.id, 'reject')}>Recusar</button></> : <button className="button outline" disabled={busyId === connection.id} onClick={() => action(connection.id, 'cancel')}>Cancelar</button>}</div></article>) : <Empty title="Nenhuma solicitação pendente" detail="Novas solicitações aparecerão aqui." />}</section><section className="list-section"><h2>Conexões aceitas</h2>{accepted.length ? accepted.map(connection => <article className="list-card" key={connection.id}><Avatar name={connection.person.displayName}/><div className="list-content"><h3>{connection.person.displayName}</h3><p>{connection.person.headline || connection.person.city || 'Membro da comunidade'}</p></div><button className="button outline" onClick={() => onMessage(connection.person.id)}>Conversar</button></article>) : <Empty title="Sua rede está começando" detail="Quando uma solicitação for aceita, ela aparecerá aqui." />}</section></>
}

function Messages({ me, targetId }: { me: Me; targetId: string | null }) {
  const [conversations, setConversations] = useState<Conversation[]>([])
  const [selected, setSelected] = useState<string | null>(null)
  const [items, setItems] = useState<MessagePage | null>(null)
  const [text, setText] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [revision, setRevision] = useState(0)
  useEffect(() => { let active = true; async function load() { try { if (targetId) { const opened = await post<Conversation>('/conversations', { targetUserId: targetId }); if (active) setSelected(opened.id) } const list = await api<Conversation[]>('/conversations'); if (active) { setConversations(list); if (!targetId && !selected && list.length) setSelected(list[0].id) } } catch (cause) { if (active) setError(message(cause)) } } void load(); return () => { active = false } }, [targetId, revision])
  useEffect(() => { if (!selected) return; let active = true; api<MessagePage>(`/conversations/${selected}/messages?size=50`).then(data => { if (active) { setItems(data); void patch<void>(`/conversations/${selected}/read`).catch(() => {}) } }).catch(cause => { if (active) setError(message(cause)) }); return () => { active = false } }, [selected, revision])
  async function send(event: FormEvent) { event.preventDefault(); if (!selected || !text.trim()) return; setBusy(true); setError(''); try { await post(`/conversations/${selected}/messages`, { content: text.trim() }); setText(''); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } finally { setBusy(false) } }
  const current = conversations.find(item => item.id === selected)
  return <><div className="page-heading"><span className="eyebrow">CONVERSE COM SUA REDE</span><h1>Mensagens</h1><p>Suas conversas com conexões aceitas.</p></div>{error && <Notice>{error}</Notice>}<div className="messages-layout"><aside className="conversation-list"><h2>Conversas</h2>{conversations.length ? conversations.map(item => <button key={item.id} className={selected === item.id ? 'selected' : ''} onClick={() => setSelected(item.id)}><Avatar name={item.displayName}/><span><b>{item.displayName}</b><small>{item.lastMessage || 'Comece a conversar'}</small></span>{item.unreadCount > 0 && <em>{item.unreadCount}</em>}</button>) : <p>Nenhuma conversa ainda.</p>}</aside><section className="chat-panel">{current ? <><div className="chat-heading"><Avatar name={current.displayName}/><h2>{current.displayName}</h2></div><div className="chat-history" aria-live="polite">{items?.content.length ? items.content.map(item => <div key={item.id} className={`bubble ${item.senderId === me.id ? 'mine' : ''}`}><p>{item.content}</p><small>{new Date(item.createdAt).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })}</small></div>) : <Empty title="Diga olá" detail="Envie uma mensagem para iniciar a conversa." />}{items && items.totalElements > items.content.length && <p className="subtle">Mostrando as 50 mensagens mais recentes.</p>}</div><form className="chat-compose" onSubmit={send}><label className="sr-only" htmlFor="new-message">Nova mensagem</label><input id="new-message" value={text} onChange={e => setText(e.target.value)} maxLength={2000} placeholder="Escreva sua mensagem" /><button className="button primary" disabled={busy || !text.trim()}>Enviar</button></form></> : <Empty title="Escolha uma conversa" detail="As mensagens aparecem depois que uma conexão é aceita." />}</section></div></>
}

function InterestsEditor({ me, onUpdate, onClose }: { me: Me; onUpdate: (next: Me) => void; onClose: () => void }) {
  const [catalog, setCatalog] = useState<{ areas: CatalogItem[]; skills: CatalogItem[]; goals: CatalogItem[] } | null>(null)
  const [areaIds, setAreaIds] = useState<number[]>([])
  const [skillIds, setSkillIds] = useState<number[]>([])
  const [goalIds, setGoalIds] = useState<number[]>([])
  const [needs, setNeeds] = useState(me.profile?.needsDescription || '')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  useEffect(() => { let active = true; Promise.all([api<CatalogItem[]>('/catalog/areas'), api<CatalogItem[]>('/catalog/skills'), api<CatalogItem[]>('/catalog/goals')]).then(([areas, skills, goals]) => { if (!active) return; setCatalog({ areas, skills, goals }); setAreaIds(areas.filter(item => me.areas.includes(item.name)).map(item => item.id)); setSkillIds(skills.filter(item => me.skills.includes(item.name)).map(item => item.id)); setGoalIds(goals.filter(item => me.goals.includes(item.name)).map(item => item.id)) }).catch(cause => { if (active) setError(message(cause)) }); return () => { active = false } }, [me])
  const toggle = (id: number, values: number[], set: (next: number[]) => void) => set(values.includes(id) ? values.filter(value => value !== id) : [...values, id])
  async function save(event: FormEvent) { event.preventDefault(); if (!catalog) return; if (me.role === 'PROFISSIONAL' && !areaIds.length) { setError('Selecione pelo menos uma área.'); return } if (me.role === 'CLIENTE' && !goalIds.length) { setError('Selecione pelo menos um objetivo.'); return } setBusy(true); setError(''); try { const next = me.role === 'PROFISSIONAL' ? await put<Me>('/me/skills', { areaIds, skillIds, customSkills: me.skills.filter(name => !catalog.skills.some(item => item.name === name)) }) : await put<Me>('/me/needs', { goalIds, needsDescription: needs.trim() || null }); onUpdate(next); onClose() } catch (cause) { setError(message(cause)) } finally { setBusy(false) } }
  return <form className="form-stack interests-edit" onSubmit={save}><h3>Editar {me.role === 'PROFISSIONAL' ? 'áreas e habilidades' : 'objetivos'}</h3>{error && <Notice>{error}</Notice>}{!catalog ? <p>Carregando opções...</p> : me.role === 'PROFISSIONAL' ? <><fieldset className="catalog-choice"><legend>Áreas</legend><div className="chip-grid">{catalog.areas.map(item => <label key={item.id} className={areaIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={areaIds.includes(item.id)} disabled={!areaIds.includes(item.id) && areaIds.length >= 6} onChange={() => toggle(item.id, areaIds, setAreaIds)} />{item.name}</label>)}</div></fieldset><fieldset className="catalog-choice"><legend>Habilidades</legend><div className="chip-grid">{catalog.skills.map(item => <label key={item.id} className={skillIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={skillIds.includes(item.id)} disabled={!skillIds.includes(item.id) && skillIds.length >= 30} onChange={() => toggle(item.id, skillIds, setSkillIds)} />{item.name}</label>)}</div></fieldset></> : <><fieldset className="catalog-choice"><legend>Objetivos</legend><div className="chip-grid">{catalog.goals.map(item => <label key={item.id} className={goalIds.includes(item.id) ? 'active' : ''}><input type="checkbox" checked={goalIds.includes(item.id)} disabled={!goalIds.includes(item.id) && goalIds.length >= 4} onChange={() => toggle(item.id, goalIds, setGoalIds)} />{item.name}</label>)}</div></fieldset><label>O que você procura?<textarea rows={3} maxLength={400} value={needs} onChange={event => setNeeds(event.target.value)} /></label></>}<div className="row"><button className="button primary" disabled={busy || !catalog}>Salvar</button><button type="button" className="button outline" onClick={onClose}>Cancelar</button></div></form>
}

function Experiences() {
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

function MyProfile({ me, onUpdate }: { me: Me; onUpdate: (next: Me) => void }) {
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

export default function App() {
  const [session, setSession] = useState<Session | null>(getSession)
  const [me, setMe] = useState<Me | null>(null)
  const [booting, setBooting] = useState(!!getSession())
  const [error, setError] = useState('')
  const [page, setPage] = useState<Page>('discover')
  const [profileId, setProfileId] = useState<string | null>(null)
  const [profileBack, setProfileBack] = useState('/discover')
  const [messageTarget, setMessageTarget] = useState<string | null>(null)

  const loadMe = useCallback(async () => { setBooting(true); setError(''); try { setMe(await api<Me>('/me')) } catch (cause) { setError(message(cause)) } finally { setBooting(false) } }, [])
  useEffect(() => { const sync = () => { const next = getSession(); setSession(next); if (!next) { setMe(null); setPage('discover'); setProfileId(null) } }; window.addEventListener('conecte-session', sync); return () => window.removeEventListener('conecte-session', sync) }, [])
  useEffect(() => {
    const syncRoute = () => {
      const route = window.location.hash.slice(1)
      const user = /^\/users\/([a-f0-9-]{36})$/i.exec(route)
      setProfileId(user?.[1] || null)
      if (user) { setPage('discover'); return }
      if (route.startsWith('/messages')) {
        setPage('messages')
        setMessageTarget(new URLSearchParams(route.split('?')[1] || '').get('with'))
      } else if (route === '/connections' || route === '/profile' || route === '/intelligent-search') {
        setPage(route.slice(1) as Page)
        setMessageTarget(null)
      } else { setPage('discover'); setMessageTarget(null) }
    }
    syncRoute()
    window.addEventListener('hashchange', syncRoute)
    return () => window.removeEventListener('hashchange', syncRoute)
  }, [])
  useEffect(() => { if (session && !me) void loadMe() }, [session?.userId, me, loadMe])
  function navigate(route: string) { window.location.hash = route }
  function openMessages(id: string) { navigate(`/messages?with=${encodeURIComponent(id)}`) }
  async function signOut() { try { await logout() } catch { /* local session was cleared */ } }

  if (!session) return <Auth onSession={setSession} />
  if (booting) return <div className="center-screen"><Brand/><p>Carregando sua conta...</p></div>
  if (!me) return <div className="center-screen"><Brand/><Notice>{error || 'Não foi possível carregar sua conta.'}</Notice><div className="row"><button className="button primary" onClick={() => void loadMe()}>Tentar novamente</button><button className="button outline" onClick={() => void signOut()}>Sair</button></div></div>
  if (!me.onboardingCompleted) return <Onboarding me={me} onUpdate={setMe} />

  const activePage = me.role === 'PROFISSIONAL' && (page === 'discover' || page === 'intelligent-search') ? 'connections' : page
  const displayName = me.profile?.displayName || me.fullName
  const pageTitle = profileId ? 'Perfil' : ({ discover: 'Pessoas', 'intelligent-search': 'Busca Inteligente', connections: 'Conexões', messages: 'Mensagens', profile: 'Meu perfil' } as const)[activePage]

  return <div className="app-shell">
    <aside className="app-sidebar">
      <div className="sidebar-brand"><Brand/><small>Sua experiência conecta</small></div>
      <nav aria-label="Navegação principal">
        {me.role === 'CLIENTE' && <button className={activePage === 'discover' ? 'active' : ''} onClick={() => navigate('/discover')}><NavIcon name="people"/>Pessoas</button>}
        {me.role === 'CLIENTE' && <button className={activePage === 'intelligent-search' ? 'active' : ''} onClick={() => navigate('/intelligent-search')}><NavIcon name="search"/>Busca Inteligente</button>}
        <button className={activePage === 'connections' ? 'active' : ''} onClick={() => navigate('/connections')}><NavIcon name="connections"/>Conexões</button>
        <button className={activePage === 'messages' ? 'active' : ''} onClick={() => navigate('/messages')}><NavIcon name="messages"/>Mensagens</button>
        <button className={activePage === 'profile' ? 'active' : ''} onClick={() => navigate('/profile')}><NavIcon name="profile"/>Meu perfil</button>
      </nav>
      <div className="sidebar-account">
        <Avatar name={displayName}/>
        <span><strong>{displayName}</strong><small>{roleName(me.role)}</small></span>
        <button className="signout" onClick={() => void signOut()}>Sair</button>
      </div>
    </aside>
    <div className="app-workspace">
      <header className="app-topbar">
        <h1>{pageTitle}</h1>
        <div className="topbar-actions"><span>Ajuda</span><button onClick={() => navigate('/profile')} aria-label="Abrir meu perfil">{initials(displayName)}</button></div>
      </header>
      <main className={`app-main ${activePage === 'intelligent-search' && !profileId ? 'smart-search-main' : ''}`}>{profileId ? <ProfileDetail id={profileId} me={me} onBack={() => navigate(profileBack)} onMessage={openMessages} backLabel={profileBack === '/intelligent-search' ? 'Busca Inteligente' : 'busca'}/> : activePage === 'intelligent-search' ? <IntelligentSearchPage me={me} onOpenProfile={id => { setProfileBack('/intelligent-search'); navigate(`/users/${id}`) }}/> : activePage === 'discover' ? <Discover me={me} onOpen={id => { setProfileBack('/discover'); navigate(`/users/${id}`) }}/> : activePage === 'connections' ? <Connections me={me} onMessage={openMessages}/> : activePage === 'messages' ? <Messages me={me} targetId={messageTarget}/> : <MyProfile me={me} onUpdate={setMe}/>}</main>
      <footer className="app-footer">Conecte-SE 50+ · Sergipe</footer>
    </div>
  </div>
}
