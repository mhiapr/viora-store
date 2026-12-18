import { useRef } from "react";
import { looks } from "../data/gallery";
import { t } from "../i18n";

export default function Hero3D() {
  const stageRef = useRef<HTMLDivElement>(null);

  const handleMove = (event: React.MouseEvent<HTMLDivElement>) => {
    const stage = stageRef.current;
    if (!stage) return;
    const rect = stage.getBoundingClientRect();
    const x = (event.clientX - rect.left) / rect.width - 0.5;
    const y = (event.clientY - rect.top) / rect.height - 0.5;
    stage.style.transform = `perspective(1200px) rotateY(${x * 14}deg) rotateX(${-y * 12}deg)`;
  };

  const handleLeave = () => {
    const stage = stageRef.current;
    if (stage) stage.style.transform = "perspective(1200px) rotateY(0deg) rotateX(0deg)";
  };

  const [first, second, third] = [looks[8], looks[0], looks[16]];

  return (
    <div
      ref={stageRef}
      onMouseMove={handleMove}
      onMouseLeave={handleLeave}
      className="relative h-[22rem] sm:h-[26rem] w-full transition-transform duration-300 ease-out surface-3d"
    >
      <div className="absolute inset-0 rounded-[2rem] bg-gradient-to-br from-brand-100 via-white to-accent-100 blur-2xl opacity-70" />

      <div className="absolute left-1/2 top-1/2 h-64 w-48 -translate-x-1/2 -translate-y-1/2 rounded-3xl overflow-hidden shadow-2xl ring-1 ring-white/60 animate-float">
        <img src={first} alt={t("components.Hero3D.1")} className="h-full w-full object-cover" />
      </div>

      <div
        className="absolute right-2 top-6 h-40 w-28 rounded-2xl overflow-hidden shadow-xl ring-1 ring-white/60 animate-float"
        style={{ transform: "translateZ(60px)", animationDelay: "0.8s" }}
      >
        <img src={second} alt={t("components.Hero3D.2")} className="h-full w-full object-cover" />
      </div>

      <div
        className="absolute left-0 bottom-8 h-44 w-32 rounded-2xl overflow-hidden shadow-xl ring-1 ring-white/60 animate-float"
        style={{ transform: "translateZ(90px)", animationDelay: "1.6s" }}
      >
        <img src={third} alt={t("components.Hero3D.3")} className="h-full w-full object-cover" />
      </div>

      <div className="absolute right-6 bottom-4 rounded-2xl glass-strong px-4 py-3 shadow-lg animate-float" style={{ animationDelay: "0.4s" }}>
        <p className="text-[11px] text-slate-500">{t("components.Hero3D.4")}</p>
        <p className="text-sm font-bold text-brand-700">{t("components.Hero3D.5")}</p>
      </div>

      <div className="absolute left-4 top-4 rounded-2xl glass-strong px-3 py-2 shadow-lg animate-float" style={{ animationDelay: "1.2s" }}>
        <p className="text-[11px] text-slate-500">{t("components.Hero3D.6")}</p>
        <p className="text-sm font-bold text-accent-600">M</p>
      </div>
    </div>
  );
}
