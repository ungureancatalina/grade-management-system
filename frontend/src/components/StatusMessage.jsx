// One line banner used for errors and confirmations
export default function StatusMessage ({ kind = 'error', text, onClose }) {
  if (!text) {
    return null
  }
  return (
    <div className={`status status--${kind}`} role="status">
      <span>{text}</span>
      {onClose && (
        <button type="button" className="status__close" onClick={onClose} aria-label="Dismiss">
          &times;
        </button>
      )}
    </div>
  )
}
