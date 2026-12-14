import Modal from './Modal.jsx'

/**
 * Asks the user to confirm a delete before it happens.
 *
 * @param {{title: string, message: string, onConfirm: Function, onCancel: Function, busy?: boolean}} props
 * @returns {JSX.Element} the confirmation dialog
 */
export default function ConfirmDialog ({ title, message, onConfirm, onCancel, busy = false }) {
  return (
    <Modal title={title} onClose={onCancel}>
      <p className="confirm-text">{message}</p>
      <div className="form-actions">
        <button type="button" className="button button--ghost" onClick={onCancel} disabled={busy}>
          Cancel
        </button>
        <button type="button" className="button button--danger" onClick={onConfirm} disabled={busy}>
          {busy ? 'Deleting...' : 'Delete'}
        </button>
      </div>
    </Modal>
  )
}
