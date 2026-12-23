import React from "react";
import { useParams } from "react-router";
import OrderDetail from "../../../components/OrderDetail.jsx";
import { CUSTOMER_ACTIONS } from "../../../components/orderLabels.js";

export default function OrderDetailPage() {
  const { orderId } = useParams();

  return (
    <>
      <h1>Detalle del pedido</h1>
      <OrderDetail key={orderId} orderId={orderId} actions={CUSTOMER_ACTIONS} />
    </>
  );
}
