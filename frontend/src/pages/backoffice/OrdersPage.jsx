import React from "react";
import { Link } from "react-router";
import RequestPanel from "../../components/RequestPanel.jsx";
import { CUSTOMER_ID, ORDER_ID } from "../../sampleData.js";
import { getOrdersByCustomer } from "../../services/api.js";

const requests = [
  { label: "Consultar pedidos", run: () => getOrdersByCustomer(CUSTOMER_ID) },
];

export default function BackofficeOrdersPage() {
  return (
    <>
      <h1>Pedidos</h1>
      <RequestPanel requests={requests} />
      <Link to={`/backoffice/orders/${ORDER_ID}`}>Ver pedido {ORDER_ID}</Link>
    </>
  );
}
