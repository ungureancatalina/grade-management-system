import { Bar, BarChart, CartesianGrid, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'

const tick = { fill: 'var(--ink-soft)', fontSize: 12 }
const label = { fill: 'var(--ink)', fontSize: 12, fontWeight: 600 }

// Keep a row for each student, with the same 0 to 10 scale for every class
export function RankingChart ({ entries }) {
  const height = Math.max(150, entries.length * 52 + 36)

  return (
    <figure className="panel reports__chart">
      <figcaption>Weighted average by student</figcaption>
      <ResponsiveContainer width="100%" height={height}>
        <BarChart data={entries} layout="vertical" margin={{ right: 40 }} aria-label="Weighted average by student">
          <CartesianGrid horizontal={false} stroke="var(--line)" />
          <XAxis type="number" domain={[0, 10]} ticks={[0, 2, 4, 6, 8, 10]}
                 tick={tick} tickLine={false} axisLine={false} />
          <YAxis type="category" dataKey="studentName" tick={tick} width={110} interval={0}
                 tickLine={false} axisLine={false}
                 tickFormatter={(name) => name.length > 24 ? name.slice(0, 23) + '…' : name} />
          <Tooltip cursor={{ fill: 'var(--olive-soft)' }} formatter={(value) => value.toFixed(2)} />
          <Bar dataKey="weightedAverage" name="Weighted average" fill="var(--olive)"
               maxBarSize={24} radius={[0, 5, 5, 0]} isAnimationActive={false}>
            <LabelList position="right" {...label} formatter={(value) => value.toFixed(2)} />
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </figure>
  )
}

// Show every mark on the axis, including those with no students
export function DistributionChart ({ distribution }) {
  return (
    <figure className="panel reports__chart">
      <figcaption>Grade distribution</figcaption>
      <ResponsiveContainer width="100%" height={188}>
        <BarChart data={distribution} margin={{ top: 20, right: 8 }} aria-label="Number of students per grade">
          <CartesianGrid vertical={false} stroke="var(--line)" />
          <XAxis dataKey="value" interval={0} tick={tick} tickLine={false} stroke="var(--line-strong)" />
          <YAxis domain={[0, 'dataMax']} allowDecimals={false} width={32}
                 tick={tick} tickLine={false} axisLine={false} />
          <Tooltip cursor={{ fill: 'var(--terra-soft)' }} labelFormatter={(value) => `Grade ${value}`} />
          {/* A one-pixel baseline keeps the zero labels visible. */}
          <Bar dataKey="count" name="Students" fill="var(--terra)" minPointSize={1}
               maxBarSize={36} radius={[5, 5, 0, 0]} isAnimationActive={false}>
            <LabelList position="top" {...label} />
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </figure>
  )
}
