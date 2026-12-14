# Cascade Extension API v1

Cascade extensions are small JavaScript modules that describe where media comes from. The app
loads each extension in its own Web Worker, asks it for catalogue data, and renders the result with
the same player and UI as the built-in sources.

An extension bundle is a JSON document with two fields:

```json
{
  "manifest": { "apiVersion": 1, "id": "com.example.hello", "name": "Hello Extension", "version": "1.0.0", "permissions": [] },
  "code": "cascade.define({ async home() { return []; } });"
}
```

A working bundle is served at [`/examples/hello-extension.json`](../public/examples/hello-extension.json).
Install it from the Extensions page by pasting that path as a URL, or use the editor and upload
buttons for a local file.

## Manifest

```ts
interface ExtensionManifest {
  apiVersion: 1;
  id: string;
  name: string;
  version: string;
  author?: string;
  description?: string;
  permissions: string[];
  icon?: string;
  homepage?: string;
}
```

| Field | Required | Rules |
| --- | --- | --- |
| `apiVersion` | yes | Must be the number `1`. |
| `id` | yes | 3–64 characters: lowercase letters, digits, `.`, `_`, `-`. The first character must be a letter or digit. |
| `name` | yes | 2–60 characters. |
| `version` | yes | 1–32 characters, starting with a digit. Use a value such as `1.0.0`. |
| `author` | no | Trimmed to 60 characters. |
| `description` | no | Trimmed to 300 characters. |
| `permissions` | yes | Array of up to 20 origins. Omit or use `[]` for no network access. |
| `icon` | no | `http(s)` URL used in the Extensions list. |
| `homepage` | no | `http(s)` URL for the project page. |

### Permissions

A permission is an origin with no path:

```json
"permissions": ["https://example.com", "https://*.example.net", "http://localhost:8080"]
```

- `https://example.com` allows exactly that host and port.
- `https://*.example.net` allows `example.net` and any subdomain of it.
- `*` allows any `http(s)` URL. Use it only when you need it.
- The protocol and port must match. A permission for `https://example.com` does not allow
  `http://example.com` or `https://example.com:8443`.
- Paths, query strings, fragments, and non-HTTP protocols are rejected by the manifest validator.

## Handler contract

Call `cascade.define({ ... })` once at the top level of your module. Every handler is optional, but an
extension with no handlers will not show anything.

```js
cascade.define({
  async home(ctx) {},
  async search(query, ctx) {},
  async details(id, ctx) {},
  async streams(id, ctx) {},
});
```

| Handler | Called when | Returns |
| --- | --- | --- |
| `home(ctx)` | Home and Shorts need rows. | `HomeSection[]` |
| `search(query, ctx)` | The user submits a search of at least 2 characters. | `MediaItem[]` |
| `details(id, ctx)` | A title page is opened. | `MediaDetails` |
| `streams(id, ctx)` | The player needs a source. `id` is the item or episode ID. | `Stream[]` |

Handlers may be async. Return JSON-serializable data that the structured clone algorithm can copy
from the Worker. Functions, DOM nodes, and class instances are not valid results.

### Home

```ts
interface HomeSection {
  id: string;
  title: string;
  subtitle?: string;
  layout?: "poster" | "wide";
  items: MediaItem[];
}
```

Return up to 12 sections. Each section can contain up to 100 valid items. Sections are namespaced
with the extension ID automatically, so IDs only need to be unique inside your extension.

### Media item

```ts
interface MediaItem {
  id: string;
  title: string;
  year?: number;
  runtimeMinutes?: number;
  genres?: string[];
  poster?: string;
  backdrop?: string;
  synopsis?: string;
  rating?: number;
  type: "movie" | "series";
}
```

`id` and `title` are required. Invalid entries are skipped instead of breaking the whole source.
For compatibility with converted bundles, Cascade also reads `name` as a title, `description` or
`overview` as a synopsis, and common artwork aliases such as `posterUrl`, `thumbnailUrl`, `image`,
`cover`, `banner`, `background`, and `fanart`. `type: "tv"` and `type: "show"` are treated as
`series`. Artwork URLs may be absolute or protocol-relative (`//host/image.jpg`).

Normalisation limits:

