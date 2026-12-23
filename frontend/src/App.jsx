import React from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import Layout from "./components/Layout.jsx";
import NotFoundPage from "./pages/NotFoundPage.jsx";
import CartPage from "./pages/customer/orders/CartPage.jsx";
import CatalogPage from "./pages/customer/products/CatalogPage.jsx";
import CheckoutPage from "./pages/customer/orders/CheckoutPage.jsx";
import OrderDetailPage from "./pages/customer/orders/OrderDetailPage.jsx";
import OrdersPage from "./pages/customer/orders/OrdersPage.jsx";
import BackofficeOrderDetailPage from "./pages/backoffice/orders/OrderDetailPage.jsx";
import BackofficeOrdersPage from "./pages/backoffice/orders/OrdersPage.jsx";
import CustomersPage from "./pages/backoffice/customers/CustomersPage.jsx";
import ProductsPage from "./pages/backoffice/products/ProductsPage.jsx";
import RegisterPage from "./pages/backoffice/orders/RegisterPage.jsx";

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<Navigate to="/customer/catalog" replace />} />
          <Route path="customer/catalog" element={<CatalogPage />} />
          <Route path="customer/cart" element={<CartPage />} />
          <Route path="customer/checkout" element={<CheckoutPage />} />
          <Route path="customer/orders" element={<OrdersPage />} />
          <Route path="customer/orders/:orderId" element={<OrderDetailPage />} />
          <Route path="backoffice/register" element={<RegisterPage />} />
          <Route path="backoffice/orders" element={<BackofficeOrdersPage />} />
          <Route path="backoffice/orders/:orderId" element={<BackofficeOrderDetailPage />} />
          <Route path="backoffice/customers" element={<CustomersPage />} />
          <Route path="backoffice/products" element={<ProductsPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
