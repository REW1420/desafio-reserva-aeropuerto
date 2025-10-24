import React from "react";
import { Navigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext"; // <- ojo: sube un nivel desde /components

export default function RequireAdmin({ children }) {
  const { hasRole } = useAuth();
  if (!hasRole("ADMIN")) return <Navigate to="/flights" replace />;
  return children;
}
