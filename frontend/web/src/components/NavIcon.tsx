type NavIconName = 'people' | 'search' | 'connections' | 'messages' | 'profile'
const navIconPaths: Record<NavIconName, string> = {
  people: 'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M22 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75',
  search: 'M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16 M21 21l-4.35-4.35 M8 11h6 M11 8v6',
  connections: 'M8 12h8 M12 8l4 4-4 4 M19 5a3 3 0 1 0 0 6 M5 13a3 3 0 1 0 0 6',
  messages: 'M21 15a4 4 0 0 1-4 4H8l-5 3V7a4 4 0 0 1 4-4h10a4 4 0 0 1 4 4z M8 9h8 M8 13h5',
  profile: 'M20 21a8 8 0 0 0-16 0 M12 13a5 5 0 1 0 0-10 5 5 0 0 0 0 10',
}

export function NavIcon({ name }: { name: NavIconName }) {
  return <svg className="nav-icon" viewBox="0 0 24 24" aria-hidden="true"><path d={navIconPaths[name]} /></svg>
}