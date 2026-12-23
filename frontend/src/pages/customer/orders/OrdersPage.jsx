import React from "react";
import OrderList from "../../../components/OrderList.jsx";

export default function OrdersPage() {
  return (
    <>
      <h1>Mis pedidos</h1>
      <OrderList basePath="/customer/orders" />
    </>
  );
}
