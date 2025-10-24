// src/pages/admin/RutasPage.jsx
import React, { useEffect, useMemo, useState } from "react";
import { api, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function RutasPage() {
  const [rows, setRows] = useState([]);
  const [aerolineas, setAerolineas] = useState([]);
  const [aeropuertos, setAeropuertos] = useState([]);

  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [form, setForm] = useState({ idAerolinea: "", idOrigen: "", idDestino: "" });
  const [err, setErr] = useState(null);
  const [loading, setLoading] = useState(true);

  // maps id -> nombre para mostrar
  const aerolineaMap = useMemo(() => {
    const m = {};
    aerolineas.forEach(a => { m[a.id] = a.nombre || `Aerolínea #${a.id}`; });
    return m;
  }, [aerolineas]);

  const aeropuertoMap = useMemo(() => {
    const m = {};
    aeropuertos.forEach(ap => {
      // Texto agradable: "Ciudad — Nombre (IATA)"
      const ciudad = ap.ciudad?.nombre ? ap.ciudad.nombre + " — " : "";
      const iata = ap.iata ? ` (${ap.iata})` : "";
      m[ap.id] = `${ciudad}${ap.nombre || "Aeropuerto" }${iata}`;
    });
    return m;
  }, [aeropuertos]);

  // Cargar todo lo necesario
  async function loadAll() {
    try {
      setErr(null);
      setLoading(true);
      const [rutasResp, aerolineasResp, aeropuertosResp] = await Promise.all([
        api.get("/admin/rutas?page=0&size=500"),
        api.get("/admin/aerolineas?page=0&size=500"),
        api.get("/admin/aeropuertos?page=0&size=1000"),
      ]);

      const rutas = asList(rutasResp);
      const als = asList(aerolineasResp);
      const aps = asList(aeropuertosResp);

      setAerolineas(als);
      setAeropuertos(aps);

      // Enriquecer filas con nombres para la tabla
      const pretty = rutas.map(r => ({
        ...r,
        aerolineaNombre: aerolineaMap[r.idAerolinea] || `#${r.idAerolinea}`,
        origenNombre: aeropuertoMap[r.idOrigen] || `#${r.idOrigen}`,
        destinoNombre: aeropuertoMap[r.idDestino] || `#${r.idDestino}`,
      }));
      setRows(pretty);
    } catch (e) {
      setErr(e.message || "Error cargando rutas");
    } finally {
      setLoading(false);
    }
  }

  // Si llegan los catálogos después, re-pintamos los nombres sin volver a pedir rutas
  useEffect(() => {
    setRows(prev => prev.map(r => ({
      ...r,
      aerolineaNombre: aerolineaMap[r.idAerolinea] || `#${r.idAerolinea}`,
      origenNombre: aeropuertoMap[r.idOrigen] || `#${r.idOrigen}`,
      destinoNombre: aeropuertoMap[r.idDestino] || `#${r.idDestino}`,
    })));
  }, [aerolineaMap, aeropuertoMap]);

  useEffect(() => { loadAll(); }, []);

  function startNew() {
    setEditId(null);
    setForm({ idAerolinea: "", idOrigen: "", idDestino: "" });
    setShowForm(true);
  }

  function startEdit(id, row) {
    setEditId(id);
    setForm({
      idAerolinea: String(row.idAerolinea ?? ""),
      idOrigen: String(row.idOrigen ?? ""),
      idDestino: String(row.idDestino ?? ""),
    });
    setShowForm(true);
  }

  async function onDelete(id) {
    if (!confirm("¿Eliminar ruta?")) return;
    await api.delete(`/admin/rutas/${id}`);
    await loadAll();
  }

  async function onSubmit(e) {
    e.preventDefault();
    const payload = {
      idAerolinea: Number(form.idAerolinea),
      idOrigen: Number(form.idOrigen),
      idDestino: Number(form.idDestino),
    };
    try {
      if (editId == null) {
        await api.post("/admin/rutas", payload);
      } else {
        await api.put(`/admin/rutas/${editId}`, payload);
      }
      setShowForm(false);
      setEditId(null);
      await loadAll();
    } catch (e) {
      setErr(e.message || "Error al guardar");
    }
  }

  const columns = [
    { key: "id", title: "ID" },
    { key: "aerolineaNombre", title: "Aerolínea" },
    { key: "origenNombre", title: "Origen" },
    { key: "destinoNombre", title: "Destino" },
    { key: "actions", title: "Acción" },
  ];

  return (
    <div className="section">
      <div className="section-title">Rutas</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      {loading ? (
        <div className="skeleton">Cargando…</div>
      ) : (
        <AdminTable
          columns={columns}
          rows={rows}
          onEdit={startEdit}
          onDelete={onDelete}
          emptyText="Sin rutas"
        />
      )}

      {showForm && (
        <FormCard
          title={editId == null ? "Nueva ruta" : "Editar ruta"}
          onClose={() => { setShowForm(false); setEditId(null); }}
        >
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              {/* Aerolínea */}
              <label>
                Aerolínea
                <select
                  className="input"
                  value={form.idAerolinea}
                  onChange={(e) => setForm({ ...form, idAerolinea: e.target.value })}
                  required
                >
                  <option value="">-- Selecciona aerolínea --</option>
                  {aerolineas.map(a => (
                    <option key={a.id} value={a.id}>
                      {a.nombre || `Aerolínea #${a.id}`}
                    </option>
                  ))}
                </select>
              </label>

              {/* Origen */}
              <label>
                Origen
                <select
                  className="input"
                  value={form.idOrigen}
                  onChange={(e) => setForm({ ...form, idOrigen: e.target.value })}
                  required
                >
                  <option value="">-- Selecciona origen --</option>
                  {aeropuertos.map(ap => {
                    const ciudad = ap.ciudad?.nombre ? ap.ciudad.nombre + " — " : "";
                    const iata = ap.iata ? ` (${ap.iata})` : "";
                    return (
                      <option key={ap.id} value={ap.id}>
                        {ciudad}{ap.nombre}{iata}
                      </option>
                    );
                  })}
                </select>
              </label>

              {/* Destino */}
              <label>
                Destino
                <select
                  className="input"
                  value={form.idDestino}
                  onChange={(e) => setForm({ ...form, idDestino: e.target.value })}
                  required
                >
                  <option value="">-- Selecciona destino --</option>
                  {aeropuertos.map(ap => {
                    const ciudad = ap.ciudad?.nombre ? ap.ciudad.nombre + " — " : "";
                    const iata = ap.iata ? ` (${ap.iata})` : "";
                    return (
                      <option key={ap.id} value={ap.id}>
                        {ciudad}{ap.nombre}{iata}
                      </option>
                    );
                  })}
                </select>
              </label>
            </div>

            <div className="actions">
              <button type="button" className="btn" onClick={() => { setShowForm(false); setEditId(null); }}>
                Cancelar
              </button>
              <button className="btn btn-brand" type="submit">
                {editId == null ? "Crear" : "Actualizar"}
              </button>
            </div>
          </form>
        </FormCard>
      )}
    </div>
  );
}
