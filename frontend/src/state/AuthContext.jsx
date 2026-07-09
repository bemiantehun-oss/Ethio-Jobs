import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { api, attachTokenInterceptor, setUnauthorizedHandler } from '../api/client.js';

const AuthContext = createContext(null);
const STORAGE_KEY = 'ethiojobs-auth';

function readStoredAuth() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY)) || {};
  } catch {
    return {};
  }
}

export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(readStoredAuth);

  const setTokens = (data) => {
    const next = {
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
      user: data.user,
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
    setAuth(next);
  };

  const logout = () => {
    localStorage.removeItem(STORAGE_KEY);
    setAuth({});
  };

  useEffect(() => {
    attachTokenInterceptor(() => readStoredAuth(), setTokens);
    setUnauthorizedHandler(logout);
  }, []);

  const login = async (payload) => {
    const response = await api.post('/auth/login', payload);
    setTokens(response.data);
    return response.data.user;
  };

  const register = async (payload) => {
    const response = await api.post('/auth/register', payload);
    return response.data;
  };

  const value = useMemo(
    () => ({
      ...auth,
      isAuthenticated: Boolean(auth.accessToken),
      login,
      register,
      logout,
      setTokens,
    }),
    [auth],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider');
  }
  return context;
}
