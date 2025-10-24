// src/pages/user/UserLayout.jsx
import React from "react";
import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";
import "../../styles/user.css"; // CSS exclusivo del panel de usuario

export default function UserLayout() {
  const { email, logout } = useAuth();

  return (
    <div className="user-shell">
      {/* Sidebar fijo (se mantiene entre rutas) */}
      <aside className="user-sidebar">
        <div className="user-brand">Panel de Usuario</div>

        <nav className="user-nav">
          {/* RUTAS RELATIVAS (sin slash inicial) */}
          <NavLink end to="" className="user-link">Inicio</NavLink>
          <NavLink to="vuelos" className="user-link">Vuelos</NavLink>
          <NavLink to="reservas" className="user-link">Mis reservas</NavLink>

          <div className="user-sep" />
          <button className="user-logout" onClick={logout}>
            Cerrar sesión
          </button>
        </nav>
      </aside>

      {/* Área de contenido (se reemplaza con Outlet, el sidebar no se desmonta) */}
      <main className="user-main">
        <header className="user-topbar">
          <div />
          <div className="user-who">{email}</div>
        </header>

        <section className="user-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
}
