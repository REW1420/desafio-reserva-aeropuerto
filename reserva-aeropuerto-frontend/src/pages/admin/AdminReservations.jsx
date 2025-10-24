import React, { useEffect, useState } from "react";
import { api, asList } from "../../services/api";
import "../../styles/auth.css";

export default function AdminReservations() {
  const [rows, setRows] = useState([]);
  const [seatById, setSeatById] = useState({});
  const [err, setErr] = useState(null);
  const [loading, setLoading] = useState(true);

  async function load() {
    try {
      setErr(null);
      setLoading(true);
      const data = await api.get("/admin/reservas?page=0&size=100");
      setRows(asList(data));
    } catch (e) {
      setErr(e.message || "Error cargando reservas");
    } finally {
      setLoading(false);
    }
  }
  useEffect(() => { load(); }, []);


  async function onConfirm(id) {
  await api.post(`/admin/reservas/${id}/confirmar`, {});
  await load(); // <— refresca
}

async function onCancel(id) {
  await api.post(`/admin/reservas/${id}/cancelar`, {});
  await load(); // <— refresca
}

async function onAssign(id, asiento) {
  await api.post(`/admin/reservas/${id}/asiento`, { asiento });
  await load(); // <— refresca
}


  const setSeat = (id, val) => setSeatById(s => ({ ...s, [id]: val }));

  async function asignarAsiento(id) {
    const asiento = seatById[id];
    if (!asiento) return alert("Ingresa un asiento");
    await api.patch(`/admin/reservas/${id}/asiento`, { asiento });
    await load();
  }
  async function confirmar(id) {
    await api.post(`/admin/reservas/${id}/confirmar`);
    await load();
  }
  async function cancelar(id) {
    if (!confirm("¿Cancelar la reserva?")) return;
    await api.post(`/admin/reservas/${id}/cancelar`);
    await load();
  }

  return (
    <div className="card">
      <div className="card-header"><h2>Reservas (admin)</h2></div>
      {err && <div className="error">{err}</div>}
      {loading ? <div className="skeleton">Cargando…</div> : (
        <div className="table-wrapper">
          <table className="table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Vuelo</th>
                <th>Salida</th>
                <th>Llegada</th>
                <th>Usuario</th>
                <th>Pasajero</th>
                <th>Asiento</th>
                <th>Estado</th>
                <th>Precio</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr><td colSpan="10" className="muted">Sin datos</td></tr>
              )}
              {rows.map(r => (
                <tr key={r.id}>
                  <td>{r.id}</td>
                  <td>{r.vueloCodigo}</td>
                  <td>{r.salida}</td>
                  <td>{r.llegada}</td>
                  <td>{r.usuarioId}</td>
                  <td>{r.pasajeroNombre}</td>
                  <td>
                    <div style={{ display:"flex", gap:6 }}>
                      <input
                        className="input"
                        placeholder="A1, B2…"
                        value={seatById[r.id] ?? (r.asiento || "")}
                        onChange={e=>setSeat(r.id, e.target.value)}
                        style={{ width: 80 }}
                      />
                      <button className="btn small" onClick={()=>asignarAsiento(r.id)}>Asignar</button>
                    </div>
                  </td>
                  <td><span className={`pill ${r.estado?.toLowerCase()}`}>{r.estado}</span></td>
                  <td>{Number(r.precioTotal).toFixed(2)}</td>
                  <td style={{ display:"flex", gap:8 }}>
                    <button className="btn small" onClick={()=>confirmar(r.id)}>Confirmar</button>
                    <button className="btn small danger" onClick={()=>cancelar(r.id)}>Cancelar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
