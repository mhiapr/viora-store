import { useEffect, useRef, useState } from "react";
import { api, TelegramLinkStartResult } from "../api/client";
import { t } from "../i18n";

interface Props {
  phoneNumber: string;
  onLinked?: () => void;
}

export default function TelegramConnect({ phoneNumber, onLinked }: Props) {
  const [result, setResult] = useState<TelegramLinkStartResult | null>(null);
  const [linked, setLinked] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const timer = useRef<number | null>(null);

  useEffect(() => {
    const phone = phoneNumber.trim();
    if (!phone) {
      return;
    }
    api
      .telegramLinkStatus(phone)
      .then((res) => setLinked(res.data.linked))
      .catch(() => undefined);
  }, [phoneNumber]);

  useEffect(
    () => () => {
      if (timer.current !== null) {
        window.clearInterval(timer.current);
      }
    },
    [],
  );

  async function start() {
    setError(null);
    const phone = phoneNumber.trim();
    if (!phone) {
      setError(t("components.TelegramConnect.1"));
      return;
    }
    setLoading(true);
    try {
      const res = await api.telegramLinkStart(phone);
      if (!res.data.configured) {
        setError(t("components.TelegramConnect.2"));
        return;
      }
      setResult(res.data);
      if (timer.current !== null) {
        window.clearInterval(timer.current);
      }
      timer.current = window.setInterval(async () => {
        try {
          const status = await api.telegramLinkStatus(phone);
          if (status.data.linked) {
            setLinked(true);
            if (timer.current !== null) {
              window.clearInterval(timer.current);
            }
            onLinked?.();
          }
        } catch {
          return;
        }
      }, 3000);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  if (linked) {
    return (
      <div className="rounded-xl border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-700">
        {t("components.TelegramConnect.3")}
      </div>
    );
  }

  return (
    <div className="space-y-2 rounded-xl border border-sky-200 bg-sky-50 p-3">
      <div className="flex items-center justify-between gap-2">
        <p className="text-sm text-sky-800">{t("components.TelegramConnect.4")}</p>
        <button type="button" className="btn-outline shrink-0 px-3 py-1 text-xs" onClick={start} disabled={loading}>
          {loading ? "..." : t("components.TelegramConnect.5")}
        </button>
      </div>
      {result && (
        <div className="space-y-2 text-xs text-sky-900">
          {result.deepLink ? (
            <a className="btn inline-block px-3 py-1 text-xs" href={result.deepLink} target="_blank" rel="noreferrer">
              {result.deepLink.startsWith("/") ? t("components.TelegramConnect.6") : t("components.TelegramConnect.7")}
            </a>
          ) : (
            <p>
              {t("components.TelegramConnect.8")} <span className="font-semibold">@{result.botUsername}</span> {t("components.TelegramConnect.9")}{" "}
              <span className="font-mono">/start {result.code}</span> {t("components.TelegramConnect.10")}
            </p>
          )}
          <p>
            {t("components.TelegramConnect.11")}
          </p>
        </div>
      )}
      {error && <p className="text-xs text-red-600">{error}</p>}
    </div>
  );
}
