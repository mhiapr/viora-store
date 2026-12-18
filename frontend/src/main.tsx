import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import App from "./App";
import { AuthProvider } from "./auth/AuthContext";
import { MusicProvider } from "./components/MusicPlayer";
import "./index.css";
import { t } from "./i18n";

document.title = t("app.title");
const metaDescription = document.querySelector('meta[name="description"]');
if (metaDescription) {
  metaDescription.setAttribute("content", t("app.description"));
}

const manifest = {
  name: t("manifest.name"),
  short_name: t("manifest.shortName"),
  description: t("manifest.description"),
  start_url: "/",
  display: "standalone",
  background_color: "#0b1020",
  theme_color: "#c9486b",
  dir: "rtl",
  lang: "fa",
  icons: [
    { src: "/logo.svg", sizes: "any", type: "image/svg+xml", purpose: "any maskable" },
  ],
  shortcuts: [
    { name: t("manifest.shortcut.products"), url: "/products" },
    { name: t("manifest.shortcut.cart"), url: "/cart" },
    { name: t("manifest.shortcut.assistant"), url: "/assistant" },
  ],
};
const manifestBlob = new Blob([JSON.stringify(manifest)], { type: "application/manifest+json" });
const manifestLink = document.querySelector('link[rel="manifest"]');
if (manifestLink) {
  manifestLink.setAttribute("href", URL.createObjectURL(manifestBlob));
}
if ("serviceWorker" in navigator && import.meta.env.PROD) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("/sw.js").catch(() => undefined);
  });
}

ReactDOM.createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <BrowserRouter>
      <MusicProvider>
        <AuthProvider>
          <App />
        </AuthProvider>
      </MusicProvider>
    </BrowserRouter>
  </React.StrictMode>
);
