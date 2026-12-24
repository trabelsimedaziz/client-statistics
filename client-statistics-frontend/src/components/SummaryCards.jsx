import { formatAmount } from '../format.js'

// Amounts of the client (one card per currency) and number of invoices per status
export default function SummaryCards({ summary }) {
  return (
    <section>
      <h2>Summary</h2>

      {/* The backend sends one total per currency: TND and EUR are never added together */}
      <div className="cards">
        {summary.amounts.map((amount) => (
          <div className="card" key={amount.currency}>
            <h3>{amount.currency}</h3>
            <dl>
              <dt>Revenue</dt>
              <dd>{formatAmount(amount.revenue, amount.currency)}</dd>
              <dt>Paid</dt>
              <dd>{formatAmount(amount.paid, amount.currency)}</dd>
              <dt>Outstanding</dt>
              <dd>{formatAmount(amount.outstanding, amount.currency)}</dd>
            </dl>
          </div>
        ))}

        <div className="card">
          <h3>Invoices</h3>
          <dl>
            <dt>Paid</dt>
            <dd>{summary.paidInvoices}</dd>
            <dt>Partially paid</dt>
            <dd>{summary.partiallyPaidInvoices}</dd>
            <dt>Unpaid</dt>
            <dd>{summary.unpaidInvoices}</dd>
          </dl>
        </div>
      </div>
    </section>
  )
}
