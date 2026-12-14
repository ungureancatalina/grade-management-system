import { useCallback, useEffect, useState } from 'react'

/**
 * Loads a list from the API and keeps the loading and error state next to it.
 *
 * Every list page in this application has the same three concerns, so they all
 * share this hook instead of repeating the same useEffect.
 *
 * @param {Function} loader function returning a promise of the list
 * @param {Array} deps values that should trigger a reload when they change
 * @returns {{items: Array, loading: boolean, error: string, reload: Function, setError: Function}}
 *   the list plus the state around it
 */
export function useAsyncList (loader, deps = []) {
  const [items, setItems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const reload = useCallback(async () => {
    setLoading(true)
    try {
      setItems(await loader())
      setError('')
    } catch (failure) {
      setError(failure.message)
    } finally {
      setLoading(false)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)

  useEffect(() => {
    reload()
  }, [reload])

  return { items, loading, error, reload, setError }
}
