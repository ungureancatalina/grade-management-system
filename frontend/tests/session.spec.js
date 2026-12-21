import { test, expect } from '@playwright/test'

const student = { role: 'STUDENT', studentId: 1, displayName: 'Catalina Ungurean' }
const teacher = { role: 'TEACHER', studentId: null, displayName: 'Ioan Badarinza' }

// Isolate the React screens from the services and record the paths they request.
async function prepare (page, account, responses = {}) {
  const paths = []
  const user = { ...account, expiresAt: new Date(Date.now() + 3600000).toISOString() }
  await page.route('https://fonts.googleapis.com/**', (route) => route.abort())
  await page.route('/api/**', (route) => {
    const request = route.request()
    const path = new URL(request.url()).pathname.slice(4)
    paths.push(path)
    if (path === '/auth/login') {
      expect(request.headers().authorization).toBeUndefined()
      if (request.postDataJSON().password === 'wrong') {
        return route.fulfill({ status: 401, json: { message: 'Invalid username or password' } })
      }
      return route.fulfill({ json: { ...user, token: 'test-token' } })
    }

    expect(request.headers().authorization).toBe('Bearer test-token')
    if (path === '/auth/me') {
      return route.fulfill({ json: user })
    }
    if (path === '/auth/logout') {
      return route.fulfill({ status: 204 })
    }
    return route.fulfill({ json: responses[path] ?? [] })
  })
  await page.goto('/login')
  return paths
}

async function login (page, password = 'correct') {
  await page.getByLabel('Username', { exact: true }).fill('demo')
  await page.getByLabel('Password', { exact: true }).fill(password)
  await page.getByLabel('Password', { exact: true }).press('Enter')
}

test('validates the form and keeps a login error on screen', async ({ page }) => {
  const paths = await prepare(page, teacher)
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page.getByText('Enter your username')).toBeVisible()
  await expect(page.getByText('Enter your password')).toBeVisible()
  expect(paths).toEqual([])
  await page.getByLabel(/Username/).fill('demo')
  await page.getByLabel(/^Password/).fill('wrong')
  await page.getByRole('button', { name: 'Sign in' }).click()
  await expect(page.getByRole('status')).toHaveText(/Invalid username or password/)
  expect(paths).toEqual(['/auth/login'])
  await expect(page).toHaveURL(/\/login$/)
})

test('restores a teacher with the bearer token and forgets it on logout', async ({ page }) => {
  const paths = await prepare(page, teacher)
  await login(page)
  await expect(page.getByRole('button', { name: 'Add student' })).toBeVisible()
  await page.reload()
  await expect(page.getByText(teacher.displayName)).toBeVisible()
  expect(paths).toContain('/auth/me')
  await page.getByRole('button', { name: 'Log out' }).click()
  await expect(page).toHaveURL(/\/login$/)
  expect(paths).toContain('/auth/logout')
  await page.reload()
  await expect(page.getByRole('button', { name: 'Sign in' })).toBeVisible()
})

test('a student URL, navigation and personal report never request another record', async ({ page }) => {
  const paths = await prepare(page, student, {
    '/students/1': { fullName: student.displayName },
    '/reports/students/1/average': {
      gradeCount: 3, passingCount: 3, simpleAverage: 9, weightedAverage: 9.06,
      earnedCredits: 16, totalCredits: 16, position: 2, passRate: 100
    }
  })
  await login(page)
  await expect(page).toHaveURL(/\/students\/1$/)
  await page.goto('/students/3')
  await expect(page.getByRole('heading', { name: student.displayName })).toBeVisible()
  await expect(page).toHaveURL(/\/students\/1$/)
  await page.getByText('My subjects').click()
  await expect(page.getByText('No subjects found')).toBeVisible()
  await page.getByText('My grades').click()
  await expect(page.getByText('No grades found')).toBeVisible()
  await expect(page.getByRole('button', { name: 'Award a grade' })).toHaveCount(0)
  await page.getByText('Reports').click()
  await expect(page.getByText('9.06')).toBeVisible()
  await expect(page.getByText('My position')).toBeVisible()
  expect(new Set(paths)).toEqual(new Set([
    '/auth/login', '/auth/me', '/students/1', '/students/1/grades',
    '/students/1/subjects', '/reports/students/1/average'
  ]))
})

