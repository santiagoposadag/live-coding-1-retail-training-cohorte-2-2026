import React from "react";
import NewOrder from "../../../components/NewOrder.jsx";
import { CUSTOMER_ACTIONS } from "../../../components/orderLabels.js";

export default function CartPage() {
  return (
    <>
      <h1>Carrito</h1>
      <NewOrder channel="WEB" actions={CUSTOMER_ACTIONS} />
    </>
  );
}
