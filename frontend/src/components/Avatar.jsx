// Palette the avatars pick from
const COLOURS = ['#c0552f', '#5d7245', '#b8862b', '#7a6a58', '#44607a', '#8c5a3c']

// Picks a colour from a name, so the same person always gets the same one
function colourFor (seed) {
  let hash = 0
  for (let index = 0; index < seed.length; index += 1) {
    hash = (hash * 31 + seed.charCodeAt(index)) % 100000
  }
  return COLOURS[hash % COLOURS.length]
}

// Builds the initials shown inside the circle
function initialsOf (name) {
  const parts = name.trim().split(/\s+/)
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase()
  }
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
}

// Round initials badge used in front of every person in the tables
export default function Avatar ({ name, large = false }) {
  return (
    <span
      className={`avatar${large ? ' avatar--lg' : ''}`}
      style={{ background: colourFor(name) }}
      aria-hidden="true"
    >
      {initialsOf(name)}
    </span>
  )
}
