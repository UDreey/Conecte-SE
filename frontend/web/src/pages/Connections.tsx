import { useEffect, useState } from 'react'
import { api, patch, type Connection, type ConnectionPage, type Me } from '../services/api'
import { Avatar } from '../components/Avatar'
import { Empty } from '../components/Empty'
import { Notice } from '../components/Notice'
import { message } from '../utils/display'
export default function Connections({ me, onMessage }: { me: Me; onMessage: (id: string) => void }) {
  const [accepted, setAccepted] = useState<Connection[]>([])
  const [pending, setPending] = useState<Connection[]>([])
  const [error, setError] = useState('')
  const [busyId, setBusyId] = useState('')
  const [revision, setRevision] = useState(0)
  useEffect(() => {
    let active = true
    setError('')

    Promise.all([
      api<ConnectionPage>('/connections?size=100'),
      api<ConnectionPage>(
        `/connections/requests?direction=${me.role === 'PROFISSIONAL' ? 'received' : 'sent'}&size=100`,
      ),
    ])
      .then(([acceptedPage, pendingPage]) => {
        if (active) {
          setAccepted(acceptedPage.content)
          setPending(pendingPage.content)
        }
      })
      .catch(cause => { if (active) setError(message(cause)) })

    return () => { active = false }
  }, [me.role, revision])
  async function action(id: string, verb: 'accept' | 'reject' | 'cancel') { setBusyId(id); setError(''); try { await patch<Connection>(`/connections/${id}/${verb}`); setRevision(n => n + 1) } catch (cause) { setError(message(cause)) } finally { setBusyId('') } }
  return <><div className="page-heading"><span className="eyebrow">SUA REDE</span><h1>Conexões</h1><p>Acompanhe solicitações e pessoas com quem você se conectou.</p></div>{error && <Notice>{error}</Notice>}<section className="list-section"><h2>{me.role === 'PROFISSIONAL' ? 'Solicitações recebidas' : 'Solicitações enviadas'}</h2>{pending.length ? pending.map(connection => <article className="list-card" key={connection.id}><Avatar name={connection.person.displayName}/><div className="list-content"><h3>{connection.person.displayName}</h3><p>{connection.person.headline || connection.person.city || 'Membro da comunidade'}</p>{connection.message && <blockquote>“{connection.message}”</blockquote>}</div><div className="list-actions">{me.role === 'PROFISSIONAL' ? <><button className="button primary" disabled={busyId === connection.id} onClick={() => action(connection.id, 'accept')}>Aceitar</button><button className="button outline" disabled={busyId === connection.id} onClick={() => action(connection.id, 'reject')}>Recusar</button></> : <button className="button outline" disabled={busyId === connection.id} onClick={() => action(connection.id, 'cancel')}>Cancelar</button>}</div></article>) : <Empty title="Nenhuma solicitação pendente" detail="Novas solicitações aparecerão aqui." />}</section><section className="list-section"><h2>Conexões aceitas</h2>{accepted.length ? accepted.map(connection => <article className="list-card" key={connection.id}><Avatar name={connection.person.displayName}/><div className="list-content"><h3>{connection.person.displayName}</h3><p>{connection.person.headline || connection.person.city || 'Membro da comunidade'}</p></div><button className="button outline" onClick={() => onMessage(connection.person.id)}>Conversar</button></article>) : <Empty title="Sua rede está começando" detail="Quando uma solicitação for aceita, ela aparecerá aqui." />}</section></>
}
