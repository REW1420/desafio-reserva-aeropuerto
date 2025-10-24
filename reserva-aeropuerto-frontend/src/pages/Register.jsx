import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../styles/auth.css";

export default function Register() {
  const navigate = useNavigate();

  const [nombre, setNombre] = useState("");
  const [email, setEmail]   = useState("");
  const [password, setPassword] = useState("");
  const [password2, setPassword2] = useState("");

  const [err, setErr] = useState(null);
  const [ok, setOk]   = useState(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(e) {
    e.preventDefault();
    setErr(null); setOk(null);

    if (password.length < 6) {
      setErr("La contraseña debe tener al menos 6 caracteres");
      return;
    }
    if (password !== password2) {
      setErr("Las contraseñas no coinciden");
      return;
    }

    setLoading(true);
    try {
      const res = await fetch("/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ nombre, email, password }),
      });
      if (!res.ok) {
        const text = await res.text().catch(() => "");
        throw new Error(text || `Error ${res.status}`);
      }
      setOk("¡Cuenta creada! Ahora puedes iniciar sesión.");
      setTimeout(() => navigate("/login", { replace: true }), 700);
    } catch (e2) {
      setErr(e2.message || "No se pudo registrar");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="auth-card">
        <h1 className="auth-title">Crear cuenta</h1>
        <p className="auth-sub">Bienvenido regístrate para continuar.</p>

        {err && <div className="auth-error">{err}</div>}
        {ok &&  <div className="auth-ok">{ok}</div>}

        <form className="auth-form" onSubmit={onSubmit}>
          <input
            className="auth-input"
            placeholder="Nombre"
            value={nombre}
            onChange={(e) => setNombre(e.target.value)}
            required
          />
          <input
            type="email"
            className="auth-input"
            placeholder="Correo"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
          <input
            type="password"
            className="auth-input"
            placeholder="Contraseña"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
          <input
            type="password"
            className="auth-input"
            placeholder="Repite la contraseña"
            value={password2}
            onChange={(e) => setPassword2(e.target.value)}
            required
          />

          <div className="auth-actions">
            <span style={{ fontSize: 13, color: "var(--muted)" }}>
              ¿Ya tienes cuenta?{" "}
              <Link className="auth-link" to="/login">Inicia sesión</Link>
            </span>

            <button className="auth-btn" type="submit" disabled={loading}>
              {loading ? "Creando..." : "Registrarme"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