| Field | Limit |
| --- | --- |
| `id` | 300 characters |
| `title` | 200 characters |
| `year` | 1870–2100 |
| `runtimeMinutes` | 0.1–1000 |
| `genres` | 8 values, 40 characters each |
| `poster`, `backdrop` | `http(s)` URL |
| `synopsis` | 2,000 characters |
| `rating` | 0–10 |
| `type` | `movie` or `series`; anything else becomes `movie` |

### Details

```ts
interface MediaDetails extends MediaItem {
  cast?: string[];
  episodes?: Episode[];
}

interface Episode {
  id: string;
  title: string;
  season?: number;
  episode?: number;
  runtimeMinutes?: number;
  still?: string;
  synopsis?: string;
}
```

`details` uses the same item rules, plus up to 12 cast names (80 characters each) and up to 500
episodes. Episode IDs are passed back to `streams`.

### Streams

```ts
interface Stream {
  id: string;
  title: string;
  url: string;
  type: "mp4" | "hls" | "web" | "auto";
  quality?: string;
  headers?: Record<string, string>;
  subtitles?: SubtitleTrack[];
}

interface SubtitleTrack {
  url: string;
  label: string;
  lang?: string;
}
```

Return up to 40 streams. Duplicate URLs are removed. If `type` is omitted or set to `auto`, the app
infers `hls` from `.m3u8` and `mp4` from `.mp4`, `.m4v`, or `.webm`. Stream `url` also accepts the
aliases `file`, `link`, `src`, `streamUrl`, `videoUrl`, `embedUrl`, and `iframeUrl`; `title`
accepts `label` or `name`; `quality` accepts `qualityLabel` or `resolution`.

Declared types are case-insensitive and accept common converted-bundle spellings: `video` and
`video/mp4` mean `mp4`; `m3u8` and HLS MIME types mean `hls`; `iframe`, `embed`, `youtube`, and
`vimeo` mean `web`.

- `mp4`: direct file played by the native `<video>` element.
- `hls`: adaptive stream played with `hls.js` when the browser has no native HLS support.
- `web`: an official provider player or embed page. Cascade renders it inline in a sandboxed
  iframe with fullscreen allowed, and keeps an **Open externally** link beside it. Use this for
  sources that only offer an embedded player (YouTube, Vimeo, and similar). The extension should
  return the embed URL, not the normal watch page.
- `auto`: infer from the URL as described above. YouTube and Vimeo embed URLs are recognised as
  `web`.

A minimal official-player source:

