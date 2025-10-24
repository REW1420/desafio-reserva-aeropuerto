import React, { useEffect, useState } from "react";
import { useCrud, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function PaisesPage() {
  const { list, create, update, remove } = useCrud("/admin/paises");
  const [rows, setRows] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({ nombre: "", codigoIso2: "" });

  async function load() {
    try {
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data) ? data : asList(data));
    } catch (e) { setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startNew() {
    setEditId(null);
    setForm({ nombre:"", codigoIso2:"" });
    setShowForm(true);
  }
  function startEdit(id, row) {
    setEditId(id);
    setForm({ nombre: row.nombre || "", codigoIso2: row.codigoIso2 || "" });
    setShowForm(true);
  }
  async function onDelete(id){
    if (confirm("¿Eliminar país?")) { await remove(id); await load(); }
  }

  async function onSubmit(e){
    e.preventDefault();
    const payload = { nombre: form.nombre, codigoIso2: form.codigoIso2.toUpperCase() };
    try{
      if (editId==null) await create(payload); else await update(editId, payload);
      setShowForm(false); setEditId(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"nombre", title:"Nombre" },
    { key:"codigoIso2", title:"ISO-2" },
  ];

  return (
    <div className="section">
      <div className="section-title">Países</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      <AdminTable columns={columns} rows={rows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin países" />

      {showForm && (
        <FormCard title={editId==null ? "Nuevo país" : "Editar país"} onClose={()=>{ setShowForm(false); setEditId(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" placeholder="Nombre" value={form.nombre}
                     onChange={e=>setForm({...form, nombre:e.target.value})} required />
              <input className="input" placeholder="ISO-2 (SV, US...)" maxLength={2} value={form.codigoIso2}
                     onChange={e=>setForm({...form, codigoIso2:e.target.value.toUpperCase()})} required />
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
