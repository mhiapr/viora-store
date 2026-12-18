import { Link } from "react-router-dom";
import { useState } from "react";
import { ProductSummary } from "../api/client";
import SpotlightCard from "./ui/SpotlightCard";
import QuickAddModal from "./QuickAddModal";
import { readCompareList, toggleCompare } from "../pages/Compare";
import { t } from "../i18n";

export default function ProductCard({ product, badge }: { product: ProductSummary; badge?: string }) {
  const [quickAdd, setQuickAdd] = useState(false);
  const [inCompare, setInCompare] = useState(() => readCompareList().includes(product.slug));

  const onToggleCompare = () => {
    setInCompare(toggleCompare(product.slug));
  };

  return (
    <SpotlightCard className="bg-white border border-slate-100 overflow-hidden">
      <Link to={`/products/${product.slug}`} className="group block">
        <div className="relative aspect-[3/4] bg-slate-100 overflow-hidden">
          {product.primaryImageUrl ? (
            <img
              src={product.primaryImageUrl}
              alt={product.title}
              className="w-full h-full object-cover group-hover:scale-110 transition duration-700"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center text-slate-400 text-sm">{t("components.ProductCard.1")}</div>
          )}
          <div className="absolute inset-0 bg-gradient-to-t from-black/35 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition" />
          {badge && (
            <span className="absolute top-3 right-3 bg-accent-500 text-white text-xs px-2 py-1 rounded-full shadow">
              {badge}
            </span>
          )}
          <span className="absolute bottom-3 left-3 rounded-full bg-white/90 px-3 py-1 text-[11px] text-brand-700 opacity-0 translate-y-2 group-hover:opacity-100 group-hover:translate-y-0 transition">
            {t("components.ProductCard.2")}
          </span>
        </div>
        <div className="p-3">
          <h2 className="font-medium text-sm line-clamp-2 min-h-[2.5rem]">{product.title}</h2>
          <p className="text-brand-700 font-bold mt-2 text-sm">
            {product.minPriceAmount != null
              ? `${product.minPriceAmount.toLocaleString("fa-IR")} ${product.currency === "IRR" ? t("components.ProductCard.7") : product.currency}`
              : t("components.ProductCard.3")}
          </p>
        </div>
      </Link>
      <div className="flex gap-2 px-3 pb-3">
        <button className="btn-outline flex-1 py-1.5 text-xs" onClick={() => setQuickAdd(true)}>
          {t("components.ProductCard.7")}
        </button>
        <button
          className={`py-1.5 px-3 text-xs rounded-xl border transition ${
            inCompare ? "border-brand-600 bg-brand-50 text-brand-700" : "border-slate-200 text-slate-600"
          }`}
          onClick={onToggleCompare}
        >
          {inCompare ? t("components.ProductCard.7") : t("components.ProductCard.6")}
        </button>
      </div>
      {quickAdd && <QuickAddModal slug={product.slug} onClose={() => setQuickAdd(false)} />}
    </SpotlightCard>
  );
}
