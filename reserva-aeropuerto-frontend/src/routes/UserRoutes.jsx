import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";

function UserHome() {
  return <div style={{padding:16}}>Bienvenido 👋 — área de usuario</div>;
}

export default function UserRoutes() {
  return (
    <Routes>
      <Route path="/" element={<UserHome />} />
      {/* luego: <Route path="vuelos" element={<Flights />} /> etc */}
      <Route path="*" element={<Navigate to="/user" replace />} />
    </Routes>
  );
}
