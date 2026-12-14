<div align="center">
  <img src="public/icons/icon.svg" width="88" alt="Cascade logo" />
  <h1>Cascade</h1>
  <p><strong>Your films. Your layout. Your rules.</strong></p>
  <p>An open-source, local-first, fully customizable media center for the web and Android.<br />
  React 19 · TypeScript · Vite · Capacitor · MIT</p>

  <p>
    <img alt="React 19" src="https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=0b0b10" />
    <img alt="TypeScript" src="https://img.shields.io/badge/TypeScript-strict-3178C6?logo=typescript&logoColor=white" />
    <img alt="Vite 8" src="https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white" />
    <img alt="Capacitor 8" src="https://img.shields.io/badge/Capacitor-8-119EFF?logo=capacitor&logoColor=white" />
    <img alt="60 tests passing" src="https://img.shields.io/badge/tests-60%20passing-3FB950" />
    <img alt="MIT license" src="https://img.shields.io/badge/license-MIT-3DA639" />
  </p>

  <p>
    <a href="#quick-start">Quick start</a> ·
    <a href="#android-app">Android</a> ·
    <a href="#extension-api">Extension API</a> ·
    <a href="docs/EXTENSION_API.md">API reference</a> ·
    <a href="#legal">Legal</a>
  </p>
</div>

![Cascade home screen](docs/screenshots/home-desktop.png)

Cascade is an MIT-licensed, browser-native media center with a real extension runtime,
an MP4/HLS player, and an appearance studio that can be reshaped live. It runs as an
installable PWA, and the same build ships to Android through a Capacitor shell with
native downloads.

It is open by design: no account, server, database, telemetry, paywall, or locked
feature. Your library, resume points, installed sources, and preferences stay in
`localStorage`, and the web build can be hosted on any static host. Fork it, restyle
it, or replace every source.

## Why Cascade

Most browser media centers either lock you into one catalogue or give you no control
over the interface. Cascade is a different trade:

- **Open by design.** MIT licensed, no account, no telemetry, no paid tier, and no
  settings held back.
- **Small and local-first.** No backend to run and no database to maintain.
- **A real extension system.** Sources are JavaScript modules in isolated Workers with
  declared network permissions, not hard-coded scrapers.
- **A player that handles real streams.** Direct MP4 files, HLS with lazy-loaded
  `hls.js`, resume points, source selection, and keyboard shortcuts.
- **An interface you can actually change.** Four presets and dozens of independent
  controls, applied live through CSS custom properties.
- **One codebase, web and Android.** Capacitor adds native downloads, hardware-back
  handling, and safe-area support without forking the UI.

## Features

### Browse and play

- Home hero and rails, continue watching, and a dedicated Shorts view.
- Search across all enabled sources with All / Movies / Shorts filters.
- Title pages with synopsis, cast, genres, source selection, sharing, and a library.
- MP4 playback and adaptive HLS through a dynamically imported `hls.js` chunk.
- Resume points and watch history, stored locally and capped to keep storage bounded.
- Keyboard shortcuts: `Space`/`K` play, `J`/`L` ±10 s, arrows ±5 s, `F` fullscreen,
  `M` mute, `P` picture-in-picture, `0–9` jump.
- Source/quality selection on the watch page, with a download control for direct files.

### Make it yours

The appearance studio applies every change live and persists it locally:

- Four presets: Cinema, Midnight OLED, Neon, and Paper.
- Dark, true-black OLED, and light modes; eight accent colours plus a custom picker.
- Density, corner radius, text scale, poster shape, and minimum grid width.
- Sidebar or bottom navigation, glass blur, animation speed, reduced motion, and
  compact rows. The sidebar stays visible in narrow desktop panes and split-screen
  editor previews; only phone-sized screens switch to the bottom bar.
- Export/import the visual theme as JSON, or reset everything from Settings.

### Extend it your way

- Extension API v1 with manifest validation and a typed handler contract.
- One dedicated Web Worker per extension: no DOM access and no direct network access.
- `ctx.fetch` is checked against the manifest's host allow-list on every request.
- 12-second startup, 35-second handler, and 12-second per-request limits; a dead host
  fails over with a clear CORS/timeout error instead of freezing the call.
- Install by pasting code, fetching a bundle URL, or uploading/dropping a local `.json`
  bundle. Re-uploading an existing id opens a Replace confirmation.
- Official web players are first-class sources: return a `web` stream and Cascade embeds it
  inline with fullscreen support, while keeping an Open externally link for providers that
  disable embedding. A complete reference bundle is in
  [`public/examples/youtube.json`](public/examples/youtube.json).
- Artwork and metadata aliases from converted bundles are normalised, and cached card
  artwork fills in when a details handler omits the poster or backdrop.
- Sources must be CORS-enabled for API calls; images render directly. A browser extension
  cannot bypass the same-origin policy, so arbitrary HTML scrapers will not work.
