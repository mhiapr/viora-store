import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { api, ProductDetail, VariantResponse } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import { t } from "../i18n";

export default function QuickAddModal({ slug, onClose }: { slug: string; onClose: () => void }) {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [product, setProduct] = useState<ProductDetail | null>(null);
  const [selected, setSelected] = useState<VariantResponse | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    api
      .product(slug)
      .then((res) => {
        setProduct(res.data);
        setSelected(res.data.variants.find((variant) => variant.active) ?? res.data.variants[0] ?? null);
      })
      .catch((err) => setMessage((err as Error).message));
  }, [slug]);

  async function add() {
    if (!user) {
      navigate("/login");
      return;
    }
    if (!selected) return;
    try {
      await api.addToCart(selected.sku, 1, selected.basePriceAmount, selected.basePriceCurrency);
      setMessage(t("components.QuickAddModal.1"));
    } catch (err) {
      setMessage((err as Error).message);
    }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 px-4" onClick={onClose}>
      <div
        className="w-full max-w-md rounded-2xl bg-white p-5 shadow-2xl space-y-4"
        onClick={(event) => event.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-3">
          <p className="font-bold text-slate-800">{product?.title ?? t("components.QuickAddModal.2")}</p>
          <button className="text-slate-400" onClick={onClose}>
            ✕
          </button>
        </div>

        {product && (
          <>
            <div className="flex flex-wrap gap-2">
              {product.variants.map((variant) => (
                <button
                  key={variant.id}
                  onClick={() => setSelected(variant)}
                  className={`rounded-lg border px-3 py-2 text-sm ${
                    selected?.id === variant.id
                      ? "border-brand-600 bg-brand-50 text-brand-700"
                      : "border-slate-300"
                  }`}
                >
                  {Object.values(variant.attributes).join(" / ") || variant.sku}
                </button>
              ))}
            </div>
            {selected && (
              <p className="text-lg font-bold text-brand-700">
                {selected.basePriceAmount.toLocaleString("fa-IR")}{" "}
                {selected.basePriceCurrency === "IRR" ? t("components.QuickAddModal.3") : selected.basePriceCurrency}
              </p>
            )}
            <button className="btn w-full" onClick={add} disabled={!selected}>
              {t("components.QuickAddModal.4")}
            </button>
          </>
        )}

        {message && <p className="text-sm text-slate-600">{message}</p>}
      </div>
    </div>
  );
}
