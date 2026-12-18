export interface DailyWheelState {
  date: string;
  index: number | null;
  empty: boolean;
}

const STORAGE_KEY = "vieux-wheel-daily-v1";

export function todayKey(date = new Date()): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

export function loadDailyWheel(): DailyWheelState | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as DailyWheelState;
    if (!parsed || parsed.date !== todayKey()) return null;
    return parsed;
  } catch {
    return null;
  }
}

export function saveDailyWheel(state: DailyWheelState) {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    return;
  }
}

export function pickWeightedOutcome(count: number): number | null {
  if (count <= 0) return null;
  const roll = Math.random() * 100;
  if (roll < 18) {
    return null;
  }
  if (roll < 60) {
    return Math.floor(Math.random() * Math.max(1, Math.ceil(count / 2)));
  }
  if (roll < 85) {
    const start = Math.ceil(count / 2);
    const end = Math.max(start + 1, count - 1);
    return start + Math.floor(Math.random() * Math.max(1, end - start));
  }
  return count - 1;
}

export function msUntilNextMidnight(now = new Date()): number {
  const next = new Date(now);
  next.setHours(24, 0, 0, 0);
  return Math.max(0, next.getTime() - now.getTime());
}

export function formatCountdown(ms: number): string {
  const total = Math.max(0, Math.floor(ms / 1000));
  const hours = Math.floor(total / 3600);
  const minutes = Math.floor((total % 3600) / 60);
  const seconds = total % 60;
  return [hours, minutes, seconds].map((value) => String(value).padStart(2, "0")).join(":");
}
