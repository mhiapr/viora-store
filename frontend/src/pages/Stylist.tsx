import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, StyleSetResult, WeatherOutfitResult } from "../api/client";
import { useAutoRevealOnScroll } from "../hooks/useScrollProgress";
import { t } from "../i18n";

const OCCASIONS = [
  t("pages.Stylist.1"),
  t("pages.Stylist.2"),
  t("pages.Stylist.3"),
  t("pages.Stylist.4"),
  t("pages.Stylist.5"),
  t("pages.Stylist.6"),
  t("pages.Stylist.7"),
  t("pages.Stylist.8"),
  t("pages.Stylist.9"),
  t("pages.Stylist.10"),
  t("pages.Stylist.11"),
  t("pages.Stylist.12"),
];

const GENDERS = [t("pages.Stylist.13"), t("pages.Stylist.14"), t("pages.Stylist.15"), t("pages.Stylist.16")];

const CITIES = [
  { name: t("pages.Stylist.17"), latitude: 35.6892, longitude: 51.389 },
  { name: t("pages.Stylist.18"), latitude: 35.84, longitude: 50.9391 },
  { name: t("pages.Stylist.19"), latitude: 32.6546, longitude: 51.668 },
  { name: t("pages.Stylist.20"), latitude: 36.2605, longitude: 59.6168 },
  { name: t("pages.Stylist.21"), latitude: 29.5918, longitude: 52.5837 },
  { name: t("pages.Stylist.22"), latitude: 38.0962, longitude: 46.2738 },
  { name: t("pages.Stylist.23"), latitude: 31.3183, longitude: 48.6706 },
  { name: t("pages.Stylist.24"), latitude: 34.6401, longitude: 50.8764 },
  { name: t("pages.Stylist.25"), latitude: 34.3142, longitude: 47.065 },
  { name: t("pages.Stylist.26"), latitude: 37.5527, longitude: 45.076 },
  { name: t("pages.Stylist.27"), latitude: 37.2808, longitude: 49.5832 },
  { name: t("pages.Stylist.28"), latitude: 29.4963, longitude: 60.8629 },
  { name: t("pages.Stylist.29"), latitude: 34.7983, longitude: 48.5146 },
  { name: t("pages.Stylist.30"), latitude: 30.2839, longitude: 57.0834 },
  { name: t("pages.Stylist.31"), latitude: 31.8974, longitude: 54.3569 },
  { name: t("pages.Stylist.32"), latitude: 38.2498, longitude: 48.2933 },
  { name: t("pages.Stylist.33"), latitude: 27.1832, longitude: 56.2666 },
  { name: t("pages.Stylist.34"), latitude: 34.0917, longitude: 49.6892 },
  { name: t("pages.Stylist.35"), latitude: 36.6764, longitude: 48.4963 },
  { name: t("pages.Stylist.36"), latitude: 36.2688, longitude: 50.0041 },
  { name: t("pages.Stylist.37"), latitude: 35.3219, longitude: 46.9862 },
  { name: t("pages.Stylist.38"), latitude: 33.4878, longitude: 48.3558 },
  { name: t("pages.Stylist.39"), latitude: 36.8427, longitude: 54.4439 },
  { name: t("pages.Stylist.40"), latitude: 36.5633, longitude: 53.0601 },
  { name: t("pages.Stylist.41"), latitude: 37.4747, longitude: 57.329 },
  { name: t("pages.Stylist.42"), latitude: 32.8663, longitude: 59.2211 },
  { name: t("pages.Stylist.43"), latitude: 28.9234, longitude: 50.8203 },
  { name: t("pages.Stylist.44"), latitude: 33.6374, longitude: 46.4227 },
  { name: t("pages.Stylist.45"), latitude: 32.3256, longitude: 50.8644 },
  { name: t("pages.Stylist.46"), latitude: 30.6682, longitude: 51.588 },
  { name: t("pages.Stylist.47"), latitude: 35.5769, longitude: 53.392 },
  { name: t("pages.Stylist.48"), latitude: 36.7011, longitude: 52.657 },
  { name: t("pages.Stylist.49"), latitude: 36.4696, longitude: 52.3507 },
  { name: t("pages.Stylist.50"), latitude: 36.6497, longitude: 51.4962 },
  { name: t("pages.Stylist.51"), latitude: 36.903, longitude: 50.6584 },
  { name: t("pages.Stylist.52"), latitude: 37.207, longitude: 50.004 },
  { name: t("pages.Stylist.53"), latitude: 37.472, longitude: 49.462 },
  { name: t("pages.Stylist.54"), latitude: 36.8167, longitude: 50.8739 },
  { name: t("pages.Stylist.55"), latitude: 33.985, longitude: 51.41 },
  { name: t("pages.Stylist.56"), latitude: 32.6346, longitude: 51.3667 },
  { name: t("pages.Stylist.57"), latitude: 32.7, longitude: 51.52 },
  { name: t("pages.Stylist.58"), latitude: 32.008, longitude: 51.864 },
  { name: t("pages.Stylist.59"), latitude: 34.296, longitude: 48.823 },
  { name: t("pages.Stylist.60"), latitude: 33.8973, longitude: 48.7516 },
  { name: t("pages.Stylist.61"), latitude: 32.3831, longitude: 48.4058 },
  { name: t("pages.Stylist.62"), latitude: 30.3392, longitude: 48.3043 },
  { name: t("pages.Stylist.63"), latitude: 30.556, longitude: 49.188 },
  { name: t("pages.Stylist.64"), latitude: 29.451, longitude: 55.681 },
  { name: t("pages.Stylist.65"), latitude: 30.4067, longitude: 55.9939 },
  { name: t("pages.Stylist.66"), latitude: 28.675, longitude: 57.74 },
  { name: t("pages.Stylist.67"), latitude: 29.106, longitude: 58.357 },
  { name: t("pages.Stylist.68"), latitude: 37.392, longitude: 46.238 },
  { name: t("pages.Stylist.69"), latitude: 38.432, longitude: 45.775 },
  { name: t("pages.Stylist.70"), latitude: 38.55, longitude: 44.952 },
  { name: t("pages.Stylist.71"), latitude: 36.969, longitude: 46.102 },
  { name: t("pages.Stylist.72"), latitude: 36.212, longitude: 57.681 },
  { name: t("pages.Stylist.73"), latitude: 36.213, longitude: 58.795 },
  { name: t("pages.Stylist.74"), latitude: 37.106, longitude: 58.509 },
  { name: t("pages.Stylist.75"), latitude: 35.274, longitude: 59.219 },
  { name: t("pages.Stylist.76"), latitude: 26.532, longitude: 53.98 },
  { name: t("pages.Stylist.77"), latitude: 26.949, longitude: 56.269 },
  { name: t("pages.Stylist.78"), latitude: 25.29, longitude: 60.643 },
  { name: t("pages.Stylist.79"), latitude: 27.202, longitude: 60.684 },
  { name: t("pages.Stylist.80"), latitude: 31.03, longitude: 61.497 },
];

