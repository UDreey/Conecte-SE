import { initials } from '../utils/display'
export function Avatar({ name, large = false }: { name: string; large?: boolean }) {
  return <span className={`avatar ${large ? 'avatar-large' : ''}`} aria-hidden="true">{initials(name)}</span>
}