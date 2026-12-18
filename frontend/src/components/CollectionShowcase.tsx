import { useEffect, useRef, useState } from "react";
import { t } from "../i18n";

interface Props {
  items: string[];
  titles?: string[];
}

export default function CollectionShowcase({ items, titles }: Props) {
  const [index, setIndex] = useState(0);
  const [paused, setPaused] = useState(false);
  const dragging = useRef(false);
  const startX = useRef(0);
  const moved = useRef(false);

  useEffect(() => {
    if (paused || items.length <= 1) return;
    const timer = window.setInterval(() => {
      setIndex((current) => (current + 1) % items.length);
    }, 3600);
    return () => window.clearInterval(timer);
  }, [paused, items.length]);

  if (items.length === 0) return null;

  const go = (delta: number) => {
    setIndex((current) => (current + delta + items.length) % items.length);
  };

  const onPointerDown = (event: React.PointerEvent<HTMLDivElement>) => {
    dragging.current = true;
    moved.current = false;
    startX.current = event.clientX;
    setPaused(true);
  };

  const onPointerMove = (event: React.PointerEvent<HTMLDivElement>) => {
    if (!dragging.current) return;
    const delta = event.clientX - startX.current;
    if (Math.abs(delta) > 45) {
      moved.current = true;
      go(delta > 0 ? -1 : 1);
      startX.current = event.clientX;
    }
  };

  const onPointerUp = () => {
    dragging.current = false;
    setPaused(false);
  };

  return (
    <div className="relative overflow-hidden rounded-3xl border border-brand-100 bg-gradient-to-br from-[#fdf2f4] via-white to-[#fbe9d6] px-4 pb-6 pt-8">
      <div className="pointer-events-none absolute -left-20 top-10 h-56 w-56 rounded-full bg-brand-200/40 blur-3xl" />
      <div className="pointer-events-none absolute -right-16 bottom-0 h-56 w-56 rounded-full bg-accent-200/40 blur-3xl" />

      <div
        className="relative mx-auto flex h-[24rem] max-w-4xl cursor-grab touch-pan-y select-none items-center justify-center active:cursor-grabbing"
        style={{ perspective: "1400px" }}
        onPointerDown={onPointerDown}
        onPointerMove={onPointerMove}
        onPointerUp={onPointerUp}
        onPointerLeave={onPointerUp}
      >
        <div className="relative h-72 w-52" style={{ transformStyle: "preserve-3d" }}>
          {items.map((src, itemIndex) => {
            let offset = itemIndex - index;
            const half = items.length / 2;
            if (offset > half) offset -= items.length;
            if (offset < -half) offset += items.length;
            const distance = Math.abs(offset);
            const visible = distance <= 3;
            return (
              <button
                key={src}
                type="button"
                onClick={() => {
                  if (!moved.current) setIndex(itemIndex);
                }}
                className="absolute inset-0 overflow-hidden rounded-2xl shadow-2xl ring-1 ring-white/60 transition-all duration-500 ease-out"
                style={{
                  transform: `translateX(${offset * 118}px) translateZ(${-distance * 130}px) rotateY(${offset * -32}deg) scale(${Math.max(0.6, 1 - distance * 0.1)})`,
                  opacity: visible ? Math.max(0.25, 1 - distance * 0.22) : 0,
                  zIndex: 30 - Math.round(distance),
                  pointerEvents: visible ? "auto" : "none",
                }}
              >
                <img
                  src={src}
                  alt={titles?.[itemIndex] ? t(titles[itemIndex]) : t("components.CollectionShowcase.1", { "v0": (itemIndex + 1) })}
                  className="h-full w-full object-cover"
                  draggable={false}
                />
                <span className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/75 via-black/35 to-transparent px-3 pb-2 pt-6 text-xs font-medium text-white">
                  {titles?.[itemIndex] ? t(titles[itemIndex]) : `${t("components.CollectionShowcase.2")} ${itemIndex + 1}`}
                </span>
              </button>
            );
          })}
        </div>

        <div className="absolute bottom-1 left-1/2 z-40 flex -translate-x-1/2 items-center gap-2 rounded-full border border-white/60 bg-white/85 px-2 py-1.5 shadow-xl backdrop-blur">
          <button
            type="button"
            onClick={() => go(-1)}
            aria-label={t("components.CollectionShowcase.3")}
            className="rounded-full px-3 py-1.5 text-sm text-slate-600 hover:bg-brand-50 hover:text-brand-700"
          >
            ‹
          </button>
          <button
            type="button"
            onClick={() => setPaused((value) => !value)}
            aria-label={paused ? t("components.CollectionShowcase.4") : t("components.CollectionShowcase.5")}
            className="rounded-full bg-brand-600 px-4 py-1.5 text-xs font-medium text-white hover:bg-brand-700"
          >
            {paused ? t("components.CollectionShowcase.6") : t("components.CollectionShowcase.7")}
          </button>
          <button
            type="button"
            onClick={() => go(1)}
            aria-label={t("components.CollectionShowcase.8")}
            className="rounded-full px-3 py-1.5 text-sm text-slate-600 hover:bg-brand-50 hover:text-brand-700"
          >
            ›
          </button>
        </div>
      </div>

      <div className="mt-2 flex justify-center gap-1.5">
        {items.map((src, dotIndex) => (
          <button
            key={src}
            type="button"
            aria-label={t("components.CollectionShowcase.9", { "v0": (dotIndex + 1) })}
            onClick={() => setIndex(dotIndex)}
            className={`h-1.5 rounded-full transition-all ${
              dotIndex === index ? "w-6 bg-brand-600" : "w-1.5 bg-brand-200 hover:bg-brand-300"
            }`}
          />
        ))}
      </div>
    </div>
  );
}
