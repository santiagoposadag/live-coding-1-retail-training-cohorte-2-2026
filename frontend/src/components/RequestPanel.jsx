import React, { useState } from "react";

export default function RequestPanel({ requests }) {
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");

  async function send(run) {
    setResult(null);
    setError("");

    try {
      setResult(await run());
    } catch (error) {
      setError(error.message);
    }
  }

  return (
    <section>
      {requests.map(({ label, run }) => (
        <button key={label} type="button" onClick={() => send(run)}>
          {label}
        </button>
      ))}
      {error && <p role="alert">Error de red: {error}</p>}
      {result && (
        <div role="status">
          <p>
            {result.method} {result.path} - Estado {result.status}
          </p>
          <pre>{result.body || "(sin cuerpo)"}</pre>
        </div>
      )}
    </section>
  );
}
