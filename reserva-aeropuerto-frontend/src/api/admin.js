import http from "./http";

export const adminListUsuarios = (page=0, size=10) =>
  http.get(`/admin/usuarios?page=${page}&size=${size}`).then(r => r.data);
