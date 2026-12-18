import {
  createContext,
  ReactNode,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import { availablePlaylists, MusicPlaylist, playlists } from "../data/music";
import WheelGame from "./WheelGame";
import { formatCountdown, msUntilNextMidnight } from "../utils/wheel";
import { t } from "../i18n";

interface MusicState {
  playlists: MusicPlaylist[];
  active: MusicPlaylist | null;
  trackIndex: number;
  playing: boolean;
  unavailable: boolean;
  select: (id: string) => void;
  toggle: () => void;
  next: () => void;
  previous: () => void;
  stop: () => void;
  seek: (seconds: number) => void;
  currentTime: number;
  duration: number;
}

const MusicContext = createContext<MusicState | undefined>(undefined);

export function MusicProvider({ children }: { children: ReactNode }) {
  const audioRef = useRef<HTMLAudioElement | null>(null);
  const [activeId, setActiveId] = useState<string | null>(null);
  const [trackIndex, setTrackIndex] = useState(0);
  const [playing, setPlaying] = useState(false);
  const [unavailable, setUnavailable] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);

  const active = useMemo(() => playlists.find((item) => item.id === activeId) ?? null, [activeId]);

  useEffect(() => {
    const audio = new Audio();
    audioRef.current = audio;
    const onTime = () => setCurrentTime(audio.currentTime);
    const onMeta = () => setDuration(audio.duration || 0);
    audio.addEventListener("timeupdate", onTime);
    audio.addEventListener("loadedmetadata", onMeta);
    audio.addEventListener("ended", () => setPlaying(false));
    audio.addEventListener("error", () => {
      setPlaying(false);
      setUnavailable(true);
    });
    return () => {
      audio.pause();
      audio.removeEventListener("timeupdate", onTime);
      audio.removeEventListener("loadedmetadata", onMeta);
    };
  }, []);

  const loadTrack = (playlist: MusicPlaylist, index: number, autoplay: boolean) => {
    const audio = audioRef.current;
    const track = playlist.tracks[index];
    if (!audio || !track) return;
    setUnavailable(false);
    audio.src = track.src;
    audio.load();
    if (autoplay) {
      audio
        .play()
        .then(() => setPlaying(true))
        .catch(() => {
          setPlaying(false);
          setUnavailable(true);
        });
    } else {
      setPlaying(false);
    }
  };

  const select = (id: string) => {
    const playlist = playlists.find((item) => item.id === id);
    if (!playlist) return;
    setActiveId(id);
    setTrackIndex(0);
    loadTrack(playlist, 0, true);
  };

  const toggle = () => {
    const audio = audioRef.current;
    if (!active) {
      if (availablePlaylists.length > 0) {
        select(availablePlaylists[0].id);
      }
      return;
    }
    if (!audio) return;
    if (playing) {
      audio.pause();
      setPlaying(false);
    } else {
      audio
        .play()
        .then(() => setPlaying(true))
        .catch(() => setUnavailable(true));
    }
  };

  const go = (delta: number) => {
    if (!active) return;
    const size = active.tracks.length;
    const index = (trackIndex + delta + size) % size;
    setTrackIndex(index);
    loadTrack(active, index, true);
  };

  const next = () => go(1);
  const previous = () => go(-1);

  const stop = () => {
    const audio = audioRef.current;
    if (audio) {
      audio.pause();
      audio.currentTime = 0;
    }
    setPlaying(false);
  };

  const seek = (seconds: number) => {
    const audio = audioRef.current;
    if (audio) {
      audio.currentTime = seconds;
      setCurrentTime(seconds);
    }
  };

  const value: MusicState = {
    playlists,
    active,
    trackIndex,
    playing,
    unavailable,
    select,
    toggle,
    next,
    previous,
    stop,
    seek,
    currentTime,
    duration,
  };

  return <MusicContext.Provider value={value}>{children}</MusicContext.Provider>;
}

export function useMusic() {
  const ctx = useContext(MusicContext);
  if (!ctx) throw new Error("useMusic must be used within MusicProvider");
  return ctx;
}

