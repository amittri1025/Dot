
<p align="center">
  <img src="./Images/Dot_Icon.png" alt="Description" width="100" />
</p>

# Dot – Advanced Media Compression Utility



Dot is a modern Android app that compresses **photos and videos** with quality comparable to WhatsApp, supports **batch selection**, and lets the user choose a **percentage / preset**.

Built entirely with **open-source libraries**.

---

## Features

- **Batch select** multiple photos **and** videos from the system Photo Picker
- **WhatsApp-like preset** (default): long edge ≈ 1600 px, JPEG quality ≈ 70
- Other presets: High / Medium / Low
- **Custom quality slider** (10 % – 100 %)
- Compresses images with [Compressor](https://github.com/zetbaitsu/Compressor) (Kotlin + Coroutines)
- Compresses videos with [Media3 Transformer](https://developer.android.com/guide/topics/media/transformer) (official AndroidX)
- Saves results into the device Gallery (`Pictures/MediaCompressor` or `Movies/MediaCompressor`)
- Shows original size → compressed size and % saved
- Share the compressed files


<p align="center">
  <img src="./Images/screen13.jpeg" alt="Description" width="200" />
  <img src="./Images/screen12.jpeg" alt="Description" width="200" />
  <img src="./Images/screen1.jpeg" alt="Description" width="200" />
</p>



---

## Requirements

| Item              | Version          |
|-------------------|------------------|
| Android Studio    | Hedgehog / Iguana / newer (AGP 8.7+) |
| minSdk            | 24 (Android 7.0) |
| targetSdk / compileSdk | 35          |
| Kotlin            | 2.0.x            |
| JDK               | 17               |

---

## How to open & run in Android Studio

1. **Unzip / clone** this folder.
2. Open Android Studio → **File → Open** → select the `MediaCompressor` directory.
3. Wait for Gradle sync (first time it downloads dependencies).
4. Connect a device or start an emulator (API 24+).
5. Click **Run ▶**.

> If Gradle asks for a wrapper, Android Studio will generate it automatically.

---

## Project structure

```
MediaCompressor/
├── app/
│   ├── build.gradle.kts          # dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/mediacompressor/
│       │   ├── MainActivity.kt           # UI + batch orchestration
│       │   ├── data/MediaItem.kt
│       │   ├── ui/MediaAdapter.kt
│       │   └── util/
│       │       ├── CompressionHelper.kt  # image + video compression logic
│       │       └── FileUtils.kt
│       └── res/ … layouts, themes, strings
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Open-source libraries used

| Library            | Purpose                          | License   |
|--------------------|----------------------------------|-----------|
| [Compressor](https://github.com/zetbaitsu/Compressor) | Image compression (JPEG quality + resolution) | Apache-2.0 |
| [Media3 Transformer](https://developer.android.com/guide/topics/media/transformer) | Video compression (official AndroidX) | Apache-2.0 |
| Coil               | Thumbnail loading                | Apache-2.0 |
| AndroidX / Material 3 | UI                              | Apache-2.0 |

No proprietary SDKs. No JitPack required.

---

## Quality mapping (approximate WhatsApp behaviour)

| Preset              | Max long edge | JPEG quality | Video height / bitrate |
|---------------------|---------------|--------------|------------------------|
| WhatsApp-like       | 1600 px       | 70           | 720p / ~1.5 Mbps       |
| High                | 2048 px       | 85           | 1080p / ~3.5 Mbps      |
| Medium              | 1600 px       | 70           | 720p / ~1.5 Mbps       |
| Low                 | 1280 px       | 50           | 480p / ~0.8 Mbps       |
| Custom (slider)     | 1024–2560 px  | 10–100 %     | scales with %          |

---

## Permissions

- **Android 13+**: Photo Picker is permission-less for the system UI.
- **Android 12 and below**: `READ_EXTERNAL_STORAGE` (and `WRITE_EXTERNAL_STORAGE` on API ≤ 28) are requested at runtime only when needed.

Compressed files are written via `MediaStore`, so they appear in the Gallery without broad storage permission on modern Android.

---

## Notes / limitations

- Very large videos (4K, long duration) take time and CPU; the UI shows a progress bar.
- HEIC / some exotic formats are converted to JPEG by the image pipeline.

---

## License

Sample code is provided as-is for learning / personal use.  
The third-party libraries keep their own licenses (see table above).
