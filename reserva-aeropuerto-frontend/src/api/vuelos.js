import http from "./http";

export const getVuelos = () =>
  http.get("/vuelos").then(r => r.data);

// Admin (si tu backend expone estos)
export const adminListVuelos = () =>
  http.get("/admin/vuelos").then(r => r.data);

export const adminCreateVuelo = (payload) =>
  http.post("/admin/vuelos", payload).then(r => r.data);

export const adminUpdateVuelo = (id, payload) =>
  http.put(`/admin/vuelos/${id}`, payload).then(r => r.data);

export const adminDeleteVuelo = (id) =>
  http.delete(`/admin/vuelos/${id}`).then(r => r.data);
