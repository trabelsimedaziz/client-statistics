// Dropdown list of the clients
export default function ClientSelector({ clients, clientId, onChange }) {
  return (
    <label className="field">
      Client
      <select value={clientId} onChange={(event) => onChange(event.target.value)}>
        <option value="" disabled>Choose a client</option>
        {clients.map((client) => (
          <option key={client.id} value={client.id}>{client.name}</option>
        ))}
      </select>
    </label>
  )
}
