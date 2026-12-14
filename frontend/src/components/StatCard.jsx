/**
 * One figure in the row of cards at the top of a page.
 *
 * @param {{label: string, value: string|number, tone?: 'plain'|'good'|'warn'}} props
 *   the caption, the figure, and an optional colour for the figure
 * @returns {JSX.Element} the card
 */
export default function StatCard ({ label, value, tone = 'plain' }) {
  const toneClass = tone === 'plain' ? '' : ` stat__value--${tone}`
  return (
    <div className="stat">
      <span className="stat__label">{label}</span>
      <span className={`stat__value${toneClass}`}>{value}</span>
    </div>
  )
}
