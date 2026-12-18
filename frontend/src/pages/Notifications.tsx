import { useEffect, useState } from "react";
import { api, NotificationLog } from "../api/client";
import { t } from "../i18n";

export default function Notifications() {
  const [items, setItems] = useState<NotificationLog[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .myNotifications()
      .then((res) => setItems(res.data))
      .catch((err) => setError((err as Error).message));
  }, []);

  return (
    <div className="mx-auto max-w-3xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Notifications.1")}</h1>
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {items.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.Notifications.2")}</div>
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <div key={item.id} className="card p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{item.templateCode}</p>
                <p className="text-xs text-slate-500">
                  {item.channel} — {new Date(item.sentAt).toLocaleString("fa-IR")}
                </p>
              </div>
              <span className="text-sm text-brand-600">{item.status}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
