# Cascade — résumé and portfolio copy

Ready-to-paste descriptions for a CV, portfolio, LinkedIn, and interviews. Replace the
placeholder links after the repository and demo are live.

- **Repository:** `https://github.com/<your-username>/cascade`
- **Live demo:** `<your-demo-url>`
- **Role:** Solo developer / designer
- **Timeline:** 2026
- **Stack:** React 19, TypeScript, Vite 8, Zustand, Capacitor 8, Java, Android SDK

## One-line summary

Built Cascade, an MIT-licensed, local-first media center for the web and Android with a
sandboxed extension runtime, adaptive HLS playback, and a live appearance studio.

## Résumé entry

**Cascade — Open-source media center** · *Solo project* · 2026
[GitHub](https://github.com/<your-username>/cascade) · [Live demo](<your-demo-url>)

- Designed and shipped a responsive React 19 + TypeScript media center with Home,
  Search, Shorts, Library, title, and watch routes, backed by Zustand stores and
  versioned `localStorage` persistence.
- Built an extension platform with manifest validation, one sandboxed Web Worker per
  source, per-origin `ctx.fetch` allow-listing, 12-second startup and 35-second handler
  timeouts, and support for URL, pasted, and local `.json` bundle installs.
- Added generic inline playback for official provider players (`web` streams) plus
  artwork/metadata alias normalisation, so YouTube-style converted bundles render
  thumbnails and play without leaving the app.
- Implemented MP4 and adaptive HLS playback with a lazy-loaded `hls.js` chunk, resume
  points, quality/source selection, keyboard shortcuts, picture-in-picture, and
  fullscreen.
- Created a live appearance studio with four presets and independent controls for theme,
  accent, density, radius, text scale, poster shape, grid width, navigation, glass blur,
  animation speed, and reduced motion.
- Packaged the same build for Android with Capacitor 8, adding `DownloadManager`
  downloads with selectable quality and folder, duplicate-safe filenames, safe areas, and
  hardware-back handling; verified on a Samsung Galaxy M35.
- Wrote 60 passing tests across 15 Vitest files, added a GitHub Actions CI workflow, and
  kept the production main bundle to roughly 138 KB gzipped with HLS lazy-loaded.

## Short portfolio blurb

Cascade is an open-source media center that runs as a PWA and as an Android app. It is
local-first by design: no account, backend, telemetry, or paid tier. Sources are
JavaScript extensions running in isolated Workers with declared network permissions, so
the catalogue is replaceable instead of hard-coded. The interface is fully customizable,
with presets and live controls for layout, colour, typography, glass, motion, and
navigation. The same React build ships to Android through Capacitor, where it gains native
downloads, safe-area support, and hardware-back navigation.

## LinkedIn description

I built Cascade, an MIT-licensed media center for the web and Android. The web app is a
React 19 + TypeScript PWA with adaptive HLS playback, resume points, and an extension API
that runs each source in its own Web Worker with an origin allow-list. The Android build
uses Capacitor and native `DownloadManager` for quality-selectable downloads. The whole
interface is customizable live, from the theme and grid density to navigation, corner
radius, and animation speed. It ships with 60 tests and a CI pipeline, and the production
bundle stays around 138 KB gzipped with HLS loaded only on demand.

## Feature highlights to discuss

| Area | What was built |
| --- | --- |
| Frontend | React 19, React Router 7, strict TypeScript, Vite 8, CSS custom properties. |
| State | Zustand 5 stores for settings, extensions, library, progress, and toasts; versioned persistence and sanitizers. |
| Performance | Virtualised grids with `@tanstack/react-virtual`, lazy posters, lazy `hls.js`, transform/opacity animations tuned for 60–144 Hz. |
| Extensions | Manifest schema validation, Worker sandbox, origin allow-list, per-request timeouts, aggregation, caching, bundle parser, drag-and-drop upload, replace-on-update flow, inline official web players. |
| Player | Native `<video>`, HLS via `hls.js`, resume points, source and quality menus, keyboard shortcuts, PiP, fullscreen. |
| Android | Capacitor 8 shell, `DownloadManager`, selectable quality/folder, duplicate-safe names, back handling, safe areas, launcher/splash assets. |
| Quality | 60 tests in 15 files, TypeScript check in the build, GitHub Actions CI, SPA configs for Netlify and Vercel. |

## Verified numbers

Use these only while they remain true:

- 15 test files, 60 passing tests.
- Production main JS: about 448 KB raw / 138 KB gzipped.
- HLS chunk: about 578 KB raw / 180 KB gzipped, lazy-loaded.
- Responsive breakpoint: sidebar down to 640px; bottom navigation on phones.
- Android minimum: API 29 (Android 10); tested on a Samsung Galaxy M35.

## Interview talking points

**Why a Worker per extension?**
It gives each source its own failure boundary and removes DOM access. The Worker shim
disables direct network APIs, and the only request path is `ctx.fetch`, which is checked
against the manifest origins both in the app and inside the Worker.

**How is the UI kept fast?**
Only visible cards are mounted in large grids, posters lazy-load, HLS is a separate chunk,
and animations stay on `transform` and `opacity`. A global speed multiplier and
reduced-motion switch keep motion comfortable without branching the components.

**Why local-first?**
There is no account or server to operate, so the app deploys as static files and private
data never leaves the device. The trade-off is that sync and multi-device history are out
of scope; the stores are versioned and sanitised so the local schema can evolve safely.

**What was the hardest part?**
Making the extension boundary useful without making it unsafe or fragile: validating
manifests, enforcing origin permissions, handling Worker startup and handler timeouts, and
normalising untrusted catalogue data so one bad source cannot break the page.

**What would you do next?**
Subtitle styling and richer track selection, TV/remote navigation, a signed release build,
and a public demo with deployment checks. The extension API is versioned so new capabilities
can ship without breaking existing sources.

## Skills demonstrated

React 19 · TypeScript · Vite · Zustand · React Router · Web Workers · CSP-style origin
allow-listing · HLS.js · Vitest · Testing Library · Capacitor · Android/Java ·
`DownloadManager` · responsive and accessible UI · CSS custom properties · PWA ·
GitHub Actions · technical writing.

## Link checklist

- [ ] Replace `<your-username>` and `<your-demo-url>`.
- [ ] Add the live demo to the README and repository description.
- [ ] Pin the repository on your GitHub profile.
- [ ] Add 3–5 screenshots or a short screen recording to the portfolio page.
- [ ] Keep the verified numbers in sync with the release you link to.
