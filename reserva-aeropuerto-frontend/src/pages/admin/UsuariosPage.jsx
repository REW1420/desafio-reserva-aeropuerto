import React, { useEffect, useState } from "react";
import { useCrud, apiFetch, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function UsuariosPage(){
  const BASE = "/admin/usuarios";
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [editRow, setEditRow] = useState(null); // solo para ver info/activar

  async function list(){
    return apiFetch(`${BASE}?page=0&size=300`);
  }
  async function toggleActivo(id, activo){
    return apiFetch(`${BASE}/${id}/activo`, {
      method:"PATCH",
      body: JSON.stringify({ activo })
    });
  }
  async function remove(id){
    return apiFetch(`${BASE}/${id}`, { method:"DELETE" });
  }

  async function load(){
    try{
      setErr(null);
      const data = await list();
      const arr = Array.isArray(data) ? data : asList(data);
      setRows(arr);
    }catch(e){ setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startEdit(_, row){ setEditRow(row); setShowForm(true); }
  async function onDelete(id){ if(confirm("¿Eliminar usuario?")){ await remove(id); await load(); } }

  async function onSubmit(e){
    e.preventDefault();
    try{
      await toggleActivo(editRow.id, !!editRow.activo);
      setShowForm(false); setEditRow(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"nombre", title:"Nombre" },
    { key:"email", title:"Email" },
    { key:"rolesLabel", title:"Roles" },
    { key:"activoLabel", title:"Estado" },
  ];
  const tableRows = (rows||[]).map(r => ({
    ...r,
    rolesLabel: Array.isArray(r.roles) ? r.roles.join(", ") : "",
    activoLabel: r.activo ? <span className="badge ok">Activo</span> : <span className="badge off">Inactivo</span>
  }));

  return (
    <div className="section">
      <div className="section-title">Usuarios</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        {/* opcionalmente botón “Nuevo” si luego agregamos endpoint para crear */}
        <span className="muted">Gestione activación / eliminación</span>
      </div>

      <AdminTable columns={columns} rows={tableRows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin usuarios"/>

      {showForm && editRow && (
        <FormCard title={`Usuario #${editRow.id}`} onClose={()=>{ setShowForm(false); setEditRow(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" value={editRow.nombre||""} readOnly />
              <input className="input" value={editRow.email||""} readOnly />
              <input className="input" value={(Array.isArray(editRow.roles)? editRow.roles.join(", ") : "")} readOnly />
              <label className="checkbox" style={{alignSelf:"center"}}>
                <input type="checkbox" checked={!!editRow.activo}
                       onChange={e=>setEditRow({...editRow, activo: e.target.checked})}/>
                <span style={{marginLeft:8}}>Activo</span>
              </label>
            </div>
            <div className="actions">
              <button type="button" className="btn" onClick={()=>{ setShowForm(false); setEditRow(null); }}>Cerrar</button>
              <button className="btn btn-brand" type="submit">Guardar</button>
            </div>
          </form>
        </FormCard>
      )}
    </div>
  );
}
