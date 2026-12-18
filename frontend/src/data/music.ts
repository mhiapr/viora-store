
import { t } from "../i18n";

export interface MusicTrack {
  title: string;
  artist: string;
  src: string;
}

export interface MusicPlaylist {
  id: string;
  title: string;
  description: string;
  cover: string;
  tracks: MusicTrack[];
}

export const playlists: MusicPlaylist[] = [
  {
    id: "pop",
    title: t("data.music.1"),
    description: t("data.music.2"),
    cover: "/gallery/look-01.jpg",
    tracks: [
      {
        title: "M Line Episode 13",
        artist: t("data.music.3"),
        src: "/music/pop-01.mp3",
      },
    ],
  },
  {
    id: "classic",
    title: t("data.music.4"),
    description: t("data.music.5"),
    cover: "/gallery/look-07.jpg",
    tracks: [],
  },
  {
    id: "chill",
    title: t("data.music.6"),
    description: t("data.music.7"),
    cover: "/gallery/look-13.jpg",
    tracks: [],
  },
  {
    id: "party",
    title: t("data.music.8"),
    description: t("data.music.9"),
    cover: "/gallery/look-18.jpg",
    tracks: [],
  },
];

export const availablePlaylists = playlists.filter((playlist) => playlist.tracks.length > 0);
