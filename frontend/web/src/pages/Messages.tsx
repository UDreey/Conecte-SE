import { TextInput } from '../components/TextInput'
import { useEffect, useState, type FormEvent } from 'react'
import {
  api,
  post,
  patch,
  type Conversation,
  type ConversationPage,
  type Me,
  type MessagePage,
} from '../services/api'
import { Avatar } from '../components/Avatar'
import { Empty } from '../components/Empty'
import { Notice } from '../components/Notice'
import { message } from '../utils/display'
export default function Messages({ me, targetId }: { me: Me; targetId: string | null }) {
  const [conversations, setConversations] = useState<Conversation[]>([])
  const [selected, setSelected] = useState<string | null>(null)
  const [items, setItems] = useState<MessagePage | null>(null)
  const [text, setText] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [revision, setRevision] = useState(0)
  useEffect(() => {
    let active = true

    async function load() {
      try {
        setError('')
        const opened = targetId
          ? await post<Conversation>('/conversations', { targetUserId: targetId })
          : null
        const page = await api<ConversationPage>('/conversations')
        if (!active) return

        const list = opened && !page.content.some(item => item.id === opened.id)
          ? [opened, ...page.content]
          : page.content
        setConversations(list)
        setSelected(current => {
          if (opened) return opened.id
          if (current && list.some(item => item.id === current)) return current
          return list[0]?.id ?? null
        })
      } catch (cause) {
        if (active) setError(message(cause))
      }
    }

    void load()
    return () => { active = false }
  }, [targetId, revision])

  useEffect(() => {
    if (!selected) {
      setItems(null)
      return
    }

    let active = true
    setItems(null)
    api<MessagePage>(`/conversations/${selected}/messages?size=50`)
      .then(data => {
        if (active) {
          setItems(data)
          void patch<void>(`/conversations/${selected}/read`).catch(() => {})
        }
      })
      .catch(cause => { if (active) setError(message(cause)) })
    return () => { active = false }
  }, [selected, revision])
  async function send(event: FormEvent) { event.preventDefault(); if (!selected || !text.trim()) return; setBusy(true); setError(''); try { await post(`/conversations/${selected}/messages`, { content: text.trim() }); setText(''); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } finally { setBusy(false) } }
  const current = conversations.find(item => item.id === selected)
  return <><div className="page-heading"><span className="eyebrow">CONVERSE COM SUA REDE</span><h1>Mensagens</h1><p>Suas conversas com conexões aceitas.</p></div>{error && <Notice>{error}</Notice>}<div className="messages-layout"><aside className="conversation-list"><h2>Conversas</h2>{conversations.length ? conversations.map(item => <button key={item.id} className={selected === item.id ? 'selected' : ''} onClick={() => setSelected(item.id)}><Avatar name={item.displayName}/><span><b>{item.displayName}</b><small>{item.lastMessage || 'Comece a conversar'}</small></span>{item.unreadCount > 0 && <em>{item.unreadCount}</em>}</button>) : <p>Nenhuma conversa ainda.</p>}</aside><section className="chat-panel">{current ? <><div className="chat-heading"><Avatar name={current.displayName}/><h2>{current.displayName}</h2></div><div className="chat-history" aria-live="polite">{items?.content.length ? items.content.map(item => <div key={item.id} className={`bubble ${item.senderId === me.id ? 'mine' : ''}`}><p>{item.content}</p><small>{new Date(item.createdAt).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })}</small></div>) : <Empty title="Diga olá" detail="Envie uma mensagem para iniciar a conversa." />}{items && items.totalElements > items.content.length && <p className="subtle">Mostrando as 50 mensagens mais recentes.</p>}</div><form className="chat-compose" onSubmit={send}><label className="sr-only" htmlFor="new-message">Nova mensagem</label><TextInput id="new-message" value={text} onChange={e => setText(e.target.value)} maxLength={2000} placeholder="Escreva sua mensagem" /><button className="button primary" disabled={busy || !text.trim()}>Enviar</button></form></> : <Empty title="Escolha uma conversa" detail="As mensagens aparecem depois que uma conexão é aceita." />}</section></div></>
}