export default function Stylist() {
  const [occasions, setOccasions] = useState<string[]>([t("pages.Stylist.81")]);
  const [gender, setGender] = useState(GENDERS[0]);
  const [styleSet, setStyleSet] = useState<StyleSetResult | null>(null);
  const [weather, setWeather] = useState<WeatherOutfitResult | null>(null);
  const [city, setCity] = useState(CITIES[0]);
  const [weatherNote, setWeatherNote] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  useAutoRevealOnScroll();

  const toggleOccasion = (item: string) => {
    setOccasions((current) => {
      if (current.includes(item)) {
        return current.length === 1 ? current : current.filter((value) => value !== item);
      }
      return [...current, item];
    });
  };

  const buildSets = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await api.aiStyleSet({ occasion: occasions.join(t("pages.Stylist.82")), gender });
      setStyleSet(res.data);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    buildSets();
  }, []);

  const loadWeather = async () => {
    setWeatherNote(null);
    try {
      const response = await fetch(
        `https://api.open-meteo.com/v1/forecast?latitude=${city.latitude}&longitude=${city.longitude}&current=temperature_2m,weather_code`,
      );
      const data = await response.json();
      const temperature = Math.round(data.current.temperature_2m);
      const condition = temperature <= 10 ? t("pages.Stylist.83") : temperature <= 22 ? t("pages.Stylist.84") : temperature <= 32 ? t("pages.Stylist.85") : t("pages.Stylist.86");
      const res = await api.aiWeatherOutfit({ temperatureC: temperature, condition, gender });
      setWeather(res.data);
      setWeatherNote(t("pages.Stylist.87", { "v0": (city.name), "v1": (temperature) }));
    } catch {
      setWeatherNote(t("pages.Stylist.88"));
    }
  };

  return (
    <div className="max-w-5xl mx-auto px-4 py-10 space-y-10">
      <header className="space-y-2 text-center">
        <h1 className="text-3xl font-bold text-slate-900">{t("pages.Stylist.89")}</h1>
        <p className="text-slate-500">
          {t("pages.Stylist.90")}
        </p>
      </header>

      {error && <p className="text-red-600 text-center text-sm">{error}</p>}

      <section className="card p-6 space-y-4">
        <div>
          <label className="mb-2 block text-sm font-medium">{t("pages.Stylist.91")}</label>
          <div className="flex flex-wrap gap-2">
            {OCCASIONS.map((item) => {
              const active = occasions.includes(item);
              return (
                <button
                  key={item}
                  type="button"
                  onClick={() => toggleOccasion(item)}
                  className={`chip px-3 py-1.5 border transition ${
                    active
                      ? "bg-brand-600 text-white border-brand-600"
                      : "bg-white border-slate-200 text-slate-600 hover:border-brand-300"
                  }`}
                >
                  {item}
                </button>
              );
            })}
          </div>
        </div>
        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm">{t("pages.Stylist.92")}</label>
            <select className="input" value={gender} onChange={(e) => setGender(e.target.value)}>
              {GENDERS.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
          </div>
          <div className="flex items-end">
            <button className="btn w-full" onClick={buildSets} disabled={loading}>
              {loading ? t("pages.Stylist.93") : t("pages.Stylist.94")}
            </button>
          </div>
        </div>
      </section>

      {styleSet && (
        <section className="space-y-4">
          <p className="text-sm text-slate-500">{styleSet.rationale}</p>
          <div className="grid gap-5 md:grid-cols-3">
            {styleSet.sets.map((set) => (
              <div key={set.name} className="card p-5 space-y-3">
                <p className="font-bold text-brand-700">{set.name}</p>
                <p className="text-xs text-slate-500">{set.description}</p>
                <ul className="space-y-2">
                  {set.items.map((item) => (
                    <li key={item.slug} className="rounded-xl border border-slate-100 p-3 text-sm">
                      <Link to={`/products/${item.slug}`} className="font-medium hover:text-brand-600">
                        {item.title}
                      </Link>
                      <p className="text-xs text-slate-500 mt-1">{item.reason}</p>
                    </li>
                  ))}
                </ul>
              </div>
            ))}
          </div>
        </section>
      )}

      <section className="card p-6 space-y-4">
        <h2 className="font-bold text-brand-700">{t("pages.Stylist.95")}</h2>
        <div className="flex flex-wrap items-end gap-3">
          <div className="min-w-[12rem]">
            <label className="mb-1 block text-sm">{t("pages.Stylist.96")}</label>
            <select
              className="input"
              value={city.name}
              onChange={(e) => setCity(CITIES.find((item) => item.name === e.target.value) ?? CITIES[0])}
            >
              {CITIES.map((item) => (
                <option key={item.name} value={item.name}>
                  {item.name}
                </option>
              ))}
            </select>
          </div>
          <button className="btn-outline" onClick={loadWeather}>
            {t("pages.Stylist.97")}
          </button>
        </div>
        {weatherNote && <p className="text-sm text-slate-500">{weatherNote}</p>}
        {weather && (
          <div className="space-y-3">
            <p className="font-medium text-slate-800">{weather.summary}</p>
            <div className="grid gap-3 md:grid-cols-2">
              {weather.items.map((item) => (
                <div key={item.slug} className="rounded-xl border border-slate-100 p-3 text-sm">
                  <Link to={`/products/${item.slug}`} className="font-medium hover:text-brand-600">
                    {item.title}
                  </Link>
                  <p className="text-xs text-slate-500 mt-1">{item.reason}</p>
                </div>
              ))}
            </div>
          </div>
        )}
      </section>
    </div>
  );
}