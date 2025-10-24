// import React, { createContext, useContext, useMemo, useState, useEffect } from "react";

// const AuthContext = createContext();

// export function AuthProvider({ children }) {
//   const [token, setToken] = useState(localStorage.getItem("token") || "");
//   const [email, setEmail]   = useState(localStorage.getItem("email") || "");
//   const [roles, setRoles]   = useState(
//     localStorage.getItem("roles") ? JSON.parse(localStorage.getItem("roles")) : []
//   );

//   const isAdmin = useMemo(
//     () => (roles || []).some(r => r === "ADMIN" || r === "ROLE_ADMIN" || r?.includes("ADMIN")),
//     [roles]
//   );

//   function login({ token, email, roles }) {
//     setToken(token || "");
//     setEmail(email || "");
//     setRoles(Array.isArray(roles) ? roles : []);
//     localStorage.setItem("token", token || "");
//     localStorage.setItem("email", email || "");
//     localStorage.setItem("roles", JSON.stringify(Array.isArray(roles) ? roles : []));
//   }

//   function logout() {
//     setToken("");
//     setEmail("");
//     setRoles([]);
//     localStorage.removeItem("token");
//     localStorage.removeItem("email");
//     localStorage.removeItem("roles");
//   }

//   // refrescar roles/token si se abre en otra pestaña
//   useEffect(() => {
//     const onStorage = () => {
//       setToken(localStorage.getItem("token") || "");
//       setEmail(localStorage.getItem("email") || "");
//       setRoles(
//         localStorage.getItem("roles") ? JSON.parse(localStorage.getItem("roles")) : []
//       );
//     };
//     window.addEventListener("storage", onStorage);
//     return () => window.removeEventListener("storage", onStorage);
//   }, []);

//   const value = { token, email, roles, isAdmin, login, logout };
//   return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
// }

// export function useAuth() {
//   return useContext(AuthContext);
// }



import React, { createContext, useContext, useEffect, useMemo, useState } from "react";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => {
    try {
      const raw = localStorage.getItem("auth");
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const isAuthenticated = !!auth?.token;

  // Normaliza roles venidos del backend (["ADMIN"] o ["ROLE_ADMIN"])
  const roles = useMemo(() => {
    const r = auth?.roles || [];
    return Array.isArray(r) ? r : [];
  }, [auth]);

  const isAdmin = useMemo(() => {
    return roles.includes("ADMIN") || roles.includes("ROLE_ADMIN");
  }, [roles]);

  function login({ token, email, roles }) {
    const payload = { token, email, roles: Array.isArray(roles) ? roles : [] };
    localStorage.setItem("auth", JSON.stringify(payload));
    setAuth(payload);
  }

  function logout() {
    localStorage.removeItem("auth");
    setAuth(null);
  }

  const value = { token: auth?.token || null, email: auth?.email || "", roles, isAdmin, isAuthenticated, login, logout };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
