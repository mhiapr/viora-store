import { useEffect, useState } from "react";
import { pushRecentlyViewed, useRecentlyViewed } from "../hooks/useRecentlyViewed";
import { useNavigate, useParams } from "react-router-dom";
import {
  api,
  ProductDetail as ProductDetailType,
  ProductSummary,
  VariantResponse,
  VariantAvailability,
} from "../api/client";
import { useAuth } from "../auth/AuthContext";
import ProductCard from "../components/ProductCard";
import { t } from "../i18n";

interface ChatMessage {
  role: "user" | "assistant";
  text: string;
}

export default function ProductDetail() {
  const { slug } = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [product, setProduct] = useState<ProductDetailType | null>(null);
  const [selected, setSelected] = useState<VariantResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [aiDescription, setAiDescription] = useState<string | null>(null);
  const [aiSize, setAiSize] = useState<string | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [question, setQuestion] = useState("");
  const [sending, setSending] = useState(false);
  const [similar, setSimilar] = useState<ProductSummary[]>([]);
  const [complementary, setComplementary] = useState<ProductSummary[]>([]);
  const [availability, setAvailability] = useState<VariantAvailability[]>([]);
  const [targetPrice, setTargetPrice] = useState("");
  const [alertMessage, setAlertMessage] = useState<string | null>(null);

  useEffect(() => {
    if (!slug) return;
    setProduct(null);
    setMessages([]);
    setSimilar([]);
    setComplementary([]);
    api
      .product(slug)
      .then((res) => {
        setProduct(res.data);
        pushRecentlyViewed(res.data.slug);
        setSelected(res.data.variants.find((v) => v.active) ?? res.data.variants[0] ?? null);
        return res.data;
      })
      .then((data) => loadSimilar(data))
      .catch((err) => setError((err as Error).message));
    api
      .productAvailability(slug)
      .then((res) => setAvailability(res.data.variants))
      .catch(() => setAvailability([]));
  }, [slug]);

  const selectedAvailability = selected
    ? availability.find((item) => item.sku === selected.sku) ?? null
    : null;
  const soldOut = Boolean(
    selectedAvailability?.tracked && selectedAvailability.availableQuantity <= 0,
  );

  async function loadSimilar(current: ProductDetailType) {
    try {
      const res = await api.products({ size: 48 });
      const candidates = res.data
        .filter((item) => item.slug !== current.slug)
        .map((item) => ({ sku: item.slug, title: item.title, category: item.categoryId }));
      const result = await api.aiSimilar({
        sku: current.slug,
        title: current.title,
        category: current.category?.id,
        candidates,
      });
      const bySlug = new Map(res.data.map((item) => [item.slug, item]));
      setSimilar(result.data.similarSkus.map((sku) => bySlug.get(sku)).filter(Boolean) as ProductSummary[]);
      setComplementary(result.data.complementarySkus.map((sku) => bySlug.get(sku)).filter(Boolean) as ProductSummary[]);
    } catch {
      setSimilar([]);
      setComplementary([]);
    }
  }

  async function addToCart() {
    if (!user) {
      navigate("/login");
      return;
    }
    if (!selected) return;
    try {
      await api.addToCart(selected.sku, 1, selected.basePriceAmount, selected.basePriceCurrency);
      setMessage(t("pages.ProductDetail.1"));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function generateDescription() {
    if (!product) return;
    try {
      const res = await api.aiDescription(product.title, selected?.attributes ?? {});
      setAiDescription(res.data.text);
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function addToWishlist() {
    if (!user) {
      navigate("/login");
      return;
    }
    if (!selected) return;
    try {
      await api.addWishlist(selected.sku);
      setMessage(t("pages.ProductDetail.2"));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function createPriceAlert() {
    if (!user) {
      navigate("/login");
      return;
    }
    if (!selected || !targetPrice.trim()) return;
    try {
      await api.createPriceAlert({
        sku: selected.sku,
        targetPrice: Number(targetPrice.replace(/[^0-9]/g, "")),
        currency: selected.basePriceCurrency,
      });
      setAlertMessage(t("pages.ProductDetail.3"));
      setTargetPrice("");
    } catch (err) {
      setAlertMessage((err as Error).message);
    }
  }

  async function suggestSize() {
    try {
      const res = await api.aiSize({ heightCm: 175, weightKg: 70, chestCm: 96, brand: product?.brand?.name });
      setAiSize(t("pages.ProductDetail.4", { "v0": (res.data.size), "v1": (Math.round(res.data.confidence * 100)), "v2": (res.data.note) }));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function askQuestion() {
    if (!product || !question.trim()) return;
    const text = question.trim();
    setMessages((prev) => [...prev, { role: "user", text }]);
    setQuestion("");
    setSending(true);
    try {
      const res = await api.aiChat({
        question: text,
        productTitle: product.title,
        productDescription: product.description ?? "",
      });
      setMessages((prev) => [...prev, { role: "assistant", text: res.data.answer }]);
    } catch (err) {
      setMessages((prev) => [...prev, { role: "assistant", text: (err as Error).message }]);
    } finally {
      setSending(false);
    }
  }

  if (error && !product) return <p className="text-red-600">{error}</p>;
  if (!product) return <p className="text-slate-500">{t("pages.ProductDetail.5")}</p>;

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 space-y-10">
      <div className="grid md:grid-cols-2 gap-8">
        <div className="card overflow-hidden">
          <div className="aspect-[3/4] bg-slate-100">
            {product.images[0] ? (
              <img src={product.images[0]} alt={product.title} className="w-full h-full object-cover" />
            ) : (
              <div className="w-full h-full flex items-center justify-center text-slate-400">{t("pages.ProductDetail.6")}</div>
            )}
          </div>
        </div>
        <div className="space-y-5">
          <div>
            {product.category && (
              <span className="chip bg-brand-50 text-brand-700 text-xs">{product.category.name}</span>
            )}
            <h1 className="text-2xl font-bold mt-2">{product.title}</h1>
            {product.brand && <p className="text-slate-500 mt-1">{product.brand.name}</p>}
          </div>
          <p className="text-slate-700 leading-7">{product.description || t("pages.ProductDetail.7")}</p>

          <div>
            <p className="text-sm font-medium mb-2">{t("pages.ProductDetail.8")}</p>
            <div className="flex flex-wrap gap-2">
              {product.variants.map((variant) => (
                <button
                  key={variant.id}
                  onClick={() => setSelected(variant)}
                  className={`px-3 py-2 rounded-lg border text-sm ${
                    selected?.id === variant.id
                      ? "border-brand-600 bg-brand-50 text-brand-700"
                      : "border-slate-300"
                  }`}
                >
                  {Object.values(variant.attributes).join(" / ") || variant.sku}
                </button>
              ))}
            </div>
          </div>

          {selected && (
            <p className="text-2xl font-bold text-brand-700">
              {selected.basePriceAmount.toLocaleString("fa-IR")}{" "}
              {selected.basePriceCurrency === "IRR" ? t("pages.ProductDetail.9") : selected.basePriceCurrency}
            </p>
          )}

          <div className="flex flex-wrap gap-3">
            <p
              className={`w-full text-sm font-medium ${
                soldOut
                  ? "text-red-600"
                  : selectedAvailability?.lowStock
                    ? "text-amber-600"
                    : "text-emerald-600"
              }`}
            >
              {selectedAvailability === null
                ? t("pages.ProductDetail.10")
                : !selectedAvailability.tracked
                  ? t("pages.ProductDetail.11")
                  : soldOut
                    ? t("pages.ProductDetail.12")
                    : t("pages.ProductDetail.13", { "v0": (selectedAvailability.availableQuantity.toLocaleString("fa-IR")), "v1": (selectedAvailability.lowStock ? t("pages.ProductDetail.30") : "") })}
            </p>
            <button className="btn flex-1" onClick={addToCart} disabled={!selected || soldOut}>
              {t("pages.ProductDetail.14")}
            </button>
            <button className="btn-outline" onClick={suggestSize}>
              {t("pages.ProductDetail.15")}
            </button>
            <button className="btn-outline" onClick={addToWishlist} disabled={!selected}>
              {t("pages.ProductDetail.30")}
            </button>
          </div>
          {message && <p className="text-green-600 text-sm">{message}</p>}

          <div className="card p-4 space-y-2">
            <p className="font-medium">{t("pages.ProductDetail.30")}</p>
            <div className="flex gap-2">
              <input
                className="input"
                placeholder={t("pages.ProductDetail.18")}
                value={targetPrice}
                onChange={(e) => setTargetPrice(e.target.value)}
              />
              <button className="btn-outline" onClick={createPriceAlert} disabled={!selected || !targetPrice.trim()}>
                {t("pages.ProductDetail.19")}
              </button>
            </div>
            {alertMessage && <p className="text-sm text-slate-600">{alertMessage}</p>}
          </div>

          <div className="card p-4">
            <div className="flex items-center justify-between">
              <p className="font-medium">{t("pages.ProductDetail.20")}</p>
              <button className="text-brand-600 text-sm" onClick={generateDescription}>
                {t("pages.ProductDetail.21")}
              </button>
            </div>
            {aiDescription && <p className="mt-3 text-sm text-slate-700 leading-7">{aiDescription}</p>}
            {aiSize && <p className="mt-3 text-sm text-slate-700">{t("pages.ProductDetail.22")} {aiSize}</p>}
          </div>
        </div>
      </div>

      <section className="card p-5">
        <div className="flex items-center gap-2 mb-4">
          <span className="text-xl">🤖</span>
          <h2 className="font-bold text-brand-700">{t("pages.ProductDetail.23")}</h2>
        </div>
        <div className="space-y-3 max-h-72 overflow-y-auto bg-slate-50 rounded-xl p-4">
          {messages.length === 0 && (
            <p className="text-sm text-slate-500">{t("pages.ProductDetail.24")}</p>
          )}
          {messages.map((chat, index) => (
            <div
              key={index}
              className={`max-w-[85%] text-sm rounded-xl px-3 py-2 ${
                chat.role === "user" ? "bg-brand-600 text-white mr-auto" : "bg-white border border-slate-200"
              }`}
            >
              {chat.text}
            </div>
          ))}
          {sending && <p className="text-xs text-slate-400">{t("pages.ProductDetail.25")}</p>}
        </div>
        <div className="flex gap-2 mt-3">
          <input
            className="input"
            placeholder={t("pages.ProductDetail.26")}
            value={question}
            onChange={(e) => setQuestion(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === "Enter") askQuestion();
            }}
          />
          <button className="btn px-5" onClick={askQuestion} disabled={sending}>
            {t("pages.ProductDetail.27")}
          </button>
        </div>
      </section>

      {similar.length > 0 && (
        <section>
          <h2 className="text-xl font-bold text-slate-800 mb-4">{t("pages.ProductDetail.28")}</h2>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-5">
            {similar.map((item) => (
              <ProductCard key={item.id} product={item} />
            ))}
          </div>
        </section>
      )}

      {complementary.length > 0 && (
        <section>
          <h2 className="text-xl font-bold text-slate-800 mb-4">{t("pages.ProductDetail.29")}</h2>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-5">
            {complementary.map((item) => (
              <ProductCard key={item.id} product={item} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
