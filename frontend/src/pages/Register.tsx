import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { api } from "../api/client";
import TelegramConnect from "../components/TelegramConnect";
import { t } from "../i18n";

export default function Register() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [phoneNumber, setPhoneNumber] = useState("");
  const [displayName, setDisplayName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [code, setCode] = useState("");
  const [codeSent, setCodeSent] = useState(false);
  const [verified, setVerified] = useState(false);
  const [devCode, setDevCode] = useState<string | null>(null);
  const [channel, setChannel] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  async function onRequestCode() {
    setError(null);
    if (!phoneNumber.trim()) {
      setError(t("pages.Register.1"));
      return;
    }
    setLoading(true);
    try {
      const res = await api.otpRequest(phoneNumber.trim());
      setCodeSent(true);
      setVerified(false);
      setDevCode(res.data.devCode ?? null);
      setChannel(res.data.channel ?? null);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function onVerifyCode() {
    setError(null);
    setLoading(true);
    try {
      const res = await api.otpVerify(phoneNumber.trim(), code.trim());
      if (!res.data.verified) {
        setError(t("pages.Register.2"));
        return;
      }
      setVerified(true);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    if (!verified) {
      setError(t("pages.Register.3"));
      return;
    }
    setLoading(true);
    try {
      await register(phoneNumber.trim(), email, password, displayName.trim() || undefined);
      navigate("/");
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="mx-4 mt-8 max-w-md card p-6 sm:mx-auto sm:p-8">
      <h1 className="mb-1 text-2xl font-bold text-brand-700">{t("pages.Register.4")}</h1>
      <p className="mb-6 text-sm text-slate-500">{t("pages.Register.5")}</p>
      <form onSubmit={onSubmit} className="space-y-4">
        <div>
          <label className="mb-1 block text-sm">{t("pages.Register.6")}</label>
          <div className="flex gap-2">
            <input
              className="input"
              placeholder="09123456789"
              value={phoneNumber}
              onChange={(e) => setPhoneNumber(e.target.value)}
              required
            />
            <button type="button" className="btn-outline shrink-0 px-3" onClick={onRequestCode} disabled={loading}>
              {codeSent ? t("pages.Register.7") : t("pages.Register.8")}
            </button>
          </div>
        </div>
        <TelegramConnect phoneNumber={phoneNumber} />
        {codeSent && (
          <div className="space-y-2 rounded-xl bg-brand-50 p-3">
            <label className="block text-sm text-brand-700">{t("pages.Register.9")}</label>
            <div className="flex gap-2">
              <input
                className="input tracking-[0.4em]"
                placeholder="-----"
                maxLength={6}
                value={code}
                onChange={(e) => setCode(e.target.value)}
              />
              <button type="button" className="btn shrink-0 px-4" onClick={onVerifyCode} disabled={loading || verified}>
                {verified ? t("pages.Register.10") : t("pages.Register.11")}
              </button>
            </div>
            {channel && !verified && (
              <p className="text-xs text-brand-700">
                {channel === "TELEGRAM" ? t("pages.Register.12") : t("pages.Register.13")}
              </p>
            )}
            {devCode && !verified && (
              <p className="text-xs text-accent-600">
                {t("pages.Register.14")} {devCode} {t("pages.Register.15")}
              </p>
            )}
          </div>
        )}
        <div>
          <label className="mb-1 block text-sm">{t("pages.Register.16")}</label>
          <input
            className="input"
            placeholder={t("pages.Register.17")}
            value={displayName}
            onChange={(e) => setDisplayName(e.target.value)}
          />
        </div>
        <div>
          <label className="mb-1 block text-sm">{t("pages.Register.18")}</label>
          <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </div>
        <div>
          <label className="mb-1 block text-sm">{t("pages.Register.19")}</label>
          <input
            className="input"
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={8}
          />
        </div>
        {error && <p className="text-sm text-red-600">{error}</p>}
        <button className="btn w-full" disabled={loading}>
          {loading ? t("pages.Register.20") : t("pages.Register.21")}
        </button>
      </form>
      <p className="mt-4 text-center text-sm">
        {t("pages.Register.22")}{" "}
        <Link to="/login" className="font-medium text-brand-600">
          {t("pages.Register.23")}
        </Link>
      </p>
    </div>
  );
}
