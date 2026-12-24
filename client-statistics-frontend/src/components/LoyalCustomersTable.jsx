// Table of the loyalty ranking
export default function LoyalCustomersTable({ customers }) {
  return (
    <div className="table-box">
      <table>
        <thead>
          <tr>
            <th className="number">Rank</th>
            <th>Client</th>
            <th className="number">Invoices</th>
            <th>Last purchase</th>
          </tr>
        </thead>
        <tbody>
          {customers.map((customer) => (
            <tr key={customer.clientId}>
              <td className="number">{customer.rank}</td>
              <td>{customer.clientName}</td>
              <td className="number">{customer.invoiceCount}</td>
              <td>{customer.lastPurchase}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
