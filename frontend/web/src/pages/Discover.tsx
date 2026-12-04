import { TextInput } from '../components/TextInput'
import { useEffect, useState } from 'react'
import { api, type Me, type UserPage } from '../services/api'
import { PersonCard } from '../components/PersonCard'
import { Empty } from '../components/Empty'
import { Notice } from '../components/Notice'
import { message } from '../utils/display'

const normalizeSearch = (value: string) => value
  .normalize('NFD')
  .replace(/[\u0300-\u036f]/g, '')
  .toLocaleLowerCase('pt-BR')

const matchesDisplayName = (displayName: string, query: string) =>
  normalizeSearch(displayName).includes(normalizeSearch(query))

async function searchByDisplayName(query: string, page: number, size: number): Promise<UserPage> {
  const first = await api<UserPage>('/users?page=0&size=100')
  const pageCount = Math.ceil(first.totalElements / first.size)
  const remaining = pageCount > 1
    ? await Promise.all(
      Array.from(
        { length: pageCount - 1 },
        (_, index) => api<UserPage>(`/users?page=${index + 1}&size=100`),
      ),
    )
    : []
  const matches = [first, ...remaining]
    .flatMap(result => result.content)
    .filter(person => matchesDisplayName(person.displayName, query))

  return {
    content: matches.slice(page * size, (page + 1) * size),
    totalElements: matches.length,
    page,
    size,
  }
}

export default function Discover({ me, onOpen }: { me: Me; onOpen: (id: string) => void }) {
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
    api<UserPage>(path)
      .then(async data => {
        if (!submitted || data.content.some(person => matchesDisplayName(person.displayName, submitted))) {
          return data
        }
        const nameResult = await searchByDisplayName(submitted, page, 12)
        return nameResult.totalElements ? nameResult : data
      })
      .then(data => { if (active) setResult(data) })
      .catch(cause => { if (active) setError(message(cause)) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [submitted, page, revision])
  return <><div className="page-heading"><span className="eyebrow">DESCUBRA NOVAS CONEXÕES</span><h1>Olá, {me.profile?.displayName || me.fullName.split(' ')[0]}!</h1><p>Encontre pessoas e experiências que combinam com seus interesses.</p></div><form className="search-form" onSubmit={e => { e.preventDefault(); setPage(0); setSubmitted(query.trim()) }}><label className="sr-only" htmlFor="search-people">Buscar pessoas</label><TextInput id="search-people" value={query} onChange={e => setQuery(e.target.value)} placeholder="Busque por nome, habilidade ou interesse" /><button className="button primary">Buscar</button></form><div className="section-head"><div><h2>{submitted ? `Resultados para “${submitted}”` : 'Recomendados para você'}</h2><p>{result ? `${result.totalElements} pessoa${result.totalElements === 1 ? '' : 's'} encontrada${result.totalElements === 1 ? '' : 's'}` : 'Explore a comunidade'}</p></div><button className="text-button" onClick={() => setRevision(n => n + 1)}>Atualizar</button></div>{error && <Notice>{error}</Notice>}{loading ? <p className="loading">Carregando pessoas...</p> : result?.content.length ? <><div className="people-grid">{result.content.map(person => <PersonCard key={person.id} person={person} onOpen={onOpen} />)}</div><div className="pagination"><button className="button outline" disabled={page === 0} onClick={() => setPage(page - 1)}>Anterior</button><span>Página {page + 1}</span><button className="button outline" disabled={(page + 1) * result.size >= result.totalElements} onClick={() => setPage(page + 1)}>Próxima</button></div></> : !error && <Empty title="Ainda não há pessoas por aqui" detail={submitted ? 'Tente outro termo de busca.' : 'Novas pessoas aparecerão conforme a comunidade crescer.'} />}</>
}
