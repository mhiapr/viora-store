import { createContext, useContext, useEffect, useState, ReactNode } from "react";
import { api, clearTokens, getToken, setTokens, UserSummary } from "../api/client";

interface AuthState {
  user: UserSummary | null;
  loading: boolean;
  login: (phoneNumber: string, password: string) => Promise<void>;
  loginWithOtp: (phoneNumber: string, code: string) => Promise<void>;
  register: (phoneNumber: string, email: string, password: string, displayName?: string) => Promise<void>;
  logout: () => void;
  setUser: (user: UserSummary) => void;
  reload: () => Promise<void>;
}

const AuthContext = createContext<AuthState | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!getToken()) {
      setLoading(false);
      return;
    }
    api
      .profile()
      .then((res) => setUser(res.data))
      .catch(() => clearTokens())
      .finally(() => setLoading(false));
  }, []);

  async function login(phoneNumber: string, password: string) {
    const res = await api.login(phoneNumber, password);
    setTokens(res.data.accessToken, res.data.refreshToken);
    setUser(res.data.user);
  }

  async function loginWithOtp(phoneNumber: string, code: string) {
    const res = await api.otpLogin(phoneNumber, code);
    setTokens(res.data.accessToken, res.data.refreshToken);
    setUser(res.data.user);
  }

  async function register(phoneNumber: string, email: string, password: string, displayName?: string) {
    const res = await api.register(phoneNumber, email, password, displayName);
    setTokens(res.data.accessToken, res.data.refreshToken);
    setUser(res.data.user);
  }

  async function reload() {
    const res = await api.profile();
    setUser(res.data);
  }

  function logout() {
    clearTokens();
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, loginWithOtp, register, logout, setUser, reload }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used within AuthProvider");
  return ctx;
}
