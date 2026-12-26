import { useEffect, useState } from 'react'

// `status` is the HTTP status of a failed request (404, 500...), or null.
// Loads data when the page opens and again when retry() is called.
// load(signal) must return a promise; the request is cancelled on unmount.
// Results of a cancelled request are ignored, so a slow old response can
// never overwrite a newer one.
export function useFetch(load, deps = []) {
  const [state, setState] = useState({ loading: true, data: null, error: null, status: null })
  const [attempt, setAttempt] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    setState((current) => ({ ...current, loading: true, error: null }))

    load(controller.signal)
      .then((data) => {
        if (!controller.signal.aborted) setState({ loading: false, data, error: null, status: null })
      })
      .catch((error) => {
        if (!controller.signal.aborted && error.name !== 'AbortError') {
          setState({ loading: false, data: null, error: error.message, status: error.status ?? null })
        }
      })

    return () => controller.abort()
    // Only `attempt` and `deps` (e.g. a filter) restart the request; `load` is a new closure every render.
  }, [attempt, ...deps]) // eslint-disable-line react-hooks/exhaustive-deps

  return { ...state, retry: () => setAttempt((n) => n + 1) }
}
