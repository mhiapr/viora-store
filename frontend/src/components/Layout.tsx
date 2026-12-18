import { useState } from "react";
import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { MusicBar, MusicSelector, WheelDock } from "./MusicPlayer";
import FloatingAssistant from "./FloatingAssistant";
import { useAutoRevealOnScroll, useScrollProgress } from "../hooks/useScrollProgress";
import { useTheme } from "../hooks/useTheme";
import { t } from "../i18n";

const navClass = ({ isActive }: { isActive: boolean }) =>
  `px-3 py-2 rounded-lg text-sm transition ${
    isActive ? "text-brand-700 font-semibold bg-brand-50" : "text-slate-600 hover:text-brand-600 hover:bg-brand-50"
  }`;

function displayNameOf(user: { displayName: string | null; phoneNumber: string }) {
  if (user.displayName && user.displayName.trim()) return user.displayName;
  return t("components.Layout.1", { "v0": (user.phoneNumber.slice(-4)) });
}

function UserAvatar({ avatarUrl, name, size }: { avatarUrl: string | null; name: string; size: string }) {
  if (avatarUrl) {
    return <img src={avatarUrl} alt={name} className={`${size} rounded-full object-cover border border-brand-100`} />;
  }
  return (
    <span
      className={`${size} flex items-center justify-center rounded-full bg-gradient-to-br from-brand-500 to-brand-700 text-sm font-bold text-white`}
    >
      {name.trim().charAt(0) || t("components.Layout.2")}
    </span>
  );
}

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const progress = useScrollProgress();
  useAutoRevealOnScroll();
  const { theme, toggle } = useTheme();
  const [menuOpen, setMenuOpen] = useState(false);

  const navLinks = (
    <>
      <NavLink to="/" className={navClass} end onClick={() => setMenuOpen(false)}>
        {t("components.Layout.3")}
      </NavLink>
      <NavLink to="/products" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.4")}
      </NavLink>
      <NavLink to="/collection" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.5")}
      </NavLink>
      <NavLink to="/wheel" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.6")}
      </NavLink>
      <NavLink to="/stylist" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.7")}
      </NavLink>
      <NavLink to="/compare" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.8")}
      </NavLink>
      <NavLink to="/assistant" className={navClass} onClick={() => setMenuOpen(false)}>
        {t("components.Layout.9")}
      </NavLink>
      {user && (
        <>
          <NavLink to="/orders" className={navClass} onClick={() => setMenuOpen(false)}>
            {t("components.Layout.10")}
          </NavLink>
          <NavLink to="/wishlist" className={navClass} onClick={() => setMenuOpen(false)}>
            {t("components.Layout.11")}
          </NavLink>
          <NavLink to="/wallet" className={navClass} onClick={() => setMenuOpen(false)}>
            {t("components.Layout.12")}
          </NavLink>
          <NavLink to="/returns" className={navClass} onClick={() => setMenuOpen(false)}>
            {t("components.Layout.13")}
          </NavLink>
          <NavLink to="/notifications" className={navClass} onClick={() => setMenuOpen(false)}>
            {t("components.Layout.14")}
          </NavLink>
        </>
      )}
      {user?.roles.includes("ADMIN") && (
        <NavLink to="/admin" className={navClass} onClick={() => setMenuOpen(false)}>
          {t("components.Layout.15")}
        </NavLink>
      )}
    </>
  );

  return (
    <div className="min-h-screen flex flex-col">
      <div className="bg-brand-700 text-white text-center text-xs py-2 px-4">
        {t("components.Layout.16")}
      </div>
      <header className="sticky top-0 z-30 border-b border-brand-100 bg-white/90 backdrop-blur">
        <div className="pointer-events-none absolute inset-0 overflow-hidden">
          <div
            className="absolute inset-y-0 right-0 bg-gradient-to-l from-brand-500/25 via-accent-500/20 to-brand-200/10 transition-[width] duration-300 ease-out"
            style={{ width: `${progress * 100}%` }}
          />
        </div>
        <div className="relative mx-auto flex max-w-6xl items-center justify-between gap-3 px-4 py-3">
          <div className="flex items-center gap-3 shrink-0">
            <svg width="0" height="0" aria-hidden="true" className="absolute">
              <defs>
                <clipPath id="logoHeartClip" clipPathUnits="objectBoundingBox">
                  <path d="M0.5 0.95 C0.2 0.74 0.03 0.56 0.03 0.35 C0.03 0.17 0.15 0.05 0.28 0.05 C0.38 0.05 0.46 0.11 0.5 0.21 C0.54 0.11 0.62 0.05 0.72 0.05 C0.85 0.05 0.97 0.17 0.97 0.35 C0.97 0.56 0.8 0.74 0.5 0.95 Z" />
                </clipPath>
              </defs>
            </svg>
            <Link to="/" className="group flex items-center gap-3">
              <span className="heartbeat-hover halo-pulse relative block h-12 w-12">
                <span
                  className="absolute -inset-[3px] rounded-xl"
                  style={{
                    clipPath: "url(#logoHeartClip)",
                    background: "linear-gradient(135deg,#c9486b 0%,#fbbf24 45%,#f9a8d4 70%,#c9486b 100%)",
                  }}
                />
                <span
                  className="absolute inset-0 overflow-hidden rounded-xl bg-white"
                  style={{ clipPath: "url(#logoHeartClip)" }}
                >
                  <img
                    src="/logo.svg"
                    alt={t("components.Layout.17")}
                    className="h-full w-full object-cover transition duration-500 group-hover:scale-110"
                  />
                </span>
                <span className="absolute -bottom-1 -left-1 flex h-4 w-4 items-center justify-center rounded-full bg-white shadow-md">
                  <svg viewBox="0 0 24 24" className="h-3 w-3 text-brand-600" fill="currentColor">
                    <path d="M12 21s-7-4.35-7-9.5A4.5 4.5 0 0 1 12 8a4.5 4.5 0 0 1 7 3.5C19 16.65 12 21 12 21z" />
                  </svg>
                </span>
              </span>
              <div className="leading-tight hidden sm:block">
                <p className="text-lg font-black tracking-tight">
                  <span className="text-shine">{t("components.Layout.18")}</span>
                </p>
                <p className="text-[11px] text-slate-500">{t("components.Layout.19")}</p>
              </div>
            </Link>
            <MusicSelector />
          </div>
          <nav className="hidden md:flex items-center gap-1">{navLinks}</nav>
          <div className="flex items-center gap-2 shrink-0">
            <button
              className="rounded-xl border border-slate-200 p-2 text-slate-600"
              aria-label={t("components.Layout.20")}
              onClick={toggle}
            >
              {theme === "dark" ? "☀" : "☾"}
            </button>
            <Link to="/cart" className="btn-outline py-1.5 px-3 text-sm hidden sm:inline-flex">
              {t("components.Layout.21")}
            </Link>
            {user ? (
              <div className="flex items-center gap-2">
                <Link to="/profile" className="flex items-center gap-2 rounded-xl px-2 py-1 hover:bg-brand-50">
                  <UserAvatar avatarUrl={user.avatarUrl} name={displayNameOf(user)} size="w-8 h-8" />
                  <span className="hidden text-sm font-medium text-slate-700 sm:block">{displayNameOf(user)}</span>
                </Link>
                <button
                  className="btn py-1.5 px-3 text-sm"
                  onClick={() => {
                    logout();
                    navigate("/login");
                  }}
                >
                  {t("components.Layout.22")}
                </button>
              </div>
            ) : (
              <Link to="/login" className="btn py-1.5 px-4 text-sm">
                {t("components.Layout.23")}
              </Link>
            )}
            <button
              className="rounded-xl border border-slate-200 p-2 md:hidden"
              aria-label={t("components.Layout.24")}
              onClick={() => setMenuOpen((value) => !value)}
            >
              <svg viewBox="0 0 24 24" className="h-5 w-5 text-slate-600" fill="currentColor">
                <path d="M3 6h18v2H3zM3 11h18v2H3zM3 16h18v2H3z" />
              </svg>
            </button>
          </div>
        </div>
        {menuOpen && (
          <div className="relative border-t border-brand-100 bg-white px-4 py-2 md:hidden">
            <div className="flex flex-col gap-1">{navLinks}</div>
            <Link to="/cart" className="btn mt-2 w-full" onClick={() => setMenuOpen(false)}>
              {t("components.Layout.25")}
            </Link>
          </div>
        )}
      </header>
      <main className="flex-1 w-full">
        <Outlet />
      </main>
      <footer className="bg-white border-t border-brand-100 mt-12">
        <div className="max-w-6xl mx-auto px-4 py-10 grid sm:grid-cols-2 md:grid-cols-4 gap-8 text-sm">
          <div>
            <div className="flex items-center gap-2 mb-3">
              <img src="/logo.svg" alt={t("components.Layout.26")} className="w-9 h-9 rounded-lg" />
              <p className="font-bold text-brand-700">{t("components.Layout.27")}</p>
            </div>
            <p className="text-slate-500 leading-6">
              {t("components.Layout.28")}
            </p>
          </div>
          <div>
            <p className="font-semibold mb-3">{t("components.Layout.29")}</p>
            <ul className="space-y-2 text-slate-500">
              <li>
                <Link to="/products?category=mens" className="hover:text-brand-600">
                  {t("components.Layout.30")}
                </Link>
              </li>
              <li>
                <Link to="/products?category=womens" className="hover:text-brand-600">
                  {t("components.Layout.31")}
                </Link>
              </li>
              <li>
                <Link to="/products?category=kids" className="hover:text-brand-600">
                  {t("components.Layout.32")}
                </Link>
              </li>
            </ul>
          </div>
          <div>
            <p className="font-semibold mb-3">{t("components.Layout.33")}</p>
            <ul className="space-y-2 text-slate-500">
              <li>
                <Link to="/assistant" className="hover:text-brand-600">
                  {t("components.Layout.34")}
                </Link>
              </li>
              <li>
                <Link to="/assistant" className="hover:text-brand-600">
                  {t("components.Layout.35")}
                </Link>
              </li>
              <li>
                <Link to="/profile" className="hover:text-brand-600">
                  {t("components.Layout.36")}
                </Link>
              </li>
            </ul>
          </div>
          <div>
            <p className="font-semibold mb-3">{t("components.Layout.37")}</p>
            <ul className="space-y-2 text-slate-500">
              <li>{t("components.Layout.38")}</li>
              <li>{t("components.Layout.39")}</li>
              <li>{t("components.Layout.40")}</li>
            </ul>
          </div>
        </div>
        <div className="border-t border-slate-100 py-4 text-center text-xs text-slate-400">
          {t("components.Layout.41")}
        </div>
      </footer>
      <MusicBar />
      <WheelDock />
      <FloatingAssistant />
    </div>
  );
}
