import React from "react";
import Flights from "./Flights";
import MyReservations from "./MyReservations";
import "../../styles/admin.css";

export default function UserDashboard(){
  return (
    <div className="admin-wrap">
      <div className="admin-container">
        <div style={{display:"grid", gap:16}}>
          <div className="admin-card">
            <div className="admin-card__head">
              <div className="admin-card__title">Vuelos disponibles</div>
            </div>
            <div style={{padding:16}}>
              <Flights embedded />
            </div>
          </div>

          <div className="admin-card">
            <div className="admin-card__head">
              <div className="admin-card__title">Mis reservas</div>
            </div>
            <div style={{padding:16}}>
              <MyReservations embedded />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
