import React from "react";
import RequestPanel from "../../components/RequestPanel.jsx";
import { CUSTOMER_ID, ORDER_ID, PRODUCT_ID } from "../../sampleData.js";
import { confirmOrder, createOrder, updateOrderItems } from "../../services/api.js";

const requests = [
  { label: "Crear pedido", run: () => createOrder(CUSTOMER_ID, "WEB") },
  {
    label: "Actualizar productos",
    run: () => updateOrderItems(ORDER_ID, [{ productId: PRODUCT_ID, quantity: 2 }]),
  },
  { label: "Confirmar pedido", run: () => confirmOrder(ORDER_ID) },
];

export default function CartPage() {
  return (
    <>
      <h1>Carrito</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
