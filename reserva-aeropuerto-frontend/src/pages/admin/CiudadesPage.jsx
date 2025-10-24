import React, { useEffect, useState } from "react";
import { useCrud, apiFetch, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function CiudadesPage() {
  const { list, create, update, remove } = useCrud("/admin/ciudades");
  const [rows, setRows] = useState([]);
  const [paises, setPaises] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({ nombre:"", idPais:"" });

  async function load() {
    try {
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data) ? data : asList(data));
      const dataP = await apiFetch("/admin/paises?page=0&size=200");
      setPaises(asList(dataP));
    } catch (e) { setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startNew() {
    setEditId(null);
    setForm({ nombre:"", idPais:"" });
    setShowForm(true);
  }
  function startEdit(id, row) {
    setEditId(id);
    setForm({ nombre: row.nombre||"", idPais: row.idPais ? String(row.idPais) : "" });
    setShowForm(true);
  }
  async function onDelete(id){
    if (confirm("¿Eliminar ciudad?")) { await remove(id); await load(); }
  }

  async function onSubmit(e){
    e.preventDefault();
    const payload = { nombre: form.nombre, idPais: form.idPais ? Number(form.idPais) : null };
    try{
      if (editId==null) await create(payload); else await update(editId, payload);
      setShowForm(false); setEditId(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"nombre", title:"Nombre" },
    { key:"idPais", title:"País (id)" },
  ];

  return (
    <div className="section">
      <div className="section-title">Ciudades</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      <AdminTable columns={columns} rows={rows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin ciudades" />

      {showForm && (
        <FormCard title={editId==null ? "Nueva ciudad" : "Editar ciudad"} onClose={()=>{ setShowForm(false); setEditId(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" placeholder="Nombre" value={form.nombre}
                     onChange={e=>setForm({...form, nombre:e.target.value})} required />
              <select className="input" value={form.idPais} onChange={e=>setForm({...form, idPais:e.target.value})} required>
                <option value="">-- País --</option>
                {paises.map(p => <option key={p.id} value={p.id}>{p.nombre} ({p.codigoIso2})</option>)}
              </select>
            </div>
            <div className="actions">
              <button type="button" className="btn" onClick={()=>{ setShowForm(false); setEditId(null); }}>Cancelar</button>
              <button className="btn btn-brand" type="submit">{editId==null? "Crear":"Actualizar"}</button>
            </div>
          </form>
        </FormCard>
      )}
    </div>
  );
}
