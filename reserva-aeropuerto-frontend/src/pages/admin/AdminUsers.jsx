import React, { useEffect, useState } from "react";
import { adminListUsuarios } from "../../api/admin";

export default function AdminUsers() {
  const [data, setData] = useState(null);
  const [err, setErr] = useState("");

  useEffect(() => {
    adminListUsuarios().then(setData).catch(e => setErr(e?.response?.data?.message || "Error al cargar usuarios"));
  }, []);

  return (
    <div style={{padding:16}}>
      <h3>Usuarios</h3>
      {err && <div style={{color:"red"}}>{err}</div>}
      {!data ? null : (
        <table border="1" cellPadding="6" style={{borderCollapse:"collapse"}}>
          <thead>
            <tr><th>ID</th><th>Nombre</th><th>Email</th><th>Activo</th></tr>
          </thead>
          <tbody>
          {data.content?.map(u => (
            <tr key={u.id}>
              <td>{u.id}</td>
              <td>{u.nombre}</td>
              <td>{u.email}</td>
              <td>{String(u.activo)}</td>
            </tr>
          ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