```js
streams: async (id) => [
  {
    id: "official",
    title: "Official player",
    quality: "Auto",
    url: `https://www.youtube.com/embed/${encodeURIComponent(id)}?autoplay=1&rel=0`,
    type: "web",
  },
];
```

A complete reference bundle is included at `public/examples/youtube.json`. It resolves metadata
and thumbnails without blocking the Watch page, then returns the official embed as a `web`
stream.

The inline web player does not send custom `headers`; they are accepted and preserved for native
or future use. HLS manifests and segments must allow cross-origin requests. Direct MP4 playback is
subject to the browser's normal media rules. Some providers disallow embedding; in that case the
iframe will show their message and the **Open externally** link still works.

A `details` response may omit artwork. Cascade fills missing `poster`, `backdrop`, `synopsis`,
`year`, `runtimeMinutes`, `genres`, and `rating` from the Home/Search card when one is cached, so a
minimal details handler still gets a thumbnail on the title and watch pages.

Subtitles: up to 10 tracks. Each track needs an `http(s)` URL. `label` defaults to “Subtitles”.

## Example

```js
cascade.define({
  async home(ctx) {
    const response = await ctx.fetch("https://example.com/api/featured");
    if (!response.ok) throw new Error(`Catalogue returned ${response.status}`);
    const rows = await response.json();

    return rows.slice(0, 4).map((row, index) => ({
      id: `row-${index}`,
      title: row.title,
      layout: index === 0 ? "wide" : "poster",
      items: row.items.map((item) => ({
        id: String(item.id),
        title: item.title,
        year: item.year,
        poster: item.poster,
        type: item.series ? "series" : "movie",
      })),
    }));
  },

  async search(query, ctx) {
    const response = await ctx.fetch(
      `https://example.com/api/search?q=${encodeURIComponent(query)}`,
    );
    if (!response.ok) return [];
    const items = await response.json();
    return items.map((item) => ({
      id: String(item.id),
      title: item.title,
      type: "movie",
    }));
  },

  async details(id, ctx) {
    const response = await ctx.fetch(`https://example.com/api/item/${encodeURIComponent(id)}`);
    if (!response.ok) throw new Error("Title not found.");
    const item = await response.json();
    return {
      id,
      title: item.title,
      synopsis: item.description,
      poster: item.poster,
      type: item.seasons ? "series" : "movie",
      episodes: item.seasons?.flatMap((season) =>
        season.episodes.map((episode) => ({
          id: String(episode.id),
          title: episode.title,
          season: season.number,
          episode: episode.number,
        })),
      ),
    };
  },

  async streams(id, ctx) {
    const response = await ctx.fetch(`https://example.com/api/streams/${encodeURIComponent(id)}`);
    if (!response.ok) return [];
    const sources = await response.json();
    return sources.map((source, index) => ({
      id: `source-${index}`,
      title: source.label,
      url: source.url,
      type: source.url.includes(".m3u8") ? "hls" : "mp4",
      quality: source.quality,
    }));
  },
});
```

The matching manifest must declare every origin the module contacts:

```json
{
  "apiVersion": 1,
  "id": "com.example.catalogue",
  "name": "Example Catalogue",
  "version": "1.0.0",
  "description": "A small example source.",
  "permissions": ["https://example.com"]
}
```

## Runtime and security model

Each non-built-in extension runs in a dedicated module Worker created from a Blob URL.

- **No DOM.** Workers have no `document`, `window`, or page access.
- **No direct network access.** `fetch`, `XMLHttpRequest`, `WebSocket`, `EventSource`,
  `indexedDB`, `caches`, `importScripts`, and `navigator.sendBeacon` are disabled.
- **One network path.** Use `ctx.fetch(url, init)`. The runtime checks the requested URL against the
  manifest permissions before making the request. The browser's CORS rules still apply. A host that
  does not send `Access-Control-Allow-Origin` cannot be fetched from a browser extension; Cascade
  does not proxy requests.
- **Isolation.** A crash, a rejected promise, or a timeout terminates that extension's Worker. Other
  sources and the app keep running.
- **Timeouts.** An extension must post its ready message within 12 seconds. Each handler gets 35
  seconds, and each `ctx.fetch` call has a 12-second deadline. A timed-out fetch rejects with a
  clear error so the handler can try another host or return an empty/fallback result. Pass your own
  `AbortSignal` in `init.signal` to cancel a request sooner; the runtime combines it with the
  deadline.
- **Logging.** `ctx.log(...)` forwards values to the app console with the extension ID.
- **Soft sandbox.** The Worker boundary and permission check reduce risk, but they are not a hard
  security boundary. Only install code you have reviewed.

The runtime injects the shim, then evaluates your module. Call `cascade.define(...)` exactly once at
the top level. If the module throws before `define`, the extension fails to start with an error in
the Extensions page.

## Install and update

The Extensions page accepts:

1. A bundle URL. The URL must return the JSON bundle with CORS enabled.
2. Pasted manifest and code in the editor.
3. A local `.json` bundle file.
4. The built-in Internet Archive and Open Movies sources.

Installing a bundle with an ID that is already present opens a **Replace** confirmation. The old
code is overwritten only after you confirm, and the enabled state, library, and watch progress are
preserved. Built-ins can be disabled but not replaced or removed. Disable a source to stop it from
being queried; remove it to delete its code and manifest.

## Debugging

- Use `ctx.log("value", object)` for messages in the browser console.
- The Extensions page shows the manifest, permissions, install source, and enabled state.
- “Restart worker” terminates the current Worker and starts a fresh one on the next request.
- If a source shows nothing, check the browser console for its error, confirm every host is in
  `permissions`, and verify that the endpoint allows CORS. The runtime reports
  `Network or CORS error` and `Request timed out after 12s` explicitly.
- Prefer JSON APIs that send `Access-Control-Allow-Origin`. Scraping an HTML page only works when
  that page is served with CORS headers; a browser cannot bypass the same-origin policy.
- Use the starter template in the Extensions page for a minimal working bundle.

## Compatibility and versioning

`apiVersion` is currently `1`. Future breaking changes will use a new API version; extensions that
declare `1` will keep the existing handler contract.

## Legal

You are responsible for the extensions you install and for the rights to the content you access.
Bundled sources link to public-domain or openly licensed films. Cascade does not host media and does
not grant rights to third-party catalogues.
