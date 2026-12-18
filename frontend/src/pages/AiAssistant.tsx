import { useEffect, useRef, useState } from "react";
import { useSearchParams } from "react-router-dom";
import {
  AdContentResult,
  api,
  OutfitResult,
  RecommendResult,
  SizeSuggestion,
} from "../api/client";
import { t } from "../i18n";

type Tab = "size" | "outfit" | "recommend" | "ads" | "chat";

const tabs: { key: Tab; label: string; icon: string }[] = [
  { key: "size", label: t("pages.AiAssistant.1"), icon: "📏" },
  { key: "outfit", label: t("pages.AiAssistant.2"), icon: "👗" },
  { key: "recommend", label: t("pages.AiAssistant.3"), icon: "🛍️" },
  { key: "ads", label: t("pages.AiAssistant.4"), icon: "📣" },
  { key: "chat", label: t("pages.AiAssistant.5"), icon: "💬" },
];

const validTabs: Tab[] = ["size", "outfit", "recommend", "ads", "chat"];

export default function AiAssistant() {
  const [searchParams] = useSearchParams();
  const initialTab = searchParams.get("tab") as Tab | null;
  const [tab, setTab] = useState<Tab>(initialTab && validTabs.includes(initialTab) ? initialTab : "size");
  const [error, setError] = useState<string | null>(null);

  const [sizeForm, setSizeForm] = useState({ heightCm: "", weightKg: "", chestCm: "", waistCm: "", brand: "" });
  const [size, setSize] = useState<SizeSuggestion | null>(null);

  const [outfitForm, setOutfitForm] = useState({ occasion: t("pages.AiAssistant.6"), gender: t("pages.AiAssistant.7"), budget: "", colors: "" });
  const [outfit, setOutfit] = useState<OutfitResult | null>(null);

  const [category, setCategory] = useState("");
  const [recommend, setRecommend] = useState<RecommendResult | null>(null);

  const [adForm, setAdForm] = useState({ productTitle: "", channel: t("pages.AiAssistant.8"), tone: t("pages.AiAssistant.9") });
  const [ad, setAd] = useState<AdContentResult | null>(null);

  const [chatInput, setChatInput] = useState("");
  const [chatMessages, setChatMessages] = useState<{ role: "user" | "assistant"; text: string }[]>([]);
  const [chatLoading, setChatLoading] = useState(false);
  const autoSent = useRef(false);

  const run = async (action: () => Promise<void>) => {
    try {
      setError(null);
      await action();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const suggestSize = () =>
    run(async () => {
      const res = await api.aiSize({
        heightCm: sizeForm.heightCm ? Number(sizeForm.heightCm) : undefined,
        weightKg: sizeForm.weightKg ? Number(sizeForm.weightKg) : undefined,
        chestCm: sizeForm.chestCm ? Number(sizeForm.chestCm) : undefined,
        waistCm: sizeForm.waistCm ? Number(sizeForm.waistCm) : undefined,
        brand: sizeForm.brand || undefined,
      });
      setSize(res.data);
    });

  const suggestOutfit = () =>
    run(async () => {
      const res = await api.aiOutfit({
        occasion: outfitForm.occasion || undefined,
        gender: outfitForm.gender || undefined,
        budgetToman: outfitForm.budget ? Number(outfitForm.budget) : undefined,
        preferredColors: outfitForm.colors ? outfitForm.colors.split(t("pages.AiAssistant.10")).map((c) => c.trim()).filter(Boolean) : [],
      });
      setOutfit(res.data);
    });

  const runRecommend = () =>
    run(async () => {
      const res = await api.aiRecommend([], category || undefined);
      setRecommend(res.data);
    });

  const generateAd = () =>
    run(async () => {
      const res = await api.aiAdContent({
        productTitle: adForm.productTitle,
        channel: adForm.channel,
        tone: adForm.tone,
      });
      setAd(res.data);
    });

  const sendChatText = async (text: string) => {
    const question = text.trim();
    if (!question || chatLoading) return;
    setChatMessages((prev) => [...prev, { role: "user", text: question }]);
    setChatInput("");
    setChatLoading(true);
    try {
      const res = await api.aiChat({ question });
      setChatMessages((prev) => [...prev, { role: "assistant", text: res.data.answer }]);
    } catch (err) {
      setChatMessages((prev) => [...prev, { role: "assistant", text: (err as Error).message }]);
    } finally {
      setChatLoading(false);
    }
  };

  const sendChat = () => sendChatText(chatInput);

  useEffect(() => {
    const question = searchParams.get("q");
    if (!question || autoSent.current) return;
    autoSent.current = true;
    setTab("chat");
    sendChatText(question);
  }, [searchParams]);

  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-6">
      <div className="rounded-2xl bg-gradient-to-l from-brand-700 to-brand-600 text-white p-6">
        <h1 className="text-2xl font-bold">{t("pages.AiAssistant.11")}</h1>
        <p className="text-white/85 mt-2 text-sm">
          {t("pages.AiAssistant.12")}
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        {tabs.map((item) => (
          <button
            key={item.key}
            onClick={() => setTab(item.key)}
            className={`chip px-4 py-2 ${
              tab === item.key ? "bg-brand-600 text-white" : "bg-white border border-slate-200 text-slate-600"
            }`}
          >
            <span className="ml-1">{item.icon}</span>
            {item.label}
          </button>
        ))}
      </div>

      {error && <p className="text-red-600 text-sm">{error}</p>}

      <div className="card p-6">
        {tab === "size" && (
          <div className="space-y-3 max-w-md">
            <h2 className="font-semibold text-brand-700">{t("pages.AiAssistant.13")}</h2>
            {[t("pages.AiAssistant.14"), t("pages.AiAssistant.15"), t("pages.AiAssistant.16"), t("pages.AiAssistant.17")].map((label, index) => {
              const keys = ["heightCm", "weightKg", "chestCm", "waistCm"] as const;
              const key = keys[index];
              return (
                <input
                  key={key}
                  className="input"
                  placeholder={label}
                  value={sizeForm[key]}
                  onChange={(e) => setSizeForm({ ...sizeForm, [key]: e.target.value })}
                />
              );
            })}
            <input
              className="input"
              placeholder={t("pages.AiAssistant.18")}
              value={sizeForm.brand}
              onChange={(e) => setSizeForm({ ...sizeForm, brand: e.target.value })}
            />
            <button className="btn w-full" onClick={suggestSize}>
              {t("pages.AiAssistant.19")}
            </button>
            {size && (
              <div className="bg-brand-50 rounded-xl p-4 text-sm">
                <p className="font-bold text-brand-700 text-lg">{t("pages.AiAssistant.20")} {size.size}</p>
                <p className="text-slate-600 mt-1">{size.note}</p>
              </div>
            )}
          </div>
        )}

        {tab === "outfit" && (
          <div className="space-y-3 max-w-lg">
            <h2 className="font-semibold text-brand-700">{t("pages.AiAssistant.21")}</h2>
            <select className="input" value={outfitForm.gender} onChange={(e) => setOutfitForm({ ...outfitForm, gender: e.target.value })}>
              <option value={t("pages.AiAssistant.22")}>{t("pages.AiAssistant.23")}</option>
              <option value={t("pages.AiAssistant.24")}>{t("pages.AiAssistant.25")}</option>
              <option value={t("pages.AiAssistant.26")}>{t("pages.AiAssistant.27")}</option>
            </select>
            <input
              className="input"
              placeholder={t("pages.AiAssistant.28")}
              value={outfitForm.occasion}
              onChange={(e) => setOutfitForm({ ...outfitForm, occasion: e.target.value })}
            />
            <input
              className="input"
              placeholder={t("pages.AiAssistant.29")}
              value={outfitForm.budget}
              onChange={(e) => setOutfitForm({ ...outfitForm, budget: e.target.value })}
            />
            <input
              className="input"
              placeholder={t("pages.AiAssistant.30")}
              value={outfitForm.colors}
              onChange={(e) => setOutfitForm({ ...outfitForm, colors: e.target.value })}
            />
            <button className="btn w-full" onClick={suggestOutfit}>
              {t("pages.AiAssistant.31")}
            </button>
            {outfit && (
              <div className="space-y-3">
                <p className="text-sm text-slate-600 bg-slate-50 rounded-xl p-3">{outfit.rationale}</p>
                <div className="grid sm:grid-cols-3 gap-3">
                  {outfit.items.map((item) => (
                    <div key={item.title} className="border border-brand-100 rounded-xl p-3">
                      <p className="font-medium text-brand-700">{item.title}</p>
                      <p className="text-xs text-slate-500 mt-1">{item.category}</p>
                      <p className="text-xs text-slate-600 mt-2">{item.reason}</p>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}

        {tab === "recommend" && (
          <div className="space-y-3 max-w-md">
            <h2 className="font-semibold text-brand-700">{t("pages.AiAssistant.32")}</h2>
            <input
              className="input"
              placeholder={t("pages.AiAssistant.33")}
              value={category}
              onChange={(e) => setCategory(e.target.value)}
            />
            <button className="btn w-full" onClick={runRecommend}>
              {t("pages.AiAssistant.34")}
            </button>
            {recommend && (
              <div className="bg-slate-50 rounded-xl p-4 text-sm space-y-1">
                <p className="text-slate-600">{recommend.rationale}</p>
                {recommend.suggestions.map((item) => (
                  <p key={item} className="font-medium">
                    {item}
                  </p>
                ))}
              </div>
            )}
          </div>
        )}

        {tab === "ads" && (
          <div className="space-y-3 max-w-lg">
            <h2 className="font-semibold text-brand-700">{t("pages.AiAssistant.35")}</h2>
            <input
              className="input"
              placeholder={t("pages.AiAssistant.36")}
              value={adForm.productTitle}
              onChange={(e) => setAdForm({ ...adForm, productTitle: e.target.value })}
            />
            <select className="input" value={adForm.channel} onChange={(e) => setAdForm({ ...adForm, channel: e.target.value })}>
              <option value={t("pages.AiAssistant.37")}>{t("pages.AiAssistant.38")}</option>
              <option value={t("pages.AiAssistant.39")}>{t("pages.AiAssistant.40")}</option>
              <option value={t("pages.AiAssistant.41")}>{t("pages.AiAssistant.42")}</option>
            </select>
            <input
              className="input"
              placeholder={t("pages.AiAssistant.43")}
              value={adForm.tone}
              onChange={(e) => setAdForm({ ...adForm, tone: e.target.value })}
            />
            <button className="btn w-full" onClick={generateAd} disabled={!adForm.productTitle}>
              {t("pages.AiAssistant.44")}
            </button>
            {ad && (
              <div className="bg-slate-50 rounded-xl p-4 text-sm space-y-2">
                <p className="font-bold text-brand-700">{ad.headline}</p>
                <p className="text-slate-600 leading-7">{ad.body}</p>
                <p className="text-accent-600">{ad.hashtags.join("  ")}</p>
              </div>
            )}
          </div>
        )}

        {tab === "chat" && (
          <div className="space-y-3">
            <h2 className="font-semibold text-brand-700">{t("pages.AiAssistant.45")}</h2>
            <div className="space-y-3 max-h-80 overflow-y-auto bg-slate-50 rounded-xl p-4">
              {chatMessages.length === 0 && (
                <p className="text-sm text-slate-500">{t("pages.AiAssistant.46")}</p>
              )}
              {chatMessages.map((chat, index) => (
                <div
                  key={index}
                  className={`max-w-[85%] text-sm rounded-xl px-3 py-2 ${
                    chat.role === "user" ? "bg-brand-600 text-white mr-auto" : "bg-white border border-slate-200"
                  }`}
                >
                  {chat.text}
                </div>
              ))}
              {chatLoading && <p className="text-xs text-slate-400">{t("pages.AiAssistant.47")}</p>}
            </div>
            <div className="flex gap-2">
              <input
                className="input"
                placeholder={t("pages.AiAssistant.48")}
                value={chatInput}
                onChange={(e) => setChatInput(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === "Enter") sendChat();
                }}
              />
              <button className="btn px-5" onClick={sendChat} disabled={chatLoading}>
                {t("pages.AiAssistant.49")}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}