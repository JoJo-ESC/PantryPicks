import { useEffect, useState } from 'react'
import { fetchHealth } from './api/health'

type BackendState =
  | { kind: 'loading' }
  | { kind: 'up'; status: string }
  | { kind: 'down'; message: string }

function App() {
  const [backend, setBackend] = useState<BackendState>({ kind: 'loading' })

  useEffect(() => {
    fetchHealth()
      .then((health) => setBackend({ kind: 'up', status: health.status }))
      .catch((error: unknown) =>
        setBackend({
          kind: 'down',
          message: error instanceof Error ? error.message : String(error),
        }),
      )
  }, [])

  return (
    <main>
      <h1>PantryPicks</h1>
      <p>
        Backend:{' '}
        {backend.kind === 'loading' && 'checking…'}
        {backend.kind === 'up' && backend.status}
        {backend.kind === 'down' && `unreachable (${backend.message})`}
      </p>
    </main>
  )
}

export default App
