import React, { useEffect, useState } from "react";
import { useCrud, asList, apiFetch } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

const ESTADOS = ["PROGRAMADO", "RETRASADO", "CANCELADO", "COMPLETADO"];

export default function AdminFlights() {
  const { list, create, update, remove } = useCrud("/admin/vuelos");
  const [rows, setRows] = useState([]);
  const [rutas, setRutas] = useState([]);
  const [aviones, setAviones] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({
    codigo: "",
    idRuta: "",
    idAvion: "",
    salida: "",
    llegada: "",
    tarifaBase: "",
    estado: "PROGRAMADO"
  });

  // 🔹 Cargar datos
  async function load() {
    try {
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data) ? data : asList(data));
      const r = await apiFetch("/admin/rutas?page=0&size=200");
      const a = await apiFetch("/admin/aviones?page=0&size=200");
      setRutas(asList(r));
      setAviones(asList(a));
    } catch (e) {
      setErr(e.message);
    }
  }

  useEffect(() => {
    load();
  }, []);

  // 🔹 Funciones CRUD
  function startNew() {
    setEditId(null);
    setForm({
      codigo: "",
      idRuta: "",
      idAvion: "",
      salida: "",
      llegada: "",
      tarifaBase: "",
      estado: "PROGRAMADO"
    });
    setShowForm(true);
  }

  function startEdit(id, row) {
    setEditId(id);
    setForm({
      codigo: row.codigo || "",
      idRuta: row.idRuta ? String(row.idRuta) : "",
      idAvion: row.idAvion ? String(row.idAvion) : "",
      salida: row.salida ? row.salida.slice(0, 16) : "",
      llegada: row.llegada ? row.llegada.slice(0, 16) : "",
      tarifaBase: row.tarifaBase ?? "",
      estado: row.estado || "PROGRAMADO"
    });
    setShowForm(true);
  }

  async function onDelete(id) {
    if (confirm("¿Eliminar vuelo?")) {
      await remove(id);
      await load();
    }
  }

  async function onSubmit(e) {
    e.preventDefault();
    const payload = {
      codigo: form.codigo,
      idRuta: Number(form.idRuta),
      idAvion: Number(form.idAvion),
      salida: form.salida,
      llegada: form.llegada,
      tarifaBase: Number(form.tarifaBase),
      estado: form.estado
    };
    try {
      if (editId == null) await create(payload);
      else await update(editId, payload);
      setShowForm(false);
      setEditId(null);
      await load();
    } catch (e) {
      setErr(e.message);
    }
  }

  // 🔹 Columnas
  const columns = [
    { key: "id", title: "ID" },
    { key: "codigo", title: "Código" },
    { key: "idRuta", title: "Ruta (id)" },
    { key: "idAvion", title: "Avión (id)" },
    { key: "salida", title: "Salida" },
    { key: "llegada", title: "Llegada" },
    { key: "tarifaBase", title: "Tarifa base" },
    { key: "estado", title: "Estado" },
    { key: "asientosDisponibles", title: "Asientos disp." }
  ];

  return (
    <div className="section">
      <div className="section-title">Vuelos</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>
          Nuevo
        </button>
      </div>

      <AdminTable
        columns={columns}
        rows={rows}
        onEdit={startEdit}
        onDelete={onDelete}
        emptyText="Sin vuelos"
      />

      {/* 🔹 Modal (FormCard) */}
      {showForm && (
        <FormCard
          title={editId == null ? "Nuevo vuelo" : "Editar vuelo"}
          onClose={() => {
            setShowForm(false);
            setEditId(null);
          }}
        >
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input
                className="input"
                placeholder="Código"
                value={form.codigo}
                onChange={(e) =>
                  setForm({ ...form, codigo: e.target.value })
                }
                required
              />
              <select
                className="input"
                value={form.idRuta}
                onChange={(e) =>
                  setForm({ ...form, idRuta: e.target.value })
                }
                required
              >
                <option value="">-- Ruta --</option>
                {rutas.map((r) => (
                  <option key={r.id} value={r.id}>
                    #{r.id} | Aerolínea {r.idAerolinea}
                  </option>
                ))}
              </select>
              <select
                className="input"
                value={form.idAvion}
                onChange={(e) =>
                  setForm({ ...form, idAvion: e.target.value })
                }
                required
              >
                <option value="">-- Avión --</option>
                {aviones.map((a) => (
                  <option key={a.id} value={a.id}>
                    {a.matricula} ({a.modelo})
                  </option>
                ))}
              </select>
              <input
                className="input"
                type="datetime-local"
                value={form.salida}
                onChange={(e) =>
                  setForm({ ...form, salida: e.target.value })
                }
                required
              />
              <input
                className="input"
                type="datetime-local"
                value={form.llegada}
                onChange={(e) =>
                  setForm({ ...form, llegada: e.target.value })
                }
                required
              />
              <input
                className="input"
                type="number"
                step="0.01"
                placeholder="Tarifa base"
                value={form.tarifaBase}
                onChange={(e) =>
                  setForm({ ...form, tarifaBase: e.target.value })
                }
                required
              />
              <select
                className="input"
                value={form.estado}
                onChange={(e) =>
                  setForm({ ...form, estado: e.target.value })
                }
              >
                {ESTADOS.map((s) => (
                  <option key={s} value={s}>
                    {s}
                  </option>
                ))}
              </select>
            </div>
            <div className="actions">
              <button
                type="button"
                className="btn"
                onClick={() => {
                  setShowForm(false);
                  setEditId(null);
                }}
              >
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
