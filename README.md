# Tasks (v1.0.0) — Android APK Project

This package wraps your **Tasks** AMOLED dark app (`www/index.html`) in **Capacitor** with a ready-to-run **GitHub Actions** workflow that builds your `.apk` automatically in the cloud.

## Option 1: Build APK free on GitHub (No Android Studio needed)
1. Create a new repository on [GitHub](https://github.com/new) (e.g. `tasks-app`).
2. Extract this ZIP and upload all files & folders (including `.github/workflows/build-apk.yml`) to the repository's `main` branch.
3. Open the **Actions** tab → click **Build Android APK** (wait ~3–4 minutes).
4. Scroll to **Artifacts** → download **Tasks-v2.3.0-debug-apk**, unzip it, and install `app-debug.apk` on your Android phone.

## Option 2: Build locally with Android Studio
```bash
npm install
npx cap add android
npx cap sync android
npx cap open android
```
Then in Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Option 3: Install as a PWA (Fastest)
Upload the `www/` folder to GitHub Pages or Netlify → open the URL in Chrome on Android → tap **⋮ → Add to Home screen**.

## Google Drive Sync Note
Your tasks are stored locally inside the app and can be exported/imported as JSON from **Settings → Backup & Google Drive**. To enable direct Drive API sync later, add your Google Cloud OAuth 2.0 Web Client ID in **Settings**.
