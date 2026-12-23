import React from "react";
import RequestPanel from "../../../components/RequestPanel.jsx";
import { CUSTOMER_ID } from "../../../sampleData.js";
import { createCustomer, getCustomer, getCustomerPoints } from "../../../services/api.js";

const requests = [
  { label: "Consultar cliente", run: () => getCustomer(CUSTOMER_ID) },
  { label: "Crear cliente", run: () => createCustomer({ id: "100", name: "Grace Hopper" }) },
  { label: "Consultar puntos", run: () => getCustomerPoints(CUSTOMER_ID) },
];

export default function CustomersPage() {
  return (
    <>
      <h1>Clientes</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
