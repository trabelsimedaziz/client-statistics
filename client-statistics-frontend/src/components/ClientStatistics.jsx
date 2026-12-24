import { getInvoices, getSummary, getTopProducts } from '../api/clientStatisticsApi.js'
import useApi from '../api/useApi.js'
import InvoiceTable from './InvoiceTable.jsx'
import Message from './Message.jsx'
import SummaryCards from './SummaryCards.jsx'
import TopProducts from './TopProducts.jsx'

// Loads the three results of one client together, then gives them to the other components
export default function ClientStatistics({ clientId }) {
  const { data, error, retry } = useApi(() =>
    Promise.all([getSummary(clientId), getInvoices(clientId), getTopProducts(clientId)]),
  )

  if (error) return <Message type="error" text={error} onRetry={retry} />
  if (!data) return <Message text="Loading statistics…" />

  const [summary, invoices, products] = data

  if (invoices.length === 0) {
    return <Message text={`${summary.clientName} has no invoices yet, so there are no statistics to show.`} />
  }

  return (
    <>
      <SummaryCards summary={summary} />
      <InvoiceTable invoices={invoices} />
      <TopProducts products={products} />
    </>
  )
}