test('a rejected bearer token sends the user back to login', async ({ page }) => {
  await prepare(page, teacher)
  await login(page)
  await expect(page.getByText(teacher.displayName)).toBeVisible()
  await page.route('/api/reports/**', (route) => route.fulfill({ status: 401, json: {} }))
  await page.getByText('Reports').click()
  await expect(page.getByRole('status')).toContainText('Your session has ended')
  await expect(page).toHaveURL(/\/login$/)
})

test('a revoked session cannot restore the teacher dashboard', async ({ page }) => {
  const paths = await prepare(page, teacher)
  await login(page)
  await expect(page.getByText('No students found')).toBeVisible()
  paths.length = 0
  await page.route('/api/auth/me', (route) => route.fulfill({ status: 401, json: {} }))
  await page.reload()
  await expect(page.getByRole('status')).toContainText('Your session has ended')
  expect(paths).toEqual([])
  await expect(page.getByRole('button', { name: 'Add student' })).toHaveCount(0)
})

test('an idle session ends at the server expiry time', async ({ page }) => {
  await page.clock.install()
  await prepare(page, teacher)
  await login(page)
  await expect(page.getByText(teacher.displayName)).toBeVisible()
  await page.clock.fastForward('01:00:01')
  await expect(page.getByRole('status')).toContainText('Your session has ended')
})

test('a failed report can be retried without signing in again', async ({ page }) => {
  await prepare(page, student, {
    '/students/1': { fullName: student.displayName },
    '/reports/students/1/average': { gradeCount: 0 }
  })
  await login(page)
  await expect(page.getByRole('heading', { name: student.displayName })).toBeVisible()
  await page.route('/api/reports/**', (route) => route.fulfill({
    status: 503, json: { message: 'The grades service is unavailable.' }
  }))
  await page.getByText('Reports').click()
  await expect(page.getByRole('status')).toContainText('The grades service is unavailable.')
  await page.unroute('/api/reports/**')
  await page.getByRole('button', { name: 'Try again' }).click()
  await expect(page.getByText('No grades yet')).toBeVisible()
})

test('a teacher can change subjects and see both charts and the empty state', async ({ page }) => {
  const entry = {
    position: 1, studentName: 'Maria Ionescu', studentId: 3,
    simpleAverage: 9.5, weightedAverage: 9.5, gradeCount: 2
  }
  await prepare(page, teacher, {
    '/subjects': [{ id: 5, name: 'Mobile and Cloud Applications', code: 'MAC' },
      { id: 6, name: 'New subject', code: 'NEW' }],
    '/reports/overview': { gradedStudents: 1, totalGrades: 2, topStudent: entry, passRate: 100 },
    '/reports/ranking': [entry],
    '/reports/subjects/5/statistics': { gradeCount: 2, average: 6.5, highest: 9, lowest: 4, passRate: 50 },
    '/reports/subjects/5/distribution': Array.from({ length: 10 }, (_, index) => ({
      value: index + 1, count: [4, 9].includes(index + 1) ? 1 : 0
    })),
    '/reports/subjects/6/statistics': { gradeCount: 0 }
  })
  await login(page)
  await page.getByText('Reports').click()
  await expect(page.getByRole('table')).toContainText('Maria Ionescu')
  await expect(page.getByText('6.50')).toBeVisible()
  await expect(page.locator('.reports__ranking .recharts-bar-rectangle')).toHaveCount(1)
  await expect(page.locator('.reports__results .recharts-bar-rectangle')).toHaveCount(10)
  await expect(page.locator('.reports__results .recharts-label-list text'))
    .toHaveText(['0', '0', '0', '1', '0', '0', '0', '0', '1', '0'])
  await page.getByRole('combobox').selectOption('6')
  await expect(page.getByText('No grades for this subject')).toBeVisible()
  await expect(page.getByText('6.50')).toHaveCount(0)
})
