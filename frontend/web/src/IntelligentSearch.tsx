import { useEffect, useRef, useState, type FormEvent } from 'react'
import { post, type Connection, type IntelligentSearch, type Me } from './services/api'
import { loadSearches, saveSearches, searchProfessionals } from './services/intelligentSearch'
import './IntelligentSearch.css'

const friendlyErrorText = (cause: unknown) => {
  const raw = cause instanceof Error ? cause.message : ''
  if (/randomuuid|crypto/i.test(raw)) return 'Não foi possível registrar esta busca. Tente novamente.'
  if (/conectar|network|fetch|failed/i.test(raw)) return 'Não conseguimos falar com o servidor agora. Verifique sua conexão e tente novamente.'
  if (/401|sessão expirou/i.test(raw)) return 'Sua sessão expirou. Entre novamente para continuar.'
  if (/403|permissão|permitido/i.test(raw)) return 'Você não tem permissão para realizar esta ação.'
  if (/429|limite/i.test(raw)) return 'Você atingiu o limite de buscas por enquanto. Tente novamente mais tarde.'
  if (/400|500|502|503|erro \d+/i.test(raw)) return 'Não foi possível concluir agora. Tente novamente em instantes.'
  return raw && !/status|http|exception/i.test(raw) ? raw : 'Não foi possível concluir a ação. Tente novamente.'
}

type Props = { me: Me; onOpenProfile: (id: string) => void }
const initials = (name: string) => name.split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase()
const errorText = (cause: unknown) => cause instanceof Error ? cause.message : 'Não foi possível concluir a busca.'

export default function IntelligentSearchPage({ me, onOpenProfile }: Props) {
  const [searches, setSearches] = useState<IntelligentSearch[]>([])
  const [selectedId, setSelectedId] = useState<string | null>(null)
  const [draft, setDraft] = useState('')
  const [loading, setLoading] = useState(true)
  const [sending, setSending] = useState(false)
  const [error, setError] = useState('')
  const [connectionStatus, setConnectionStatus] = useState<Record<string, string>>({})
  const [connectingId, setConnectingId] = useState<string | null>(null)
  const [dialogMessage, setDialogMessage] = useState('')
  const bottom = useRef<HTMLDivElement>(null)
  const selected = searches.find(item => item.id === selectedId)

  useEffect(() => {
    let active = true
    const items = loadSearches(me.id)
    if (active) { setSearches(items); setSelectedId(items[0]?.id ?? null); setLoading(false) }
    return () => { active = false }
  }, [me.id])

  useEffect(() => { bottom.current?.scrollIntoView({ behavior: 'smooth', block: 'nearest' }) }, [selectedId, sending])

  async function submit(event: FormEvent) {
    event.preventDefault()
    const message = draft.trim()
    if (!message || sending) return
    setError('')
    setSending(true)
    try {
      const result = await searchProfessionals(message)
      setSearches(current => { const next = [result, ...current]; saveSearches(me.id, next); return next })
      setSelectedId(result.id)
      setDraft('')
    } catch (cause) { setDialogMessage(friendlyErrorText(cause)) }
    finally { setSending(false) }
  }

  async function requestConnection(personId: string) {
    if (connectingId) return
    setError('')
    setConnectingId(personId)
    try {
      await post<Connection>('/connections', { targetUserId: personId, message: null })
      setConnectionStatus(current => ({ ...current, [personId]: 'Solicitação enviada' }))
      setError('Solicitação enviada com sucesso.')
    } catch (cause) { setDialogMessage(friendlyErrorText(cause)) }
    finally { setConnectingId(null) }
  }

  return <div className="smart-search-page"><header className="smart-search-page-header"><h1>Busca Inteligente</h1><span className="smart-search-header-avatar" aria-label={me.profile?.displayName || me.fullName}>{initials(me.profile?.displayName || me.fullName)}</span></header><section className="smart-search" aria-label="Busca Inteligente">
    <aside className="smart-search-history">
      <div className="smart-search-history-head"><h1>Buscas</h1><button type="button" onClick={() => { setSelectedId(null); setError('') }}>+ Nova busca</button></div>
      <div className="smart-search-history-card">
        <h2>Buscas realizadas</h2>
        {loading ? <p className="smart-search-muted">Carregando buscas...</p> : searches.length === 0 ? <p className="smart-search-muted">Suas buscas aparecerão aqui.</p> : <div className="smart-search-items">
          {searches.map(item => <button type="button" key={item.id} className={selectedId === item.id ? 'selected' : ''} onClick={() => setSelectedId(item.id)}>
            <span className="smart-search-mini-avatar" aria-hidden="true">{initials(me.profile?.displayName || me.fullName)}</span>
            <span><strong>{item.query}</strong><small>{new Date(item.createdAt).toLocaleDateString('pt-BR', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' })}</small></span>
          </button>)}
        </div>}
      </div>
    </aside>
    <div className="smart-search-chat">
      <div className="smart-search-date">{selected ? new Date(selected.createdAt).toLocaleDateString('pt-BR', { day: '2-digit', month: 'long' }) : 'Hoje'}</div>
      <div className="smart-search-messages" aria-live="polite">
        <div className="smart-search-intro">Olá, sou seu assistente inteligente. Como posso ajudar você hoje?</div>
        {selected && <>
          <div className="smart-search-user">{selected.query}</div>
          <div className="smart-search-answer"><p>{selected.answer}</p></div>
          {selected.matches.length > 0 && <div className="smart-search-results">{selected.matches.map(person => <div className="smart-search-result" key={person.id}>
            <span className="smart-search-result-avatar">{initials(person.displayName)}</span><span className="smart-search-result-info"><strong>{person.displayName}</strong><small>{person.headline || person.featuredSkills[0] || 'Profissional da comunidade'}</small><span className="smart-search-result-actions"><button type="button" onClick={() => onOpenProfile(person.id)}>Ver perfil</button><button type="button" onClick={() => void requestConnection(person.id)} disabled={!!connectingId || !!connectionStatus[person.id]}>{connectionStatus[person.id] || (connectingId === person.id ? 'Enviando...' : 'Solicitar conexão')}</button></span></span>
          </div>)}</div>}
        </>}
        {sending && <div className="smart-search-answer">Procurando profissionais para você...</div>}
        <div ref={bottom}/>
      </div>
      {error && <div className="smart-search-snackbar" role="status">{error}</div>}
      <form className="smart-search-compose" onSubmit={submit}>
        <label className="sr-only" htmlFor="smart-search-message">Escreva uma mensagem</label>
        <input id="smart-search-message" value={draft} onChange={event => setDraft(event.target.value)} maxLength={1000} placeholder="Escreva uma mensagem..." disabled={sending} />
        <button type="submit" disabled={sending || !draft.trim()}>{sending ? 'Buscando...' : 'Enviar'}</button>
      </form>
    </div>
  </section>{dialogMessage && <div className="smart-search-dialog-backdrop"><div className="smart-search-dialog" role="alertdialog" aria-modal="true" aria-labelledby="smart-search-dialog-title"><h2 id="smart-search-dialog-title">Não foi possível concluir</h2><p>{dialogMessage}</p><button type="button" className="button primary" onClick={() => setDialogMessage('')}>Entendi</button></div></div>}</div>
}
