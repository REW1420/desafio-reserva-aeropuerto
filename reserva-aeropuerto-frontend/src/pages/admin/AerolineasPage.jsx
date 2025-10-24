import React, { useEffect, useState } from "react";
import { useCrud, apiFetch, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function AerolineasPage(){
  const { list, create, update, remove } = useCrud("/admin/aerolineas");
  const [rows, setRows] = useState([]);
  const [paises, setPaises] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({ nombre:"", idPais:"", activo:true });

  async function load(){
    try{
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data) ? data : asList(data));
      const p = await apiFetch("/admin/paises?page=0&size=200");
      setPaises(asList(p));
    }catch(e){ setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startNew(){
    setEditId(null);
    setForm({ nombre:"", idPais:"", activo:true });
    setShowForm(true);
  }
  function startEdit(id,row){
    setEditId(id);
    setForm({
      nombre: row.nombre || "",
      idPais: row.idPais ? String(row.idPais) : "",
      activo: !!row.activo
    });
    setShowForm(true);
  }
  async function onDelete(id){ if(confirm("¿Eliminar aerolínea?")){ await remove(id); await load(); } }

  async function onSubmit(e){
    e.preventDefault();
    const payload = {
      nombre: form.nombre,
      idPais: form.idPais ? Number(form.idPais) : null,
      activo: !!form.activo
    };
    try{
      if (editId==null) await create(payload); else await update(editId, payload);
      setShowForm(false); setEditId(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"nombre", title:"Nombre" },
    { key:"idPais", title:"País (id)" },
    { key:"activoLabel", title:"Estado" },
  ];
  const tableRows = (rows||[]).map(r => ({
    ...r,
    activoLabel: r.activo ? <span className="badge ok">Activa</span> : <span className="badge off">Inactiva</span>
  }));

  return (
    <div className="section">
      <div className="section-title">Aerolíneas</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      <AdminTable columns={columns} rows={tableRows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin aerolíneas" />

      {showForm && (
        <FormCard title={editId==null? "Nueva aerolínea":"Editar aerolínea"} onClose={()=>{ setShowForm(false); setEditId(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" placeholder="Nombre" value={form.nombre}
                     onChange={e=>setForm({...form, nombre:e.target.value})} required />
              <select className="input" value={form.idPais} onChange={e=>setForm({...form, idPais:e.target.value})}>
                <option value="">-- País --</option>
                {paises.map(p => <option key={p.id} value={p.id}>{p.nombre} ({p.codigoIso2})</option>)}
              </select>
              <label className="checkbox" style={{alignSelf:"center"}}>
                <input type="checkbox" checked={form.activo}
                       onChange={e=>setForm({...form, activo: e.target.checked})}/>
                <span style={{marginLeft:8}}>Activa</span>
              </label>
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