function formatTime(seconds: number) {
  if (!seconds || Number.isNaN(seconds)) return "0:00";
  const minutes = Math.floor(seconds / 60);
  const rest = Math.floor(seconds % 60);
  return `${minutes}:${rest.toString().padStart(2, "0")}`;
}

export function MusicSelector() {
  const music = useMusic();
  const [open, setOpen] = useState(false);
  const playable = music.playlists.filter((playlist) => playlist.tracks.length > 0);

  return (
    <div className="relative">
      <button
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-label={t("components.MusicPlayer.1")}
        className={`flex h-10 w-10 items-center justify-center rounded-xl border transition ${
          music.playing
            ? "border-brand-500 bg-brand-50 text-brand-700 animate-pulse-ring"
            : "border-slate-200 bg-white text-slate-500 hover:text-brand-600"
        }`}
      >
        <svg viewBox="0 0 24 24" className="h-5 w-5" fill="none" stroke="currentColor" strokeWidth="2">
          <path d="M9 18V5l12-2v13" strokeLinecap="round" strokeLinejoin="round" />
          <circle cx="6" cy="18" r="3" />
          <circle cx="18" cy="16" r="3" />
        </svg>
      </button>
      {open && (
        <div className="absolute left-0 top-12 z-40 w-72 rounded-2xl border border-slate-100 bg-white p-4 shadow-xl">
          <p className="mb-1 font-semibold text-brand-700">{t("components.MusicPlayer.2")}</p>
          <p className="mb-3 text-xs text-slate-500">{t("components.MusicPlayer.3")}</p>
          <div className="space-y-2">
            {playable.map((playlist) => (
              <button
                key={playlist.id}
                onClick={() => {
                  music.select(playlist.id);
                  setOpen(false);
                }}
                className={`flex w-full items-center gap-3 rounded-xl border p-2 text-right transition ${
                  music.active?.id === playlist.id
                    ? "border-brand-500 bg-brand-50"
                    : "border-slate-100 hover:border-brand-200 hover:bg-slate-50"
                }`}
              >
                <img src={playlist.cover} alt={playlist.title} className="h-10 w-10 rounded-lg object-cover" />
                <span className="flex-1">
                  <span className="block text-sm font-medium">{playlist.title}</span>
                  <span className="block text-xs text-slate-500">{playlist.description}</span>
                </span>
                <span className="text-xs text-slate-400">
                  {playlist.tracks.length} {t("components.MusicPlayer.13")}
                </span>
              </button>
            ))}
          </div>
          {playable.length === 0 && (
            <p className="rounded-xl bg-slate-50 px-3 py-2 text-xs text-slate-500">{t("components.MusicPlayer.12")}</p>
          )}
        </div>
      )}
    </div>
  );
}

