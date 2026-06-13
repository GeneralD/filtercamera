# Filtered Camera

![platform](https://img.shields.io/badge/platform-Android-3ddc84) ![language](https://img.shields.io/badge/language-Java-b07219) ![min%20SDK](https://img.shields.io/badge/min%20SDK-21-blue) ![graphics](https://img.shields.io/badge/graphics-OpenGL%20ES%202.0-purple) ![rendering](https://img.shields.io/badge/rendering-GLSL%20shaders-purple) ![build](https://img.shields.io/badge/build-Gradle-02303a) ![status](https://img.shields.io/badge/status-archived-lightgrey)

![Filtered Camera — an Android camera app applying real-time GLSL color and exposure filters to a live preview](assets/hero.png)

> A real-time GLSL-shader camera for Android: tune color and exposure on the live preview, frame the shot, then upload it to a server.

## Highlights

- **Real-time GLSL filtering** — a custom fragment shader applies exposure tone-mapping, gamma correction, and per-channel RGBA color balance to the live camera preview, not just the captured photo.
- **Interactive tuning** — exposure and red/green/blue sliders feed shader uniforms directly, with an "auto" mode that bypasses adjustment.
- **Photo frames** — gender/generation overlays (adult/child, boy/girl) are masked over the captured image, with a letterbox fill for non-matching aspect ratios.
- **Touch-to-focus & zoom** — tap the preview to drive the camera's focus areas; optional pinch zoom and pan with restore-on-resume.
- **Server upload** — the finished photo is sent as a multipart POST (with gender, generation, and camera-group metadata) to a configurable endpoint.
- **Two product flavors** — `origin` (full UI) and `okasan` (a single-frame variant with its own app name and icon).
- **Bilingual UI** — English and Japanese string resources.

## How it works

The capture pipeline is built around the [Spectaculum](https://github.com/protyposis/Spectaculum) GLSL effect library and the legacy `android.hardware.Camera` API:

```text
SpectaculumActivity   live camera + GLSL filter, capture a frame
        |
        v
PreviewActivity       re-apply the filter, overlay a photo frame, upload
        |
        v
CompletedActivity     pick gender/generation, loop back for the next shot
```

`CompletedActivity` is the launcher entry point; the user selects gender and
generation there before shooting.

## The shader

The custom fragment shader (`app/src/main/assets/shaders/fs_custom.glsl`) is the
heart of the filter. Color and exposure are passed in as uniforms from
`CustomFilterShaderProgram`:

```glsl
precision mediump float;

uniform sampler2D s_Texture;
uniform vec4 color;
uniform float exposure;
varying vec2 v_TextureCoord;

void main() {
    vec3 tex = texture2D(s_Texture, v_TextureCoord).rgb;

    // Exposure tone mapping
    vec3 mapped = vec3(1.0) - exp(-tex * exposure);

    // Gamma correction
    const float gamma = 2.2;
    mapped = pow(mapped, vec3(1.0 / gamma));

    // Adjust RGB
    gl_FragColor = vec4(mapped, 1.0) * color;
}
```

A second shader, `fs_custom_rounded.glsl`, additionally masks the output into an
ellipse — an alternative selectable in `CustomFilterShaderProgram`.

## Build

```text
# Build the default (origin) flavor
./gradlew assembleOriginDebug

# Build the okasan flavor
./gradlew assembleOkasanDebug

# Install on a connected device
./gradlew installOriginDebug
```

Set the upload server's IP address in the in-app Settings screen; the endpoint
path is defined by the `url_upload_destination` string resource.

## Project layout

```text
.
├── app/
│   ├── build.gradle              # app module: flavors (origin, okasan), deps
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/shaders/   # fs_custom.glsl, fs_custom_rounded.glsl
│       │   ├── java/.../filtercamera/
│       │   │   ├── application/  # singleton state, Gender/Generation enums
│       │   │   ├── preview/      # PreviewActivity + capture callbacks
│       │   │   ├── settings/     # SettingActivity, file-serialized Settings
│       │   │   ├── spectaculum/  # CustomFilterEffect + ShaderProgram, Activity
│       │   │   ├── view/         # MyCameraView, PhotoFrameView, custom EditTexts
│       │   │   └── CompletedActivity.java   # launcher entry
│       │   └── res/              # layouts, drawables, values (en + ja)
│       └── okasan/               # okasan flavor overrides (drawables, strings)
├── build.gradle                  # top-level build config
├── settings.gradle
└── gradlew / gradlew.bat
```

## Tech stack

- **Java** on the legacy `android.hardware.Camera` API (min SDK 21, target SDK 25)
- **OpenGL ES 2.0 / GLSL** via `net.protyposis.android.spectaculum` for real-time effects
- **ButterKnife** for view binding
- **Fast Android Networking** (`com.amitshekhar.android`) over OkHttp for multipart upload
- **KProgressHUD** for loading overlays, **Sneaker** for in-app notifications
- **Lightweight-Stream-API** (`com.annimon:stream`) for collection processing
- **Gradle** (Android Gradle Plugin 3.0.1, Gradle 4.1) with two product flavors

<sub>Migrated from Bitbucket. Commit history preserved as-is.</sub>
