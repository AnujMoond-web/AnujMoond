# Changelog

All notable changes to Cascade are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- Bundle replacement flow: uploading a `.json` bundle whose `manifest.id` is already
  installed opens a Replace confirmation. Enabled state, library, and progress are
  preserved; built-ins cannot be replaced.
- 12-second deadline for every extension `ctx.fetch` call, with explicit
  `Network or CORS error` and `Request timed out` messages. Callers can pass their own
  `AbortSignal` to cancel sooner.
- Drag-and-drop, clipboard paste, and optional auto-install for local extension bundles.
- `web` streams now play inline in a sandboxed 16:9 iframe with fullscreen support and an
  Open externally fallback. This covers official YouTube/Vimeo-style players without
  extracting or proxying their media.
- Artwork and metadata aliases used by converted bundles: `name`, `description`,
  `thumbnailUrl`, `posterUrl`, `image`, `cover`, `banner`, `background`, `fanart`,
  `file`, `link`, `src`, `streamUrl`, `videoUrl`, `embedUrl`, and `iframeUrl`.
- Stream type aliases such as `MP4`, `iframe`, `embed`, `m3u8`, and common HLS MIME
  types, so converted bundles do not need to rewrite their stream declarations.
- A details response that omits artwork is merged with the cached Home/Search card, so the
  title and watch pages keep their poster and backdrop.
- `public/examples/youtube.json`, an optional reference bundle that returns the official
  embed as a `web` stream and falls back to `i.ytimg.com` artwork.

### Changed

- Watch pages start details and streams requests in parallel, and render as soon as a
  playable stream is ready. A slow or failed details request no longer blocks playback.
- A cached Home/Search item is used as a fallback when a details request fails.
- Extensions page explains that third-party sources must be CORS-enabled.
- The inline web player has its own notice and hides keyboard-shortcut help that does not
  apply to provider-controlled playback.

### Fixed

- A dead source no longer consumes the full 35-second handler budget before fallback.
- Replacing a bundle with the same id no longer requires removing the old copy first.
- YouTube-style sources returned an external link instead of playing on the Watch page.
- Missing or aliased thumbnails no longer fall back to a letter when a usable poster URL
  is present on the Home/Search item.

## [1.0.0] — 2026-12-11

### Added

- Local-first React media center with Home, Shorts, Search, Library, Title, and
  Watch routes.
- MP4 and HLS playback with lazy-loaded `hls.js`, resume points, source
  selection, keyboard shortcuts, picture-in-picture, and fullscreen.
- Sandboxed extension API v1: Web Worker runtime, manifest validation, origin
  allow-list, timeouts, built-in Internet Archive and Open Movies sources.
- Extension installation by manifest/code, bundle URL, and local `.json` upload,
  with bundle validation and a review prompt.
- Appearance studio with four presets, dark/OLED/light modes, accents, density,
  radius, text scale, poster shape, grid width, navigation position, glass blur,
  animation speed, reduced motion, and compact rows.
- Capacitor 8 Android shell with hardware-back handling, edge-to-edge safe
  areas, branded launcher icon and splash screen.
- Native downloads through Android `DownloadManager` with selectable quality
  (Highest, Lowest, Ask), selectable folder, notification progress, and
  duplicate-safe file names.
- Installable PWA with an offline app-shell service worker and generated icons.
- Vitest and Testing Library suite: 12 files, 52 tests.
- GitHub Actions CI workflow for tests and production build.

### Changed

- The chosen sidebar now stays visible on tablets, narrow desktop windows, and
  split-screen previews down to 640px; only phone-sized screens switch to bottom
  navigation.
- Expanded appearance ranges: radius 0–48px, text 75–160%, grid 96–360px, glass
  0–40px, and animation speed 0.25–3×.

### Security

- Extension workers have no DOM access, no direct `fetch`, and cannot use
  WebSockets, `EventSource`, IndexedDB, Cache Storage, or `importScripts`.
- Install flow validates the bundle shape and rejects native plugin archives.

### Documentation

- Full extension API reference, setup guide, Android build instructions, and a
  short legal notice.
