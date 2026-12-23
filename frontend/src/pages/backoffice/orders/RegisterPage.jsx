import React from "react";
import NewOrder from "../../../components/NewOrder.jsx";
import RequestPanel from "../../../components/RequestPanel.jsx";
import { CUSTOMER_ID } from "../../../sampleData.js";
import { getCustomer, getProducts } from "../../../services/api.js";

const requests = [
  { label: "Consultar cliente", run: () => getCustomer(CUSTOMER_ID) },
  { label: "Consultar productos", run: () => getProducts() },
];

export default function RegisterPage() {
  return (
    <>
      <h1>Caja</h1>
      <RequestPanel requests={requests} />
      <NewOrder channel="STORE" />
    </>
  );
}
