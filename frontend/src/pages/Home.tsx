import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, ProductSummary } from "../api/client";
import ProductCard from "../components/ProductCard";
import Hero3D from "../components/Hero3D";
import Aurora from "../components/ui/Aurora";
import Marquee from "../components/ui/Marquee";
import SpotlightCard from "../components/ui/SpotlightCard";
import { looks } from "../data/gallery";
import { t } from "../i18n";

const categories = [
  { slug: "mens", title: t("pages.Home.1"), image: looks[8], desc: t("pages.Home.2") },
  { slug: "womens", title: t("pages.Home.3"), image: looks[0], desc: t("pages.Home.4") },
  { slug: "kids", title: t("pages.Home.5"), image: looks[16], desc: t("pages.Home.6") },
];

const trustItems = [
  t("pages.Home.7"),
  t("pages.Home.8"),
  t("pages.Home.9"),
  t("pages.Home.10"),
  t("pages.Home.11"),
  t("pages.Home.12"),
];

export default function Home() {
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const featuredLooks = looks.slice(0, 8);

  useEffect(() => {
    api
      .products({ size: 8 })
      .then((res) => setProducts(res.data))
      .catch(() => undefined);
  }, []);

  return (
    <div className="space-y-16 pb-10">
      <section className="relative overflow-hidden">
        <Aurora />
        <div className="max-w-6xl mx-auto px-4 pt-10 pb-4 grid md:grid-cols-2 items-center gap-10">
          <div className="space-y-6 animate-tilt-in">
            <span className="chip gradient-border text-brand-700 font-medium px-4 py-1.5">
              {t("pages.Home.13")}
            </span>
            <h1 className="text-3xl md:text-5xl font-extrabold leading-[1.35]">
              <span className="text-shine">{t("pages.Home.14")}</span> {t("pages.Home.15")}
            </h1>
            <p className="text-slate-600 leading-8 max-w-lg">
              {t("pages.Home.16")}
            </p>
            <div className="flex flex-wrap gap-3">
              <Link to="/products" className="btn px-7 py-3 shadow-lg shadow-brand-500/20 hover:-translate-y-0.5 transition">
                {t("pages.Home.17")}
              </Link>
              <Link to="/collection" className="btn-gold px-7 py-3 hover:-translate-y-0.5 transition">
                {t("pages.Home.18")}
              </Link>
              <Link to="/collection" className="btn-outline px-7 py-3 bg-white/70 backdrop-blur">
                {t("pages.Home.19")}
              </Link>
            </div>
          </div>
          <Hero3D />
        </div>
        <div className="max-w-6xl mx-auto px-4">
          <Marquee items={trustItems} />
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4">
        <div className="grid sm:grid-cols-3 gap-5">
          {categories.map((category) => (
            <SpotlightCard key={category.slug} className="border border-brand-100 bg-white">
              <Link to={`/products?category=${category.slug}`} className="block group">
                <div className="relative overflow-hidden rounded-t-2xl">
                  <img
                    src={category.image}
                    alt={category.title}
                    className="w-full h-56 object-cover group-hover:scale-105 transition duration-500"
                  />
                  <div className="absolute inset-0 bg-gradient-to-t from-black/50 via-transparent to-transparent" />
                </div>
                <div className="p-4 flex items-center justify-between">
                  <div>
                    <p className="font-bold text-brand-700 text-lg">{category.title}</p>
                    <p className="text-slate-500 text-xs mt-1">{category.desc}</p>
                  </div>
                  <span className="text-accent-500 transition group-hover:-translate-x-1">←</span>
                </div>
              </Link>
            </SpotlightCard>
          ))}
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4">
        <div className="flex items-end justify-between mb-6">
          <div>
            <h2 className="text-2xl font-bold text-slate-800">{t("pages.Home.20")}</h2>
            <p className="text-sm text-slate-500 mt-1">{t("pages.Home.21")}</p>
          </div>
          <Link to="/assistant" className="text-brand-600 text-sm font-medium hover:text-brand-700">
            {t("pages.Home.22")}
          </Link>
        </div>
        <div className="grid gap-4 md:grid-cols-3 md:grid-rows-2">
          <SpotlightCard className="md:row-span-2 bg-gradient-to-br from-brand-700 to-brand-600 text-white border-0 p-6 flex flex-col justify-between min-h-[16rem]">
            <div className="space-y-3">
              <span className="text-3xl">🧠</span>
              <p className="text-xl font-bold">{t("pages.Home.23")}</p>
              <p className="text-white/80 text-sm leading-7">
                {t("pages.Home.24")}
              </p>
            </div>
            <Link to="/assistant?tab=chat" className="mt-4 inline-flex w-fit rounded-xl bg-white/15 px-4 py-2 text-sm hover:bg-white/25 transition">
              {t("pages.Home.25")}
            </Link>
          </SpotlightCard>
          <Link to="/assistant?tab=size" className="group block">
            <SpotlightCard className="bg-white border border-slate-100 p-6 transition group-hover:-translate-y-1 group-hover:shadow-lg">
              <span className="text-2xl">📏</span>
              <p className="font-bold text-brand-700 mt-3">{t("pages.Home.26")}</p>
              <p className="text-sm text-slate-500 mt-1 leading-7">{t("pages.Home.27")}</p>
              <span className="mt-3 inline-block text-xs font-medium text-brand-600">{t("pages.Home.28")}</span>
            </SpotlightCard>
          </Link>
          <Link to="/profile" className="group block">
            <SpotlightCard className="bg-white border border-slate-100 p-6 transition group-hover:-translate-y-1 group-hover:shadow-lg">
              <span className="text-2xl">🪞</span>
              <p className="font-bold text-brand-700 mt-3">{t("pages.Home.29")}</p>
              <p className="text-sm text-slate-500 mt-1 leading-7">{t("pages.Home.30")}</p>
              <span className="mt-3 inline-block text-xs font-medium text-brand-600">{t("pages.Home.31")}</span>
            </SpotlightCard>
          </Link>
          <Link to="/assistant?tab=chat&q=%D8%B4%D8%B1%D8%A7%DB%8C%D8%B7%20%D8%A7%D8%B1%D8%B3%D8%A7%D9%84%20%D8%B3%D9%81%D8%A7%D8%B1%D8%B4%20%DA%86%DB%8C%D8%B3%D8%AA%D8%9F" className="group block">
            <SpotlightCard className="bg-white border border-slate-100 p-6 transition group-hover:-translate-y-1 group-hover:shadow-lg">
              <span className="text-2xl">🚚</span>
              <p className="font-bold text-brand-700 mt-3">{t("pages.Home.32")}</p>
              <p className="text-sm text-slate-500 mt-1 leading-7">{t("pages.Home.33")}</p>
              <span className="mt-3 inline-block text-xs font-medium text-brand-600">{t("pages.Home.34")}</span>
            </SpotlightCard>
          </Link>
          <Link to="/assistant?tab=chat&q=%DA%A9%DB%8C%D9%81%20%D9%BE%D9%88%D9%84%20%D9%88%20%D8%B1%D9%88%D8%B4%E2%80%8C%D9%87%D8%A7%DB%8C%20%D9%BE%D8%B1%D8%AF%D8%A7%D8%AE%D8%AA" className="group block">
            <SpotlightCard className="bg-white border border-slate-100 p-6 transition group-hover:-translate-y-1 group-hover:shadow-lg">
              <span className="text-2xl">💳</span>
              <p className="font-bold text-brand-700 mt-3">{t("pages.Home.35")}</p>
              <p className="text-sm text-slate-500 mt-1 leading-7">{t("pages.Home.36")}</p>
              <span className="mt-3 inline-block text-xs font-medium text-brand-600">{t("pages.Home.37")}</span>
            </SpotlightCard>
          </Link>
        </div>      </section>

      <section className="max-w-6xl mx-auto px-4">
        <div className="flex items-center justify-between mb-5">
          <div>
            <h2 className="text-2xl font-bold text-slate-800">{t("pages.Home.38")}</h2>
            <p className="text-sm text-slate-500 mt-1">{t("pages.Home.39")}</p>
          </div>
          <Link to="/collection" className="text-brand-600 text-sm font-medium hover:text-brand-700">
            {t("pages.Home.40")}
          </Link>
        </div>
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {featuredLooks.map((src, index) => (
            <Link key={src} to="/collection" className="group relative overflow-hidden rounded-2xl shadow-sm hover:shadow-xl transition">
              <img
                src={src}
                alt={t("pages.Home.41", { "v0": (index + 1) })}
                className="w-full aspect-[4/5] object-cover group-hover:scale-105 transition duration-500"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/40 via-transparent to-transparent opacity-0 group-hover:opacity-100 transition" />
              <span className="absolute bottom-3 right-3 text-white text-xs opacity-0 group-hover:opacity-100 transition">
                {t("pages.Home.42")}
              </span>
            </Link>
          ))}
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4">
        <div className="flex items-center justify-between mb-5">
          <div>
            <h2 className="text-2xl font-bold text-slate-800">{t("pages.Home.43")}</h2>
            <p className="text-sm text-slate-500 mt-1">{t("pages.Home.44")}</p>
          </div>
          <Link to="/products" className="text-brand-600 text-sm font-medium hover:text-brand-700">
            {t("pages.Home.45")}
          </Link>
        </div>
        {products.length === 0 ? (
          <div className="card p-10 text-center text-slate-500">{t("pages.Home.46")}</div>
        ) : (
          <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-5">
            {products.map((product, index) => (
              <ProductCard key={product.id} product={product} badge={index === 0 ? t("pages.Home.47") : undefined} />
            ))}
          </div>
        )}
      </section>

      <section className="max-w-6xl mx-auto px-4">
        <div className="relative overflow-hidden rounded-3xl bg-brand-700 text-white p-8 md:p-12 grid md:grid-cols-2 gap-8 items-center noise">
          <div className="absolute -top-24 -left-16 h-64 w-64 rounded-full bg-accent-500/25 blur-3xl" />
          <div className="absolute -bottom-24 -right-10 h-64 w-64 rounded-full bg-brand-500/30 blur-3xl" />
          <div className="relative space-y-4">
            <h2 className="text-2xl font-bold">{t("pages.Home.48")}</h2>
            <p className="text-white/85 leading-8">
              {t("pages.Home.49")}
            </p>
            <Link to="/assistant" className="inline-block btn-gold px-6 py-3">
              {t("pages.Home.50")}
            </Link>
          </div>
          <div className="relative space-y-3 text-sm">
            {[
              t("pages.Home.51"),
              t("pages.Home.52"),
              t("pages.Home.53"),
              t("pages.Home.54"),
            ].map((item) => (
              <div key={item} className="flex items-center gap-3 bg-white/10 rounded-xl px-4 py-3 backdrop-blur">
                <span className="text-accent-500">◆</span>
                <span>{item}</span>
              </div>
            ))}
          </div>
        </div>
      </section>
    </div>
  );
}
