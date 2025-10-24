import http from "./http";

export const getMisReservas = (page=0, size=10) =>
  http.get(`/reservas?page=${page}&size=${size}`).then(r => r.data);

export const crearReserva = (idVuelo, idPasajero, precioTotal) =>
  http.post("/reservas", { idVuelo, idPasajero, precioTotal }).then(r => r.data);

export const asignarAsiento = (idReserva, asiento) =>
  http.put(`/reservas/${idReserva}/asiento`, { asiento }).then(r => r.data);

export const confirmarReserva = (idReserva) =>
  http.put(`/reservas/${idReserva}/confirmar`).then(r => r.data);

export const cancelarReserva = (idReserva) =>
  http.put(`/reservas/${idReserva}/cancelar`).then(r => r.data);

// Admin (si lo expones)
export const adminListReservas = (page=0, size=10) =>
  http.get(`/admin/reservas?page=${page}&size=${size}`).then(r => r.data);
