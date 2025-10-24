// src/pages/admin/AdminDashboard.jsx
import React from "react";
import { Link } from "react-router-dom";

export default function AdminDashboard() {
  return (
    <div>
      <h1 style={{ marginTop: 0 }}>Dashboard</h1>

      {/* Tarjetas rápidas */}
      <div style={{ display: "grid", gridTemplateColumns: "repeat(3, 1fr)", gap: 12, marginBottom: 16 }}>
        <div style={{ border: "1px solid #eee", borderRadius: 8, padding: 16 }}>
          <div style={{ fontSize: 12, color: "#666" }}>Vuelos activos</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>—</div>
        </div>
        <div style={{ border: "1px solid #eee", borderRadius: 8, padding: 16 }}>
          <div style={{ fontSize: 12, color: "#666" }}>Reservas hoy</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>—</div>
        </div>
        <div style={{ border: "1px solid #eee", borderRadius: 8, padding: 16 }}>
          <div style={{ fontSize: 12, color: "#666" }}>Usuarios activos</div>
          <div style={{ fontSize: 28, fontWeight: 700 }}>—</div>
        </div>
      </div>

      {/* Accesos rápidos */}
      <h3>Accesos rápidos</h3>
      <ul>
        <li><Link to="/admin/aerolineas">Gestionar Aerolíneas</Link></li>
        <li><Link to="/admin/usuarios">Gestionar Usuarios</Link></li>
        {/* Agrega aquí más accesos: aeropuertos, rutas, aviones, vuelos */}
      </ul>
    </div>
  );
}
