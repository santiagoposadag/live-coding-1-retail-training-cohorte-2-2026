import React, { useEffect, useState } from "react";
import { CUSTOMER_ID } from "../sampleData.js";
import { getOrdersByCustomer, readData } from "../services/api.js";

// Loads the customer's orders and lets each page decide how to show them.
export default function CustomerOrders({ children }) {
  const [orders, setOrders] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    readData(getOrdersByCustomer(CUSTOMER_ID))
      .then(setOrders)
      .catch((error) => setError(error.message));
  }, []);

  if (error) {
    return <p role="alert">{error}</p>;
  }
  return orders ? children(orders) : <p>Cargando...</p>;
}
