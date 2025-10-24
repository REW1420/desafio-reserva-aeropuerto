// const API = import.meta.env.VITE_API_URL || "http://localhost:8080";

// /**
//  * Llama a la API usando fetch con manejo automático de token JWT.
//  */
// export async function apiFetch(path, options = {}) {
//   const token = localStorage.getItem("token") || "";
//   const headers = {
//     "Content-Type": "application/json",
//     ...(token ? { Authorization: `Bearer ${token}` } : {}),
//     ...(options.headers || {}),
//   };

//   const res = await fetch(`${API}${path}`, { ...options, headers });
//   if (!res.ok) {
//     const txt = await res.text();
//     throw new Error(txt || `HTTP ${res.status}`);
//   }

//   // Si el servidor devuelve JSON lo parsea
//   const ct = res.headers.get("content-type") || "";
//   return ct.includes("application/json") ? res.json() : res.text();
// }

// /**
//  * Convierte una respuesta paginada ({ content: [...] }) o lista a un simple array.
//  */
// export function asList(data) {
//   if (!data) return [];
//   if (Array.isArray(data)) return data;
//   if (typeof data === "object" && data.content) return data.content;
//   return [];
// }

// /**
//  * Hook de utilidad para CRUD genérico (list, create, update, remove).
//  *  Ejemplo:
//  *    const { list, create, update, remove } = useCrud("/admin/paises");
//  */
// export function useCrud(baseUrl) {
//   async function list() {
//     const data = await apiFetch(`${baseUrl}?page=0&size=200`);
//     return asList(data);
//   }
//   async function create(payload) {
//     return apiFetch(baseUrl, {
//       method: "POST",
//       body: JSON.stringify(payload),
//     });
//   }
//   async function update(id, payload) {
//     return apiFetch(`${baseUrl}/${id}`, {
//       method: "PUT",
//       body: JSON.stringify(payload),
//     });
//   }
//   async function remove(id) {
//     return apiFetch(`${baseUrl}/${id}`, { method: "DELETE" });
//   }

//   return { list, create, update, remove };
// }



// src/services/api.js
// src/services/api.js
// src/services/api.js
const API = import.meta.env.VITE_API_URL || "http://localhost:8080";

// --- Auth helpers ---
function getToken() {
  try {
    const raw = localStorage.getItem("auth");
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    return parsed?.token || null;
  } catch {
    return null;
  }
}

function buildHeaders(extra = {}) {
  const headers = { "Content-Type": "application/json", ...extra };
  const token = getToken();
  if (token) headers["Authorization"] = `Bearer ${token}`;
  return headers;
}

// --- apiFetch: usado en admin/usuario ---
export async function apiFetch(path, opts = {}) {
  const url = path.startsWith("http") ? path : `${API}${path}`;
  const options = {
    method: opts.method || "GET",
    headers: buildHeaders(opts.headers),
    body: opts.body
      ? (typeof opts.body === "string" ? opts.body : JSON.stringify(opts.body))
      : undefined,
  };

  const res = await fetch(url, options);
  if (!res.ok) {
    let msg = "";
    try { msg = (await res.json()).message || ""; } catch {
      try { msg = await res.text(); } catch {}
    }
    // eslint-disable-next-line no-console
    console.error("API ERROR", res.status, "on", path + ":", msg);
    throw new Error(msg || `HTTP ${res.status}`);
  }
  if (res.status === 204) return null;

  const ct = res.headers.get("content-type") || "";
  if (ct.includes("application/json")) return res.json();
  return res.text();
}

// --- Atajos estilo axios-lite ---
export const api = {
  get: (path) => apiFetch(path),
  post: (path, body) => apiFetch(path, { method: "POST", body }),
  put: (path, body) => apiFetch(path, { method: "PUT", body }),
  patch: (path, body) => apiFetch(path, { method: "PATCH", body }),
  delete: (path) => apiFetch(path, { method: "DELETE" }),
};

// --- Normalizador de páginas a lista ---
export function asList(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.content)) return data.content;
  return [];
}

// --- Hook CRUD genérico (admin) ---
export function useCrud(basePath) {
  const list = async (page = 0, size = 100) => {
    const data = await api.get(`${basePath}?page=${page}&size=${size}`);
    return asList(data);
  };
  const create = (payload) => api.post(basePath, payload);
  const update = (id, payload) => api.put(`${basePath}/${id}`, payload);
  const remove = (id) => api.delete(`${basePath}/${id}`);
  const get = (id) => api.get(`${basePath}/${id}`);

  return { list, create, update, remove, get };
}

// --- DEFAULT EXPORT para código viejo que hacía `import api from ...` ---
export default { apiFetch, api, asList, useCrud };
