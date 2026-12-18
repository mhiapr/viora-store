import { useEffect, useState } from "react";
import { api, OrderResponse } from "../api/client";
import { t } from "../i18n";

const STATUS_LABELS: Record<string, string> = {
  AWAITING_PAYMENT: t("pages.Orders.1"),
  PAID: t("pages.Orders.2"),
  CANCELLED: t("pages.Orders.3"),
  PAYMENT_FAILED: t("pages.Orders.4"),
};

export default function Orders() {
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .orders()
      .then((res) => setOrders(res.data))
      .catch((err) => setError((err as Error).message));
  }, []);

  if (error) return <p className="text-red-600">{error}</p>;

  return (
    <div className="mx-auto max-w-3xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Orders.5")}</h1>
      {orders.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.Orders.6")}</div>
      ) : (
        <div className="space-y-3">
          {orders.map((order) => (
            <div key={order.id} className="card p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{t("pages.Orders.7")} {order.id.slice(0, 8)}</p>
                <p className="text-sm text-slate-500">
                  {new Date(order.createdAt).toLocaleDateString("fa-IR")}
                </p>
              </div>
              <div className="text-left">
                <p className="font-bold">
                  {order.totalAmount.toLocaleString("fa-IR")} {order.currency}
                </p>
                <p className="text-sm text-brand-600">{STATUS_LABELS[order.status] ?? order.status}</p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
