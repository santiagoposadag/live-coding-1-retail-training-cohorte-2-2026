import React from "react";
import RequestPanel from "../../components/RequestPanel.jsx";
import { CUSTOMER_ID, ORDER_ID, PRODUCT_ID } from "../../sampleData.js";
import {
  confirmOrder,
  createOrder,
  deliverOrder,
  getCustomer,
  getProducts,
  payOrder,
  updateOrderItems,
} from "../../services/api.js";

const requests = [
  { label: "Consultar cliente", run: () => getCustomer(CUSTOMER_ID) },
  { label: "Consultar productos", run: () => getProducts() },
  { label: "Crear pedido", run: () => createOrder(CUSTOMER_ID, "STORE") },
  {
    label: "Actualizar productos",
    run: () => updateOrderItems(ORDER_ID, [{ productId: PRODUCT_ID, quantity: 2 }]),
  },
  { label: "Confirmar pedido", run: () => confirmOrder(ORDER_ID) },
  { label: "Pagar pedido", run: () => payOrder(ORDER_ID) },
  { label: "Entregar pedido", run: () => deliverOrder(ORDER_ID) },
];

export default function RegisterPage() {
  return (
    <>
      <h1>Caja</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
