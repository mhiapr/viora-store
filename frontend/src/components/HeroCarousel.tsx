import { useEffect, useState } from "react";
import { banners } from "../data/gallery";
import { t } from "../i18n";

export default function HeroCarousel() {
  const [index, setIndex] = useState(0);

  useEffect(() => {
    const timer = setInterval(() => {
      setIndex((current) => (current + 1) % banners.length);
    }, 4500);
    return () => clearInterval(timer);
  }, []);

  return (
    <div className="relative rounded-2xl overflow-hidden shadow-lg">
      {banners.map((src, i) => (
        <img
          key={src}
          src={src}
          alt={t("components.HeroCarousel.1", { "v0": (i + 1) })}
          className={`w-full h-[280px] sm:h-[360px] lg:h-[420px] object-cover transition-opacity duration-700 ${
            i === index ? "opacity-100 relative" : "opacity-0 absolute inset-0"
          }`}
        />
      ))}
      <div className="absolute bottom-4 left-0 right-0 flex justify-center gap-2">
        {banners.map((src, i) => (
          <button
            key={src}
            onClick={() => setIndex(i)}
            aria-label={t("components.HeroCarousel.2", { "v0": (i + 1) })}
            className={`h-2 rounded-full transition-all ${
              i === index ? "w-6 bg-white" : "w-2 bg-white/60 hover:bg-white/80"
            }`}
          />
        ))}
      </div>
    </div>
  );
}
