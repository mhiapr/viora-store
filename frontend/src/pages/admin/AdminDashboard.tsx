import { useEffect, useState } from "react";
import { api, AdminDashboard as DashboardData } from "../../api/client";
import { t } from "../../i18n";

const orderStatusLabels: Record<string, string> = {
  AWAITING_PAYMENT: t("pages.admin.AdminDashboard.1"),
  PAYMENT_FAILED: t("pages.admin.AdminDashboard.2"),
  PARTIALLY_PAID: t("pages.admin.AdminDashboard.3"),
  PAID: t("pages.admin.AdminDashboard.4"),
  CANCELLED: t("pages.admin.AdminDashboard.5"),
};

export default function AdminDashboard() {
  const [data, setData] = useState<DashboardData | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api
      .adminDashboard()
      .then((res) => setData(res.data))
      .catch((err) => setError((err as Error).message));
  }, []);

  if (error) return <p className="text-red-600">{error}</p>;
  if (!data) return <p className="text-slate-500">{t("pages.admin.AdminDashboard.6")}</p>;

  const cards = [
    { label: t("pages.admin.AdminDashboard.7"), value: data.totalUsers },
    { label: t("pages.admin.AdminDashboard.8"), value: data.totalProducts },
    { label: t("pages.admin.AdminDashboard.9"), value: data.publishedProducts },
    { label: t("pages.admin.AdminDashboard.10"), value: data.totalOrders },
    { label: t("pages.admin.AdminDashboard.11"), value: data.paidOrders },
    { label: t("pages.admin.AdminDashboard.12"), value: data.pendingReviews },
    { label: t("pages.admin.AdminDashboard.13"), value: `${data.paidRevenue.toLocaleString("fa-IR")} ${data.revenueCurrency}` },
    {
      label: t("pages.admin.AdminDashboard.14"),
      value: `${Math.round(data.averageOrderValue).toLocaleString("fa-IR")} ${data.revenueCurrency}`,
    },
  ];

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
        {cards.map((card) => (
          <div key={card.label} className="card p-5">
            <p className="text-sm text-slate-500">{card.label}</p>
            <p className="text-2xl font-bold mt-2">{card.value}</p>
          </div>
        ))}
      </div>
      <div className="card p-5">
        <h2 className="font-bold mb-3">{t("pages.admin.AdminDashboard.15")}</h2>
        <ul className="divide-y divide-slate-100">
          {Object.entries(data.ordersByStatus).map(([status, count]) => (
            <li key={status} className="flex items-center justify-between py-2 text-sm">
              <span>{orderStatusLabels[status] ?? status}</span>
              <span className="font-medium">{count}</span>
            </li>
          ))}
        </ul>
      </div>
    </div>
  );
}
