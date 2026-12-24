import { useState } from 'react'
import { getClients } from '../api/clientStatisticsApi.js'
import useApi from '../api/useApi.js'
import ClientSelector from '../components/ClientSelector.jsx'
import ClientStatistics from '../components/ClientStatistics.jsx'
import Message from '../components/Message.jsx'

// Page 1: choose a client, then see the statistics of this client
export default function ClientStatisticsPage() {
  const { data: clients, error, retry } = useApi(getClients)
  const [clientId, setClientId] = useState('')

  if (error) return <Message type="error" text={error} onRetry={retry} />
  if (!clients) return <Message text="Loading clients…" />

  return (
    <>
      <h1>Client statistics</h1>
      <ClientSelector clients={clients} clientId={clientId} onChange={setClientId} />

      {/* "key" makes React start again with an empty component for each new client */}
      {clientId === ''
        ? <Message text="Choose a client to see the statistics." />
        : <ClientStatistics key={clientId} clientId={clientId} />}
    </>
  )
}
