import { FormEvent, useEffect, useState } from "react";
import { useAuth } from "../auth/AuthContext";
import { api, PriceAlert, ProductSummary, uploadMedia, UserPhoto } from "../api/client";
import { t } from "../i18n";

export default function Profile() {
  const { user, logout, setUser } = useAuth();
  const [displayName, setDisplayName] = useState(user?.displayName ?? "");
  const [email, setEmail] = useState(user?.email ?? "");
  const [avatarUrl, setAvatarUrl] = useState(user?.avatarUrl ?? "");
  const [photos, setPhotos] = useState<UserPhoto[]>([]);
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [selectedPhoto, setSelectedPhoto] = useState<string>("");
  const [selectedProduct, setSelectedProduct] = useState<string>("");
  const [tryOnImage, setTryOnImage] = useState<string | null>(null);
  const [tryOnMessage, setTryOnMessage] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [priceAlerts, setPriceAlerts] = useState<PriceAlert[]>([]);

  useEffect(() => {
    api.myPhotos().then((res) => setPhotos(res.data)).catch(() => undefined);
    api.products({ size: 12 }).then((res) => setProducts(res.data)).catch(() => undefined);
    api.priceAlerts().then((res) => setPriceAlerts(res.data)).catch(() => undefined);
  }, []);

  if (!user) return null;

  const name = user.displayName?.trim() || t("pages.Profile.1", { "v0": (user.phoneNumber.slice(-4)) });

  async function saveProfile(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res = await api.updateProfile({ displayName, email, avatarUrl });
      setUser(res.data);
      setMessage(t("pages.Profile.2"));
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  async function onUpload(file: File) {
    setError(null);
    try {
      const url = await uploadMedia(file);
      const res = await api.uploadPhoto(url);
      setPhotos((prev) => [res.data, ...prev]);
      setMessage(t("pages.Profile.3"));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function removePhoto(photoId: string) {
    try {
      await api.deletePhoto(photoId);
      setPhotos((prev) => prev.filter((photo) => photo.id !== photoId));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  async function runTryOn() {
    setError(null);
    setTryOnMessage(null);
    setTryOnImage(null);
    if (!selectedPhoto || !selectedProduct) {
      setError(t("pages.Profile.4"));
      return;
    }
    const product = products.find((item) => item.id === selectedProduct);
    setBusy(true);
    try {
      const res = await api.aiTryOn({
        userPhotoUrl: `${window.location.origin}${selectedPhoto}`,
        productImageUrl: product?.primaryImageUrl
          ? `${window.location.origin}${product.primaryImageUrl}`
          : `${window.location.origin}/logo.svg`,
        productTitle: product?.title,
      });
      setTryOnMessage(res.data.message);
      setTryOnImage(res.data.imageUrl);
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="mx-auto max-w-3xl space-y-6 px-4 py-8">
      <div className="card flex flex-wrap items-center gap-4 p-6">
        {user.avatarUrl ? (
          <img src={user.avatarUrl} alt={name} className="h-16 w-16 rounded-full border border-brand-100 object-cover" />
        ) : (
          <span className="flex h-16 w-16 items-center justify-center rounded-full bg-gradient-to-br from-brand-500 to-brand-700 text-2xl font-bold text-white">
            {name.charAt(0)}
          </span>
        )}
        <div className="flex-1">
          <p className="text-xl font-bold text-brand-700">{name}</p>
          <p className="text-sm text-slate-500">{user.phoneNumber}</p>
          <p className="text-xs text-slate-400">{t("pages.Profile.5")} {user.roles.join(t("pages.Profile.6")) || "-"}</p>
        </div>
        <button className="btn-outline" onClick={logout}>
          {t("pages.Profile.7")}
        </button>
      </div>

      {message && <p className="text-sm text-green-600">{message}</p>}
      {error && <p className="text-sm text-red-600">{error}</p>}

      <form onSubmit={saveProfile} className="card space-y-4 p-6">
        <h2 className="font-bold text-brand-700">{t("pages.Profile.8")}</h2>
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm">{t("pages.Profile.9")}</label>
            <input className="input" value={displayName} onChange={(e) => setDisplayName(e.target.value)} />
          </div>
          <div>
            <label className="mb-1 block text-sm">{t("pages.Profile.10")}</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} />
          </div>
        </div>
        <div>
          <label className="mb-1 block text-sm">{t("pages.Profile.11")}</label>
          <input className="input" value={avatarUrl} onChange={(e) => setAvatarUrl(e.target.value)} />
        </div>
        <button className="btn" disabled={busy}>
          {t("pages.Profile.12")}
        </button>
      </form>

      <div className="card space-y-4 p-6">
        <div className="flex items-center justify-between">
          <h2 className="font-bold text-brand-700">{t("pages.Profile.13")}</h2>
          <span className="text-xs text-slate-400">{photos.length} {t("pages.Profile.14")}</span>
        </div>
        <p className="text-sm text-slate-500">
          {t("pages.Profile.15")}
        </p>
        <div className="flex flex-wrap items-center gap-3">
          {photos.map((photo) => (
            <div key={photo.id} className="w-28 space-y-1">
              <img src={photo.url} alt={t("pages.Profile.16")} className="h-32 w-28 rounded-xl border border-slate-200 object-cover" />
              <div className="flex gap-1">
                <button
                  type="button"
                  className="chip bg-brand-50 text-xs text-brand-700"
                  onClick={() => setAvatarUrl(photo.url)}
                >
                  {t("pages.Profile.17")}
                </button>
                <button
                  type="button"
                  className="chip bg-slate-100 text-xs text-slate-600"
                  onClick={() => removePhoto(photo.id)}
                >
                  {t("pages.Profile.18")}
                </button>
              </div>
            </div>
          ))}
          {photos.length < 3 && (
            <label className="flex h-32 w-28 cursor-pointer flex-col items-center justify-center rounded-xl border-2 border-dashed border-brand-200 text-brand-500 hover:bg-brand-50">
              <span className="text-2xl">+</span>
              <span className="text-xs">{t("pages.Profile.19")}</span>
              <input
                type="file"
                accept="image/*"
                className="hidden"
                onChange={(e) => {
                  const file = e.target.files?.[0];
                  if (file) onUpload(file);
                }}
              />
            </label>
          )}
        </div>
      </div>

      <div className="card space-y-4 p-6">
        <h2 className="font-bold text-brand-700">{t("pages.Profile.20")}</h2>
        <p className="text-sm text-slate-500">
          {t("pages.Profile.21")}
        </p>
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm">{t("pages.Profile.22")}</label>
            <select className="input" value={selectedPhoto} onChange={(e) => setSelectedPhoto(e.target.value)}>
              <option value="">{t("pages.Profile.23")}</option>
              {photos.map((photo) => (
                <option key={photo.id} value={photo.url}>
                  {photo.createdAt.slice(0, 10)}
                </option>
              ))}
            </select>
          </div>
          <div>
            <label className="mb-1 block text-sm">{t("pages.Profile.24")}</label>
            <select className="input" value={selectedProduct} onChange={(e) => setSelectedProduct(e.target.value)}>
              <option value="">{t("pages.Profile.25")}</option>
              {products.map((product) => (
                <option key={product.id} value={product.id}>
                  {product.title}
                </option>
              ))}
            </select>
          </div>
        </div>
        <button className="btn-gold" onClick={runTryOn} disabled={busy}>
          {t("pages.Profile.26")}
        </button>
        {tryOnMessage && <p className="text-sm text-slate-600">{tryOnMessage}</p>}
        {tryOnImage && (
          <img src={tryOnImage} alt={t("pages.Profile.27")} className="max-h-96 rounded-2xl border border-slate-200 object-contain" />
        )}
      </div>

      <div className="card space-y-4 p-6">
        <h2 className="font-bold text-brand-700">{t("pages.Profile.28")}</h2>
        {priceAlerts.length === 0 ? (
          <p className="text-sm text-slate-500">
            {t("pages.Profile.29")}
          </p>
        ) : (
          <ul className="space-y-2">
            {priceAlerts.map((alert) => (
              <li
                key={alert.id}
                className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-slate-200 px-3 py-2 text-sm"
              >
                <span className="font-medium text-slate-700">{alert.sku}</span>
                <span className="text-slate-500">
                  {t("pages.Profile.30")} {alert.targetPrice.toLocaleString("fa-IR")} {t("pages.Profile.31")}
                </span>
                <span
                  className={`chip text-xs ${
                    alert.matched ? "bg-emerald-50 text-emerald-700" : "bg-slate-100 text-slate-600"
                  }`}
                >
                  {alert.matched ? t("pages.Profile.32") : t("pages.Profile.33")}
                </span>
                <button
                  className="text-xs text-red-500"
                  onClick={async () => {
                    await api.deletePriceAlert(alert.id).catch(() => undefined);
                    setPriceAlerts((prev) => prev.filter((item) => item.id !== alert.id));
                  }}
                >
                  {t("pages.Profile.34")}
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
