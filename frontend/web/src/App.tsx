import { useCallback, useEffect, useState } from 'react'
import IntelligentSearchPage from './pages/IntelligentSearch'
import Auth from './pages/Auth'
import Onboarding from './pages/Onboarding'
import Discover from './pages/Discover'
import ProfileDetail from './pages/ProfileDetail'
import Connections from './pages/Connections'
import Messages from './pages/Messages'
import MyProfile from './pages/MyProfile'
import Faq from './pages/Faq'
import { Avatar } from './components/Avatar'
import { Brand } from './components/Brand'
import { NavIcon } from './components/NavIcon'
import { Notice } from './components/Notice'
import { initials, message, roleName } from './utils/display'
import { api, getSession, logout, type Me, type Session } from './services/api'

type Page = 'discover' | 'connections' | 'messages' | 'profile' | 'intelligent-search' | 'faq'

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
      } else if (route === '/connections' || route === '/profile' || route === '/intelligent-search' || route === '/faq') {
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
  const pageTitle = profileId ? 'Perfil' : ({ discover: 'Pessoas', 'intelligent-search': 'Busca Inteligente', connections: 'Conexões', messages: 'Mensagens', profile: 'Meu perfil', faq: 'Ajuda' } as const)[activePage]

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
        <div className="topbar-actions"><button type="button" className="help-link" onClick={() => navigate('/faq')} aria-current={activePage === 'faq' ? 'page' : undefined}>Ajuda</button><button onClick={() => navigate('/profile')} aria-label="Abrir meu perfil">{initials(displayName)}</button></div>
      </header>
      <main className={`app-main ${activePage === 'intelligent-search' && !profileId ? 'smart-search-main' : ''}`}>{profileId ? <ProfileDetail id={profileId} me={me} onBack={() => navigate(profileBack)} onMessage={openMessages} backLabel={profileBack === '/intelligent-search' ? 'Busca Inteligente' : 'busca'}/> : activePage === 'faq' ? <Faq/> : activePage === 'intelligent-search' ? <IntelligentSearchPage me={me} onOpenProfile={id => { setProfileBack('/intelligent-search'); navigate(`/users/${id}`) }}/> : activePage === 'discover' ? <Discover me={me} onOpen={id => { setProfileBack('/discover'); navigate(`/users/${id}`) }}/> : activePage === 'connections' ? <Connections me={me} onMessage={openMessages}/> : activePage === 'messages' ? <Messages me={me} targetId={messageTarget}/> : <MyProfile me={me} onUpdate={setMe}/>}</main>
      <footer className="app-footer">Conecte-SE 50+ · Sergipe</footer>
    </div>
  </div>
}
