export function LoadingState({ label = 'Loading' }) {
  return <div className="state state-loading" role="status"><span className="spinner" aria-hidden="true" />{label}…</div>
}

export function EmptyState({ title, children, action }) {
  return <div className="state state-empty"><span className="state-mark" aria-hidden="true">—</span><h2>{title}</h2>{children && <p>{children}</p>}{action}</div>
}

export function ErrorState({ message, onRetry }) {
  return <div className="state state-error" role="alert"><div><strong>We couldn’t load this.</strong><p>{message}</p></div>{onRetry && <button className="button button-secondary" onClick={onRetry}>Try again</button>}</div>
}

export function InlineNotice({ children, tone = 'info' }) {
  return <div className={`notice notice-${tone}`} role={tone === 'error' ? 'alert' : 'status'}>{children}</div>
}
