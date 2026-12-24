// All the calls to the backend are in this file.

const BASE_URL = 'http://localhost:8096/api/statistics/clients'

// Sends a GET request and returns the JSON, or throws an error with a clear message
async function getJson(path) {
  let response
  try {
    response = await fetch(BASE_URL + path)
  } catch {
    // fetch fails when there is no answer at all, for example when the backend is stopped
    throw new Error('The backend is not responding. Start ClientStatisticsApplication (port 8096), then try again.')
  }

  if (!response.ok) {
    // 400 or 404: the backend explains the problem in the "message" field
    const error = await response.json().catch(() => ({}))
    throw new Error(error.message ?? `The backend returned error ${response.status}.`)
  }
  return response.json()
}

export function getClients() {
  return getJson('')
}

export function getSummary(clientId) {
  return getJson(`/${clientId}/summary`)
}

export function getInvoices(clientId) {
  return getJson(`/${clientId}/invoices`)
}

export function getTopProducts(clientId) {
  return getJson(`/${clientId}/top-products`)
}

export function getLoyalCustomers() {
  return getJson('/loyal')
}
