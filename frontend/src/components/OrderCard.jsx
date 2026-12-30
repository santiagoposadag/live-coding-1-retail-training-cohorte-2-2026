import React, { useState } from "react";
import {
  cancelOrder,
  confirmOrder,
  deliverOrder,
  dispatchOrder,
  getOrder,
  payOrder,
  readData,
} from "../services/api.js";
import { CHANNEL_LABELS, STATUS_LABELS } from "./orderLabels.js";

const ACTIONS = {
  confirm: { label: "Confirmar pedido", run: confirmOrder },
  pay: { label: "Pagar pedido", run: payOrder },
  dispatch: { label: "Despachar pedido", run: dispatchOrder },
  deliver: { label: "Entregar pedido", run: deliverOrder },
  cancel: { label: "Cancelar pedido", run: cancelOrder },
};

export default function OrderCard({ initialOrder, actions = Object.keys(ACTIONS) }) {
  const [order, setOrder] = useState(initialOrder);
  const [error, setError] = useState("");

  async function apply(action) {
    setError("");

    try {
      setOrder(await readData(ACTIONS[action].run(order.id)));
    } catch (error) {
      setError(error.message);
      // The order may have changed elsewhere, so show its current state.
      readData(getOrder(order.id)).then(setOrder).catch(() => {});
    }
  }

  return (
    <section>
      <h2>Pedido {order.id}</h2>
      <p>Canal: {CHANNEL_LABELS[order.channel]}</p>
      <p>Estado: {STATUS_LABELS[order.status]}</p>
      {order.allowedActions
        .filter((action) => actions.includes(action))
        .map((action) => (
          <button key={action} type="button" onClick={() => apply(action)}>
            {ACTIONS[action].label}
          </button>
        ))}
      {error && <p role="alert">{error}</p>}
    </section>
  );
}
