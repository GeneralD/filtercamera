# Filtered Camera — Project Context

> Migrated from Bitbucket to GitHub. The full commit history is preserved
> as-is (44 commits, 2017-05 to 2017-09, plus a later 2018-01 touch-focus
> change). Nothing was rewritten or squashed during migration.

## What this is

An Android camera app that applies **real-time GLSL fragment-shader filters**
(color balance + exposure tone-mapping) to the live camera preview, lets the
user frame the shot with a photo-frame overlay, and uploads the result to a
configurable server. Built by Yumenosuke Koukata (GeneralD / "ZYXW") in 2017.
It is a legacy/archived project, not under active development.

## Stack

- **Language**: Java (no Kotlin in `src`, despite a stray `kotlinc.xml` IDE file)
- **Camera**: legacy `android.hardware.Camera` API (Camera1). An earlier
  Camera2 attempt was abandoned — see commits `remove camera2 implementations`
  and `cancel using camera2. extending with camera1.`
- **Graphics**: OpenGL ES 2.0 / GLSL via `net.protyposis.android.spectaculum`
  (the Spectaculum effect library) — `SpectaculumView` is subclassed by
  `MyCameraView`
- **Build**: Gradle 4.1, Android Gradle Plugin 3.0.1, `compileSdkVersion 25`,
  `minSdkVersion 21`, `targetSdkVersion 25`, `buildToolsVersion 27.0.3`
- **Key libraries**: ButterKnife 8.6.0 (view binding + annotation processor),
  Fast Android Networking 0.2.0 over OkHttp 3 (multipart upload), KProgressHUD
  (HUD), Sneaker (in-app notifications), Lightweight-Stream-API
  (`com.annimon:stream`), AndroidBitmapTransform
- Dependencies use the deprecated `compile`/`androidTestCompile` configurations
  and `jcenter()` — both are end-of-life. A build today needs migration to
  `implementation`/`androidTestImplementation`, `mavenCentral()`, and almost
  certainly newer AGP/Gradle. The Spectaculum artifacts come from JitPack.

## Architecture & flow

Activities (all `portrait`, `singleTask`):

1. **`CompletedActivity`** — the launcher entry point (the `MAIN`/`LAUNCHER`
   intent filter is here, not on a "Main" activity). User picks gender and
   generation, then proceeds to shoot. Also handles the runtime CAMERA
   permission request on Android 6+.
2. **`SpectaculumActivity`** (`spectaculum/`) — live camera with the GLSL
   filter applied to the preview; captures a frame.
3. **`PreviewActivity`** (`preview/`) — re-applies the filter to the still,
   overlays a `PhotoFrameView`, and uploads on confirm.
4. **`SettingActivity`** (`settings/`) — server IP, exposure, RGB, image width,
   camera group; persisted via `Settings` (a `FileSerializableBase` written to
   `settings.dat`).

Shader layer (`spectaculum/`):

- `CustomFilterEffect` extends `ShaderEffect`; maps `Settings` values to
  `FloatParameter`s (Red/Green/Blue/Alpha/Exposure).
- `CustomFilterShaderProgram` extends `TextureShaderProgram`, loads
  `fs_custom.glsl` (or `fs_custom_rounded.glsl` for an elliptical mask — toggled
  by a commented `super(...)` call), and pushes `color` (vec4) + `exposure`
  (float) uniforms.
- Shaders live in `app/src/main/assets/shaders/`.

Shared state:

- `ApplicationProcess` is a hand-rolled singleton (`sharedProcess()`) holding the
  current `Gender`, `Generation`, and the captured `Bitmap`. `Settings` is also a
  singleton (`sharedSettings()`). No DI framework.

Custom views (`view/`):

- `MyCameraView` — the camera + Spectaculum integration: picks picture/preview
  sizes by aspect ratio, handles display orientation, touch-to-focus (drives
  `Camera.Area`s), and optional zoom/pan with store/restore.
