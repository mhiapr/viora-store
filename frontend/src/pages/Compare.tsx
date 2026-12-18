import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ProductDetail } from "../api/client";
import { t } from "../i18n";

const KEY = "compare";
const LIMIT = 4;

export function readCompareList(): string[] {
  try {
    const raw = localStorage.getItem(KEY);
    const parsed = raw ? (JSON.parse(raw) as string[]) : [];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function toggleCompare(slug: string) {
  const list = readCompareList();
  if (list.includes(slug)) {
    localStorage.setItem(KEY, JSON.stringify(list.filter((item) => item !== slug)));
    return false;
  }
  const next = [slug, ...list].slice(0, LIMIT);
  localStorage.setItem(KEY, JSON.stringify(next));
  return true;
}

export default function Compare() {
  const [items, setItems] = useState<ProductDetail[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const slugs = readCompareList();
    Promise.all(slugs.map((slug) => api.product(slug).then((res) => res.data)))
      .then(setItems)
      .catch((err) => setError((err as Error).message));
  }, []);

  const remove = (slug: string) => {
    toggleCompare(slug);
    setItems((prev) => prev.filter((item) => item.slug !== slug));
  };

  const rows: { label: string; value: (item: ProductDetail) => string }[] = [
    {
      label: t("pages.Compare.1"),
      value: (item) => {
        const variant = item.variants.find((option) => option.active) ?? item.variants[0];
        return variant ? t("pages.Compare.2", { "v0": (variant.basePriceAmount.toLocaleString("fa-IR")) }) : t("pages.Compare.3");
      },
    },
    { label: t("pages.Compare.4"), value: (item) => item.category?.name ?? "-" },
    { label: t("pages.Compare.5"), value: (item) => item.brand?.name ?? "-" },
    {
      label: t("pages.Compare.6"),
      value: (item) => t("pages.Compare.7", { "v0": (item.variants.length.toLocaleString("fa-IR")) }),
    },
    {
      label: t("pages.Compare.8"),
      value: (item) =>
        item.variants
          .map((variant) => Object.values(variant.attributes).join(" / "))
          .filter(Boolean)
          .join(t("pages.Compare.9")) || "-",
    },
  ];

  return (
    <div className="max-w-6xl mx-auto px-4 py-10 space-y-6">
      <h1 className="text-2xl font-bold text-slate-900">{t("pages.Compare.10")}</h1>
      {error && <p className="text-red-600">{error}</p>}

      {items.length === 0 ? (
        <div className="card p-10 text-center space-y-3">
          <p className="text-slate-600">{t("pages.Compare.11")}</p>
          <Link to="/products" className="btn inline-block">
            {t("pages.Compare.12")}
          </Link>
        </div>
      ) : (
        <div className="card overflow-x-auto">
          <table className="w-full text-sm min-w-[36rem]">
            <thead>
              <tr>
                <th className="p-3 text-right text-slate-500">{t("pages.Compare.13")}</th>
                {items.map((item) => (
                  <th key={item.id} className="p-3 text-right">
                    <div className="space-y-2">
                      {item.images[0] && (
                        <img
                          src={item.images[0]}
                          alt={item.title}
                          className="h-28 w-24 rounded-xl object-cover"
                        />
                      )}
                      <Link to={`/products/${item.slug}`} className="block font-medium hover:text-brand-600">
                        {item.title}
                      </Link>
                      <button className="text-xs text-red-500" onClick={() => remove(item.slug)}>
                        {t("pages.Compare.14")}
                      </button>
                    </div>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map((row) => (
                <tr key={row.label} className="border-t border-slate-100">
                  <td className="p-3 text-slate-500">{row.label}</td>
                  {items.map((item) => (
                    <td key={item.id} className="p-3 text-slate-800">
                      {row.value(item)}
                    </td>
                  ))}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
