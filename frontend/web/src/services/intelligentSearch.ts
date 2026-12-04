import { api, type CompatibilityExplanation, type IntelligentSearch, type UserCard, type UserPage } from './api'

const ignored = new Set(['quero', 'encontrar', 'alguem', 'ajude', 'ajudar', 'preciso', 'pessoa', 'pessoas', 'profissional', 'profissionais', 'para', 'com', 'uma', 'sobre', 'tenha', 'possa', 'fazer', 'gostaria', 'servico', 'procuro', 'por', 'de', 'da', 'do', 'das', 'dos'])
const normalize = (value: string) => value.normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase()
const termsFrom = (query: string) => [...new Set(normalize(query).split(/[^a-z0-9]+/).filter(word => word.length >= 2 && !ignored.has(word)))].slice(0, 6)
const storageKey = (userId: string) => `conecte-se-smart-search:${userId}`
const createId = () => typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function'
  ? crypto.randomUUID()
  : `search-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`

export function loadSearches(userId: string): IntelligentSearch[] {
  try {
    const saved = JSON.parse(sessionStorage.getItem(storageKey(userId)) || '[]')
    return Array.isArray(saved) ? saved.slice(0, 30) as IntelligentSearch[] : []
  } catch { return [] }
}

export function saveSearches(userId: string, searches: IntelligentSearch[]) {
  try { sessionStorage.setItem(storageKey(userId), JSON.stringify(searches.slice(0, 30))) }
  catch { /* A busca continua disponível mesmo sem armazenamento na aba. */ }
}

export async function searchProfessionals(query: string): Promise<IntelligentSearch> {
  const terms = termsFrom(query)
  const requests = [api<UserPage>('/recommendations?page=0&size=100')]
  for (const term of terms.slice(0, 4)) {
    requests.push(api<UserPage>(`/users?q=${encodeURIComponent(term)}&page=0&size=100`))
  }
  const pages = await Promise.all(requests)
  const candidates = [...new Map(pages.flatMap(page => page.content).map(person => [person.id, person])).values()]
  const score = (person: UserCard) => {
    const searchable = normalize([person.displayName, person.headline, person.miniBio, person.city, ...person.featuredSkills].filter(Boolean).join(' '))
    return terms.reduce((sum, term) => sum + (searchable.includes(term) ? 1 : 0), 0)
  }
  const matches = candidates.filter(person => score(person) > 0)
    .sort((a, b) => score(b) - score(a) || b.compatibility - a.compatibility).slice(0, 3)

  let answer = matches.length
    ? `Encontrei ${matches.length} ${matches.length === 1 ? 'profissional que pode' : 'profissionais que podem'} ajudar. Veja os perfis e escolha com quem deseja se conectar.`
    : 'Ainda não encontrei um profissional para esse pedido. Tente mencionar uma habilidade, área ou nome específico.'
  if (matches.length) {
    try {
      const explanation = await api<CompatibilityExplanation>(`/ai/compatibility-explanation/${matches[0].id}`)
      if (explanation.explanation?.trim()) answer += ` Sobre a compatibilidade com ${matches[0].displayName}: ${explanation.explanation.trim()}`
    } catch { /* A busca e os perfis funcionam mesmo sem a explicação de IA. */ }
  }
  return { id: createId(), query, answer, matches, createdAt: new Date().toISOString() }
}
