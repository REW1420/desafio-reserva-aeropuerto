import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";

// Layout contenedor
import AdminLayout from "../pages/admin/AdminLayout";

// Páginas de CRUD que ya tenías
import PaisesPage from "../pages/admin/PaisesPage";
import CiudadesPage from "../pages/admin/CiudadesPage";
import AeropuertosPage from "../pages/admin/AeropuertosPage";
import AerolineasPage from "../pages/admin/AerolineasPage";
import AvionesPage from "../pages/admin/AvionesPage";
import RutasPage from "../pages/admin/RutasPage";
import AdminFlights from "../pages/admin/AdminFlights";
import UsuariosPage from "../pages/admin/UsuariosPage";
import AdminReservations from "../pages/admin/AdminReservations";

// Home del admin (puedes personalizarlo)
function AdminHome() {
  return <div>Bienvenido al panel de administración</div>;
}

export default function AdminRoutes() {
  return (
    <Routes>
      <Route path="/" element={<AdminLayout />}>
        <Route index element={<AdminHome />} />

        {/* Catálogo */}
        <Route path="paises" element={<PaisesPage />} />
        <Route path="ciudades" element={<CiudadesPage />} />
        <Route path="aeropuertos" element={<AeropuertosPage />} />

        {/* Operación */}
        <Route path="aerolineas" element={<AerolineasPage />} />
        <Route path="aviones" element={<AvionesPage />} />
        <Route path="rutas" element={<RutasPage />} />
        <Route path="vuelos" element={<AdminFlights />} />

        {/* Personas */}
        <Route path="usuarios" element={<UsuariosPage />} />
        <Route path="reservas" element={<AdminReservations />} />

        {/* fallback */}
        <Route path="*" element={<Navigate to="/admin" replace />} />
      </Route>
    </Routes>
  );
}
