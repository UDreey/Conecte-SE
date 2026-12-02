import type { Role } from '../services/api'

export const message = (error: unknown) => {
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
export const roleName = (role: Role) => role === 'PROFISSIONAL' ? 'Profissional' : 'Cliente'
export const initials = (name: string) => name.split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase()

