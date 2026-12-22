import React, { useState } from "react";

export default function App() {
  const [id, setId] = useState("42");
  const [customer, setCustomer] = useState(null);
  const [error, setError] = useState("");

  async function findCustomer(event) {
    event.preventDefault();
    setCustomer(null);
    setError("");

    try {
      const response = await fetch(
        `http://localhost:8080/api/customers/${encodeURIComponent(id)}`
      );
      if (!response.ok) throw new Error(`Error HTTP ${response.status}`);
      setCustomer(await response.json());
    } catch (error) {
      setError(error.message);
    }
  }

  return (
    <main>
      <h1>Consultar cliente</h1>
      <form onSubmit={findCustomer}>
        <label htmlFor="customer-id">ID del cliente</label>
        <input
          id="customer-id"
          value={id}
          onChange={(event) => setId(event.target.value)}
        />
        <button type="submit">Buscar</button>
      </form>
      {error && <p role="alert">{error}</p>}
      {customer && (
        <p>
          {customer.id}: {customer.name}
        </p>
      )}
    </main>
  );
}
