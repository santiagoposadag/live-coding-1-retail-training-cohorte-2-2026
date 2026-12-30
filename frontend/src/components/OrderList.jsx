import React from "react";
import { Link } from "react-router";
import CustomerOrders from "./CustomerOrders.jsx";
import { CHANNEL_LABELS, STATUS_LABELS } from "./orderLabels.js";

export default function OrderList({ basePath }) {
  return (
    <CustomerOrders>
      {(orders) =>
        orders.length === 0 ? (
          <p>No hay pedidos</p>
        ) : (
          <ul>
            {orders.map((order) => (
              <li key={order.id}>
                <Link to={`${basePath}/${order.id}`}>Ver pedido {order.id}</Link> -{" "}
                {CHANNEL_LABELS[order.channel]} - {STATUS_LABELS[order.status]}
              </li>
            ))}
          </ul>
        )
      }
    </CustomerOrders>
  );
}
