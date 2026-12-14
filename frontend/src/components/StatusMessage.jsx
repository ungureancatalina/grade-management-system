/**
 * One line banner used for errors and confirmations.
 *
 * @param {{kind: 'error'|'success', text: string, onClose?: Function}} props
 *   kind drives the colour, text is shown as it comes from the backend
 * @returns {JSX.Element|null} the banner, or nothing when there is no text
 */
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
