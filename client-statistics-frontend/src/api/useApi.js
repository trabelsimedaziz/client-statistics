import { useEffect, useState } from 'react'

// Custom hook: calls the backend when a component appears on the screen.
// data  = the answer (null while loading)
// error = the error message (null if there is no error)
// retry = function that sends the request again
export default function useApi(callApi) {
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [attempt, setAttempt] = useState(1)

  useEffect(() => {
    let ignore = false // becomes true if the component disappears before the answer arrives

    callApi()
      .then((result) => { if (!ignore) setData(result) })
      .catch((e) => { if (!ignore) setError(e.message) })

    return () => { ignore = true }
  }, [attempt]) // runs at the start, then each time "attempt" changes

  function retry() {
    setError(null)
    setAttempt(attempt + 1)
  }

  return { data, error, retry }
}
