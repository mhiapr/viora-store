import WheelGame from "../components/WheelGame";
import { useAutoRevealOnScroll } from "../hooks/useScrollProgress";
import { t } from "../i18n";

export default function CouponWheel() {
  useAutoRevealOnScroll();
  return (
    <div className="max-w-5xl mx-auto px-4 py-10 space-y-8">
      <header className="text-center space-y-2">
        <h1 className="text-3xl font-bold text-slate-900">{t("pages.CouponWheel.1")}</h1>
        <p className="text-slate-500">
          {t("pages.CouponWheel.2")}
        </p>
      </header>
      <WheelGame />
    </div>
  );
}