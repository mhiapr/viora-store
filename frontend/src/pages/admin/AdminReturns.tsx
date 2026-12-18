import { useEffect, useState } from "react";
import { api, ReturnRequestDetail } from "../../api/client";
import { t } from "../../i18n";

const STATUS_LABELS: Record<string, string> = {
  PENDING_REVIEW: t("pages.admin.AdminReturns.1"),
  APPROVED: t("pages.admin.AdminReturns.2"),
  REJECTED: t("pages.admin.AdminReturns.3"),
  ITEM_RECEIVED: t("pages.admin.AdminReturns.4"),
  QUALITY_CHECKED: t("pages.admin.AdminReturns.5"),
  REFUNDED: t("pages.admin.AdminReturns.6"),
};

export default function AdminReturns() {
  const [returns, setReturns] = useState<ReturnRequestDetail[]>([]);
  const [status, setStatus] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = () =>
    api
      .allReturns(status || undefined)
      .then((res) => setReturns(res.data))
      .catch((err) => setError((err as Error).message));

  useEffect(() => {
    load();
  }, [status]);

  const change = async (returnId: string, value: string) => {
    try {
      await api.changeReturnStatus(returnId, value);
      setMessage(t("pages.admin.AdminReturns.7"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const refund = async (returnId: string, method: string) => {
    try {
      await api.refundReturn(returnId, method);
      setMessage(t("pages.admin.AdminReturns.8"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-5">
      <div className="flex items-center justify-between">
        <h2 className="text-lg font-semibold">{t("pages.admin.AdminReturns.9")}</h2>
        <select className="input w-48" value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">{t("pages.admin.AdminReturns.10")}</option>
          {Object.entries(STATUS_LABELS).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
      </div>
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {message && <p className="text-green-600 text-sm">{message}</p>}
      {returns.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.admin.AdminReturns.11")}</div>
      ) : (
        <div className="space-y-3">
          {returns.map((item) => (
            <div key={item.id} className="card p-4 space-y-3">
              <div className="flex items-center justify-between">
                <div>
                  <p className="font-medium">{t("pages.admin.AdminReturns.12")} {item.id.slice(0, 8)}</p>
                  <p className="text-sm text-slate-500">{item.reason}</p>
                </div>
                <span className="text-sm text-brand-600">
                  {STATUS_LABELS[item.status] ?? item.status}
                </span>
              </div>
              <div className="flex flex-wrap gap-2">
                {["APPROVED", "REJECTED", "ITEM_RECEIVED", "QUALITY_CHECKED"].map((value) => (
                  <button
                    key={value}
                    className="btn-outline py-1 px-2"
                    onClick={() => change(item.id, value)}
                  >
                    {STATUS_LABELS[value]}
                  </button>
                ))}
                <button
                  className="btn py-1 px-2"
                  onClick={() => refund(item.id, "WALLET")}
                >
                  {t("pages.admin.AdminReturns.13")}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
