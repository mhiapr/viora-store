import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, Cart as CartType } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import { t } from "../i18n";

export default function Cart() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [cart, setCart] = useState<CartType | null>(null);
  const [error, setError] = useState<string | null>(null);

  function load() {
    if (!user) return;
    api
      .cart()
      .then((res) => setCart(res.data))
      .catch((err) => setError((err as Error).message));
  }

  useEffect(load, [user]);

  async function remove(itemId: string) {
    try {
      const res = await api.removeCartItem(itemId);
      setCart(res.data);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  if (!user) {
    return (
      <div className="card p-10 text-center">
        {t("pages.Cart.1")}
        <button className="btn block mx-auto mt-4" onClick={() => navigate("/login")}>
          {t("pages.Cart.2")}
        </button>
      </div>
    );
  }

  if (error) return <p className="text-red-600">{error}</p>;
  if (!cart) return <p className="text-slate-500">{t("pages.Cart.3")}</p>;

  return (
    <div className="mx-auto max-w-3xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Cart.4")}</h1>
      {cart.items.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.Cart.5")}</div>
      ) : (
        <>
          <div className="card divide-y divide-slate-100">
            {cart.items.map((item) => (
              <div key={item.id} className="p-4 flex items-center justify-between">
                <div>
                  <p className="font-medium">{item.sku}</p>
                  <p className="text-sm text-slate-500">{t("pages.Cart.6")} {item.quantity}</p>
                </div>
                <div className="flex items-center gap-4">
                  <p className="font-bold">
                    {item.lineTotal.toLocaleString("fa-IR")} {item.currency}
                  </p>
                  <button className="text-red-600 text-sm" onClick={() => remove(item.id)}>
                    {t("pages.Cart.7")}
                  </button>
                </div>
              </div>
            ))}
          </div>
          <div className="card p-4 flex items-center justify-between">
            <p className="font-medium">
              {t("pages.Cart.8")} <span className="text-brand-700 font-bold">
                {cart.totalAmount.toLocaleString("fa-IR")} {cart.currency}
              </span>
            </p>
            <button className="btn" onClick={() => navigate("/checkout")}>
              {t("pages.Cart.9")}
            </button>
          </div>
        </>
      )}
    </div>
  );
}
