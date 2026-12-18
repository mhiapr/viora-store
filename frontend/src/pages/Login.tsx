import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { api } from "../api/client";
import TelegramConnect from "../components/TelegramConnect";
import { t } from "../i18n";

export default function Login() {
  const { login, loginWithOtp } = useAuth();
  const navigate = useNavigate();
  const [mode, setMode] = useState<"password" | "otp">("password");
  const [phoneNumber, setPhoneNumber] = useState("");
  const [password, setPassword] = useState("");
  const [code, setCode] = useState("");
  const [codeSent, setCodeSent] = useState(false);
  const [channel, setChannel] = useState<string | null>(null);
  const [devCode, setDevCode] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await login(phoneNumber, password);
      navigate("/");
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function onRequestCode() {
    setError(null);
    if (!phoneNumber.trim()) {
      setError(t("pages.Login.1"));
      return;
    }
    setLoading(true);
    try {
      const res = await api.otpLoginRequest(phoneNumber.trim());
      setCodeSent(true);
      setChannel(res.data.channel ?? null);
      setDevCode(res.data.devCode ?? null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function onOtpLogin() {
    setError(null);
    setLoading(true);
    try {
      await loginWithOtp(phoneNumber.trim(), code.trim());
      navigate("/");
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="mx-4 mt-8 max-w-md card p-6 sm:mx-auto sm:p-8">
      <h1 className="text-2xl font-bold mb-4">{t("pages.Login.2")}</h1>
      <div className="mb-5 grid grid-cols-2 gap-2 rounded-xl bg-slate-100 p-1 text-sm">
        <button
          type="button"
          className={`rounded-lg py-2 ${mode === "password" ? "bg-white font-semibold shadow" : "text-slate-500"}`}
          onClick={() => setMode("password")}
        >
          {t("pages.Login.3")}
        </button>
        <button
          type="button"
          className={`rounded-lg py-2 ${mode === "otp" ? "bg-white font-semibold shadow" : "text-slate-500"}`}
          onClick={() => setMode("otp")}
        >
          {t("pages.Login.4")}
        </button>
      </div>
      {mode === "password" ? (
        <form onSubmit={onSubmit} className="space-y-4">
          <div>
            <label className="block text-sm mb-1">{t("pages.Login.5")}</label>
            <input
              className="input"
              placeholder="09123456789"
              value={phoneNumber}
              onChange={(e) => setPhoneNumber(e.target.value)}
              required
            />
          </div>
          <div>
            <label className="block text-sm mb-1">{t("pages.Login.6")}</label>
            <input
              className="input"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>
          {error && <p className="text-red-600 text-sm">{error}</p>}
          <button className="btn w-full" disabled={loading}>
            {loading ? t("pages.Login.7") : t("pages.Login.8")}
          </button>
        </form>
      ) : (
        <div className="space-y-4">
          <div>
            <label className="block text-sm mb-1">{t("pages.Login.9")}</label>
            <div className="flex gap-2">
              <input
                className="input"
                placeholder="09123456789"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
              />
              <button type="button" className="btn-outline shrink-0 px-3" onClick={onRequestCode} disabled={loading}>
                {codeSent ? t("pages.Login.10") : t("pages.Login.11")}
              </button>
            </div>
          </div>
          <TelegramConnect phoneNumber={phoneNumber} />
          {codeSent && (
            <div className="space-y-2 rounded-xl bg-brand-50 p-3">
              <label className="block text-sm text-brand-700">{t("pages.Login.12")}</label>
              <div className="flex gap-2">
                <input
                  className="input tracking-[0.4em]"
                  placeholder="-----"
                  maxLength={6}
                  value={code}
                  onChange={(e) => setCode(e.target.value)}
                />
                <button type="button" className="btn shrink-0 px-4" onClick={onOtpLogin} disabled={loading}>
                  {t("pages.Login.13")}
                </button>
              </div>
              {channel && (
                <p className="text-xs text-brand-700">
                  {channel === "TELEGRAM" ? t("pages.Login.14") : t("pages.Login.15")}
                </p>
              )}
              {devCode && <p className="text-xs text-accent-600">{t("pages.Login.16")} {devCode} {t("pages.Login.17")}</p>}
            </div>
          )}
          {error && <p className="text-red-600 text-sm">{error}</p>}
        </div>
      )}
      <p className="text-sm mt-4 text-center">
        {t("pages.Login.18")}{" "}
        <Link to="/register" className="text-brand-600 font-medium">
          {t("pages.Login.19")}
        </Link>
      </p>
    </div>
  );
}
