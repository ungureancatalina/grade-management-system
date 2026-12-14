import { useCallback, useEffect, useState } from 'react'

// Loads a list from the API and keeps the loading and error state next to it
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
