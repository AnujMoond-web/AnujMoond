# Publishing Cascade on GitHub

This guide takes the local `cascade` folder to a public GitHub repository, a live demo,
and an optional Android release. Everything here is optional except the first two
sections.

## 1. Pre-flight check

Run these from the project root before the first push:

```bash
npm ci
npm test
npm run build
```

Expected result: 15 test files and 60 passing tests, then a production build in `dist/`.
The repository should contain source files only. `node_modules/`, `dist/`, Android build
outputs, APKs, keystores, `local.properties`, and editor files are already excluded by
`.gitignore`.

Useful files that should be present:

| File | Purpose |
| --- | --- |
| `README.md` | Project landing page, screenshots, setup, and API overview. |
| `LICENSE` | MIT licence. |
| `NOTICE.md` | Attribution for demo films and artwork. |
| `CONTRIBUTING.md` | Contribution workflow and coding expectations. |
| `SECURITY.md` | How to report a vulnerability. |
| `CHANGELOG.md` | Release history. |
| `.github/workflows/ci.yml` | Tests and production build on every push. |
| `docs/EXTENSION_API.md` | Full extension reference. |
| `docs/social-preview.png` | 1280×640 GitHub social preview image. |
| `docs/screenshots/` | README screenshots. |

## 2. Install Git and GitHub CLI

Cascade can be uploaded through the GitHub website, but Git is the normal path and keeps
history usable.

### Windows

```powershell
winget install --id Git.Git -e
winget install --id GitHub.cli -e
```

Close and reopen the terminal, then check:

```powershell
git --version
gh --version
```

### macOS

```bash
brew install git gh
```

### Linux

Use your distribution packages, or see <https://git-scm.com/downloads> and
<https://cli.github.com/>.

## 3. Configure Git once

```bash
git config --global user.name "Your Name"
git config --global user.email "you@example.com"
```

Use the email attached to your GitHub account, or a GitHub noreply address if you want to
keep your real address private.

## 4. Create the first commit

```bash
cd cascade
git init
git branch -M main
git add .
git status
git commit -m "feat: initial Cascade media center release"
```

Read the `git status` output before committing. It should not list `node_modules`, `dist`,
an APK, a keystore, or `android/local.properties`.

If Git reports that the default branch is already `main`, the second command is harmless.

## 5. Create the GitHub repository

### Option A: GitHub CLI (recommended)

```bash
gh auth login
gh repo create cascade --public --source=. --remote=origin --push
```

`gh auth login` opens a browser and stores credentials securely. Choose HTTPS when asked.

### Option B: GitHub website

1. Open <https://github.com/new>.
2. Name the repository `cascade`.
3. Choose **Public**, and do **not** initialise it with a README, licence, or `.gitignore`.
4. Create the repository, then connect and push:

```bash
git remote add origin https://github.com/<your-username>/cascade.git
git push -u origin main
```

### Option C: No Git installed

GitHub's web uploader accepts individual files and folders, but it is slow for a project
of this size and does not preserve history. Prefer **GitHub Desktop**
(<https://desktop.github.com/>): add the local folder, publish the repository, and push.
The repository must remain public for the open-source listing.

## 6. Polish the repository page

After the first push:

1. Open **Settings → General** and set the description:
   `An open-source, local-first, fully customizable media center for the web and Android.`
2. Add topics: `media-center`, `react`, `typescript`, `vite`, `capacitor`, `android`,
   `pwa`, `hls`, `extension-api`, `local-first`.
3. Set the website to your deployed demo URL once it exists.
4. Under **Settings → Social preview**, upload `docs/social-preview.png`.
5. Check that GitHub detects the **MIT license**.
6. Enable **Issues** and, if you want community sources, **Discussions**.
7. Open the **Actions** tab and confirm the CI workflow passes on `main`.

## 7. Deploy the web demo

The build is static and needs an SPA rewrite. Netlify and Vercel are configured already.

### Netlify

- Import the repository, or drag `dist/` into <https://app.netlify.com/drop>.
- Build command: `npm run build`
- Publish directory: `dist`

`netlify.toml` supplies the rewrite. Add the resulting URL to the repository description.

### Vercel

- Import the repository.
- The Vite preset and rewrite in `vercel.json` are detected automatically.

### GitHub Pages

GitHub Pages does not read `vercel.json` or `netlify.toml`, and a project site is served
from `/<repo>/` rather than `/`. To use Pages:

1. Set the Vite base to your repository name in `vite.config.ts`:

   ```ts
   export default defineConfig({
     base: '/cascade/',
     // ...
   });
   ```

2. Build, then copy `dist/index.html` to `dist/404.html` so deep links fall back to the
   app shell:

   ```powershell
   npm run build
   Copy-Item dist/index.html dist/404.html
   ```

   On macOS or Linux, use `cp dist/index.html dist/404.html`.

3. Publish `dist/` to a `gh-pages` branch with your preferred tool, or use the official
   Pages actions. Choose **Settings → Pages → Deploy from a branch**.

For a custom domain or a root-level user site, adjust `base` to `/` instead.

## 8. Publish an Android APK (optional)

The debug APK is for testing and is ignored by Git. For a public download, build a release
APK signed with your own key and attach it to a GitHub Release.

1. Create a keystore **outside the repository**, for example in your user profile:

   ```powershell
   keytool -genkeypair -v -keystore "$env:USERPROFILE\cascade-release.jks" `
     -alias cascade -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Configure signing using `android/keystore.properties` (ignored by `.gitignore`) or
   Gradle environment variables. Never commit the keystore or its passwords.
3. Build the release APK with Android Studio or:

   ```powershell
   cd android
   .\gradlew.bat assembleRelease
   ```

4. Create a release on GitHub and upload `android/app/build/outputs/apk/release/app-release.apk`.
5. Include the version, supported Android version (10 / API 29+), and a short install note.
   Users must allow installation from their browser or file manager.

Do not attach the debug APK as the main public download. It is signed with a public debug
key and is not suitable for distribution.

## 9. Troubleshooting

| Symptom | Fix |
| --- | --- |
| `npm.ps1 cannot be loaded` on Windows | Run `npm.cmd test` and `npm.cmd run build`, or adjust the PowerShell execution policy. |
| `git: command not found` after installing | Close and reopen the terminal so `PATH` refreshes. |
| Push rejected because the remote has commits | Create the repository empty, or run `git pull --rebase origin main` before pushing. |
| CI fails on `npm ci` | Commit `package-lock.json`; do not edit it by hand. |
| Deep links 404 on static hosting | Add the SPA rewrite. Netlify and Vercel configs are included; Pages needs `404.html`. |
| APK or keystore appears in `git status` | Remove it from the index with `git rm --cached <file>` and confirm `.gitignore`. |
| Repository looks cluttered | Keep generated screenshots in `docs/`, source in `src/`, and build output out of Git. |

## 10. Release checklist

- [ ] `npm ci`, `npm test`, and `npm run build` pass locally.
- [ ] CI is green on `main`.
- [ ] README screenshots render on GitHub.
- [ ] Social preview is uploaded.
- [ ] Repository description, topics, and licence are set.
- [ ] Demo URL is live and deep links work.
- [ ] No secrets, keystores, APKs, or local paths are committed.
- [ ] `CHANGELOG.md` matches the release tag.
- [ ] A GitHub Release is tagged `v1.0.0` with notes.
