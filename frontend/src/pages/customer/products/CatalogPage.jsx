import React from "react";
import RequestPanel from "../../../components/RequestPanel.jsx";
import { getProducts } from "../../../services/api.js";

const requests = [
  { label: "Consultar productos", run: () => getProducts() },
];

export default function CatalogPage() {
  return (
    <>
      <h1>Catálogo</h1>
      <RequestPanel requests={requests} />
    </>
  );
}
