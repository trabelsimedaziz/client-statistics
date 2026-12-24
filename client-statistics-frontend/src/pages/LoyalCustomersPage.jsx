import { getLoyalCustomers } from '../api/clientStatisticsApi.js'
import useApi from '../api/useApi.js'
import LoyalCustomersTable from '../components/LoyalCustomersTable.jsx'
import Message from '../components/Message.jsx'

// Page 2: ranking of the most loyal customers
export default function LoyalCustomersPage() {
  const { data: customers, error, retry } = useApi(getLoyalCustomers)

  if (error) return <Message type="error" text={error} onRetry={retry} />
  if (!customers) return <Message text="Loading the ranking…" />

  return (
    <>
      <h1>Most loyal customers</h1>
      <p className="hint">Ranked by number of invoices. If tied, the most recent purchase comes first.</p>
      {customers.length === 0
        ? <Message text="No client has an invoice yet." />
        : <LoyalCustomersTable customers={customers} />}
    </>
  )
}