- Built-in sources can be disabled. Third-party extensions are reviewed by you, not by
  a gatekeeper.

### Ship it to Android

- Capacitor 8 shell that packages the same production build.
- Native downloads through Android `DownloadManager`, with progress in the
  notification shade.
- Selectable download quality: **Highest**, **Lowest**, or **Ask each time**.
- Selectable folder: `Downloads/Cascade` (default), shared `Downloads`, or app-private
  storage.
- Duplicate-safe naming: existing files get ` (2)`, ` (3)`, … instead of being
  overwritten.
- Hardware back closes the player or a dialog first, then walks history, and minimizes
  at the root.
- Edge-to-edge safe areas and a branded launcher icon/splash generated from `assets/`.
- Tested on a physical Samsung Galaxy M35.

### Fast by default

- Large grids use `@tanstack/react-virtual`, so only visible cards are mounted.
- Posters lazy-load and fade in; hero artwork is prioritized.
- `hls.js` is a separate chunk, fetched only when HLS playback starts.
- Source aggregation runs in parallel and surfaces per-source errors.
- Animation uses only `transform` and `opacity`, with a global speed multiplier and a
  reduced-motion switch. The layout is designed to feel consistent at 60, 90, 120, and
  144 Hz.
- Production main bundle: about **138 KB gzipped**; HLS chunk: about **180 KB gzipped**
  and lazy.

## Screenshots

| Home | Title details |
|:---:|:---:|
| ![Home](docs/screenshots/home-desktop.png) | ![Title details](docs/screenshots/title.png) |

| Watch + downloads | Extensions |
|:---:|:---:|
| ![Watch page](docs/screenshots/watch.png) | ![Extensions](docs/screenshots/extensions.png) |

| Appearance studio | Mobile |
|:---:|:---:|
| ![Settings](docs/screenshots/settings.png) | <img src="docs/screenshots/mobile-home.png" alt="Cascade on a phone" width="320" /> |

More phone screens: [watch page with quality selector](docs/screenshots/mobile-watch.png).

### Official provider players

Sources that only offer an embedded player can return a `web` stream. Cascade renders it inline
with fullscreen support and an Open externally fallback. The optional YouTube example resolves
its thumbnails through `i.ytimg.com` and plays the official embed without leaving the app:

![Official YouTube player inside Cascade](docs/screenshots/youtube.png)

### Narrow desktop panes

The full sidebar stays available in a 680px-wide split-screen pane instead of collapsing to
bottom navigation. Only phone-sized screens use the bottom bar.

![Cascade sidebar in a narrow desktop pane](docs/screenshots/narrow-desktop.png)

## Tech stack

| Layer | Choice |
| --- | --- |
| UI | React 19, React Router 7 |
| Language | TypeScript (strict) |
| Build | Vite 8 |
| State | Zustand 5 with `persist` |
| Lists | `@tanstack/react-virtual` |
| Video | Native `<video>` + lazy `hls.js` |
| Styling | CSS custom properties + token-driven stylesheets |
| Tests | Vitest 5, Testing Library, jsdom |
| Android | Capacitor 8, Java, Android SDK 36 |
| PWA | Web app manifest + app-shell service worker |

## Architecture

```text
React 19 UI
├─ pages / components          Home, Shorts, Search, Title, Watch, Library, Settings
├─ Zustand stores              settings · extensions · library · progress · toasts
│    └─ localStorage           namespaced, versioned keys (cascade.*.v1)
│
├─ extension service           validates, installs, aggregates, caches
│    └─ Web Worker per source  manifest permissions · ctx.fetch allow-list · timeouts
│         ├─ Internet Archive  public-domain catalogue from archive.org
│         └─ Open Movies       Blender Foundation open movies
│
└─ Capacitor bridge            DownloadManager · hardware back · safe areas
```

The web app has no server component. The Android shell only adds native capabilities;
the catalogue and UI are the same build in `dist/`.

## Quick start

Requirements: **Node.js 22+** and npm.

```bash
git clone https://github.com/<your-username>/cascade.git
cd cascade
npm install
npm run dev
```

Open <http://localhost:5173>. On Windows PowerShell, use `npm.cmd` if script execution
policy blocks `npm.ps1`.

```bash
npm test          # Vitest: 15 files, 60 tests
npm run build     # TypeScript check + production Vite build
npm run preview   # serve dist/ on http://localhost:4173
```

The production build is written to `dist/`. Serve it with an SPA fallback that rewrites
unknown paths to `index.html`; routing uses the History API.

## Android app

Requirements: **JDK 21+**, Android SDK Platform 36, Build-Tools 36.0.0, and
`platform-tools` (`adb`). Set `ANDROID_HOME` to the SDK path.

