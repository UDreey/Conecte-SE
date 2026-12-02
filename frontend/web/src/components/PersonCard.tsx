import type { UserCard } from '../services/api'
import { Avatar } from './Avatar'
import { Button } from './Button'
export function PersonCard({ person, onOpen }: { person: UserCard; onOpen: (id: string) => void }) {
  return <article className="person-card">
    <div className="person-top"><Avatar name={person.displayName}/><span className="score">{person.compatibility}% de afinidade</span></div>
    <h3>{person.displayName}</h3>
    <p className="person-headline">{person.headline || 'Conheça esta pessoa'}</p>
    <p className="person-city">⌖ {person.city || 'Sergipe'}</p>
    <p className="person-bio">{person.miniBio || 'Veja o perfil para saber mais sobre sua trajetória.'}</p>
    <div className="chips">{person.featuredSkills.slice(0, 3).map(skill => <span key={skill}>{skill}</span>)}</div>
    <Button variant="outline" onClick={() => onOpen(person.id)}>Ver perfil</Button>
  </article>
}