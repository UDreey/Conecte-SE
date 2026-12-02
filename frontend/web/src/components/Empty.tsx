export function Empty({ title, detail }: { title: string; detail: string }) {
  return <div className="empty"><span className="empty-icon" aria-hidden="true">✦</span><h3>{title}</h3><p>{detail}</p></div>
}