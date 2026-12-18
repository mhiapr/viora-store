import { useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api, ProductDetail as ProductDetailData, ProductSummary } from "../api/client";
import ProductCard from "../components/ProductCard";
import { banners } from "../data/gallery";
import { ProductSkeletonGrid } from "../components/Skeleton";
import { useRecentlyViewed } from "../hooks/useRecentlyViewed";
import { t } from "../i18n";

interface CategoryOption {
  id: string;
  name: string;
  slug: string;
}

const quickTabs = [
  { slug: "", label: t("pages.Products.1") },
  { slug: "mens", label: t("pages.Products.2") },
  { slug: "womens", label: t("pages.Products.3") },
  { slug: "kids", label: t("pages.Products.4") },
];

const genderByCategory: Record<string, string> = {
  mens: t("pages.Products.5"),
  womens: t("pages.Products.6"),
  kids: t("pages.Products.7"),
};

export default function Products() {
  const [searchParams, setSearchParams] = useSearchParams();
  const categorySlug = searchParams.get("category") ?? "";
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [categories, setCategories] = useState<CategoryOption[]>([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [listening, setListening] = useState(false);
  const [voiceNote, setVoiceNote] = useState<string | null>(null);
  const [aiResults, setAiResults] = useState<ProductSummary[] | null>(null);
  const [aiNote, setAiNote] = useState<string | null>(null);
  const [aiLoading, setAiLoading] = useState(false);
  const { slugs: recentSlugs, clear: clearRecent } = useRecentlyViewed();
  const [recent, setRecent] = useState<ProductSummary[]>([]);

  const runAiSearch = async (query: string) => {
    const text = query.trim();
    if (!text) return;
    setAiLoading(true);
    setAiNote(null);
    try {
      const res = await api.aiSearch({ query: text, gender: genderByCategory[categorySlug] });
      setAiResults(res.data.items);
      setAiNote(res.data.rationale);
    } catch (err) {
      setAiNote((err as Error).message);
      setAiResults([]);
    } finally {
      setAiLoading(false);
    }
  };

  const startVoiceSearch = () => {
    const speechWindow = window as unknown as { webkitSpeechRecognition?: new () => any; SpeechRecognition?: new () => any };
    const Recognition = speechWindow.SpeechRecognition ?? speechWindow.webkitSpeechRecognition;
    if (!Recognition) {
      setVoiceNote(t("pages.Products.8"));
      return;
    }
    const recognition = new Recognition();
    recognition.lang = "fa-IR";
    recognition.onresult = (event: { results?: { 0?: { 0?: { transcript?: string } } } }) => {
      const transcript = event.results?.[0]?.[0]?.transcript ?? "";
      setSearch(transcript);
      runAiSearch(transcript);
    };
    recognition.onerror = () => {
      setVoiceNote(t("pages.Products.9"));
      setListening(false);
    };
    recognition.onend = () => setListening(false);
    setVoiceNote(null);
    setListening(true);
    recognition.start();
  };

  useEffect(() => {
    api.categories().then((res) => setCategories(res.data)).catch(() => undefined);
  }, []);

  useEffect(() => {
    if (recentSlugs.length === 0) {
      setRecent([]);
      return;
    }
    let active = true;
    Promise.all(recentSlugs.map((slug) => api.product(slug).then((res) => res.data).catch(() => null))).then(
      (data) => {
        if (!active) return;
        setRecent(
          data
            .filter((item): item is ProductDetailData => item !== null)
            .map((item) => ({
              id: item.id,
              title: item.title,
              slug: item.slug,
              status: item.status,
              categoryId: item.category?.id ?? "",
              brandId: item.brand?.id ?? null,
              primaryImageUrl: item.images[0] ?? null,
              minPriceAmount: item.variants[0]?.basePriceAmount ?? null,
              currency: "IRR",
            })),
        );
      },
    );
    return () => {
      active = false;
    };
  }, [recentSlugs]);

  const categoryId = useMemo(
    () => categories.find((category) => category.slug === categorySlug)?.id ?? "",
    [categories, categorySlug],
  );

  useEffect(() => {
    setLoading(true);
    api
      .products({ search, categoryId: categoryId || undefined, size: 24 })
      .then((res) => setProducts(res.data))
      .catch((err) => setError((err as Error).message))
      .finally(() => setLoading(false));
  }, [search, categoryId]);

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 space-y-6">
      <div className="rounded-2xl bg-gradient-to-l from-brand-50 to-[#fbe9d6] border border-brand-100 p-6">
        <h1 className="text-2xl font-bold text-brand-700">{t("pages.Products.10")}</h1>
        <p className="text-sm text-slate-600 mt-1">{t("pages.Products.11")}</p>
      </div>

      {recent.length > 0 && (
        <section className="space-y-3">
          <div className="flex items-center justify-between">
            <h2 className="font-bold text-slate-800">{t("pages.Products.12")}</h2>
            <button className="text-xs text-slate-500 hover:text-brand-600" onClick={clearRecent}>
              {t("pages.Products.13")}
            </button>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            {recent.map((item) => (
              <ProductCard key={item.id} product={item} />
            ))}
          </div>
        </section>
      )}

      <Link to="/collection" className="group relative block overflow-hidden rounded-2xl">
        <img src={banners[1]} alt={t("pages.Products.14")} className="w-full h-40 md:h-52 object-cover group-hover:scale-105 transition duration-500" />
        <div className="absolute inset-0 bg-gradient-to-l from-black/55 to-transparent flex items-center">
          <div className="p-6 text-white">
            <p className="font-bold text-lg">{t("pages.Products.15")}</p>
            <p className="text-white/85 text-sm">{t("pages.Products.16")}</p>
          </div>
        </div>
      </Link>

      <div className="flex flex-wrap items-center gap-2">
        {quickTabs.map((tab) => {
          const active = categorySlug === tab.slug;
          return (
            <button
              key={tab.slug || "all"}
              onClick={() => setSearchParams(tab.slug ? { category: tab.slug } : {})}
              className={`chip ${
                active ? "bg-brand-600 text-white" : "bg-white border border-slate-200 text-slate-600 hover:border-brand-300"
              } px-4 py-2`}
            >
              {tab.label}
            </button>
          );
        })}
      </div>

      <div className="flex flex-col md:flex-row gap-3 md:items-center md:justify-between">
        <div className="flex gap-2 w-full md:max-w-xl">
          <input
            className="input flex-1"
            placeholder={t("pages.Products.17")}
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setAiResults(null);
            }}
            onKeyDown={(e) => {
              if (e.key === "Enter") runAiSearch(search);
            }}
          />
          <button
            className="rounded-xl border border-brand-200 bg-brand-50 px-3 py-2 text-sm text-brand-700 hover:bg-brand-100"
            aria-label={t("pages.Products.18")}
            onClick={() => runAiSearch(search)}
            disabled={aiLoading || !search.trim()}
          >
            ✨
          </button>
          <button
            className={`rounded-xl border px-3 py-2 text-sm ${listening ? "border-brand-600 bg-brand-50 text-brand-700" : "border-slate-200 text-slate-600"}`}
            aria-label="voice-search"
            onClick={startVoiceSearch}
          >
            🎤
          </button>
        </div>
        <select className="input md:max-w-xs" value={categorySlug} onChange={(e) => setSearchParams(e.target.value ? { category: e.target.value } : {})}>
          <option value="">{t("pages.Products.19")}</option>
          {categories.map((category) => (
            <option key={category.id} value={category.slug}>
              {category.name}
            </option>
          ))}
        </select>
      </div>

      {error && <p className="text-red-600">{error}</p>}
      {voiceNote && <p className="text-sm text-slate-500">{voiceNote}</p>}

      {(aiResults !== null || aiLoading) && (
        <section className="rounded-2xl border border-brand-100 bg-gradient-to-l from-brand-50/70 to-white p-4 space-y-3">
          <div className="flex items-center justify-between gap-2">
            <div>
              <p className="font-bold text-brand-700">{t("pages.Products.20")}</p>
              {aiNote && <p className="text-xs text-slate-500 mt-1">{aiNote}</p>}
            </div>
            <button className="text-xs text-slate-500 hover:text-brand-600" onClick={() => setAiResults(null)}>
              {t("pages.Products.21")}
            </button>
          </div>
          {aiLoading ? (
            <p className="text-sm text-slate-500">{t("pages.Products.22")}</p>
          ) : aiResults && aiResults.length > 0 ? (
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              {aiResults.map((product) => (
                <ProductCard key={product.id} product={product} />
              ))}
            </div>
          ) : (
            <p className="text-sm text-slate-500">{t("pages.Products.23")}</p>
          )}
        </section>
      )}

      {loading ? (
        <ProductSkeletonGrid />
      ) : products.length === 0 ? (
        <div className="card p-10 text-center text-slate-500">
          {t("pages.Products.24")}
        </div>
      ) : (
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-5">
          {products.map((product) => (
            <ProductCard key={product.id} product={product} />
          ))}
        </div>
      )}
    </div>
  );
}