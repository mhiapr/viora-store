export const banners: string[] = Array.from({ length: 11 }, (_, i) => `/gallery/banner-${String(i + 1).padStart(2, "0")}.jpg`);

export const looks: string[] = Array.from({ length: 22 }, (_, i) => `/gallery/look-${String(i + 1).padStart(2, "0")}.jpg`);

export const brandSquare = "/gallery/brand-01.jpg";

export const lookKeys: string[] = looks.map((_, i) => `collection.look.${String(i + 1).padStart(2, "0")}`);

export const bannerKeys: string[] = banners.map((_, i) => `collection.banner.${String(i + 1).padStart(2, "0")}`);
