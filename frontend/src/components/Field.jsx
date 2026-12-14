/**
 * Labelled form control with room for a validation message.
 *
 * @param {{label: string, error?: string, children: import('react').ReactNode, hint?: string}} props
 * @returns {JSX.Element} the labelled field
 */
export default function Field ({ label, error, hint, children }) {
  return (
    <label className={`field${error ? ' field--invalid' : ''}`}>
      <span className="field__label">{label}</span>
      {children}
      {hint && !error && <span className="field__hint">{hint}</span>}
      {error && <span className="field__error">{error}</span>}
    </label>
  )
}
