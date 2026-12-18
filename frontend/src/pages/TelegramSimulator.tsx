import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api, TelegramDevMessage } from "../api/client";
import { t } from "../i18n";

export default function TelegramSimulator() {
  const [params] = useSearchParams();
  const code = (params.get("start") ?? "").trim();
  const phone = (params.get("phone") ?? "").trim();
  const [messages, setMessages] = useState<TelegramDevMessage[]>([]);
  const [linked, setLinked] = useState(false);
  const [started, setStarted] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!code) {
      setError(t("pages.TelegramSimulator.1"));
      return;
    }
    api
      .telegramDevStart(code)
      .then((res) => {
        if (!res.data.ok) {
          setError(res.data.message ?? t("pages.TelegramSimulator.2"));
          return;
        }
        setMessages(res.data.messages ?? []);
        setStarted(true);
      })
      .catch((err) => setError((err as Error).message));
  }, [code]);

  async function shareContact() {
    setError(null);
    setLoading(true);
    try {
      const res = await api.telegramDevContact(code, phone);
      if (!res.data.ok) {
        setError(res.data.message ?? t("pages.TelegramSimulator.3"));
        return;
      }
      setMessages(res.data.messages ?? []);
      setLinked(Boolean(res.data.linked));
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="mx-auto max-w-md px-4 py-8">
      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-xl">
        <div className="flex items-center gap-3 bg-sky-500 px-4 py-3 text-white">
          <span className="grid h-9 w-9 place-items-center rounded-full bg-white/20 text-lg">✈</span>
          <div>
            <p className="font-bold">{t("pages.TelegramSimulator.4")}</p>
            <p className="text-xs text-white/80">{t("pages.TelegramSimulator.5")}</p>
          </div>
        </div>
        <div className="min-h-[18rem] space-y-3 bg-slate-50 p-4">
          {messages.map((message, index) => (
            <div
              key={index}
              className="max-w-[85%] rounded-2xl rounded-tr-sm bg-white px-4 py-2 text-sm leading-7 text-slate-700 shadow-sm"
            >
              {message.text}
            </div>
          ))}
          {!started && !error && <p className="text-center text-xs text-slate-400">{t("pages.TelegramSimulator.6")}</p>}
          {error && <p className="rounded-xl bg-red-50 px-3 py-2 text-sm text-red-600">{error}</p>}
        </div>
        <div className="space-y-3 border-t border-slate-100 p-4">
          {!linked ? (
            <button className="btn w-full" onClick={shareContact} disabled={loading || !started}>
              {loading ? t("pages.TelegramSimulator.7") : t("pages.TelegramSimulator.8")}
            </button>
          ) : (
            <div className="rounded-xl bg-emerald-50 px-3 py-2 text-center text-sm text-emerald-700">
              {t("pages.TelegramSimulator.9")}
            </div>
          )}
          <Link to="/" className="btn-outline block w-full text-center">
            {t("pages.TelegramSimulator.10")}
          </Link>
        </div>
      </div>
    </div>
  );
}
