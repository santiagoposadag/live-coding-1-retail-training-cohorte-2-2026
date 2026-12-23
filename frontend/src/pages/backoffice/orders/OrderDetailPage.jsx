import React from "react";
import { useParams } from "react-router";
import OrderDetail from "../../../components/OrderDetail.jsx";

export default function BackofficeOrderDetailPage() {
  const { orderId } = useParams();

  return (
    <>
      <h1>Detalle del pedido</h1>
      <OrderDetail key={orderId} orderId={orderId} />
    </>
  );
}
