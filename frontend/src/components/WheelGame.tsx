import { useEffect, useMemo, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { api, Coupon } from "../api/client";
import {
  formatCountdown,
  loadDailyWheel,
  msUntilNextMidnight,
  pickWeightedOutcome,
  saveDailyWheel,
  todayKey,
} from "../utils/wheel";
import { t } from "../i18n";

const SLOT_COUNT = 8;

const SLOT_FILL = [
  "#e11d48",
  "#f59e0b",
  "#0ea5e9",
  "#10b981",
  "#8b5cf6",
  "#ec4899",
  "#84cc16",
  "#06b6d4",
];

const SLOT_FILL_DARK = [
  "#9f1239",
  "#b45309",
  "#0369a1",
  "#047857",
  "#5b21b6",
  "#9d174d",
  "#3f6212",
  "#0e7490",
];

const SLOT_FILL_EMPTY = ["#475569", "#334155"];

const toRad = (deg: number) => (deg * Math.PI) / 180;

function polar(cx: number, cy: number, radius: number, deg: number) {
  return [cx + radius * Math.cos(toRad(deg)), cy + radius * Math.sin(toRad(deg))];
}

function slicePath(cx: number, cy: number, radius: number, from: number, to: number) {
  const [x1, y1] = polar(cx, cy, radius, from);
  const [x2, y2] = polar(cx, cy, radius, to);
  const large = to - from > 180 ? 1 : 0;
  return `M ${cx} ${cy} L ${x1.toFixed(2)} ${y1.toFixed(2)} A ${radius} ${radius} 0 ${large} 1 ${x2.toFixed(2)} ${y2.toFixed(2)} Z`;
}

interface Props {
  compact?: boolean;
}

export default function WheelGame({ compact = false }: Props) {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [spinning, setSpinning] = useState(false);
  const [rotation, setRotation] = useState(0);
  const [result, setResult] = useState<Coupon | null>(null);
  const [emptyResult, setEmptyResult] = useState(false);
  const [spunToday, setSpunToday] = useState(false);
  const [copied, setCopied] = useState(false);
  const [remaining, setRemaining] = useState(msUntilNextMidnight());
  const timer = useRef<number | null>(null);

  useEffect(() => {
    api
      .wheelCoupons()
      .then((res) => setCoupons(res.data.slice(0, SLOT_COUNT)))
      .catch((err) => setError((err as Error).message));
  }, []);

  useEffect(() => {
    const tick = () => setRemaining(msUntilNextMidnight());
    tick();
    const interval = window.setInterval(tick, 1000);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(() => {
    const state = loadDailyWheel();
    if (!state) return;
    setSpunToday(true);
    const step = 360 / SLOT_COUNT;
    if (state.empty || state.index === null || !coupons[state.index]) {
      setEmptyResult(true);
      setRotation(360 * 6 + (360 - (SLOT_COUNT - 1) * step));
      return;
    }
    setResult(coupons[state.index]);
    setRotation(360 * 6 + 360 - state.index * step);
  }, [coupons]);

  useEffect(
    () => () => {
      if (timer.current !== null) {
        window.clearTimeout(timer.current);
      }
    },
    [],
  );

  const step = 360 / SLOT_COUNT;

  const slots = useMemo(
    () => Array.from({ length: SLOT_COUNT }, (_, index) => coupons[index] ?? null),
    [coupons],
  );

  const label = (coupon: Coupon) =>
    coupon.discountType === "PERCENTAGE"
      ? t("components.WheelGame.1", { "v0": coupon.discountValue.toLocaleString("fa-IR") })
      : t("components.WheelGame.2", { "v0": (coupon.discountValue / 10000).toLocaleString("fa-IR") });

  const spin = () => {
    if (spinning || coupons.length === 0 || spunToday) {
      return;
    }
    setSpinning(true);
    setResult(null);
    setEmptyResult(false);
    setCopied(false);
    const outcome = pickWeightedOutcome(coupons.length);
    const emptySlots = slots.map((slot, index) => (slot ? -1 : index)).filter((index) => index >= 0);
    const slotIndex =
      outcome === null
        ? emptySlots.length > 0
          ? emptySlots[Math.floor(Math.random() * emptySlots.length)]
          : Math.floor(Math.random() * SLOT_COUNT)
        : outcome;
    setRotation(360 * 6 + 360 - slotIndex * step);
    timer.current = window.setTimeout(() => {
      if (outcome === null) {
        setEmptyResult(true);
        saveDailyWheel({ date: todayKey(), index: null, empty: true });
      } else {
        setResult(coupons[outcome]);
        saveDailyWheel({ date: todayKey(), index: outcome, empty: false });
      }
      setSpunToday(true);
      setSpinning(false);
    }, 4200);
  };

  const copy = async () => {
    if (!result) return;
    try {
      await navigator.clipboard.writeText(result.code);
      setCopied(true);
    } catch {
      setCopied(false);
    }
  };

  const wheelSize = compact ? "w-52 h-52" : "w-80 h-80 md:w-96 md:h-96";

  return (
    <div className={compact ? "space-y-3" : "grid gap-8 md:grid-cols-2 md:items-center"}>
      {error && <p className="text-center text-sm text-red-600">{error}</p>}
      {coupons.length === 0 && !error ? (
        <div className="card space-y-2 p-6 text-center">
          <p className="text-sm text-slate-600">{t("components.WheelGame.3")}</p>
          {!compact && (
            <Link to="/products" className="btn inline-block">
              {t("components.WheelGame.4")}
            </Link>
          )}
        </div>
      ) : (
        <>
          <div className="relative flex justify-center">
            <div className={`absolute z-20 ${compact ? "-top-2" : "-top-3"}`}>
              <svg
                viewBox="0 0 32 40"
                className={`${compact ? "h-8 w-6" : "h-11 w-8"} drop-shadow-[0_4px_10px_rgba(190,24,93,0.55)]`}
              >
                <defs>
                  <linearGradient id="wheelPointer" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0" stopColor="#fef3c7" />
                    <stop offset="0.45" stopColor="#fbbf24" />
                    <stop offset="1" stopColor="#b45309" />
                  </linearGradient>
                </defs>
                <path
                  d="M16 40 L4 12 A13 13 0 0 1 28 12 Z"
                  fill="url(#wheelPointer)"
                  stroke="#ffffff"
                  strokeWidth="2"
                />
                <circle cx="16" cy="12" r="5.5" fill="#ffffff" opacity="0.9" />
              </svg>
            </div>

            <div
              className={`relative ${wheelSize}`}
              style={{
                transform: `rotate(${rotation}deg)`,
                transition: "transform 4.2s cubic-bezier(0.15, 0.72, 0.1, 1)",
              }}
            >
              <svg viewBox="0 0 200 200" className="h-full w-full drop-shadow-[0_18px_40px_rgba(120,20,60,0.35)]">
                <defs>
                  <linearGradient id="wheelRim" x1="0" y1="0" x2="1" y2="1">
                    <stop offset="0" stopColor="#fef9c3" />
                    <stop offset="0.35" stopColor="#fbbf24" />
                    <stop offset="0.65" stopColor="#b45309" />
                    <stop offset="1" stopColor="#fde68a" />
                  </linearGradient>
                  <filter id="wheelSegmentShadow" x="-20%" y="-20%" width="140%" height="140%">
                    <feDropShadow dx="0" dy="1.5" stdDeviation="1.6" floodColor="#000000" floodOpacity="0.28" />
                  </filter>
                </defs>

                <circle cx="100" cy="100" r="98" fill="url(#wheelRim)" />
                <circle cx="100" cy="100" r="92" fill="#0f172a" />

                <g filter="url(#wheelSegmentShadow)">
                  {slots.map((coupon, index) => {
                    const from = index * step - 90 - step / 2;
                    const to = from + step;
                    const fill = coupon
                      ? index % 2 === 0
                        ? SLOT_FILL[index % SLOT_FILL.length]
                        : SLOT_FILL_DARK[index % SLOT_FILL_DARK.length]
                      : SLOT_FILL_EMPTY[index % SLOT_FILL_EMPTY.length];
                    const [tx, ty] = polar(100, 100, 63, from + step / 2);
                    return (
                      <g key={index}>
                        <path
                          d={slicePath(100, 100, 92, from, to)}
                          fill={fill}
                          stroke="#ffffff"
                          strokeWidth="0.9"
                          strokeOpacity="0.85"
                        />
                        <text
                          x={tx}
                          y={ty}
                          transform={`rotate(${from + step / 2 + 90} ${tx} ${ty})`}
                          textAnchor="middle"
                          dominantBaseline="middle"
                          fill="#ffffff"
                          fontWeight="800"
                          fontSize={compact ? 9 : 11}
                          style={{ paintOrder: "stroke", stroke: "rgba(0,0,0,0.3)", strokeWidth: 1.6 }}
                        >
                          {coupon ? label(coupon) : t("components.WheelGame.21")}
                        </text>
                      </g>
                    );
                  })}
                </g>

                <circle
                  cx="100"
                  cy="100"
                  r="84"
                  fill="none"
                  stroke="#ffffff"
                  strokeOpacity="0.45"
                  strokeWidth="1.2"
                  strokeDasharray="3 7"
                />
              </svg>

              <button
                type="button"
                className={`absolute left-1/2 top-1/2 flex items-center justify-center rounded-full font-extrabold text-white transition hover:brightness-110 disabled:cursor-not-allowed ${
                  compact ? "h-16 w-16 text-[11px]" : "h-24 w-24 text-sm"
                }`}
                style={{
                  background:
                    "radial-gradient(circle at 30% 25%, #ffffff 0%, #f9a8d4 28%, #db2777 68%, #6b2149 100%)",
                  boxShadow:
                    "0 0 0 6px rgba(255,255,255,0.72), 0 0 0 8px rgba(251,191,36,0.8), 0 14px 34px rgba(124,45,99,0.45)",
                  transform: `translate(-50%, -50%) rotate(${-rotation}deg)`,
                }}
                onClick={spin}
                disabled={spinning || spunToday}
              >
                <span className="px-2 text-center drop-shadow">
                  {spinning ? "…" : spunToday ? t("components.WheelGame.5") : t("components.WheelGame.6")}
                </span>
              </button>
            </div>
          </div>

          <div className={compact ? "space-y-2 text-center" : "card space-y-4 p-6"}>
            {result ? (
              <>
                <p className={`${compact ? "text-sm" : "text-lg"} font-bold text-brand-700`}>{t("components.WheelGame.7")}</p>
                <p className={`${compact ? "text-xl" : "text-3xl"} font-black tracking-widest text-slate-900`}>{result.code}</p>
                <p className="text-xs text-slate-600">
                  {result.discountType === "PERCENTAGE"
                    ? t("components.WheelGame.8", { "v0": result.discountValue.toLocaleString("fa-IR") })
                    : t("components.WheelGame.9", { "v0": result.discountValue.toLocaleString("fa-IR") })}{" "}
                  {t("components.WheelGame.10")} {new Date(result.validUntil).toLocaleDateString("fa-IR")}
                </p>
                <div className={`flex gap-2 ${compact ? "justify-center" : ""}`}>
                  <button className="btn-outline px-3 py-1 text-xs" onClick={copy}>
                    {copied ? t("components.WheelGame.11") : t("components.WheelGame.12")}
                  </button>
                  {!compact && (
                    <Link className="btn px-3 py-1 text-xs" to="/products">
                      {t("components.WheelGame.13")}
                    </Link>
                  )}
                </div>
              </>
            ) : emptyResult ? (
              <div className="space-y-2">
                <p className="font-bold text-slate-700">{t("components.WheelGame.14")}</p>
                <p className="text-xs leading-6 text-slate-500">{t("components.WheelGame.15")}</p>
              </div>
            ) : (
              <>
                {!compact && <p className="font-semibold text-slate-800">{t("components.WheelGame.16")}</p>}
                <ul className={`list-disc space-y-1 pr-5 text-slate-600 ${compact ? "text-[11px]" : "space-y-2 text-sm"}`}>
                  <li>{t("components.WheelGame.17")}</li>
                  <li>{t("components.WheelGame.18")}</li>
                  <li>{t("components.WheelGame.19")}</li>
                </ul>
              </>
            )}
            <div className="rounded-xl bg-slate-50 px-3 py-2 text-xs text-slate-600">
              {t("components.WheelGame.20")}{" "}
              <span className="font-mono font-bold text-brand-700" dir="ltr">
                {formatCountdown(remaining)}
              </span>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
