import React from "react";
import OrderList from "../../../components/OrderList.jsx";

export default function BackofficeOrdersPage() {
  return (
    <>
      <h1>Pedidos</h1>
      <OrderList basePath="/backoffice/orders" />
    </>
  );
}
