import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import { useAuth } from "./auth/AuthContext";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Home from "./pages/Home";
import Products from "./pages/Products";
import Collection from "./pages/Collection";
import CouponWheel from "./pages/CouponWheel";
import Stylist from "./pages/Stylist";
import Compare from "./pages/Compare";
import ProductDetail from "./pages/ProductDetail";
import Cart from "./pages/Cart";
import Checkout from "./pages/Checkout";
import Orders from "./pages/Orders";
import Profile from "./pages/Profile";
import Wishlist from "./pages/Wishlist";
import Wallet from "./pages/Wallet";
import Returns from "./pages/Returns";
import Notifications from "./pages/Notifications";
import AiAssistant from "./pages/AiAssistant";
import AdminLayout from "./pages/admin/AdminLayout";
import AdminDashboard from "./pages/admin/AdminDashboard";
import AdminProducts from "./pages/admin/AdminProducts";
import AdminOrders from "./pages/admin/AdminOrders";
import AdminReviews from "./pages/admin/AdminReviews";
import AdminInventory from "./pages/admin/AdminInventory";
import AdminCoupons from "./pages/admin/AdminCoupons";
import AdminVendors from "./pages/admin/AdminVendors";
import AdminReturns from "./pages/admin/AdminReturns";
import AdminTelegram from "./pages/admin/AdminTelegram";
import TelegramSimulator from "./pages/TelegramSimulator";
import { t } from "./i18n";

function Protected({ children }: { children: JSX.Element }) {
  const { user, loading } = useAuth();
  if (loading) return <p className="text-slate-500">{t("App.1")}</p>;
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="products" element={<Products />} />
        <Route path="collection" element={<Collection />} />
        <Route path="showcase" element={<Navigate to="/collection" replace />} />
        <Route path="wheel" element={<CouponWheel />} />
        <Route path="stylist" element={<Stylist />} />
        <Route path="compare" element={<Compare />} />
        <Route path="products/:slug" element={<ProductDetail />} />
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />
        <Route path="telegram-sim" element={<TelegramSimulator />} />
        <Route path="cart" element={<Cart />} />
        <Route
          path="checkout"
          element={
            <Protected>
              <Checkout />
            </Protected>
          }
        />
        <Route
          path="orders"
          element={
            <Protected>
              <Orders />
            </Protected>
          }
        />
        <Route
          path="profile"
          element={
            <Protected>
              <Profile />
            </Protected>
          }
        />
        <Route
          path="wishlist"
          element={
            <Protected>
              <Wishlist />
            </Protected>
          }
        />
        <Route
          path="wallet"
          element={
            <Protected>
              <Wallet />
            </Protected>
          }
        />
        <Route
          path="returns"
          element={
            <Protected>
              <Returns />
            </Protected>
          }
        />
        <Route
          path="notifications"
          element={
            <Protected>
              <Notifications />
            </Protected>
          }
        />
        <Route path="assistant" element={<AiAssistant />} />
        <Route path="admin" element={<AdminLayout />}>
          <Route index element={<AdminDashboard />} />
          <Route path="products" element={<AdminProducts />} />
          <Route path="orders" element={<AdminOrders />} />
          <Route path="reviews" element={<AdminReviews />} />
          <Route path="inventory" element={<AdminInventory />} />
          <Route path="coupons" element={<AdminCoupons />} />
          <Route path="vendors" element={<AdminVendors />} />
          <Route path="returns" element={<AdminReturns />} />
          <Route path="telegram" element={<AdminTelegram />} />
        </Route>
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
