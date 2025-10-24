// src/App.jsx (SOLO la sección de <Routes> donde va /user)
import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "./auth/AuthContext";
import ProtectedRoute from "./auth/ProtectedRoute";

// LOGIN/REGISTRO
import Login from "./pages/Login";
import Register from "./pages/Register";

// ADMIN
import AdminLayout from "./pages/admin/AdminLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";
import AerolineasPage from "./pages/admin/AerolineasPage";
import AeropuertosPage from "./pages/admin/AeropuertosPage";
import AvionesPage from "./pages/admin/AvionesPage";
import RutasPage from "./pages/admin/RutasPage";
import AdminFlights from "./pages/admin/AdminFlights";
import UsuariosPage from "./pages/admin/UsuariosPage";
import AdminReservations from "./pages/admin/AdminReservations";
import PaisesPage from "./pages/admin/PaisesPage";
import CiudadesPage from "./pages/admin/CiudadesPage";

// USUARIO
import UserLayout from "./pages/user/UserLayout";
import Flights from "./pages/user/Flights";
import MyReservations from "./pages/user/MyReservations";

// Puedes tener tu navbar global fuera si quieres, pero no es requerido para esto.
export default function App() {
  const { token, isAdmin } = useAuth();

  return (
    <Routes>
      {/* Auth */}
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Admin (anidado) */}
      <Route
        path="/admin"
        element={
          <ProtectedRoute requireAdmin>
            <AdminLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<AdminDashboard />} />
        <Route path="paises" element={<PaisesPage />} />
        <Route path="ciudades" element={<CiudadesPage />} />
        <Route path="aeropuertos" element={<AeropuertosPage />} />
        <Route path="aerolineas" element={<AerolineasPage />} />
        <Route path="aviones" element={<AvionesPage />} />
        <Route path="rutas" element={<RutasPage />} />
        <Route path="vuelos" element={<AdminFlights />} />
        <Route path="usuarios" element={<UsuariosPage />} />
        <Route path="reservas" element={<AdminReservations />} />
      </Route>

      {/* Usuario (anidado) */}
      <Route
        path="/user"
        element={
          <ProtectedRoute>
            <UserLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<div>Bienvenido 👋 — selecciona una opción del menú.</div>} />
        <Route path="vuelos" element={<Flights />} />
        <Route path="reservas" element={<MyReservations />} />
      </Route>

      {/* Redirecciones por defecto */}
      <Route
        path="/"
        element={
          token
            ? (isAdmin ? <Navigate to="/admin" replace /> : <Navigate to="/user" replace />)
            : <Navigate to="/login" replace />
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
