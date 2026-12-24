import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { authService, SESSION_EXPIRED_EVENT, sessionStore } from '../lib/api';
import type { LoginPayload, RegisterPayload, UserSummary } from '../types';

interface AuthState {
  user: UserSummary | null;
  isAuthenticated: boolean;
  login: (payload: LoginPayload) => Promise<void>;
  register: (payload: RegisterPayload) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(() =>
    sessionStore.getToken() ? sessionStore.getUser() : null,
  );

  const logout = useCallback(() => {
    sessionStore.clear();
    setUser(null);
  }, []);

  useEffect(() => {
    const handler = () => setUser(null);
    window.addEventListener(SESSION_EXPIRED_EVENT, handler);
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, handler);
  }, []);

  const login = useCallback(async (payload: LoginPayload) => {
    const auth = await authService.login(payload);
    sessionStore.save(auth);
    setUser(auth.user);
  }, []);

  const register = useCallback(async (payload: RegisterPayload) => {
    const auth = await authService.register(payload);
    sessionStore.save(auth);
    setUser(auth.user);
  }, []);

  const value = useMemo(
    () => ({ user, isAuthenticated: user !== null, login, register, logout }),
    [user, login, register, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
