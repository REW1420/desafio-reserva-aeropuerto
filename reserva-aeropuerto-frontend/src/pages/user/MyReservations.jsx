import React, { useEffect, useRef, useState } from "react";
import { api, asList } from "../../services/api";

export default function MyReservations() {
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState(null);
  const [loading, setLoading] = useState(true);
  const pollRef = useRef(null);

  async function load() {
    try {
      setErr(null);
      setLoading(true);
      const data = await api.get("/reservas?page=0&size=200");
      setRows(asList(data));
    } catch (e) {
      setErr(e.message || "Error cargando reservas");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
    // Polling suave para reflejar cambios hechos por el admin
    pollRef.current = setInterval(load, 5000);
    return () => clearInterval(pollRef.current);
  }, []);

  return (
    <div className="card">
      <div className="card-header" style={{display:"flex", alignItems:"center", justifyContent:"space-between"}}>
        <h2>Mis reservas</h2>
        <button className="btn" onClick={load} disabled={loading}>
          {loading ? "Actualizando…" : "Actualizar"}
        </button>
      </div>

      {err && <div className="error">{err}</div>}

      {loading ? (
        <div className="skeleton">Cargando…</div>
      ) : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>Código</th>
                <th>Salida</th>
                <th>Llegada</th>
                <th>Asiento</th>
                <th>Estado</th>
                <th>Precio</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr>
                  <td colSpan="6" className="muted">Sin reservas</td>
                </tr>
              )}
              {rows.map(r => (
                <tr key={r.id}>
                  <td>{r.vueloCodigo}</td>
                  <td>{r.salida}</td>
                  <td>{r.llegada}</td>
                  <td>{r.asiento || "-"}</td>
                  <td>
                    <span className={`pill ${String(r.estado || "").toLowerCase()}`}>
                      {r.estado || "-"}
                    </span>
                  </td>
                  <td>{Number(r.precioTotal).toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
