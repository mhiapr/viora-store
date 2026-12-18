import { useEffect, useState } from "react";
import { api } from "../../api/client";
import { t } from "../../i18n";

export default function AdminTelegram() {
  const [status, setStatus] = useState<{ configured: boolean; botUsername: string; linkedCount: number } | null>(null);
  const [message, setMessage] = useState("");
  const [result, setResult] = useState<{ sent: number; total: number } | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api
      .adminTelegramStatus()
      .then((res) => setStatus(res.data))
      .catch((err) => setError((err as Error).message));
  }, []);

  async function send() {
    setError(null);
    setResult(null);
    if (!message.trim()) {
      setError(t("pages.admin.AdminTelegram.1"));
      return;
    }
    setLoading(true);
    try {
      const res = await api.adminTelegramBroadcast(message.trim());
      setResult(res.data);
      setMessage("");
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="space-y-6">
      <div className="card p-6 space-y-2">
        <h2 className="text-lg font-bold">{t("pages.admin.AdminTelegram.2")}</h2>
        {status ? (
          <div className="text-sm text-slate-600 space-y-1">
            <p>
              {t("pages.admin.AdminTelegram.3")}{" "}
              <span className={status.configured ? "text-emerald-600 font-semibold" : "text-red-600 font-semibold"}>
                {status.configured ? t("pages.admin.AdminTelegram.4") : t("pages.admin.AdminTelegram.5")}
              </span>
            </p>
            <p>{t("pages.admin.AdminTelegram.6")} {status.botUsername ? `@${status.botUsername}` : t("pages.admin.AdminTelegram.7")}</p>
            <p>{t("pages.admin.AdminTelegram.8")} {status.linkedCount.toLocaleString("fa-IR")}</p>
          </div>
        ) : (
          <p className="text-sm text-slate-500">{t("pages.admin.AdminTelegram.9")}</p>
        )}
      </div>

      <div className="card p-6 space-y-3">
        <h2 className="text-lg font-bold">{t("pages.admin.AdminTelegram.10")}</h2>
        <textarea
          className="input min-h-32"
          placeholder={t("pages.admin.AdminTelegram.11")}
          value={message}
          onChange={(e) => setMessage(e.target.value)}
        />
        {error && <p className="text-sm text-red-600">{error}</p>}
        {result && (
          <p className="text-sm text-emerald-700">
            {t("pages.admin.AdminTelegram.12")} {result.sent.toLocaleString("fa-IR")} {t("pages.admin.AdminTelegram.13")} {result.total.toLocaleString("fa-IR")} {t("pages.admin.AdminTelegram.14")}
          </p>
        )}
        <button className="btn" onClick={send} disabled={loading}>
          {loading ? t("pages.admin.AdminTelegram.15") : t("pages.admin.AdminTelegram.16")}
        </button>
      </div>
    </div>
  );
}