- `PhotoFrameView` — draws the gender/generation overlay PNG with letterbox
  masking; behaves differently for the `okasan` flavor.
- `OverPanImageView`, and validating `EditText` subclasses
  (`Ipv4AddressEditText`, `ImageWidthEditText`, `CameraGroupEditText`).

## Product flavors

`flavorDimensions 'use'` with two flavors:

- **`origin`** — default; full gender/generation UI, applicationId
  `filter_camera.zyxw.com.filtercamera`.
- **`okasan`** — applicationId `...filtercamera.okasan`, app name "OKASAN" /
  「おかあさん」, ships its own drawables and forces a single
  (`Man`/`Adult`) frame. Branching is done with `BuildConfig.FLAVOR.equals("okasan")`.

Note: the generated build output (`app/build/`) references extra flavor combos
like `okasanPreinstalledFrame`, `okasanServer_frame`, `originServerFrame` from a
prior `build.gradle`; the current `build.gradle` only declares `origin` and
`okasan`. Trust `build.gradle`, not the stale generated sources.

## Conventions

- Tabs for indentation in Java/XML.
- File header comment block: `Created by Yumenosuke Koukata on <date>. Copyright
  (c) 2017 ZYXW. All rights reserved.`
- Bilingual resources: `res/values/` (English) and `res/values-ja/` (Japanese).
- Heavy use of anonymous inner classes / callbacks (pre-lambda Java style).
- `MyCameraView.getOnFrameCapturedCallback()` reaches into the Spectaculum
  superclass's private `mOnFrameCapturedCallback` field via reflection — fragile
  against any Spectaculum version bump.

## Gotchas / things to know

- **Committed IDE config**: 13 `.idea/` files are tracked in git (codeStyle,
  compiler, copyright, dictionaries, inspection profiles, misc, modules, vcs,
  etc.). `.gitignore` excludes `*.iml`, `build/`, `.gradle/`,
  `local.properties`, and keystores. The local working tree also contains
  untracked `build/`, `.gradle/`, and `local.properties` — these are NOT in git.
- **No package-manager directories are committed** — there is no `Pods/`,
  `node_modules/`, `Carthage/`, or vendored libs in the index. Dependencies
  resolve from jcenter/google/JitPack at build time. (The on-disk `app/build/`
  artifacts, including ~80 MB `.ap_` resource bundles and a ~19 MB debug APK,
  are local build output, untracked.)
- **History is large (~347 MB .git)**: the photo-frame drawables (`adult_*`,
  `child_*` PNGs, up to ~12 MB each in `drawable-xxxhdpi/`) were committed and
  re-committed multiple times ("replace photo frames", "optimize okasan
  photoframe"), so several large-blob versions live in history. Per the
  migration policy, **history was preserved as-is — do NOT rewrite it** (no
  `git filter-repo` / BFG) unless the user explicitly asks.
- **Settings default IP is malformed**: `Settings.ip = "192.268.10.1"` (`268`
  is out of range). Looks like a typo for `192.168.10.1`.
- **Upload endpoint**: `http://%s/photo_app/add_photo.php` (string
  `url_upload_destination`), plain HTTP, IP supplied at runtime. The server
  considers the upload successful when it responds with the body `1`.
- **Security note**: the original Bitbucket README committed a keystore
  password in plaintext. That line was dropped when writing the new README, but
  **the secret still exists in the git history** (commit `8a799d2 modify
  README` and earlier). Treat it as compromised — the signing key it protects
  should be considered exposed now that the repo is public. Rotating/replacing
  the keystore is the right move; scrubbing it from history would require a
  history rewrite (do not do this without explicit approval).
- **Deprecated APIs everywhere**: Camera1, support library (`android.support.*`,
  not AndroidX), `AsyncTask`, `compile` configuration. A modern build/run is a
  porting exercise, not a `./gradlew` away.
