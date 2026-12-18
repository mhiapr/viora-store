import { useCallback, useEffect, useState } from "react";
import { api, ProductSummary, uploadMedia } from "../../api/client";
import { t } from "../../i18n";

const statusLabels: Record<string, string> = {
  DRAFT: t("pages.admin.AdminProducts.1"),
  PENDING_APPROVAL: t("pages.admin.AdminProducts.2"),
  PUBLISHED: t("pages.admin.AdminProducts.3"),
  ARCHIVED: t("pages.admin.AdminProducts.4"),
};

interface Option {
  id: string;
  name: string;
}

export default function AdminProducts() {
  const [products, setProducts] = useState<ProductSummary[]>([]);
  const [status, setStatus] = useState("");
  const [search, setSearch] = useState("");
  const [categories, setCategories] = useState<Option[]>([]);
  const [brands, setBrands] = useState<Option[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);
  const [showForm, setShowForm] = useState(false);
  const [saving, setSaving] = useState(false);
  const [form, setForm] = useState({
    title: "",
    slug: "",
    categoryId: "",
    brandId: "",
    description: "",
    sku: "",
    price: "",
    imageUrl: "",
    publish: true,
  });

  const load = useCallback(() => {
    api
      .adminProducts({ status: status || undefined, search: search || undefined })
      .then((res) => setProducts(res.data))
      .catch((err) => setError((err as Error).message));
  }, [status, search]);

  useEffect(() => {
    load();
  }, [load]);

  useEffect(() => {
    api.categories().then((res) => setCategories(res.data)).catch(() => undefined);
    api.brands().then((res) => setBrands(res.data)).catch(() => undefined);
  }, []);

  async function changeStatus(productId: string, next: string) {
    setBusyId(productId);
    setError(null);
    try {
      await api.adminChangeProductStatus(productId, next);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusyId(null);
    }
  }

  async function createProduct() {
    setError(null);
    setSuccess(null);
    if (!form.title.trim() || !form.categoryId) {
      setError(t("pages.admin.AdminProducts.5"));
      return;
    }
    setSaving(true);
    try {
      const slug = form.slug.trim() || `product-${Date.now()}`;
      const created = await api.createProduct({
        categoryId: form.categoryId,
        brandId: form.brandId || undefined,
        title: form.title.trim(),
        slug,
        description: form.description,
        status: "DRAFT",
      });
      const productId = created.data.id;
      if (form.sku.trim() && form.price) {
        await api.addVariant(productId, {
          sku: form.sku.trim(),
          attributes: { size: "M", color: "default" },
          basePriceAmount: Number(form.price),
        });
      }
      if (form.imageUrl.trim()) {
        await api.addProductImage(productId, { url: form.imageUrl.trim(), primary: true });
      }
      if (form.publish) {
        await api.publishProduct(productId);
      }
      setSuccess(t("pages.admin.AdminProducts.6"));
      setForm({ title: "", slug: "", categoryId: "", brandId: "", description: "", sku: "", price: "", imageUrl: "", publish: true });
      setShowForm(false);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setSaving(false);
    }
  }

  async function uploadImage(file: File) {
    try {
      const url = await uploadMedia(file);
      setForm((prev) => ({ ...prev, imageUrl: url }));
    } catch (err) {
      setError((err as Error).message);
    }
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-3 md:flex-row md:items-center">
        <input
          className="input md:w-64"
          placeholder={t("pages.admin.AdminProducts.7")}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <select className="input md:w-48" value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">{t("pages.admin.AdminProducts.8")}</option>
          {Object.entries(statusLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </select>
        <button className="btn md:mr-auto" onClick={() => setShowForm((value) => !value)}>
          {showForm ? t("pages.admin.AdminProducts.9") : t("pages.admin.AdminProducts.10")}
        </button>
      </div>

      {error && <p className="text-red-600">{error}</p>}
      {success && <p className="text-green-600">{success}</p>}

      {showForm && (
        <div className="card space-y-4 p-5">
          <h3 className="font-bold text-brand-700">{t("pages.admin.AdminProducts.11")}</h3>
          <div className="grid gap-4 md:grid-cols-2">
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.12")}</label>
              <input className="input" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
            </div>
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.13")}</label>
              <input className="input" value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} />
            </div>
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.14")}</label>
              <select className="input" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: e.target.value })}>
                <option value="">{t("pages.admin.AdminProducts.15")}</option>
                {categories.map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.16")}</label>
              <select className="input" value={form.brandId} onChange={(e) => setForm({ ...form, brandId: e.target.value })}>
                <option value="">{t("pages.admin.AdminProducts.17")}</option>
                {brands.map((brand) => (
                  <option key={brand.id} value={brand.id}>
                    {brand.name}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.18")}</label>
              <input className="input" value={form.sku} onChange={(e) => setForm({ ...form, sku: e.target.value })} />
            </div>
            <div>
              <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.19")}</label>
              <input
                className="input"
                type="number"
                value={form.price}
                onChange={(e) => setForm({ ...form, price: e.target.value })}
              />
            </div>
          </div>
          <div>
            <label className="mb-1 block text-sm">{t("pages.admin.AdminProducts.20")}</label>
            <textarea
              className="input min-h-[80px]"
              value={form.description}
              onChange={(e) => setForm({ ...form, description: e.target.value })}
            />
          </div>
          <div className="flex flex-wrap items-center gap-3">
            <input
              className="input flex-1 min-w-[200px]"
              placeholder={t("pages.admin.AdminProducts.21")}
              value={form.imageUrl}
              onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
            />
            <label className="btn-outline cursor-pointer">
              {t("pages.admin.AdminProducts.22")}
              <input
                type="file"
                accept="image/*"
                className="hidden"
                onChange={(e) => {
                  const file = e.target.files?.[0];
                  if (file) uploadImage(file);
                }}
              />
            </label>
            {form.imageUrl && <img src={form.imageUrl} alt={t("pages.admin.AdminProducts.23")} className="h-14 w-14 rounded-lg object-cover" />}
          </div>
          <label className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              checked={form.publish}
              onChange={(e) => setForm({ ...form, publish: e.target.checked })}
            />
            {t("pages.admin.AdminProducts.24")}
          </label>
          <button className="btn" onClick={createProduct} disabled={saving}>
            {saving ? t("pages.admin.AdminProducts.25") : t("pages.admin.AdminProducts.26")}
          </button>
        </div>
      )}

      <div className="card overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="p-3 text-right">{t("pages.admin.AdminProducts.27")}</th>
              <th className="p-3 text-right">{t("pages.admin.AdminProducts.28")}</th>
              <th className="p-3 text-right">{t("pages.admin.AdminProducts.29")}</th>
              <th className="p-3 text-right">{t("pages.admin.AdminProducts.30")}</th>
              <th className="p-3 text-right">{t("pages.admin.AdminProducts.31")}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {products.map((product) => (
              <tr key={product.id}>
                <td className="p-3">{product.title}</td>
                <td className="p-3 text-slate-500">{product.slug}</td>
                <td className="p-3">{statusLabels[product.status] ?? product.status}</td>
                <td className="p-3">
                  {product.minPriceAmount ? `${product.minPriceAmount.toLocaleString("fa-IR")} ${product.currency}` : "-"}
                </td>
                <td className="p-3">
                  <div className="flex gap-2">
                    {product.status !== "PUBLISHED" && (
                      <button
                        className="btn px-3 py-1 text-xs"
                        disabled={busyId === product.id}
                        onClick={() => changeStatus(product.id, "PUBLISHED")}
                      >
                        {t("pages.admin.AdminProducts.32")}
                      </button>
                    )}
                    {product.status !== "ARCHIVED" && (
                      <button
                        className="btn-outline px-3 py-1 text-xs"
                        disabled={busyId === product.id}
                        onClick={() => changeStatus(product.id, "ARCHIVED")}
                      >
                        {t("pages.admin.AdminProducts.33")}
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
            {products.length === 0 && (
              <tr>
                <td colSpan={5} className="p-6 text-center text-slate-500">
                  {t("pages.admin.AdminProducts.34")}
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
