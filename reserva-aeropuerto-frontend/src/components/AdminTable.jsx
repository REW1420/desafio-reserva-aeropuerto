import React from "react";

/**
 * columns: [{key:'nombre', title:'Nombre'}, ...]
 * rows:    array de objetos
 * onEdit(id,row), onDelete(id)
 * emptyText: string
 */
export default function AdminTable({ columns, rows, onEdit, onDelete, emptyText="Sin datos" }){
  const keys = columns.map(c=>c.key);

  return (
    <div className="card">
      <table className="table">
        <thead>
        <tr>
          {columns.map(col => <th key={col.key}>{col.title}</th>)}
          {(onEdit || onDelete) && <th>Acción</th>}
        </tr>
        </thead>
        <tbody>
        {(Array.isArray(rows) ? rows : []).map((r,i)=>(
          <tr key={r.id ?? i}>
            {keys.map(k => <td key={k}>{r[k]}</td>)}
            {(onEdit || onDelete) && (
              <td style={{display:"flex", gap:8}}>
                {onEdit && <button className="btn" onClick={()=>onEdit(r.id, r)}>Editar</button>}
                {onDelete && <button className="btn btn-danger" onClick={()=>onDelete(r.id)}>Eliminar</button>}
              </td>
            )}
          </tr>
        ))}
        {(!rows || rows.length===0) && (
          <tr><td colSpan={(onEdit||onDelete)? columns.length+1 : columns.length}>{emptyText}</td></tr>
        )}
        </tbody>
      </table>
    </div>
  );
}
