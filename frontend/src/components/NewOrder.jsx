import React, { useState } from "react";
import { CUSTOMER_ID, PRODUCT_ID } from "../sampleData.js";
import { createOrder, readData, updateOrderItems } from "../services/api.js";
import OrderCard from "./OrderCard.jsx";
import RequestPanel from "./RequestPanel.jsx";

export default function NewOrder({ channel, actions }) {
  const [order, setOrder] = useState(null);
  const [error, setError] = useState("");

  async function create() {
    setError("");

    try {
      setOrder(await readData(createOrder(CUSTOMER_ID, channel)));
    } catch (error) {
      setError(error.message);
    }
  }

  return (
    <>
      <button type="button" onClick={create}>
        Crear pedido
      </button>
      {error && <p role="alert">{error}</p>}
      {order && (
        <>
          <OrderCard key={order.id} initialOrder={order} actions={actions} />
          <RequestPanel
            key={`items-${order.id}`}
            requests={[
              {
                label: "Actualizar productos",
                run: () => updateOrderItems(order.id, [{ productId: PRODUCT_ID, quantity: 2 }]),
              },
            ]}
          />
        </>
      )}
    </>
  );
}
