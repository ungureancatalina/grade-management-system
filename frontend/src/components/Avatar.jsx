/**
 * Palette the avatars pick from. Kept small and warm on purpose, so a table
 * full of students still reads as one page rather than a box of crayons.
 */
const COLOURS = ['#c0552f', '#5d7245', '#b8862b', '#7a6a58', '#44607a', '#8c5a3c']

/**
 * Picks a colour from a name, so the same person always gets the same one.
 *
 * @param {string} seed text to hash, normally the full name
 * @returns {string} a colour from the palette
 */
function colourFor (seed) {
  let hash = 0
  for (let index = 0; index < seed.length; index += 1) {
    hash = (hash * 31 + seed.charCodeAt(index)) % 100000
  }
  return COLOURS[hash % COLOURS.length]
}

/**
 * Builds the initials shown inside the circle.
 *
 * @param {string} name full name, or a subject code
 * @returns {string} one or two upper case letters
 */
function initialsOf (name) {
  const parts = name.trim().split(/\s+/)
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase()
  }
  return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
}

/**
 * Round initials badge used in front of every person in the tables.
 *
 * @param {{name: string, large?: boolean}} props the name to derive from, and
 *   whether to render the bigger variant used on the detail page
 * @returns {JSX.Element} the avatar
 */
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
