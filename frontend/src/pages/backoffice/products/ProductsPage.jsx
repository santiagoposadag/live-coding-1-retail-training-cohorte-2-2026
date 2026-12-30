import React from "react";
import RequestPanel from "../../../components/RequestPanel.jsx";
import { PRODUCT_ID } from "../../../sampleData.js";
import { createProduct, getProducts, updateInventory } from "../../../services/api.js";

const requests = [
  { label: "Consultar productos", run: () => getProducts() },
  {
    label: "Crear producto",
    run: () => createProduct({ name: "Keyboard", price: 120000, onHand: 10 }),
  },
  { label: "Actualizar inventario", run: () => updateInventory(PRODUCT_ID, 15) },
];

export default function ProductsPage() {
  return (
    <>
      <h1>Productos e inventario</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
