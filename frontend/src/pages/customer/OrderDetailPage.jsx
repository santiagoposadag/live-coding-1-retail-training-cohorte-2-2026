import React from "react";
import { useParams } from "react-router";
import RequestPanel from "../../components/RequestPanel.jsx";
import { cancelOrder, getOrder } from "../../services/api.js";

export default function OrderDetailPage() {
  const { orderId } = useParams();
  const requests = [
    { label: "Consultar pedido", run: () => getOrder(orderId) },
    { label: "Cancelar pedido", run: () => cancelOrder(orderId) },
  ];

  return (
    <>
      <h1>Detalle del pedido</h1>
      <RequestPanel key={orderId} requests={requests} />
    </>
  );
}
