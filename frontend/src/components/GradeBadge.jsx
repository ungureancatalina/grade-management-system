/**
 * Shows a mark, olive when it passes and terracotta when it does not.
 *
 * @param {{value: number|string, passing: boolean}} props the mark and its verdict
 * @returns {JSX.Element} the badge
 */
export default function GradeBadge ({ value, passing }) {
  return (
    <span className={`grade-badge${passing ? '' : ' grade-badge--fail'}`}>{value}</span>
  )
}
