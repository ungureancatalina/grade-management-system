// Minimal HTTP helper shared by every API module.
// Every path is relative, so calls go through the Vite proxy in development and
// through nginx in Docker, and end up at the gateway either way.

const BASE = '/api'

// Turns a failed response into an Error with a readable message
async function toError (response) {
  let message = `Request failed with status ${response.status}`
  try {
    const body = await response.json()
    if (body.message) {
      message = body.message
    }
    if (body.fieldErrors) {
      const details = Object.entries(body.fieldErrors)
        .map(([field, text]) => `${field}: ${text}`)
        .join(', ')
      message = `${message} (${details})`
    }
  } catch {
    // The body was not JSON; the status based message is good enough.
  }
  const error = new Error(message)
  error.status = response.status
  return error
}

// Performs a request and parses the JSON answer
async function request (path, options = {}) {
  const response = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options
  })

  if (!response.ok) {
    throw await toError(response)
  }
  if (response.status === 204) {
    return null
  }
  return response.json()
}

export const http = {
  // GET request
  get: (path) => request(path),

  // POST request
  post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body) }),

  // PUT request
  put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body) }),

  // DELETE request
  remove: (path) => request(path, { method: 'DELETE' })
}
