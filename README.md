# openGym for Android

Open this repository root in Android Studio with Android SDK 35, JDK 17 or 21 and Node 22.12+ on PATH. Select the app configuration and Run, or use the Gradle wrapper.

```sh
./gradlew :app:assembleDebug
```

On Windows use gradlew.bat. The debug APK is written to app/build/outputs/apk/debug/app-debug.apk. The first build needs internet for dependencies. Gradle installs the locked npm dependencies and bundles the Vite build automatically.

Android 8+ with an updated Android System WebView is required. The Kotlin activity serves the bundled UI through AndroidX WebViewAssetLoader. No internet permission, server, sync, or packaged videos. Demo history and edits stay in local WebView storage. Clearing app data removes them. External links open in other apps. Native camera, notifications, downloads and file pickers are outside this wrapper.

For browser development run npm ci and npm run dev inside web/. Edit the React UI there. The Android entry point is app/src/main/java/io/github/areorgb/opengym/MainActivity.kt.

Adapted from Areo-RGB/openGym2 on 2026-12-23. See LICENSE and NOTICE.md. The original stills are restricted to non-commercial openGym forks. Replace or separately license them for other uses.

## Exercise illustrations

The ZIP files in web/illustrations contain the unmodified WebP stills. Vite serves them directly during development and writes each original file to dist/exercise-media/still during production builds. Android packages that same output offline. No manual extraction is needed.

Keep numeric WebP filenames at the root of each ZIP, with no duplicates across archives. Restart Vite after changing an archive. The usage restrictions in NOTICE.md still apply.
