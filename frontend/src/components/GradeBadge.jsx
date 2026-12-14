// Shows a mark, olive when it passes and terracotta when it does not
export default function GradeBadge ({ value, passing }) {
  return (
    <span className={`grade-badge${passing ? '' : ' grade-badge--fail'}`}>{value}</span>
  )
}
