import { useEffect, useState, type ReactNode } from 'react'
export function Notice({ children, kind = 'error' }: { children: ReactNode; kind?: 'error' | 'success' }) {
  const [open, setOpen] = useState(true)
  useEffect(() => {
    if (kind !== 'success') return
    const timer = window.setTimeout(() => setOpen(false), 4200)
    return () => window.clearTimeout(timer)
  }, [kind])
  if (!open) return null
  if (kind === 'success') return <div className="notice success snackbar" role="status">{children}</div>
  return <div className="notice-dialog-backdrop"><div className="notice-dialog" role="alertdialog" aria-modal="true" aria-labelledby="notice-dialog-title"><h2 id="notice-dialog-title">Não foi possível concluir</h2><p>{children}</p><button type="button" className="button primary" onClick={() => setOpen(false)}>Entendi</button></div></div>
}