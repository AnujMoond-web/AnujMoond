# Security policy

## Supported versions

Cascade 1.x receives security fixes on the `main` branch.

## Reporting a vulnerability

Please use GitHub's **private vulnerability reporting** for this repository
(Security → Advisories → Report a vulnerability) instead of opening a public
issue. Include reproduction steps and the affected route, store, or extension
runtime path.

## Extension sandbox

Cascade runs third-party extensions in a dedicated Web Worker:

- no DOM access,
- network requests only through `ctx.fetch`,
- each request checked against the manifest's origin allow-list,
- startup and handler timeouts,
- one Worker per extension.

This is a **soft sandbox**. It reduces risk but is not a hard security boundary:
a Worker shares the browser's network identity, CPU, and memory. Only install
code you have reviewed and trust. Cascade does not auto-install third-party
extensions, and the install flow shows a trust confirmation before storing a
bundle.

## Content policy

Cascade ships only public-domain and openly licensed demo sources. The project
does not accept extensions that scrape unlicensed catalogues, bypass paywalls,
or circumvent DRM.
