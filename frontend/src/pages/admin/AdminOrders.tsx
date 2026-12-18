import { useCallback, useEffect, useState } from "react";
import { api, AdminOrderSummary } from "../../api/client";
import { t } from "../../i18n";

const statusLabels: Record<string, string> = {
  AWAITING_PAYMENT: t("pages.admin.AdminOrders.1"),
  PAYMENT_FAILED: t("pages.admin.AdminOrders.2"),
  PARTIALLY_PAID: t("pages.admin.AdminOrders.3"),
  PAID: t("pages.admin.AdminOrders.4"),
  CANCELLED: t("pages.admin.AdminOrders.5"),
};

export default function AdminOrders() {
  const [orders, setOrders] = useState<AdminOrderSummary[]>([]);
  const [status, setStatus] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = useCallback(() => {
    api
      .adminOrders({ status: status || undefined })
      .then((res) => setOrders(res.data))
      .catch((err) => setError((err as Error).message));
  }, [status]);

  useEffect(() => {
    load();
  }, [load]);

  async function changeStatus(orderId: string, next: string) {
    setBusyId(orderId);
    setError(null);
    try {
      await api.adminChangeOrderStatus(orderId, next);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-4">
      <select className="input md:w-56" value={status} onChange={(e) => setStatus(e.target.value)}>
        <option value="">{t("pages.admin.AdminOrders.6")}</option>
        {Object.entries(statusLabels).map(([value, label]) => (
          <option key={value} value={value}>
            {label}
          </option>
        ))}
      </select>
      {error && <p className="text-red-600">{error}</p>}
      <div className="card overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="text-right p-3">{t("pages.admin.AdminOrders.7")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminOrders.8")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminOrders.9")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminOrders.10")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminOrders.11")}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {orders.map((order) => (
              <tr key={order.id}>
                <td className="p-3 text-slate-500" title={order.id}>
                  {order.id.slice(0, 8)}
                </td>
                <td className="p-3 text-slate-500" title={order.userRefId}>
                  {order.userRefId.slice(0, 8)}
                </td>
                <td className="p-3">
                  {order.totalAmount.toLocaleString("fa-IR")} {order.currency}
                </td>
                <td className="p-3">{statusLabels[order.status] ?? order.status}</td>
                <td className="p-3">
                  <select
                    className="input py-1 text-xs"
                    value=""
                    disabled={busyId === order.id}
                    onChange={(e) => e.target.value && changeStatus(order.id, e.target.value)}
                  >
                    <option value="">{t("pages.admin.AdminOrders.12")}</option>
                    {Object.entries(statusLabels)
                      .filter(([value]) => value !== order.status)
                      .map(([value, label]) => (
                        <option key={value} value={value}>
                          {label}
                        </option>
                      ))}
                  </select>
                </td>
              </tr>
            ))}
            {orders.length === 0 && (
              <tr>
                <td colSpan={5} className="p-6 text-center text-slate-500">
                  {t("pages.admin.AdminOrders.13")}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
