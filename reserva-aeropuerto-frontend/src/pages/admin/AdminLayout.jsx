import React from "react";
import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";
import "../../styles/admin.css"; // estilos del admin

export default function AdminLayout() {
  const { email, logout } = useAuth();
  const nav = useNavigate();

  const linkStyle = ({ isActive }) => ({
    display: "block",
    padding: "10px 12px",
    borderRadius: 10,
    textDecoration: "none",
    color: isActive ? "#111827" : "#e5e7eb",
    background: isActive ? "#93c5fd" : "transparent",
    fontWeight: 600,
  });

  async function handleLogout() {
    logout();
    nav("/login", { replace: true });
  }

  return (
    <div style={{ display: "grid", gridTemplateColumns: "260px 1fr", minHeight: "100vh" }}>
      {/* Sidebar */}
      <aside
        style={{
          background: "#0b1220",
          borderRight: "1px solid #1f2937",
          padding: 16,
          display: "flex",
          flexDirection: "column",
          gap: 10,
        }}
      >
        <div style={{ marginBottom: 12 }}>
          <div style={{ color: "#93c5fd", fontSize: 12, letterSpacing: 1, marginBottom: 6 }}>
            ADMIN
          </div>
          <div style={{ color: "#e5e7eb", fontWeight: 700 }}>Panel de administración</div>
          <div style={{ color: "#9ca3af", fontSize: 12, marginTop: 4 }}>{email}</div>
        </div>

        <div style={{ color: "#9ca3af", fontSize: 12, letterSpacing: 1, marginTop: 6 }}>
          CATÁLOGO
        </div>
        <NavLink to="/admin/paises" style={linkStyle}>Países</NavLink>
        <NavLink to="/admin/ciudades" style={linkStyle}>Ciudades</NavLink>
        <NavLink to="/admin/aeropuertos" style={linkStyle}>Aeropuertos</NavLink>

        <div style={{ color: "#9ca3af", fontSize: 12, letterSpacing: 1, marginTop: 12 }}>
          OPERACIÓN
        </div>
        <NavLink to="/admin/aerolineas" style={linkStyle}>Aerolíneas</NavLink>
        <NavLink to="/admin/aviones" style={linkStyle}>Aviones</NavLink>
        <NavLink to="/admin/rutas" style={linkStyle}>Rutas</NavLink>
        <NavLink to="/admin/vuelos" style={linkStyle}>Vuelos</NavLink>

        <div style={{ color: "#9ca3af", fontSize: 12, letterSpacing: 1, marginTop: 12 }}>
          PERSONAS
        </div>
        <NavLink to="/admin/usuarios" style={linkStyle}>Usuarios</NavLink>
        <NavLink to="/admin/reservas" style={linkStyle}>Reservas</NavLink>

        {/* empujar botón al fondo */}
        <div style={{ flex: 1 }} />

        <button
          onClick={handleLogout}
          style={{
            marginTop: 12,
            width: "100%",
            border: 0,
            borderRadius: 10,
            padding: "10px 12px",
            background: "#ef4444",
            color: "white",
            fontWeight: 700,
            cursor: "pointer",
          }}
        >
          Cerrar sesión
        </button>
      </aside>

      {/* Contenido */}
      <main style={{ background: "#0f172a", color: "#e5e7eb", minHeight: "100vh" }}>
        <div style={{ padding: 18, borderBottom: "1px solid #1f2937" }}>
          <h1 style={{ margin: 0, fontSize: 20 }}>Administración</h1>
        </div>
        <div style={{ padding: 18 }}>
          <Outlet />
        </div>
      </main>
    </div>
  );
}
