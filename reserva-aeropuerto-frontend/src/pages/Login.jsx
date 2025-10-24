import React, { useState } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import "../styles/auth.css"; // tu CSS de login (mantiene estilos)

const API = import.meta.env.VITE_API_URL || "http://localhost:8080";

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("admin@demo.com");
  const [password, setPassword] = useState("admin123");
  const [error, setError] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    try {
      const res = await fetch(`${API}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email, password }),
      });

      if (!res.ok) {
        const t = await res.text();
        throw new Error(t || "Login failed");
      }

      const data = await res.json();
      const roles = Array.isArray(data.roles) ? data.roles : [];
      login({ token: data.token, email: data.email, roles });

      const isAdmin = roles.some(r => r === "ADMIN" || r === "ROLE_ADMIN" || r?.includes("ADMIN"));

      // Redirige por rol
      if (isAdmin) {
        navigate("/admin", { replace: true });
      } else {
        const redirectTo = location.state?.from?.pathname || "/user";
        navigate(redirectTo, { replace: true });
      }
    } catch (err) {
      setError(err.message || "Error de autenticación");
    }
  }

  return (
    <div className="auth-bg">
      <div className="auth-card">
        <h2 className="auth-title">Iniciar sesión</h2>
        <p className="auth-sub">Bienvenido de nuevo. Ingresa tus credenciales.</p>

        <form onSubmit={handleSubmit} className="auth-form">
          <input
            className="auth-input"
            autoFocus
            type="email"
            value={email}
            onChange={e => setEmail(e.target.value)}
            placeholder="Correo (p. ej. admin@demo.com)"
          />

          <input
            className="auth-input"
            type="password"
            value={password}
            onChange={e => setPassword(e.target.value)}
            placeholder="Contraseña"
          />

          {error && <div className="auth-error">{error}</div>}

          <div className="auth-actions">
            <button type="submit" className="auth-btn">Entrar</button>
          </div>
        </form>
      </div>
    </div>
  );
}
