import React, { useEffect, useState } from "react";
import { useCrud, apiFetch, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function AvionesPage(){
  const { list, create, update, remove } = useCrud("/admin/aviones");
  const [rows, setRows] = useState([]);
  const [aerolineas, setAerolineas] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({ matricula:"", modelo:"", capacidad:"", idAerolinea:"", activo:true });

  async function load(){
    try{
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data)? data : asList(data));
      const a = await apiFetch("/admin/aerolineas?page=0&size=200");
      setAerolineas(asList(a));
    }catch(e){ setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startNew(){ setEditId(null); setForm({ matricula:"", modelo:"", capacidad:"", idAerolinea:"", activo:true }); setShowForm(true); }
  function startEdit(id, row){
    setEditId(id);
    setForm({
      matricula: row.matricula||"",
      modelo: row.modelo||"",
      capacidad: row.capacidad ?? "",
      idAerolinea: row.idAerolinea? String(row.idAerolinea):"",
      activo: !!row.activo
    });
    setShowForm(true);
  }
  async function onDelete(id){ if(confirm("¿Eliminar avión?")){ await remove(id); await load(); } }

  async function onSubmit(e){
    e.preventDefault();
    const payload = {
      matricula: form.matricula.toUpperCase(),
      modelo: form.modelo,
      capacidad: Number(form.capacidad),
      idAerolinea: Number(form.idAerolinea),
      activo: !!form.activo
    };
    try{
      if(editId==null) await create(payload); else await update(editId, payload);
      setShowForm(false); setEditId(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"matricula", title:"Matrícula" },
    { key:"modelo", title:"Modelo" },
    { key:"capacidad", title:"Capacidad" },
    { key:"idAerolinea", title:"Aerolínea (id)" },
    { key:"activoLabel", title:"Estado" },
  ];
  const tableRows = (rows||[]).map(r => ({
    ...r,
    activoLabel: r.activo ? <span className="badge ok">Activo</span> : <span className="badge off">Inactivo</span>
  }));

  return (
    <div className="section">
      <div className="section-title">Aviones</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      <AdminTable columns={columns} rows={tableRows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin aviones"/>

      {showForm && (
        <FormCard title={editId==null? "Nuevo avión":"Editar avión"} onClose={()=>{ setShowForm(false); setEditId(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" placeholder="Matrícula" value={form.matricula}
                     onChange={e=>setForm({...form, matricula:e.target.value})} required/>
              <input className="input" placeholder="Modelo" value={form.modelo}
                     onChange={e=>setForm({...form, modelo:e.target.value})} required/>
              <input className="input" type="number" min="1" placeholder="Capacidad" value={form.capacidad}
                     onChange={e=>setForm({...form, capacidad:e.target.value})} required/>
              <select className="input" value={form.idAerolinea} onChange={e=>setForm({...form, idAerolinea:e.target.value})} required>
                <option value="">-- Aerolínea --</option>
                {aerolineas.map(a => <option key={a.id} value={a.id}>{a.nombre}</option>)}
              </select>
              <label className="checkbox" style={{alignSelf:"center"}}>
                <input type="checkbox" checked={form.activo} onChange={e=>setForm({...form, activo:e.target.checked})}/>
                <span style={{marginLeft:8}}>Activo</span>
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
