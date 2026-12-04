export type Role = 'PROFISSIONAL' | 'CLIENTE'
export type CatalogItem = { id: number; name: string }
export type City = CatalogItem & { stateCode: string; stateName: string }
export type Session = {
  accessToken: string
  refreshToken: string
  userId: string
  role: Role
  onboardingStep: number
  onboardingCompleted: boolean
}
export type Me = {
  id: string
  fullName: string
  email: string
  role: Role
  onboardingStep: number
  onboardingCompleted: boolean
  profile: null | {
    displayName: string
    birthDate: string
    cityId: number
    city: string
    headline: string | null
    bio: string | null
    needsDescription: string | null
  }
  areas: string[]
  skills: string[]
  goals: string[]
}
export type UserCard = {
  id: string
  displayName: string
  headline: string | null
  city: string | null
  photoPath: string | null
  featuredSkills: string[]
  miniBio: string | null
  compatibility: number
  favorited: boolean
}
export type UserPage = { content: UserCard[]; totalElements: number; page: number; size: number }
export type IntelligentSearch = {
  id: string
  query: string
  answer: string
  matches: UserCard[]
  createdAt: string
}
export type CompatibilityExplanation = { compatibility: number; commonInterests: string[]; explanation: string }
export type ConnectionMessageSuggestion = { suggestions: string[] }
export type PublicProfile = {
  id: string
  role: Role
  displayName: string
  headline: string | null
  city: string | null
  bio: string | null
  compatibility: number
  connectionStatus: string | null
  areas: string[]
  skills: string[]
  sharedInterests: string[]
  totalConnections: number
  yearsOfExperience: number
}
export type Connection = {
  id: string
  status: string
  message: string | null
  createdAt: string
  person: { id: string; displayName: string; headline: string | null; city: string | null }
}
export type ConnectionPage = { content: Connection[]; totalElements: number; page: number; size: number }
export type Conversation = {
  id: string
  otherUserId: string
  displayName: string
  lastMessage: string | null
  lastMessageAt: string | null
  unreadCount: number
}
export type ConversationPage = { content: Conversation[]; totalElements: number; page: number; size: number }
export type ChatMessage = { id: string; senderId: string; content: string; createdAt: string }
export type MessagePage = { content: ChatMessage[]; totalElements: number; page: number; size: number }
export type Experience = {
  id: string
  role: string
  organization: string | null
  startDate: string
  endDate: string | null
  description: string | null
}

const sessionKey = 'conecte-se-session'
const apiRoot = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')
let refreshInFlight: Promise<Session> | null = null

export function getSession(): Session | null {
  try {
    const value = sessionStorage.getItem(sessionKey)
    return value ? JSON.parse(value) as Session : null
  } catch {
    return null
  }
}

export function saveSession(session: Session | null) {
  if (session) sessionStorage.setItem(sessionKey, JSON.stringify(session))
  else sessionStorage.removeItem(sessionKey)
  window.dispatchEvent(new Event('conecte-session'))
}

export class ApiError extends Error {
  constructor(message: string, public status: number, public fieldErrors: Record<string, string> = {}) {
    super(message)
  }
}

async function parseResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new ApiError(body?.message || `Erro ${response.status}. Tente novamente.`, response.status, body?.fieldErrors || {})
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

async function refreshSession(): Promise<Session> {
  if (!refreshInFlight) {
    refreshInFlight = (async () => {
      const current = getSession()
      if (!current?.refreshToken) throw new ApiError('Sua sessão expirou. Entre novamente.', 401)
      const response = await fetch(`${apiRoot}/auth/refresh`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ refreshToken: current.refreshToken }),
      })
      const next = await parseResponse<Session>(response)
      saveSession(next)
      return next
    })().finally(() => { refreshInFlight = null })
  }
  return refreshInFlight
}

export async function api<T>(path: string, init: RequestInit = {}, retry = true): Promise<T> {
  const session = getSession()
  const response = await fetch(`${apiRoot}${path}`, {
    ...init,
    headers: {
      ...(init.body ? { 'Content-Type': 'application/json' } : {}),
      ...(session ? { Authorization: `Bearer ${session.accessToken}` } : {}),
      ...init.headers,
    },
  }).catch(() => { throw new ApiError('Não foi possível conectar à API. Verifique se o servidor está em execução.', 0) })
  if (response.status === 401 && session && retry && !path.startsWith('/auth/')) {
    try {
      await refreshSession()
      return api<T>(path, init, false)
    } catch {
      saveSession(null)
      throw new ApiError('Sua sessão expirou. Entre novamente.', 401)
    }
  }
  return parseResponse<T>(response)
}

export const post = <T>(path: string, data: unknown) => api<T>(path, { method: 'POST', body: JSON.stringify(data) })
export const put = <T>(path: string, data: unknown) => api<T>(path, { method: 'PUT', body: JSON.stringify(data) })
export const patch = <T>(path: string) => api<T>(path, { method: 'PATCH' })

export async function logout() {
  const token = getSession()?.refreshToken
  try { if (token) await post<void>('/auth/logout', { refreshToken: token }) }
  finally { saveSession(null) }
}
