import React from "react";
import RequestPanel from "../../components/RequestPanel.jsx";
import { ORDER_ID } from "../../sampleData.js";
import { payOrder } from "../../services/api.js";

const requests = [
  { label: "Pagar pedido", run: () => payOrder(ORDER_ID) },
];

export default function CheckoutPage() {
  return (
    <>
      <h1>Pago</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
