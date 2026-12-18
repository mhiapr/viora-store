import { useEffect, useState } from "react";
import { api } from "../api/client";
import { t } from "../i18n";

interface Message {
  role: "user" | "assistant";
  text: string;
}

const quickQuestions = [t("components.FloatingAssistant.1"), t("components.FloatingAssistant.2"), t("components.FloatingAssistant.3")];

export default function FloatingAssistant() {
  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<Message[]>([
    { role: "assistant", text: t("components.FloatingAssistant.4") },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [aiMode, setAiMode] = useState<string | null>(null);

  useEffect(() => {
    api
      .aiStatus()
      .then((res) => setAiMode(res.data.mode))
      .catch(() => setAiMode(null));
  }, []);

  async function send(text: string) {
    const question = text.trim();
    if (!question || loading) return;
    setMessages((prev) => [...prev, { role: "user", text: question }]);
    setInput("");
    setLoading(true);
    try {
      const history = messages.map((message) => `${message.role === "user" ? t("components.FloatingAssistant.14") : t("components.FloatingAssistant.15")}: ${message.text}`);
      const res = await api.aiChat({ question, history });
      setMessages((prev) => [...prev, { role: "assistant", text: res.data.answer }]);
    } catch {
      setMessages((prev) => [
        ...prev,
        { role: "assistant", text: t("components.FloatingAssistant.5") },
      ]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      {open && (
        <div className="fixed bottom-24 left-4 z-50 flex h-[26rem] w-[min(20rem,92vw)] flex-col overflow-hidden rounded-2xl border border-slate-100 bg-white shadow-2xl">
          <div className="flex items-center gap-3 bg-gradient-to-l from-brand-700 to-brand-600 px-4 py-3 text-white">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-white/20 text-lg">🧠</span>
            <div className="flex-1">
              <p className="text-sm font-semibold">{t("components.FloatingAssistant.6")}</p>
              <p className="text-[11px] text-white/80">{t("components.FloatingAssistant.7")}</p>
            </div>
            <button onClick={() => setOpen(false)} aria-label={t("components.FloatingAssistant.8")} className="rounded-lg p-1 hover:bg-white/20">
              <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
                <path d="M15.5 4l-1.4-1.4L7.4 9.3 5 7l-1.4 1.4L9.2 14l-5.6 5.5L5 21l5.5-5.5L16 21l1.4-1.4L12.8 14z" />
              </svg>
            </button>
          </div>
          {aiMode !== null && aiMode !== "cloud" && aiMode !== "local" && (
            <p className="border-b border-amber-100 bg-amber-50 px-4 py-2 text-[11px] leading-5 text-amber-700">
              {t("components.FloatingAssistant.9")}
            </p>
          )}
          <div className="flex-1 space-y-3 overflow-y-auto bg-slate-50 p-4">
            {messages.map((message, index) => (
              <div
                key={index}
                className={`max-w-[85%] rounded-2xl px-3 py-2 text-sm leading-6 ${
                  message.role === "user"
                    ? "ml-auto bg-brand-600 text-white"
                    : "border border-slate-200 bg-white text-slate-700"
                }`}
              >
                {message.text}
              </div>
            ))}
            {loading && <p className="text-xs text-slate-400">{t("components.FloatingAssistant.10")}</p>}
          </div>
          <div className="flex flex-wrap gap-2 border-t border-slate-100 px-3 pt-3">
            {quickQuestions.map((question) => (
              <button
                key={question}
                onClick={() => send(question)}
                className="rounded-full bg-brand-50 px-3 py-1 text-xs text-brand-700 hover:bg-brand-100"
              >
                {question}
              </button>
            ))}
          </div>
          <div className="flex items-center gap-2 p-3">
            <input
              className="input"
              placeholder={t("components.FloatingAssistant.11")}
              value={input}
              onChange={(event) => setInput(event.target.value)}
              onKeyDown={(event) => {
                if (event.key === "Enter") send(input);
              }}
            />
            <button className="btn px-4" onClick={() => send(input)} disabled={loading}>
              {t("components.FloatingAssistant.12")}
            </button>
          </div>
        </div>
      )}
      <button
        onClick={() => setOpen((value) => !value)}
        aria-label={t("components.FloatingAssistant.13")}
        className="fixed bottom-6 left-6 z-50 flex h-14 w-14 items-center justify-center rounded-full bg-gradient-to-br from-brand-600 to-brand-700 text-2xl text-white shadow-2xl transition hover:scale-105"
      >
        {open ? "✕" : "🧑‍💼"}
      </button>
    </>
  );
}
