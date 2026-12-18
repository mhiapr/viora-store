import { useCallback, useEffect, useState } from "react";

const KEY = "recently_viewed";
const LIMIT = 8;

export function readRecentlyViewed(): string[] {
  try {
    const raw = localStorage.getItem(KEY);
    const parsed = raw ? (JSON.parse(raw) as string[]) : [];
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function pushRecentlyViewed(slug: string) {
  if (!slug) return;
  const list = readRecentlyViewed().filter((item) => item !== slug);
  list.unshift(slug);
  localStorage.setItem(KEY, JSON.stringify(list.slice(0, LIMIT)));
}

export function useRecentlyViewed() {
  const [slugs, setSlugs] = useState<string[]>(readRecentlyViewed);

  useEffect(() => {
    setSlugs(readRecentlyViewed());
  }, []);

  const clear = useCallback(() => {
    localStorage.removeItem(KEY);
    setSlugs([]);
  }, []);

  return { slugs, clear };
}
