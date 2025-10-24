// src/components/admin/AdminCrud.jsx
import React, { useEffect, useMemo, useState } from "react";

export default function AdminCrud({
  entityName,            // "Aerolinea" / "Aeropuerto"
  columns,               // [{ header, render: (row) => JSX }]
  fetchList,             // async () => arrayDeItems
  onCreate,              // async (form) => void
  onUpdate,              // async (id, form) => void
  onDelete,              // async (id) => void
  emptyForm,             // objeto inicial del form
  toForm,                // (row) => objeto form mapeado
  FormFields,            // componente de campos <FormFields form, setForm, catalogs />
  catalogs = {},         // catálogos opcionales (paises, ciudades, etc)
}) {
  const [loading, setLoading] = useState(false);
  const [list, setList] = useState([]);
  const [q, setQ] = useState("");
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState({ ...emptyForm });
  const [error, setError] = useState("");

  async function load() {
    setLoading(true);
    setError("");
    try {
      const data = await fetchList();
      setList(Array.isArray(data) ? data : (data?.content ?? []));
    } catch (e) {
      setError(e?.message || "Error cargando datos");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => { load(); }, []);

  function newItem() {
    setSelected(null);
    setForm({ ...emptyForm });
  }

  function editItem(row) {
    setSelected(row);
    setForm(toForm ? toForm(row) : { ...row });
  }

  async function save(e) {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      if (selected?.id || selected?.idAeropuerto) {
        const id = selected.id ?? selected.idAeropuerto;
        await onUpdate(id, form);
      } else {
        await onCreate(form);
      }
      newItem();
      await load();
    } catch (e) {
      setError(e?.message || "Error al guardar");
    } finally {
      setLoading(false);
    }
  }

  async function remove(row) {
    if (!confirm(`¿Eliminar ${entityName}?`)) return;
    setLoading(true);
    setError("");
    try {
      const id = row.id ?? row.idAeropuerto;
      await onDelete(id);
      if (selected && (selected.id ?? selected.idAeropuerto) === id) newItem();
      await load();
    } catch (e) {
      setError(e?.message || "Error al eliminar");
    } finally {
      setLoading(false);
    }
  }

  const filtered = useMemo(() => {
    if (!q) return list;
    const qq = q.toLowerCase();
    return list.filter(row => JSON.stringify(row).toLowerCase().includes(qq));
  }, [q, list]);

  return (
    <div style={{ display: "grid", gridTemplateColumns: "1fr 420px", gap: 16 }}>
      {/* LISTA */}
      <div>
        <div style={{ display: "flex", gap: 8, marginBottom: 8 }}>
          <input
            value={q}
            onChange={e => setQ(e.target.value)}
            placeholder={`Buscar ${entityName.toLowerCase()}...`}
            style={{ flex: 1, padding: 6 }}
          />
          <button onClick={load} disabled={loading}>Recargar</button>
          <button onClick={newItem}>Nuevo</button>
        </div>

        {error && <div style={{ color: "crimson", marginBottom: 8 }}>{error}</div>}

        <div style={{ overflowX: "auto" }}>
          <table border="1" cellPadding="6" style={{ width: "100%", borderCollapse: "collapse" }}>
            <thead>
              <tr>
                {columns.map((c, i) => <th key={i} style={{ textAlign: "left" }}>{c.header}</th>)}
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr><td colSpan={columns.length + 1}>Cargando...</td></tr>
              ) : filtered.length === 0 ? (
                <tr><td colSpan={columns.length + 1}>Sin datos</td></tr>
              ) : filtered.map((row, idx) => (
                <tr key={row.id ?? row.idAeropuerto ?? idx}>
                  {columns.map((c, i) => <td key={i}>{c.render(row)}</td>)}
                  <td style={{ whiteSpace: "nowrap" }}>
                    <button onClick={() => editItem(row)}>Editar</button>{" "}
                    <button onClick={() => remove(row)}>Borrar</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* FORM */}
      <div style={{ border: "1px solid #ddd", borderRadius: 8, padding: 12 }}>
        <h3 style={{ marginTop: 0 }}>
          {selected ? `Editar ${entityName}` : `Nueva ${entityName}`}
        </h3>
        <form onSubmit={save}>
          <FormFields form={form} setForm={setForm} catalogs={catalogs} />
          <div style={{ display: "flex", gap: 8, marginTop: 12 }}>
            <button type="submit" disabled={loading}>
              {selected ? "Actualizar" : "Crear"}
            </button>
            <button type="button" onClick={newItem}>Limpiar</button>
          </div>
        </form>
      </div>
    </div>
  );
}
