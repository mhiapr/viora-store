import { useEffect, useState } from "react";
import { api, Coupon, PriceRule } from "../../api/client";
import { t } from "../../i18n";

function toIso(value: string) {
  return new Date(value).toISOString();
}

export default function AdminCoupons() {
  const [coupons, setCoupons] = useState<Coupon[]>([]);
  const [rules, setRules] = useState<PriceRule[]>([]);
  const [form, setForm] = useState({
    code: "",
    discountType: "PERCENTAGE",
    discountValue: "10",
    usageLimitTotal: "",
    usageLimitPerUser: "1",
    validFrom: "",
    validUntil: "",
  });
  const [rule, setRule] = useState({ target: "", minQuantity: "10", discountPercentage: "5" });
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = async () => {
    try {
      const [couponsRes, rulesRes] = await Promise.all([api.coupons(), api.priceRules()]);
      setCoupons(couponsRes.data);
      setRules(rulesRes.data);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const createCoupon = async () => {
    try {
      await api.createCoupon({
        code: form.code,
        discountType: form.discountType,
        discountValue: Number(form.discountValue),
        usageLimitTotal: form.usageLimitTotal ? Number(form.usageLimitTotal) : undefined,
        usageLimitPerUser: form.usageLimitPerUser ? Number(form.usageLimitPerUser) : undefined,
        validFrom: toIso(form.validFrom),
        validUntil: toIso(form.validUntil),
      });
      setForm({ ...form, code: "" });
      setMessage(t("pages.admin.AdminCoupons.1"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const createRule = async () => {
    try {
      await api.createPriceRule({
        categoryRefId: rule.target || undefined,
        tiers: [
          {
            minQuantity: Number(rule.minQuantity),
            discountPercentage: Number(rule.discountPercentage),
          },
        ],
      });
      setMessage(t("pages.admin.AdminCoupons.2"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-6">
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {message && <p className="text-green-600 text-sm">{message}</p>}

      <div className="card p-5 space-y-3">
        <h2 className="font-semibold">{t("pages.admin.AdminCoupons.3")}</h2>
        <div className="grid md:grid-cols-3 gap-3">
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.4")}
            value={form.code}
            onChange={(e) => setForm({ ...form, code: e.target.value })}
          />
          <select
            className="input"
            value={form.discountType}
            onChange={(e) => setForm({ ...form, discountType: e.target.value })}
          >
            <option value="PERCENTAGE">{t("pages.admin.AdminCoupons.5")}</option>
            <option value="FIXED_AMOUNT">{t("pages.admin.AdminCoupons.6")}</option>
          </select>
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.7")}
            value={form.discountValue}
            onChange={(e) => setForm({ ...form, discountValue: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.8")}
            value={form.usageLimitTotal}
            onChange={(e) => setForm({ ...form, usageLimitTotal: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.9")}
            value={form.usageLimitPerUser}
            onChange={(e) => setForm({ ...form, usageLimitPerUser: e.target.value })}
          />
          <input
            className="input"
            type="datetime-local"
            value={form.validFrom}
            onChange={(e) => setForm({ ...form, validFrom: e.target.value })}
          />
          <input
            className="input"
            type="datetime-local"
            value={form.validUntil}
            onChange={(e) => setForm({ ...form, validUntil: e.target.value })}
          />
        </div>
        <button className="btn" onClick={createCoupon}>
          {t("pages.admin.AdminCoupons.10")}
        </button>
      </div>

      <div className="card p-5 space-y-3">
        <h2 className="font-semibold">{t("pages.admin.AdminCoupons.11")}</h2>
        <div className="grid md:grid-cols-3 gap-3">
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.12")}
            value={rule.target}
            onChange={(e) => setRule({ ...rule, target: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.13")}
            value={rule.minQuantity}
            onChange={(e) => setRule({ ...rule, minQuantity: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminCoupons.14")}
            value={rule.discountPercentage}
            onChange={(e) => setRule({ ...rule, discountPercentage: e.target.value })}
          />
        </div>
        <button className="btn" onClick={createRule}>
          {t("pages.admin.AdminCoupons.15")}
        </button>
      </div>

      <div className="grid md:grid-cols-2 gap-5">
        <div className="card overflow-hidden">
          <h2 className="font-semibold p-4 pb-0">{t("pages.admin.AdminCoupons.16")}</h2>
          <table className="w-full text-sm mt-3">
            <thead className="bg-slate-50 text-slate-500">
              <tr>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.17")}</th>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.18")}</th>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.19")}</th>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.20")}</th>
              </tr>
            </thead>
            <tbody>
              {coupons.length === 0 ? (
                <tr>
                  <td colSpan={4} className="p-6 text-center text-slate-500">
                    {t("pages.admin.AdminCoupons.21")}
                  </td>
                </tr>
              ) : (
                coupons.map((coupon) => (
                  <tr key={coupon.id} className="border-t border-slate-100">
                    <td className="p-3">{coupon.code}</td>
                    <td className="p-3">{coupon.discountType}</td>
                    <td className="p-3">{coupon.discountValue}</td>
                    <td className="p-3">{coupon.active ? t("pages.admin.AdminCoupons.22") : t("pages.admin.AdminCoupons.23")}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
        <div className="card overflow-hidden">
          <h2 className="font-semibold p-4 pb-0">{t("pages.admin.AdminCoupons.24")}</h2>
          <table className="w-full text-sm mt-3">
            <thead className="bg-slate-50 text-slate-500">
              <tr>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.25")}</th>
                <th className="text-right p-3">{t("pages.admin.AdminCoupons.26")}</th>
              </tr>
            </thead>
            <tbody>
              {rules.length === 0 ? (
                <tr>
                  <td colSpan={2} className="p-6 text-center text-slate-500">
                    {t("pages.admin.AdminCoupons.27")}
                  </td>
                </tr>
              ) : (
                rules.map((item) => (
                  <tr key={item.id} className="border-t border-slate-100">
                    <td className="p-3">{item.id.slice(0, 8)}</td>
                    <td className="p-3">
                      {item.tiers
                        .map((tier) => `${tier.minQuantity}+ : ${tier.discountPercentage}%`)
                        .join(t("pages.admin.AdminCoupons.28"))}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
