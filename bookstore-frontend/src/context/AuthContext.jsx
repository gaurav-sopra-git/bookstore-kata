import { createContext, useContext, useEffect, useState } from "react";
import { resetCsrf, setUnauthorizedHandler } from "../api/client";
import { authApi } from "../api/endpoints";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(undefined);

  useEffect(() => {
    setUnauthorizedHandler(() => setUser(null));
    const controller = new AbortController();

    authApi.me(controller.signal).then(setUser, (error) => {
      if (error.name !== "AbortError") setUser(null);
    });
    return () => {
      controller.abort();
      setUnauthorizedHandler(null);
    };
  }, []);

  async function login({ email, password }) {
    await authApi.login({ email, password });
    resetCsrf();
    setUser(await authApi.me());
  }

  async function register(details) {
    await authApi.register(details);
    await login(details);
  }

  async function logout() {
    try {
      await authApi.logout();
    } finally {
      resetCsrf();
      setUser(null);
    }
  }

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
