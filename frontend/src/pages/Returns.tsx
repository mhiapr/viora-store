import { useEffect, useState } from "react";
import { api, OrderResponse, ReturnRequestDetail } from "../api/client";
import { t } from "../i18n";

const STATUS_LABELS: Record<string, string> = {
  PENDING_REVIEW: t("pages.Returns.1"),
  APPROVED: t("pages.Returns.2"),
  REJECTED: t("pages.Returns.3"),
  ITEM_RECEIVED: t("pages.Returns.4"),
  QUALITY_CHECKED: t("pages.Returns.5"),
  REFUNDED: t("pages.Returns.6"),
};

export default function Returns() {
  const [orders, setOrders] = useState<OrderResponse[]>([]);
  const [returns, setReturns] = useState<ReturnRequestDetail[]>([]);
  const [orderId, setOrderId] = useState("");
  const [subOrderId, setSubOrderId] = useState("");
  const [itemId, setItemId] = useState("");
  const [quantity, setQuantity] = useState("1");
  const [reason, setReason] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = async () => {
    try {
      const [ordersRes, returnsRes] = await Promise.all([api.orders(), api.myReturns()]);
      setOrders(ordersRes.data);
      setReturns(returnsRes.data);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const order = orders.find((item) => item.id === orderId);
  const subOrder = order?.subOrders.find((item) => item.id === subOrderId);

  const submit = async () => {
    if (!orderId || !subOrderId || !itemId || !reason.trim()) {
      setError(t("pages.Returns.7"));
      return;
    }
    try {
      await api.createReturn({
        orderRefId: orderId,
        subOrderRefId: subOrderId,
        reason: reason.trim(),
        items: [{ orderItemRefId: itemId, quantity: Number(quantity) || 1 }],
      });
      setReason("");
      setItemId("");
      setQuantity("1");
      setMessage(t("pages.Returns.8"));
      setError(null);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-6 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Returns.9")}</h1>
      <div className="card p-5 space-y-3">
        <div className="grid md:grid-cols-2 gap-3">
          <select
            className="input"
            value={orderId}
            onChange={(e) => {
              setOrderId(e.target.value);
              setSubOrderId("");
              setItemId("");
            }}
          >
            <option value="">{t("pages.Returns.10")}</option>
            {orders.map((item) => (
              <option key={item.id} value={item.id}>
                {t("pages.Returns.11")} {item.id.slice(0, 8)} — {item.status}
              </option>
            ))}
          </select>
          <select
            className="input"
            value={subOrderId}
            onChange={(e) => {
              setSubOrderId(e.target.value);
              setItemId("");
            }}
            disabled={!order}
          >
            <option value="">{t("pages.Returns.12")}</option>
            {order?.subOrders.map((item) => (
              <option key={item.id} value={item.id}>
                {item.vendorRefId ? item.vendorRefId.slice(0, 8) : t("pages.Returns.13")} — {item.status}
              </option>
            ))}
          </select>
          <select
            className="input"
            value={itemId}
            onChange={(e) => setItemId(e.target.value)}
            disabled={!subOrder}
          >
            <option value="">{t("pages.Returns.14")}</option>
            {subOrder?.items.map((item) => (
              <option key={item.id} value={item.id}>
                {item.productTitle} ({item.sku}) × {item.quantity}
              </option>
            ))}
          </select>
          <input
            className="input"
            placeholder={t("pages.Returns.15")}
            value={quantity}
            onChange={(e) => setQuantity(e.target.value)}
          />
        </div>
        <textarea
          className="input min-h-24"
          placeholder={t("pages.Returns.16")}
          value={reason}
          onChange={(e) => setReason(e.target.value)}
        />
        <button className="btn" onClick={submit}>
          {t("pages.Returns.17")}
        </button>
        {error && <p className="text-red-600 text-sm">{error}</p>}
        {message && <p className="text-green-600 text-sm">{message}</p>}
      </div>

      <h2 className="text-lg font-semibold">{t("pages.Returns.18")}</h2>
      {returns.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.Returns.19")}</div>
      ) : (
        <div className="space-y-3">
          {returns.map((item) => (
            <div key={item.id} className="card p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{t("pages.Returns.20")} {item.id.slice(0, 8)}</p>
                <p className="text-sm text-slate-500">{item.reason}</p>
              </div>
              <div className="text-left text-sm">
                <p className="text-brand-600">{STATUS_LABELS[item.status] ?? item.status}</p>
                <p className="text-slate-500">
                  {new Date(item.createdAt).toLocaleDateString("fa-IR")}
                </p>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
