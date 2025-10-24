import React, { useEffect, useState } from "react";
import { useCrud, apiFetch, asList } from "../../services/api";
import AdminTable from "../../components/AdminTable";
import FormCard from "../../components/FormCard";

export default function AeropuertosPage(){
  const { list, create, update, remove } = useCrud("/admin/aeropuertos");
  const [rows, setRows]   = useState([]);
  const [ciudades, setCiudades] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [err, setErr] = useState(null);
  const [form, setForm] = useState({ iata:"", nombre:"", idCiudad:"" });

  async function load(){
    try{
      setErr(null);
      const data = await list();
      setRows(Array.isArray(data)? data : asList(data));
      const c = await apiFetch("/admin/ciudades?page=0&size=200");
      setCiudades(asList(c));
    }catch(e){ setErr(e.message); }
  }
  useEffect(()=>{ load(); }, []);

  function startNew(){ setEditId(null); setForm({ iata:"", nombre:"", idCiudad:"" }); setShowForm(true); }
  function startEdit(id, row){
    setEditId(id);
    setForm({ iata:row.iata||"", nombre:row.nombre||"", idCiudad: row.idCiudad? String(row.idCiudad):"" });
    setShowForm(true);
  }
  async function onDelete(id){ if(confirm("¿Eliminar aeropuerto?")){ await remove(id); await load(); } }

  async function onSubmit(e){
    e.preventDefault();
    const payload = { iata: form.iata.toUpperCase(), nombre: form.nombre, idCiudad: Number(form.idCiudad) };
    try{
      if(editId==null) await create(payload); else await update(editId, payload);
      setShowForm(false); setEditId(null); await load();
    }catch(e){ setErr(e.message); }
  }

  const columns = [
    { key:"id", title:"ID" },
    { key:"iata", title:"IATA" },
    { key:"nombre", title:"Nombre" },
    { key:"idCiudad", title:"Ciudad (id)" },
  ];

  return (
    <div className="section">
      <div className="section-title">Aeropuertos</div>
      {err && <div className="err">{err}</div>}

      <div className="toolbar">
        <button className="btn btn-brand" onClick={startNew}>Nuevo</button>
      </div>

      <AdminTable columns={columns} rows={rows} onEdit={startEdit} onDelete={onDelete} emptyText="Sin aeropuertos"/>

      {showForm && (
        <FormCard title={editId==null? "Nuevo aeropuerto":"Editar aeropuerto"} onClose={()=>{ setShowForm(false); setEditId(null); }}>
          <form onSubmit={onSubmit}>
            <div className="form-grid">
              <input className="input" placeholder="IATA (3 letras)" maxLength={3}
                     value={form.iata} onChange={e=>setForm({...form, iata:e.target.value})} required />
              <input className="input" placeholder="Nombre"
                     value={form.nombre} onChange={e=>setForm({...form, nombre:e.target.value})} required />
              <select className="input" value={form.idCiudad} onChange={e=>setForm({...form, idCiudad:e.target.value})} required>
                <option value="">-- Ciudad --</option>
                {ciudades.map(c => <option key={c.id} value={c.id}>{c.nombre} (pais {c.idPais})</option>)}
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
