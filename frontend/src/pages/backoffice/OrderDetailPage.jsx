import React from "react";
import { useParams } from "react-router";
import RequestPanel from "../../components/RequestPanel.jsx";
import {
  cancelOrder,
  confirmOrder,
  deliverOrder,
  dispatchOrder,
  getOrder,
  payOrder,
} from "../../services/api.js";

export default function BackofficeOrderDetailPage() {
  const { orderId } = useParams();
  const requests = [
    { label: "Consultar pedido", run: () => getOrder(orderId) },
    { label: "Confirmar pedido", run: () => confirmOrder(orderId) },
    { label: "Pagar pedido", run: () => payOrder(orderId) },
    { label: "Despachar pedido", run: () => dispatchOrder(orderId) },
    { label: "Entregar pedido", run: () => deliverOrder(orderId) },
    { label: "Cancelar pedido", run: () => cancelOrder(orderId) },
  ];

  return (
    <>
      <h1>Detalle del pedido</h1>
      <RequestPanel key={orderId} requests={requests} />
    </>
  );
}
