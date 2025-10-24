import React, { useEffect, useState } from "react";
import { api } from "../../services/api";
import "../../styles/user.css";
import "../../styles/auth.css";
import "../../styles/admin.css";

export default function Flights() {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [err, setErr] = useState(null);

  // Modal
  const [open, setOpen] = useState(false);
  const [vueloSel, setVueloSel] = useState(null);
  const [pax, setPax] = useState({
    nombreCompleto: "",
    fechaNacimiento: "",
    pasaporte: "",
    preferenciaAsiento: "Window",
  });
  const [saving, setSaving] = useState(false);
  const [okMsg, setOkMsg] = useState("");

  const fmtDateTime = (s) => (s ? s.replace("T", " ") : "-");
  const money = (n) => (typeof n === "number" ? n.toFixed(2) : (Number(n || 0)).toFixed(2));

  async function load() {
    try {
      setErr(null);
      setLoading(true);
      const data = await api.get("/vuelos?page=0&size=500");
      const list = Array.isArray(data) ? data : (data?.content || []);
      setRows(list);
    } catch (e) {
      setErr(e.message || "Error cargando vuelos");
    } finally {
      setLoading(false);
    }
  }
  useEffect(() => { load(); }, []);

  function abrirReserva(vuelo) {
    setVueloSel(vuelo);
    setPax({
      nombreCompleto: "",
      fechaNacimiento: "",
      pasaporte: "",
      preferenciaAsiento: "Window",
    });
    setOkMsg("");
    setOpen(true);
  }

  async function crearReserva(e) {
    e.preventDefault();
    if (!vueloSel) return;
    setSaving(true);
    setOkMsg("");
    try {
      const nuevoPax = await api.post("/pasajeros", {
        nombreCompleto: pax.nombreCompleto,
        fechaNacimiento: pax.fechaNacimiento,
        pasaporte: pax.pasaporte,
        preferenciaAsiento: pax.preferenciaAsiento,
      });
      await api.post("/reservas", {
        idVuelo: vueloSel.id,
        idPasajero: nuevoPax.id,
        precioTotal: null,
      });
      setOkMsg("¡Reserva creada! Revisa 'Mis reservas'.");
    } catch (e) {
      setErr(e.message || "No se pudo crear la reserva");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="section">
      <div className="section-title">Vuelos disponibles</div>
      {err && <div className="err">{err}</div>}

      {loading ? (
        <div className="skeleton">Cargando…</div>
      ) : (
        <div className="table-card">
          <table className="nice-table">
            <thead>
              <tr>
                <th style={{ minWidth: 90 }}>Código</th>
                <th style={{ minWidth: 220 }}>Origen</th>
                <th style={{ minWidth: 220 }}>Destino</th>
                <th style={{ minWidth: 160 }}>Salida</th>
                <th style={{ minWidth: 160 }}>Llegada</th>
                <th style={{ minWidth: 110 }}>Tarifa</th>
                <th style={{ width: 120 }}></th>
              </tr>
            </thead>
            <tbody>
              {rows.length === 0 && (
                <tr><td colSpan="7" className="muted">No hay vuelos disponibles</td></tr>
              )}
              {rows.map(v => (
                <tr key={v.id}>
                  <td className="mono">{v.codigo}</td>
                  <td>{v.origenNombre || "-"}</td>
                  <td>{v.destinoNombre || "-"}</td>
                  <td className="mono">{fmtDateTime(v.salida)}</td>
                  <td className="mono">{fmtDateTime(v.llegada)}</td>
                  <td className="mono">{money(v.tarifaBase)}</td>
                  <td className="ta-right">
                    <button className="btn btn-brand" onClick={() => abrirReserva(v)}>
                      Reservar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {open && (
        <div className="modal-backdrop" onClick={() => setOpen(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <div className="modal-title">Nueva reserva</div>
              <button className="modal-close" onClick={() => setOpen(false)}>✕</button>
            </div>

            {vueloSel && (
              <div className="modal-subtitle">
                Vuelo <b>{vueloSel.codigo}</b><br />
                {vueloSel.origenNombre} → {vueloSel.destinoNombre}<br />
                {fmtDateTime(vueloSel.salida)} → {fmtDateTime(vueloSel.llegada)}
              </div>
            )}

            {okMsg && <div className="ok-banner">{okMsg}</div>}
            {err && <div className="err-banner">{err}</div>}

            <form onSubmit={crearReserva} className="grid-form">
              <label>
                Nombre completo
                <input
                  value={pax.nombreCompleto}
                  onChange={(e) => setPax({ ...pax, nombreCompleto: e.target.value })}
                  required
                />
              </label>
              <label>
                Fecha de nacimiento
                <input
                  type="date"
                  value={pax.fechaNacimiento}
                  onChange={(e) => setPax({ ...pax, fechaNacimiento: e.target.value })}
                  required
                />
              </label>
              <label>
                Pasaporte
                <input
                  value={pax.pasaporte}
                  onChange={(e) => setPax({ ...pax, pasaporte: e.target.value })}
                  required
                />
              </label>
              <label>
                Preferencia de asiento
                <select
                  value={pax.preferenciaAsiento}
                  onChange={(e) => setPax({ ...pax, preferenciaAsiento: e.target.value })}
                >
                  <option>Window</option>
                  <option>Aisle</option>
                  <option>Middle</option>
                </select>
              </label>

              <div className="modal-actions">
                <button type="button" className="btn" onClick={() => setOpen(false)}>
                  Cancelar
                </button>
                <button className="btn btn-brand" disabled={saving}>
                  {saving ? "Guardando..." : "Crear reserva"}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
