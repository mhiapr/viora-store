
import { t } from "../i18n";const TOKEN_KEY = "access_token";
const REFRESH_KEY = "refresh_token";

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setTokens(accessToken: string, refreshToken: string) {
  localStorage.setItem(TOKEN_KEY, accessToken);
  localStorage.setItem(REFRESH_KEY, refreshToken);
}

export function clearTokens() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(REFRESH_KEY);
}

export async function uploadMedia(file: File): Promise<string> {
  const form = new FormData();
  form.append("file", file);
  const token = getToken();
  const response = await fetch("/api/media/upload", {
    method: "POST",
    headers: token ? { Authorization: `Bearer ${token}` } : {},
    body: form,
  });
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.detail || t("api.client.1"));
  }
  return body.data.url as string;
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string>),
  };
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  const response = await fetch(path, { ...options, headers });
  if (response.status === 204) {
    return undefined as T;
  }
  const body = await response.json().catch(() => null);
  if (!response.ok) {
    const message = body?.detail || body?.message || t("api.client.2");
    throw new Error(message);
  }
  return body as T;
}

export interface ApiResponse<T> {
  data: T;
  timestamp: string;
}

export interface PageMetadata {
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface PagedResponse<T> {
  data: T[];
  pagination: PageMetadata;
  timestamp: string;
}

export interface UserSummary {
  id: string;
  phoneNumber: string;
  email: string | null;
  displayName: string | null;
  avatarUrl: string | null;
  userType: string;
  status: string;
  roles: string[];
}

export interface UserPhoto {
  id: string;
  url: string;
  createdAt: string;
}

export interface OtpRequestResult {
  sent: boolean;
  devCode: string | null;
  expiresInSeconds: number;
  channel?: string;
}

export interface TelegramLinkStartResult {
  code: string | null;
  deepLink: string | null;
  botUsername: string;
  configured: boolean;
}

export interface TelegramDevMessage {
  text: string;
  sentAt: string;
}

export interface TelegramDevStartResult {
  ok: boolean;
  message?: string;
  chatId?: number;
  messages?: TelegramDevMessage[];
}

export interface TelegramDevContactResult {
  ok: boolean;
  message?: string;
  linked?: boolean;
  messages?: TelegramDevMessage[];
}

export interface TryOnResult {
  imageUrl: string | null;
  generated: boolean;
  provider: string;
  message: string;
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  user: UserSummary;
}

export interface ProductSummary {
  id: string;
  title: string;
  slug: string;
  status: string;
  categoryId: string;
  brandId: string | null;
  primaryImageUrl: string | null;
  minPriceAmount: number | null;
  currency: string;
}

export interface VariantResponse {
  id: string;
  sku: string;
  attributes: Record<string, string>;
  basePriceAmount: number;
  basePriceCurrency: string;
  active: boolean;
}

export interface ProductDetail {
  id: string;
  title: string;
  slug: string;
  description: string | null;
  status: string;
  category: { id: string; name: string } | null;
  brand: { id: string; name: string } | null;
  images: string[];
  variants: VariantResponse[];
}

export interface VariantAvailability {
  sku: string;
  availableQuantity: number;
  tracked: boolean;
  lowStock: boolean;
}

export interface ProductAvailability {
  slug: string;
  variants: VariantAvailability[];
}

export interface CartItem {
  id: string;
  sku: string;
  quantity: number;
  unitPriceAmount: number;
  currency: string;
  lineTotal: number;
}

export interface Cart {
  id: string;
  status: string;
  items: CartItem[];
  itemCount: number;
  totalAmount: number;
  currency: string;
}

export interface OrderResponse {
  id: string;
  status: string;
  totalAmount: number;
  currency: string;
  createdAt: string;
  subOrders: SubOrderDetail[];
}

export interface AdminDashboard {
  totalUsers: number;
  totalProducts: number;
  publishedProducts: number;
  totalOrders: number;
  paidOrders: number;
  pendingReviews: number;
  paidRevenue: number;
  averageOrderValue: number;
  revenueCurrency: string;
  ordersByStatus: Record<string, number>;
}

export interface AdminOrderSummary {
  id: string;
  userRefId: string;
  status: string;
  totalAmount: number;
  currency: string;
  createdAt: string;
}

export interface ReviewItem {
  id: string;
  productRefId: string;
  userRefId: string;
  rating: number;
  comment: string | null;
  moderationStatus: string;
  createdAt: string;
}

export interface WishlistItem {
  id: string;
  sku: string;
  addedAt: string;
}

export interface WalletAccount {
  id: string;
  userRefId: string;
  balanceAmount: number;
  balanceCurrency: string;
}

export interface WalletEntry {
  id: string;
  entryType: string;
  amount: number;
  currency: string;
  balanceAfter: number;
  referenceType: string;
  referenceId: string | null;
  createdAt: string;
}

export interface OrderItemDetail {
  id: string;
  sku: string;
  productTitle: string;
  unitPriceAmount: number;
  unitPriceCurrency: string;
  quantity: number;
  lineTotalAmount: number;
}

export interface SubOrderDetail {
  id: string;
  vendorRefId: string | null;
  status: string;
  trackingCode: string | null;
  subtotalAmount: number;
  subtotalCurrency: string;
  items: OrderItemDetail[];
}

export interface ReturnItemDetail {
  id: string;
  orderItemRefId: string;
  quantity: number;
  qualityCheckResult: string | null;
}

export interface ReturnRequestDetail {
  id: string;
  orderRefId: string;
  subOrderRefId: string;
  userRefId: string;
  reason: string;
  status: string;
  refundMethod: string | null;
  items: ReturnItemDetail[];
  createdAt: string;
}

export interface NotificationLog {
  id: string;
  userRefId: string;
  channel: string;
  templateCode: string;
  status: string;
  sentAt: string;
}

export interface Warehouse {
  id: string;
  name: string;
  city: string;
  address: string;
  active: boolean;
}

export interface StockItem {
  id: string;
  warehouseId: string;
  sku: string;
  quantityOnHand: number;
  quantityReserved: number;
  availableQuantity: number;
  lowStockThreshold: number;
  lowStock: boolean;
}

export interface Coupon {
  id: string;
  code: string;
  discountType: string;
  discountValue: number;
  usageLimitTotal: number | null;
  usageLimitPerUser: number | null;
  validFrom: string;
  validUntil: string;
  active: boolean;
}

export interface PriceRule {
  id: string;
  ruleType: string;
  categoryRefId: string | null;
  productRefId: string | null;
  active: boolean;
  tiers: { id: string; minQuantity: number; discountPercentage: number }[];
}

export interface PriceAlert {
  id: string;
  sku: string;
  targetPrice: number;
  currency: string;
  notified: boolean;
  matched: boolean;
  createdAt: string;
}

export interface Vendor {
  id: string;
  ownerUserRefId: string;
  businessName: string;
  nationalId: string;
  status: string;
  defaultCommissionRate: number;
  createdAt: string;
}

export interface SizeSuggestion {
  size: string;
  confidence: number;
  note: string;
}

export interface RecommendResult {
  suggestions: string[];
  rationale: string;
}

export interface ChatResult {
  answer: string;
}

export interface OutfitItem {
  title: string;
  category: string;
  reason: string;
}

export interface OutfitResult {
  items: OutfitItem[];
  rationale: string;
}

export interface AdContentResult {
  headline: string;
  body: string;
  hashtags: string[];
}

export interface SimilarResult {
  similarSkus: string[];
  complementarySkus: string[];
  rationale: string;
}

export interface CandidateProduct {
  sku: string;
  title: string;
  category: string;
}

export interface StyleSetItem {
  slug: string;
  title: string;
  reason: string;
}

export interface StyleSet {
  name: string;
  description: string;
  items: StyleSetItem[];
}

export interface StyleSetResult {
  rationale: string;
  sets: StyleSet[];
}

export interface WeatherOutfitResult {
  summary: string;
  items: StyleSetItem[];
}

export interface AiSearchResult {
  items: ProductSummary[];
  rationale: string;
}

export const api = {
  login: (phoneNumber: string, password: string) =>
    request<ApiResponse<TokenResponse>>("/api/auth/login", {
      method: "POST",
      body: JSON.stringify({ phoneNumber, password }),
    }),
  otpRequest: (phoneNumber: string) =>
    request<ApiResponse<OtpRequestResult>>("/api/auth/otp/request", {
      method: "POST",
      body: JSON.stringify({ phoneNumber }),
    }),
  otpVerify: (phoneNumber: string, code: string) =>
    request<ApiResponse<{ verified: boolean }>>("/api/auth/otp/verify", {
      method: "POST",
      body: JSON.stringify({ phoneNumber, code }),
    }),
  otpLoginRequest: (phoneNumber: string) =>
    request<ApiResponse<OtpRequestResult>>("/api/auth/otp/login/request", {
      method: "POST",
      body: JSON.stringify({ phoneNumber }),
    }),
  otpLogin: (phoneNumber: string, code: string) =>
    request<ApiResponse<TokenResponse>>("/api/auth/otp/login", {
      method: "POST",
      body: JSON.stringify({ phoneNumber, code }),
    }),
  telegramLinkStart: (phoneNumber: string) =>
    request<ApiResponse<TelegramLinkStartResult>>("/api/telegram/link/start", {
      method: "POST",
      body: JSON.stringify({ phoneNumber }),
    }),
  telegramLinkStatus: (phoneNumber: string) =>
    request<ApiResponse<{ linked: boolean; configured: boolean }>>(
      `/api/telegram/link/status?phoneNumber=${encodeURIComponent(phoneNumber)}`,
    ),
  telegramDevStart: (code: string) =>
    request<ApiResponse<TelegramDevStartResult>>("/api/telegram/dev/start", {
      method: "POST",
      body: JSON.stringify({ code }),
    }),
  telegramDevContact: (code: string, phoneNumber: string) =>
    request<ApiResponse<TelegramDevContactResult>>("/api/telegram/dev/contact", {
      method: "POST",
      body: JSON.stringify({ code, phoneNumber }),
    }),
  adminTelegramStatus: () =>
    request<ApiResponse<{ configured: boolean; botUsername: string; linkedCount: number }>>(
      "/api/admin/telegram/status",
    ),
  adminTelegramBroadcast: (message: string) =>
    request<ApiResponse<{ sent: number; total: number }>>("/api/admin/telegram/broadcast", {
      method: "POST",
      body: JSON.stringify({ message }),
    }),
  register: (phoneNumber: string, email: string, password: string, displayName?: string) =>
    request<ApiResponse<TokenResponse>>("/api/auth/register", {
      method: "POST",
      body: JSON.stringify({ phoneNumber, email, password, userType: "B2C", displayName }),
    }),
  updateProfile: (payload: { email?: string; displayName?: string; avatarUrl?: string }) =>
    request<ApiResponse<UserSummary>>("/api/users/me", {
      method: "PUT",
      body: JSON.stringify(payload),
    }),
  changePassword: (currentPassword: string, newPassword: string) =>
    request<void>("/api/users/me/password", {
      method: "PUT",
      body: JSON.stringify({ currentPassword, newPassword }),
    }),
  myPhotos: () => request<ApiResponse<UserPhoto[]>>("/api/users/me/photos"),
  uploadPhoto: (url: string) =>
    request<ApiResponse<UserPhoto>>("/api/users/me/photos", {
      method: "POST",
      body: JSON.stringify({ url }),
    }),
  deletePhoto: (photoId: string) =>
    request<void>(`/api/users/me/photos/${photoId}`, { method: "DELETE" }),
  aiTryOn: (payload: { userPhotoUrl: string; productImageUrl: string; productTitle?: string; gender?: string }) =>
    request<ApiResponse<TryOnResult>>("/api/ai/try-on", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  profile: () => request<ApiResponse<UserSummary>>("/api/users/me"),
  products: (params: { page?: number; size?: number; search?: string; categoryId?: string } = {}) => {
    const query = new URLSearchParams();
    query.set("page", String(params.page ?? 0));
    query.set("size", String(params.size ?? 12));
    if (params.search) query.set("search", params.search);
    if (params.categoryId) query.set("categoryId", params.categoryId);
    return request<PagedResponse<ProductSummary>>(`/api/catalog/products?${query.toString()}`);
  },
  product: (slug: string) => request<ApiResponse<ProductDetail>>(`/api/catalog/products/${slug}`),
  productAvailability: (slug: string) =>
    request<ApiResponse<ProductAvailability>>(`/api/catalog/products/${slug}/availability`),
  categories: () => request<ApiResponse<{ id: string; name: string; slug: string }[]>>("/api/catalog/categories"),
  cart: () => request<ApiResponse<Cart>>("/api/cart"),
  addToCart: (sku: string, quantity: number, unitPriceAmount: number, unitPriceCurrency: string) =>
    request<ApiResponse<Cart>>("/api/cart/items", {
      method: "POST",
      body: JSON.stringify({ sku, quantity, unitPriceAmount, unitPriceCurrency }),
    }),
  removeCartItem: (itemId: string) =>
    request<ApiResponse<Cart>>(`/api/cart/items/${itemId}`, { method: "DELETE" }),
  placeOrder: (payload: unknown) =>
    request<ApiResponse<OrderResponse>>("/api/orders", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  orders: () => request<PagedResponse<OrderResponse>>("/api/orders?page=0&size=20"),
  initiatePayment: (orderRefId: string, amount: number, currency: string) =>
    request<ApiResponse<{ id: string; status: string }>>("/api/payments/initiate", {
      method: "POST",
      body: JSON.stringify({ orderRefId, amount, currency }),
    }),
  paymentCallback: (transactionId: string, success: boolean) =>
    request<ApiResponse<unknown>>("/api/payments/callback", {
      method: "POST",
      body: JSON.stringify({ transactionId, success }),
    }),
  aiDescription: (productTitle: string, attributes: Record<string, string>) =>
    request<ApiResponse<{ text: string }>>("/api/ai/description", {
      method: "POST",
      body: JSON.stringify({ productTitle, attributes }),
    }),
  aiSize: (payload: { heightCm?: number; weightKg?: number; chestCm?: number; waistCm?: number; brand?: string }) =>
    request<ApiResponse<{ size: string; confidence: number; note: string }>>("/api/ai/size", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  adminDashboard: () => request<ApiResponse<AdminDashboard>>("/api/admin/dashboard"),
  adminProducts: (params: { status?: string; search?: string; page?: number; size?: number } = {}) => {
    const query = new URLSearchParams();
    query.set("page", String(params.page ?? 0));
    query.set("size", String(params.size ?? 20));
    if (params.status) query.set("status", params.status);
    if (params.search) query.set("search", params.search);
    return request<PagedResponse<ProductSummary>>(`/api/admin/products?${query.toString()}`);
  },
  adminChangeProductStatus: (productId: string, status: string) =>
    request<ApiResponse<ProductDetail>>(`/api/admin/products/${productId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }),
  adminOrders: (params: { status?: string; page?: number; size?: number } = {}) => {
    const query = new URLSearchParams();
    query.set("page", String(params.page ?? 0));
    query.set("size", String(params.size ?? 20));
    if (params.status) query.set("status", params.status);
    return request<PagedResponse<AdminOrderSummary>>(`/api/admin/orders?${query.toString()}`);
  },
  adminChangeOrderStatus: (orderId: string, status: string) =>
    request<ApiResponse<AdminOrderSummary>>(`/api/admin/orders/${orderId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }),
  adminReviews: (params: { status?: string; page?: number; size?: number } = {}) => {
    const query = new URLSearchParams();
    query.set("page", String(params.page ?? 0));
    query.set("size", String(params.size ?? 20));
    if (params.status) query.set("status", params.status);
    return request<PagedResponse<ReviewItem>>(`/api/admin/reviews?${query.toString()}`);
  },
  adminChangeReviewStatus: (reviewId: string, status: string) =>
    request<ApiResponse<ReviewItem>>(`/api/admin/reviews/${reviewId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }),
  wishlist: () => request<ApiResponse<WishlistItem[]>>("/api/cart/wishlist"),
  addWishlist: (sku: string) =>
    request<ApiResponse<WishlistItem>>(`/api/cart/wishlist/${encodeURIComponent(sku)}`, { method: "POST" }),
  removeWishlist: (sku: string) =>
    request<void>(`/api/cart/wishlist/${encodeURIComponent(sku)}`, { method: "DELETE" }),
  wallet: () => request<ApiResponse<WalletAccount>>("/api/wallet"),
  walletStatement: () => request<ApiResponse<WalletEntry[]>>("/api/wallet/statement"),
  walletCredit: (amount: number, referenceType: string) =>
    request<ApiResponse<WalletEntry>>("/api/wallet/credit", {
      method: "POST",
      body: JSON.stringify({ amount, referenceType }),
    }),
  myReturns: () => request<ApiResponse<ReturnRequestDetail[]>>("/api/returns/me"),
  createReturn: (payload: {
    orderRefId: string;
    subOrderRefId: string;
    reason: string;
    items: { orderItemRefId: string; quantity: number }[];
  }) =>
    request<ApiResponse<ReturnRequestDetail>>("/api/returns", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  myNotifications: () => request<ApiResponse<NotificationLog[]>>("/api/notifications/me"),
  aiRecommend: (viewedSkus: string[], category?: string) =>
    request<ApiResponse<RecommendResult>>("/api/ai/recommend", {
      method: "POST",
      body: JSON.stringify({ viewedSkus, category }),
    }),
  aiChat: (payload: { question: string; productTitle?: string; productDescription?: string; history?: string[] }) =>
    request<ApiResponse<ChatResult>>("/api/ai/chat", {
      method: "POST",
      body: JSON.stringify({ ...payload, history: payload.history ?? [] }),
    }),
  aiStatus: () =>
    request<
      ApiResponse<{
        llmConfigured: boolean;
        imageConfigured: boolean;
        localModelConfigured: boolean;
        rerankConfigured: boolean;
        model: string;
        rerankModel: string;
        mode: string;
      }>
    >("/api/ai/status"),
  aiStyleSet: (payload: { occasion?: string; gender?: string; baseTitle?: string }) =>
    request<ApiResponse<StyleSetResult>>("/api/ai/style-set", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  aiWeatherOutfit: (payload: { temperatureC: number; condition?: string; gender?: string }) =>
    request<ApiResponse<WeatherOutfitResult>>("/api/ai/weather-outfit", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  aiSearch: (payload: { query: string; gender?: string }) =>
    request<ApiResponse<AiSearchResult>>("/api/ai/search", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  aiOutfit: (payload: { occasion?: string; gender?: string; budgetToman?: number; preferredColors?: string[] }) =>
    request<ApiResponse<OutfitResult>>("/api/ai/outfit", {
      method: "POST",
      body: JSON.stringify({ ...payload, preferredColors: payload.preferredColors ?? [] }),
    }),
  aiAdContent: (payload: { productTitle: string; channel?: string; tone?: string }) =>
    request<ApiResponse<AdContentResult>>("/api/ai/ad-content", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  aiSimilar: (payload: { sku?: string; title?: string; category?: string; candidates: CandidateProduct[] }) =>
    request<ApiResponse<SimilarResult>>("/api/ai/similar", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  brands: () => request<ApiResponse<{ id: string; name: string; slug: string }[]>>("/api/catalog/brands"),
  createCategory: (payload: { name: string; slug: string; parentId?: string; displayOrder?: number }) =>
    request<ApiResponse<{ id: string; name: string; slug: string }>>("/api/catalog/categories", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  createBrand: (payload: { name: string; slug: string }) =>
    request<ApiResponse<{ id: string; name: string; slug: string }>>("/api/catalog/brands", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  createProduct: (payload: {
    categoryId: string;
    brandId?: string;
    title: string;
    slug: string;
    description?: string;
    status?: string;
  }) =>
    request<ApiResponse<ProductDetail>>("/api/catalog/products", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  addVariant: (
    productId: string,
    payload: {
      sku: string;
      attributes: Record<string, string>;
      basePriceAmount: number;
      basePriceCurrency?: string;
    }
  ) =>
    request<ApiResponse<VariantResponse>>(`/api/catalog/products/${productId}/variants`, {
      method: "POST",
      body: JSON.stringify({ ...payload, basePriceCurrency: payload.basePriceCurrency ?? "IRR" }),
    }),
  addProductImage: (productId: string, payload: { url: string; displayOrder?: number; primary?: boolean }) =>
    request<void>(`/api/catalog/products/${productId}/images`, {
      method: "POST",
      body: JSON.stringify({ ...payload, displayOrder: payload.displayOrder ?? 0, primary: payload.primary ?? true }),
    }),
  publishProduct: (productId: string) =>
    request<ApiResponse<ProductDetail>>(`/api/catalog/products/${productId}/publish`, { method: "POST" }),
  warehouses: () => request<ApiResponse<Warehouse[]>>("/api/inventory/warehouses"),
  createWarehouse: (payload: { name: string; city: string; address: string }) =>
    request<ApiResponse<Warehouse>>("/api/inventory/warehouses", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  stockItems: (params: { sku?: string; warehouseId?: string } = {}) => {
    const query = new URLSearchParams();
    if (params.sku) query.set("sku", params.sku);
    if (params.warehouseId) query.set("warehouseId", params.warehouseId);
    return request<ApiResponse<StockItem[]>>(`/api/inventory/stock-items?${query.toString()}`);
  },
  lowStockItems: () => request<ApiResponse<StockItem[]>>("/api/inventory/low-stock"),
  createStockItem: (payload: {
    warehouseId: string;
    sku: string;
    quantityOnHand: number;
    lowStockThreshold?: number;
  }) =>
    request<ApiResponse<StockItem>>("/api/inventory/stock-items", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  adjustStock: (stockItemId: string, quantityDelta: number) =>
    request<ApiResponse<StockItem>>(`/api/inventory/stock-items/${stockItemId}/adjust`, {
      method: "POST",
      body: JSON.stringify({ quantityDelta }),
    }),
  coupons: () => request<ApiResponse<Coupon[]>>("/api/pricing/coupons"),
  wheelCoupons: () => request<ApiResponse<Coupon[]>>("/api/pricing/coupons/wheel"),
  priceAlerts: () => request<ApiResponse<PriceAlert[]>>("/api/catalog/price-alerts/me"),
  validateCoupon: (code: string, orderAmount: number) =>
    request<ApiResponse<{ code: string; applicable: boolean; discountAmount: number }>>(
      "/api/pricing/coupons/validate",
      {
        method: "POST",
        body: JSON.stringify({ code, orderAmount }),
      },
    ),
  redeemCoupon: (code: string, orderRefId: string) =>
    request<ApiResponse<{ id: string }>>("/api/pricing/coupons/redeem", {
      method: "POST",
      body: JSON.stringify({ code, orderRefId }),
    }),
  createPriceAlert: (payload: { sku: string; targetPrice: number; currency?: string }) =>
    request<ApiResponse<PriceAlert>>("/api/catalog/price-alerts", {
      method: "POST",
      body: JSON.stringify({ ...payload, currency: payload.currency ?? "IRR" }),
    }),
  deletePriceAlert: (alertId: string) =>
    request<void>(`/api/catalog/price-alerts/${alertId}`, { method: "DELETE" }),
  createCoupon: (payload: {
    code: string;
    discountType: string;
    discountValue: number;
    usageLimitTotal?: number;
    usageLimitPerUser?: number;
    validFrom: string;
    validUntil: string;
  }) =>
    request<ApiResponse<Coupon>>("/api/pricing/coupons", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  priceRules: () => request<ApiResponse<PriceRule[]>>("/api/pricing/rules"),
  createPriceRule: (payload: {
    categoryRefId?: string;
    productRefId?: string;
    tiers: { minQuantity: number; discountPercentage: number }[];
  }) =>
    request<ApiResponse<PriceRule>>("/api/pricing/rules", {
      method: "POST",
      body: JSON.stringify(payload),
    }),
  vendors: () => request<ApiResponse<Vendor[]>>("/api/vendors"),
  changeVendorStatus: (vendorId: string, status: string) =>
    request<ApiResponse<Vendor>>(`/api/vendors/${vendorId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }),
  updateVendorCommission: (vendorId: string, defaultCommissionRate: number) =>
    request<ApiResponse<Vendor>>(`/api/vendors/${vendorId}/commission`, {
      method: "PUT",
      body: JSON.stringify({ defaultCommissionRate }),
    }),
  allReturns: (status?: string) =>
    request<ApiResponse<ReturnRequestDetail[]>>(
      `/api/returns${status ? `?status=${encodeURIComponent(status)}` : ""}`,
    ),
  changeReturnStatus: (returnId: string, status: string) =>
    request<ApiResponse<ReturnRequestDetail>>(`/api/returns/${returnId}/status`, {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }),
  refundReturn: (returnId: string, refundMethod: string) =>
    request<ApiResponse<ReturnRequestDetail>>(`/api/returns/${returnId}/refund`, {
      method: "POST",
      body: JSON.stringify({ refundMethod }),
    }),
};
