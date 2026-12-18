import { NavLink, Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../../auth/AuthContext";
import { t } from "../../i18n";

const tabs = [
  { to: "/admin", label: t("pages.admin.AdminLayout.1"), end: true },
  { to: "/admin/products", label: t("pages.admin.AdminLayout.2"), end: false },
  { to: "/admin/orders", label: t("pages.admin.AdminLayout.3"), end: false },
  { to: "/admin/reviews", label: t("pages.admin.AdminLayout.4"), end: false },
  { to: "/admin/inventory", label: t("pages.admin.AdminLayout.5"), end: false },
  { to: "/admin/coupons", label: t("pages.admin.AdminLayout.6"), end: false },
  { to: "/admin/vendors", label: t("pages.admin.AdminLayout.7"), end: false },
  { to: "/admin/returns", label: t("pages.admin.AdminLayout.8"), end: false },
  { to: "/admin/telegram", label: t("pages.admin.AdminLayout.9"), end: false },
];

export default function AdminLayout() {
  const { user, loading } = useAuth();
  if (loading) return <p className="text-slate-500">{t("pages.admin.AdminLayout.10")}</p>;
  if (!user) return <Navigate to="/login" replace />;
  if (!user.roles.includes("ADMIN")) return <Navigate to="/" replace />;

  return (
    <div className="mx-auto max-w-6xl space-y-6 px-4 py-8">
      <div>
        <h1 className="text-2xl font-bold">{t("pages.admin.AdminLayout.11")}</h1>
        <p className="text-sm text-slate-500 mt-1">{t("pages.admin.AdminLayout.12")}</p>
      </div>
      <nav className="flex flex-wrap gap-2 border-b border-slate-200 pb-2">
        {tabs.map((tab) => (
          <NavLink
            key={tab.to}
            to={tab.to}
            end={tab.end}
            className={({ isActive }) =>
              `px-4 py-2 rounded-lg text-sm font-medium transition ${
                isActive ? "bg-brand-600 text-white" : "hover:bg-slate-100"
              }`
            }
          >
            {tab.label}
          </NavLink>
        ))}
      </nav>
      <Outlet />
    </div>
  );
}
