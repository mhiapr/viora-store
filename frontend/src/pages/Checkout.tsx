import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, Cart as CartType } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import { t } from "../i18n";

export default function Checkout() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [cart, setCart] = useState<CartType | null>(null);
  const [address, setAddress] = useState({
    recipientName: "",
    recipientPhone: "",
    province: "",
    city: "",
    postalCode: "",
    fullAddress: "",
  });
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [couponCode, setCouponCode] = useState("");
  const [couponMessage, setCouponMessage] = useState<string | null>(null);
  const [discount, setDiscount] = useState(0);
  const [appliedCoupon, setAppliedCoupon] = useState<string | null>(null);

  useEffect(() => {
    if (!user) return;
    api.cart().then((res) => setCart(res.data)).catch((err) => setError((err as Error).message));
  }, [user]);

  async function pay() {
    if (!cart || cart.items.length === 0) return;
    setLoading(true);
    setError(null);
    try {
      const order = await api.placeOrder({
        idempotencyKey: crypto.randomUUID(),
        shippingAddress: address,
        items: cart.items.map((item) => ({
          sku: item.sku,
          productTitle: item.sku,
          unitPriceAmount: item.unitPriceAmount,
          currency: item.currency,
          quantity: item.quantity,
        })),
      });
      const payment = await api.initiatePayment(order.data.id, order.data.totalAmount, order.data.currency);
      await api.paymentCallback(payment.data.id, true);
      if (appliedCoupon) {
        await api.redeemCoupon(appliedCoupon, order.data.id).catch(() => undefined);
      }
      navigate("/orders");
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function applyCoupon() {
    if (!cart || !couponCode.trim()) return;
    setCouponMessage(null);
    try {
      const res = await api.validateCoupon(couponCode.trim(), cart.totalAmount);
      if (res.data.applicable) {
        setDiscount(res.data.discountAmount);
        setAppliedCoupon(res.data.code);
        setCouponMessage(t("pages.Checkout.1", { "v0": (res.data.discountAmount.toLocaleString("fa-IR")) }));
      } else {
        setDiscount(0);
        setAppliedCoupon(null);
        setCouponMessage(t("pages.Checkout.2"));
      }
    } catch (err) {
      setCouponMessage((err as Error).message);
    }
  }

  if (!user) {
    navigate("/login");
    return null;
  }

  return (
    <div className="mx-auto max-w-2xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Checkout.3")}</h1>
      <div className="card p-6 space-y-3">
        <p className="font-medium">{t("pages.Checkout.4")}</p>
        {Object.entries({
          recipientName: t("pages.Checkout.5"),
          recipientPhone: t("pages.Checkout.6"),
          province: t("pages.Checkout.7"),
          city: t("pages.Checkout.8"),
          postalCode: t("pages.Checkout.9"),
          fullAddress: t("pages.Checkout.10"),
        }).map(([key, label]) => (
          <div key={key}>
            <label className="block text-sm mb-1">{label}</label>
            <input
              className="input"
              value={(address as Record<string, string>)[key]}
              onChange={(e) => setAddress((prev) => ({ ...prev, [key]: e.target.value }))}
            />
          </div>
        ))}
      </div>
      {error && <p className="text-red-600">{error}</p>}
      <div className="card p-4 space-y-2">
        <p className="font-medium">{t("pages.Checkout.11")}</p>
        <div className="flex gap-2">
          <input
            className="input"
            placeholder={t("pages.Checkout.12")}
            value={couponCode}
            onChange={(e) => setCouponCode(e.target.value)}
          />
          <button className="btn-outline" onClick={applyCoupon} disabled={!couponCode.trim()}>
            {t("pages.Checkout.13")}
          </button>
        </div>
        {couponMessage && <p className="text-sm text-slate-600">{couponMessage}</p>}
      </div>
      <div className="card p-4 flex items-center justify-between">
        <p className="font-medium">
          {t("pages.Checkout.14")}{" "}
          <span className="text-brand-700 font-bold">
            {cart
              ? `${(cart.totalAmount - discount).toLocaleString("fa-IR")} ${cart.currency}`
              : "-"}
          </span>
          {discount > 0 && (
            <span className="block text-xs text-emerald-600">
              {t("pages.Checkout.15")} {discount.toLocaleString("fa-IR")} {t("pages.Checkout.16")}
            </span>
          )}
        </p>
        <button className="btn" onClick={pay} disabled={loading || !cart || cart.items.length === 0}>
          {loading ? t("pages.Checkout.17") : t("pages.Checkout.18")}
        </button>
      </div>
    </div>
  );
}