export function MusicBar() {
  const music = useMusic();
  const [visible, setVisible] = useState(false);

  useEffect(() => {
    const onScroll = () => setVisible(window.scrollY > 200);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  if (!music.active || !visible) return null;
  const track = music.active.tracks[music.trackIndex];
  const percent = music.duration > 0 ? (music.currentTime / music.duration) * 100 : 0;

  return (
    <div className="fixed bottom-4 left-1/2 z-40 w-[92vw] max-w-md -translate-x-1/2 rounded-2xl border border-white/40 bg-white/90 p-3 shadow-2xl backdrop-blur">
      <div className="flex items-center gap-3">
        <img src={music.active.cover} alt={music.active.title} className="h-10 w-10 rounded-lg object-cover" />
        <div className="min-w-0 flex-1">
          <p className="truncate text-sm font-medium">{track?.title ?? t("components.MusicPlayer.5")}</p>
          <p className="truncate text-xs text-slate-500">{music.active.title}</p>
        </div>
        <div className="flex items-center gap-1">
          <button onClick={music.previous} aria-label={t("components.MusicPlayer.6")} className="rounded-lg p-2 hover:bg-slate-100">
            <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
              <path d="M6 6h2v12H6zM20 6v12l-9-6z" />
            </svg>
          </button>
          <button
            onClick={music.toggle}
            aria-label={music.playing ? t("components.MusicPlayer.7") : t("components.MusicPlayer.8")}
            className="rounded-full bg-brand-600 p-2 text-white hover:bg-brand-700"
          >
            {music.playing ? (
              <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
                <path d="M6 5h4v14H6zM14 5h4v14h-4z" />
              </svg>
            ) : (
              <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
                <path d="M7 5v14l11-7z" />
              </svg>
            )}
          </button>
          <button onClick={music.next} aria-label={t("components.MusicPlayer.9")} className="rounded-lg p-2 hover:bg-slate-100">
            <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
              <path d="M16 6h2v12h-2zM4 6l9 6-9 6z" />
            </svg>
          </button>
          <button onClick={music.stop} aria-label={t("components.MusicPlayer.10")} className="rounded-lg p-2 hover:bg-slate-100">
            <svg viewBox="0 0 24 24" className="h-4 w-4" fill="currentColor">
              <path d="M7 7h10v10H7z" />
            </svg>
          </button>
        </div>
      </div>
      <div className="mt-2">
        <input
          type="range"
          min={0}
          max={music.duration || 1}
          value={music.currentTime}
          onChange={(event) => music.seek(Number(event.target.value))}
          className="h-1 w-full cursor-pointer accent-brand-600"
        />
        {music.unavailable && (
          <p className="mt-1 text-[11px] text-amber-600">{t("components.MusicPlayer.11")}</p>
        )}
        <div className="mt-0.5 flex justify-between text-[10px] text-slate-400">
          <span>{formatTime(music.currentTime)}</span>
          <span>{Math.round(percent)}%</span>
          <span>{formatTime(music.duration)}</span>
        </div>
      </div>
    </div>
  );
}
export function WheelDock() {
  const [open, setOpen] = useState(false);
  const [remaining, setRemaining] = useState(msUntilNextMidnight());

  useEffect(() => {
    const tick = () => setRemaining(msUntilNextMidnight());
    tick();
    const interval = window.setInterval(tick, 1000);
    return () => window.clearInterval(interval);
  }, []);

  return (
    <>
      <div className="fixed bottom-40 left-6 z-50 flex flex-col items-center gap-2">
        <button
          type="button"
          onClick={() => setOpen((value) => !value)}
          aria-label={t("components.MusicPlayer.14")}
          className="group relative flex h-14 w-14 items-center justify-center rounded-full p-[3px] shadow-[0_10px_30px_rgba(190,24,93,0.45)] transition hover:scale-105"
          style={{
            background:
              "conic-gradient(from 0deg, #f43f5e, #f59e0b, #22c55e, #06b6d4, #6366f1, #d946ef, #f43f5e)",
          }}
        >
          <span className="flex h-full w-full items-center justify-center rounded-full bg-[#1f1235]/85">
            <svg
              viewBox="0 0 24 24"
              className="h-6 w-6 text-amber-300 transition-transform duration-700 group-hover:rotate-180"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.9"
            >
              <circle cx="12" cy="12" r="9" />
              <path d="M12 3v18M3 12h18M5.6 5.6l12.8 12.8M18.4 5.6L5.6 18.4" />
              <circle cx="12" cy="12" r="2.6" fill="#fbbf24" stroke="none" />
            </svg>
          </span>
          <span className="absolute -top-1 -right-1 flex h-5 w-5 items-center justify-center rounded-full bg-amber-400 text-[10px] font-bold text-amber-950 shadow">
            %
          </span>
        </button>
        <span
          className="rounded-full bg-[#1f1235]/85 px-2 py-0.5 font-mono text-[10px] text-amber-200 shadow"
          dir="ltr"
        >
          {formatCountdown(remaining)}
        </span>
      </div>

      {open && (
        <div className="fixed bottom-24 left-20 z-50 w-[min(22rem,88vw)] rounded-3xl border border-white/50 bg-white/95 p-4 shadow-2xl backdrop-blur-xl">
          <div className="mb-3 flex items-center justify-between">
            <p className="font-bold text-brand-700">{t("components.MusicPlayer.15")}</p>
            <button
              type="button"
              onClick={() => setOpen(false)}
              aria-label={t("components.MusicPlayer.16")}
              className="rounded-full px-2 py-1 text-slate-400 hover:bg-slate-100 hover:text-slate-600"
            >
              ✕
            </button>
          </div>
          <WheelGame compact />
        </div>
      )}
    </>
  );
}