```bash
npm install
npm run android:sync      # build the web app and copy it into android/
npm run android:apk       # debug APK
adb install -r android/app/build/outputs/apk/debug/app-debug.apk
```

`npm run android:run` builds and installs straight to a connected device. You can open
the project in Android Studio with `npm run android:open`.

The minimum Android version is 10 (API 29). Release builds need your own signing key;
the debug APK is signed with the debug key and is intended for sideloading and testing.

> **Plugin format:** Cascade extensions are JavaScript bundles. Android-native plugin
> formats cannot run in the browser shell; use the Cascade `{ manifest, code }` format.

## Extension API

An extension is a manifest plus one JavaScript module:

```js
cascade.define({
  async home(ctx) {
    return [{
      id: 'my-row',
      title: 'My row',
      layout: 'poster',
      items: [{
        id: 'film-1',
        title: 'Film title',
        year: 2024,
        runtimeMinutes: 92,
        genres: ['Drama'],
        poster: 'https://example.com/poster.jpg',
        type: 'movie',
      }],
    }];
  },

  async search(query, ctx) {
    return [];
  },

  async streams(id, ctx) {
    return [{
      id: 'source-1',
      title: '720p',
      url: 'https://example.com/video.mp4',
      type: 'mp4',
      quality: '720p',
    }];
  },
});
```

The runtime enforces:

- `apiVersion: 1`, a valid ID, and a declared permission list.
- No DOM, no `XMLHttpRequest`, no WebSockets, no IndexedDB, no `importScripts`.
- `ctx.fetch` only, checked against the manifest's origins.
- 12 s startup, 35 s per handler, 40 streams per title.

See **[docs/EXTENSION_API.md](docs/EXTENSION_API.md)** for the full manifest schema,
handler contract, limits, and security model. Working bundles are served at
`/examples/hello-extension.json` and `/examples/youtube.json`; the second one returns the
official YouTube embed as a `web` stream.

> Extensions run in a soft sandbox. It reduces risk but is not a hard security
> boundary. Only install code you have reviewed and trust.

## Testing and CI

```text
Test Files  15 passed (15)
Tests       60 passed (60)
```

The suite covers store persistence and sanitizers, theme generation, extension
manifest validation, bundle parsing, search/home aggregation, and onboarding. GitHub
Actions runs `npm ci`, `npm test`, and `npm run build` on every push and pull request
(`.github/workflows/ci.yml`).

## Project structure

```text
cascade/
├─ android/                     Capacitor Android shell
├─ assets/                      source icon and splash artwork
├─ docs/
│  ├─ EXTENSION_API.md          full extension reference
│  ├─ CASCADE_GITHUB_UPLOAD.md  publishing and release guide
│  ├─ CASCADE_RESUME.md         portfolio and résumé copy
│  ├─ social-preview.png        GitHub social preview image
│  └─ screenshots/              README screenshots
├─ public/
│  ├─ examples/                 installable example bundles
│  ├─ icons/                    SVG + generated PNG icons
│  ├─ manifest.webmanifest      PWA manifest
│  └─ sw.js                     app-shell service worker
├─ src/
│  ├─ components/               shell, cards, rows, virtual grid, player, dialogs
│  ├─ lib/
│  │  ├─ extensions/            manifest validation, Worker runtime, built-ins
│  │  ├─ format.ts              runtime/year/bytes helpers
│  │  ├─ keys.ts                stable media keys and route builders
│  │  └─ theme.ts               token generation from settings
│  ├─ pages/                    Home, Shorts, Search, Title, Watch, Library, Settings
│  ├─ stores/                   Zustand stores
│  ├─ styles/                   tokens, base styles, components
│  └─ App.tsx                   routes and shell
└─ vite.config.ts
```

## Deployment

The app is a static build. `netlify.toml` and `vercel.json` are included with the
required SPA rewrite:

- **Netlify:** import the repository (build `npm run build`, publish `dist`) or drag
  `dist/` into Netlify Drop.
- **Vercel:** import the repository; the Vite preset and rewrites are detected.
- **Any static host:** upload `dist/` and rewrite unknown paths to `index.html`.

Serve over HTTPS. The service worker registers only in production and requires a
secure context (localhost is exempt). It caches the app shell and same-origin static
assets only, never media or API responses.

## Legal

Cascade is an independent, MIT-licensed project. Bundled demo sources link to
public-domain or openly licensed films hosted by their respective archives; see
[NOTICE.md](NOTICE.md) for attribution. You are responsible for the extensions you
install and for the content you access. Cascade does not include or host copyrighted
media.

## Roadmap

- Deploy a public demo and add it to this README.
- Subtitle styling and richer track selection.
- TV/remote navigation and a 10-foot layout.
- More open catalogue providers.
- Release-signed APK and F-Droid-ready build metadata.

## License

[MIT](LICENSE) © 2026 Cascade contributors
