import { useState } from 'react'
import { formatAmount, STATUS_LABELS } from '../format.js'

// Table of the invoices, with a filter on the status
export default function InvoiceTable({ invoices }) {
  const [status, setStatus] = useState('ALL')

  const visibleInvoices = invoices.filter(
    (invoice) => status === 'ALL' || invoice.status === status,
  )

  return (
    <section>
      <h2>Invoices</h2>

      <label className="field">
        Status
        <select value={status} onChange={(event) => setStatus(event.target.value)}>
          <option value="ALL">All</option>
          <option value="PAID">{STATUS_LABELS.PAID}</option>
          <option value="PARTIALLY_PAID">{STATUS_LABELS.PARTIALLY_PAID}</option>
          <option value="UNPAID">{STATUS_LABELS.UNPAID}</option>
        </select>
      </label>

      {visibleInvoices.length === 0 ? (
        <p className="hint">No invoice with this status.</p>
      ) : (
        <div className="table-box">
          <table>
            <thead>
              <tr>
                <th>Number</th>
                <th>Date</th>
                <th className="number">Total</th>
                <th className="number">Paid</th>
                <th className="number">Remaining</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {visibleInvoices.map((invoice) => (
                <tr key={invoice.invoiceId}>
                  <td>{invoice.number}</td>
                  <td>{invoice.issuedOn}</td>
                  <td className="number">{formatAmount(invoice.total, invoice.currency)}</td>
                  <td className="number">{formatAmount(invoice.paid, invoice.currency)}</td>
                  <td className="number">{formatAmount(invoice.remaining, invoice.currency)}</td>
                  <td>
                    <span className={`badge ${invoice.status}`}>{STATUS_LABELS[invoice.status]}</span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
