import { useState } from "react";
import { Link } from "react-router-dom";
import { bannerKeys, banners, lookKeys, looks } from "../data/gallery";
import CollectionShowcase from "../components/CollectionShowcase";
import { t } from "../i18n";

export default function Collection() {
  const [active, setActive] = useState<string | null>(null);

  return (
    <div className="max-w-6xl mx-auto px-4 py-8 space-y-10">
      <div className="relative rounded-3xl overflow-hidden">
        <img src={banners[0]} alt={t("pages.Collection.1")} className="w-full h-64 md:h-80 object-cover" />
        <div className="absolute inset-0 bg-gradient-to-l from-black/60 via-black/20 to-transparent flex items-center">
          <div className="p-8 text-white space-y-3">
            <h1 className="text-3xl font-bold">{t("pages.Collection.2")}</h1>
            <p className="text-white/85 max-w-md leading-7">
              {t("pages.Collection.3")}
            </p>
            <Link to="/products" className="inline-block btn-gold px-5 py-2.5">
              {t("pages.Collection.4")}
            </Link>
          </div>
        </div>
      </div>

      <section id="showcase" className="space-y-4">
        <div className="text-center space-y-2">
          <span className="chip bg-accent-100 text-accent-600 font-medium">{t("pages.Collection.5")}</span>
          <h2 className="text-2xl font-bold text-slate-800">{t("pages.Collection.6")}</h2>
          <p className="text-sm text-slate-500">{t("pages.Collection.7")}</p>
        </div>
        <CollectionShowcase items={looks} titles={lookKeys} />
      </section>

      <section>
        <h2 className="text-xl font-bold text-slate-800 mb-4">{t("pages.Collection.8")}</h2>
        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          {looks.map((src, index) => (
            <button
              key={src}
              onClick={() => setActive(src)}
              className="group relative overflow-hidden rounded-2xl text-right focus:outline-none"
            >
              <img
                src={src}
                alt={t(lookKeys[index])}
                className="w-full aspect-[4/5] object-cover group-hover:scale-105 transition duration-500"
              />
              <span className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/75 via-black/30 to-transparent px-3 pb-2 pt-8 text-xs font-medium text-white">
                {t(lookKeys[index])}
              </span>
              <span className="absolute inset-0 bg-black/0 group-hover:bg-black/10 transition" />
            </button>
          ))}
        </div>
      </section>

      <section>
        <h2 className="text-xl font-bold text-slate-800 mb-4">{t("pages.Collection.10")}</h2>
        <div className="grid sm:grid-cols-2 gap-4">
          {banners.map((src, index) => (
            <button
              key={src}
              onClick={() => setActive(src)}
              className="group relative overflow-hidden rounded-2xl text-right focus:outline-none"
            >
              <img
                src={src}
                alt={t(bannerKeys[index])}
                className="w-full h-48 object-cover hover:scale-105 transition duration-500"
              />
              <span className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/75 via-black/30 to-transparent px-3 pb-2 pt-8 text-xs font-medium text-white">
                {t(bannerKeys[index])}
              </span>
            </button>
          ))}
        </div>
      </section>

      {active && (
        <div
          className="fixed inset-0 z-50 bg-black/80 flex items-center justify-center p-4"
          onClick={() => setActive(null)}
        >
          <img src={active} alt={t("pages.Collection.12")} className="max-h-[90vh] max-w-full rounded-xl shadow-2xl" />
          <button
            className="absolute top-5 left-5 text-white text-3xl leading-none"
            onClick={() => setActive(null)}
            aria-label={t("pages.Collection.13")}
          >
            ×
          </button>
        </div>
      )}
    </div>
  );
}
