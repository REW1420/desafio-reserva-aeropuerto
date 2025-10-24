import React from "react";

export default function UserHome() {
  return (
    <div>
      <h1 style={{ marginBottom: 12 }}>Bienvenido 👋</h1>
      <p>Esta es tu área de usuario. Usa el menú izquierdo para:</p>
      <ul style={{ marginTop: 8, lineHeight: 1.8 }}>
        <li>Explorar <b>Vuelos</b> disponibles y reservar.</li>
        <li>Revisar <b>Mis reservas</b> y su estado.</li>
      </ul>
    </div>
  );
}
