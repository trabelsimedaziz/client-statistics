// Message box for loading, information and errors. The button appears only if onRetry is given.
export default function Message({ type = 'info', text, onRetry }) {
  return (
    <div className={`message ${type}`} role={type === 'error' ? 'alert' : 'status'}>
      <p>{text}</p>
      {onRetry && <button onClick={onRetry}>Try again</button>}
    </div>
  )
}
