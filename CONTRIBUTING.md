# Contributing to Cascade

Thanks for taking an interest. Cascade is a small, dependency-light project, so
contributions are easiest to review when they stay focused.

## Development setup

Requirements: Node.js 22 or newer and npm.

```bash
npm install
npm run dev
```

Useful checks before opening a pull request:

```bash
npm test
npm run build
```

`npm run build` runs the TypeScript check before the Vite production build, so a
passing build also means the types are clean.

## Project conventions

- **TypeScript first.** Avoid `any`; prefer explicit domain types from
  `src/lib/types.ts`.
- **Keep the bundle small.** Explain new runtime dependencies in the pull
  request. `hls.js` is lazy-loaded on purpose.
- **Style with tokens.** Colours, spacing, radii, and motion belong in
  `src/styles/tokens.css`, not hard-coded in components.
- **Motion stays on the compositor.** Animate `transform` and `opacity`; respect
  the reduced-motion setting.
- **Keyboard and screen-reader support are part of a feature**, not a follow-up.
- **State belongs in a Zustand store** when it must persist or be shared across
  routes. Keep component-local state local.
- **Tests:** add a Vitest test for new store logic, sanitizers, or extension
  runtime behaviour.

## Extension contributions

Cascade only supports sources that are legal to access.

- Built-in catalogue additions must be public domain, openly licensed, or
  explicitly authorized by the rights holder.
- Do not add scrapers for unlicensed streaming catalogues, DRM circumvention,
  credential sharing, or anything that bypasses a paywall.
- Request the smallest network allow-list that works. Wildcard permissions need
  a clear justification.
- Extensions run in a Worker with a host allow-list. Treat that as a safety
  layer, not a licence to run untrusted code.

## Commit messages

Conventional commits are appreciated:

```text
feat(player): remember playback speed per title
fix(extensions): reject bundles without a manifest id
docs: clarify Android download folders
```

## Pull requests

Include:

1. What changed and why.
2. How it was tested (commands, browser, and device if relevant).
3. Screenshots for visual changes.
4. Any legal or security implications for new sources.
