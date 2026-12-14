/**
 * Minimal HTTP helper shared by every API module.
 *
 * All requests are relative, so they go through the Vite proxy in development
 * and through nginx in the Docker image; in both cases they end up at the API
 * gateway. Errors are unwrapped into a single Error carrying the message the
 * backend produced, which is what the pages display.
 */

const BASE = '/api'

/**
 * Turns a failed response into an Error with a readable message.
 *
 * @param {Response} response the fetch response, already known to be not ok
 * @returns {Promise<Error>} the error to throw
 */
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

/**
 * Performs a request and parses the JSON answer.
 *
 * @param {string} path  path after /api, for example /students
 * @param {object} options fetch options, body already stringified by the caller
 * @returns {Promise<any>} the parsed body, or null for 204 answers
 */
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
  /**
   * GET request.
   *
   * @param {string} path path after /api
   * @returns {Promise<any>} the parsed body
   */
  get: (path) => request(path),

  /**
   * POST request.
   *
   * @param {string} path path after /api
   * @param {object} body payload to send
   * @returns {Promise<any>} the created resource
   */
  post: (path, body) => request(path, { method: 'POST', body: JSON.stringify(body) }),

  /**
   * PUT request.
   *
   * @param {string} path path after /api
   * @param {object} body payload to send
   * @returns {Promise<any>} the updated resource
   */
  put: (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body) }),

  /**
   * DELETE request.
   *
   * @param {string} path path after /api
   * @returns {Promise<null>} nothing, the backend answers 204
   */
  remove: (path) => request(path, { method: 'DELETE' })
}
