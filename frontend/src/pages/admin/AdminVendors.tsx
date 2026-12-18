import { useEffect, useState } from "react";
import { api, Vendor } from "../../api/client";
import { t } from "../../i18n";

const STATUS_LABELS: Record<string, string> = {
  PENDING_REVIEW: t("pages.admin.AdminVendors.1"),
  APPROVED: t("pages.admin.AdminVendors.2"),
  ACTIVE: t("pages.admin.AdminVendors.3"),
  SUSPENDED: t("pages.admin.AdminVendors.4"),
  REJECTED: t("pages.admin.AdminVendors.5"),
};

export default function AdminVendors() {
  const [vendors, setVendors] = useState<Vendor[]>([]);
  const [error, setError] = useState<string | null>(null);

  const load = () =>
    api
      .vendors()
      .then((res) => setVendors(res.data))
      .catch((err) => setError((err as Error).message));

  useEffect(() => {
    load();
  }, []);

  const changeStatus = async (vendorId: string, status: string) => {
    try {
      await api.changeVendorStatus(vendorId, status);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const changeCommission = async (vendor: Vendor, value: string) => {
    const rate = Number(value);
    if (Number.isNaN(rate)) return;
    try {
      await api.updateVendorCommission(vendor.id, rate);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-5">
      <h2 className="text-lg font-semibold">{t("pages.admin.AdminVendors.6")}</h2>
      {error && <p className="text-red-600 text-sm">{error}</p>}
      <div className="card overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="text-right p-3">{t("pages.admin.AdminVendors.7")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminVendors.8")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminVendors.9")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminVendors.10")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminVendors.11")}</th>
            </tr>
          </thead>
          <tbody>
            {vendors.length === 0 ? (
              <tr>
                <td colSpan={5} className="p-6 text-center text-slate-500">
                  {t("pages.admin.AdminVendors.12")}
                </td>
              </tr>
            ) : (
              vendors.map((vendor) => (
                <tr key={vendor.id} className="border-t border-slate-100">
                  <td className="p-3">{vendor.businessName}</td>
                  <td className="p-3">{vendor.nationalId}</td>
                  <td className="p-3">{STATUS_LABELS[vendor.status] ?? vendor.status}</td>
                  <td className="p-3">
                    <input
                      className="input w-20 py-1"
                      defaultValue={String(vendor.defaultCommissionRate)}
                      onBlur={(e) => changeCommission(vendor, e.target.value)}
                    />
                  </td>
                  <td className="p-3 flex gap-2">
                    <button
                      className="btn-outline py-1 px-2"
                      onClick={() => changeStatus(vendor.id, "ACTIVE")}
                    >
                      {t("pages.admin.AdminVendors.13")}
                    </button>
                    <button
                      className="btn-outline py-1 px-2"
                      onClick={() => changeStatus(vendor.id, "SUSPENDED")}
                    >
                      {t("pages.admin.AdminVendors.14")}
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
