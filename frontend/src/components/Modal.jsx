import { useEffect } from 'react'

/**
 * Centred dialog used by every create and edit form.
 *
 * Closes on Escape and when the backdrop is clicked, so the forms themselves do
 * not have to deal with any of that.
 *
 * @param {{title: string, onClose: Function, children: import('react').ReactNode}} props
 * @returns {JSX.Element} the dialog
 */
export default function Modal ({ title, onClose, children }) {
  useEffect(() => {
    const onKeyDown = (event) => {
      if (event.key === 'Escape') {
        onClose()
      }
    }
    window.addEventListener('keydown', onKeyDown)
    return () => window.removeEventListener('keydown', onKeyDown)
  }, [onClose])

  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-label={title}
        onMouseDown={(event) => event.stopPropagation()}
      >
        <div className="modal__head">
          <h2>{title}</h2>
          <button type="button" className="icon-button" onClick={onClose} aria-label="Close">
            &times;
          </button>
        </div>
        <div className="modal__body">{children}</div>
      </div>
    </div>
  )
}
