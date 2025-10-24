import http from "./http";

export const login = (email, password) =>
  http.post("/auth/login", { email, password }).then(r => r.data);

export const register = (nombre, email, password) =>
  http.post("/auth/register", { nombre, email, password }).then(r => r.data);
