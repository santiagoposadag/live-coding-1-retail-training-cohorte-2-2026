import React from "react";
import { NavLink, Outlet } from "react-router";

export default function Layout() {
  return (
    <>
      <nav>
        <h2>Cliente final</h2>
        <ul>
          <li>
            <NavLink to="/customer/catalog">Catálogo</NavLink>
          </li>
          <li>
            <NavLink to="/customer/cart">Carrito</NavLink>
          </li>
          <li>
            <NavLink to="/customer/checkout">Pago</NavLink>
          </li>
          <li>
            <NavLink to="/customer/orders">Mis pedidos</NavLink>
          </li>
        </ul>
        <h2>Back office</h2>
        <ul>
          <li>
            <NavLink to="/backoffice/register">Caja</NavLink>
          </li>
          <li>
            <NavLink to="/backoffice/orders">Pedidos</NavLink>
          </li>
          <li>
            <NavLink to="/backoffice/customers">Clientes</NavLink>
          </li>
          <li>
            <NavLink to="/backoffice/products">Productos e inventario</NavLink>
          </li>
        </ul>
      </nav>
      <main>
        <Outlet />
      </main>
    </>
  );
}
