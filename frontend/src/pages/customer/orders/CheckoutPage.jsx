import React from "react";
import CustomerOrders from "../../../components/CustomerOrders.jsx";
import OrderCard from "../../../components/OrderCard.jsx";
import { CUSTOMER_ACTIONS } from "../../../components/orderLabels.js";

export default function CheckoutPage() {
  return (
    <>
      <h1>Pago</h1>
      <CustomerOrders>
        {(orders) => {
          const pending = orders.filter((order) => order.status === "PENDING_PAYMENT");
          return pending.length === 0 ? (
            <p>No hay pedidos pendientes de pago</p>
          ) : (
            pending.map((order) => (
              <OrderCard key={order.id} initialOrder={order} actions={CUSTOMER_ACTIONS} />
            ))
          );
        }}
      </CustomerOrders>
    </>
  );
}
