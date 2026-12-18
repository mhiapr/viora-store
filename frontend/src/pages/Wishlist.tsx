import { useEffect, useState } from "react";
import { api, WishlistItem } from "../api/client";
import { t } from "../i18n";

export default function Wishlist() {
  const [items, setItems] = useState<WishlistItem[]>([]);
  const [sku, setSku] = useState("");
  const [error, setError] = useState<string | null>(null);

  const load = () =>
    api
      .wishlist()
      .then((res) => setItems(res.data))
      .catch((err) => setError((err as Error).message));

  useEffect(() => {
    load();
  }, []);

  const add = async () => {
    if (!sku.trim()) return;
    try {
      await api.addWishlist(sku.trim());
      setSku("");
      setError(null);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const remove = async (value: string) => {
    try {
      await api.removeWishlist(value);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Wishlist.1")}</h1>
      <div className="card p-4 flex gap-3">
        <input
          className="input flex-1"
          placeholder={t("pages.Wishlist.2")}
          value={sku}
          onChange={(e) => setSku(e.target.value)}
        />
        <button className="btn" onClick={add}>
          {t("pages.Wishlist.3")}
        </button>
      </div>
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {items.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">{t("pages.Wishlist.4")}</div>
      ) : (
        <div className="space-y-3">
          {items.map((item) => (
            <div key={item.id} className="card p-4 flex items-center justify-between">
              <div>
                <p className="font-medium">{item.sku}</p>
                <p className="text-xs text-slate-500">
                  {new Date(item.addedAt).toLocaleDateString("fa-IR")}
                </p>
              </div>
              <button className="btn-outline py-1 px-3" onClick={() => remove(item.sku)}>
                {t("pages.Wishlist.5")}
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
