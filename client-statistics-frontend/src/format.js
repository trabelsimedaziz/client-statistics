// Displays an amount with its currency: "TND 3,500.000" (3 decimals) or "EUR 260.00" (2 decimals)
export function formatAmount(amount, currency) {
  return amount.toLocaleString('en-US', { style: 'currency', currency, currencyDisplay: 'code' })
}

// Text displayed for each status sent by the backend
export const STATUS_LABELS = {
  PAID: 'Paid',
  PARTIALLY_PAID: 'Partially paid',
  UNPAID: 'Unpaid',
}
