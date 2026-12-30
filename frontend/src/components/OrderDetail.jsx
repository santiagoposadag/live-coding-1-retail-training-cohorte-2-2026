import React, { useEffect, useState } from "react";
import { getOrder, readData } from "../services/api.js";
import OrderCard from "./OrderCard.jsx";

export default function OrderDetail({ orderId, actions }) {
  const [order, setOrder] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    readData(getOrder(orderId))
      .then(setOrder)
      .catch((error) => setError(error.message));
  }, [orderId]);

  if (error) {
    return <p role="alert">{error}</p>;
  }
  return order ? <OrderCard initialOrder={order} actions={actions} /> : <p>Cargando...</p>;
}
