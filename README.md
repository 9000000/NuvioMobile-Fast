<div align="center">

  <h1>NuvioMobile-Fast</h1>

  <p>
    An <strong>unofficial, performance-focused fork</strong> of <a href="https://github.com/NuvioMedia/NuvioMobile">NuvioMobile</a> — a free, open-source video media app for your phone, desktop, and TV.
    <br />
    Bring your own sources. Turn them into a library with artwork, ratings, subtitles, and synced watch progress across devices.
  </p>

  [GitHub Releases](https://github.com/9000000/NuvioMobile-Fast/releases/latest) · [Upstream Project (NuvioMedia/NuvioMobile)](https://github.com/NuvioMedia/NuvioMobile) · [Privacy Policy](./PRIVACY.md)

</div>

> **Note:** This repository (`9000000/NuvioMobile-Fast`) is an independent, unofficial fork of [NuvioMedia/NuvioMobile](https://github.com/NuvioMedia/NuvioMobile) and is **not** the official Nuvio repository.

## Trakt Notice

NuvioMobile-Fast uses Trakt but is not endorsed or certified by Trakt.

## Privacy Policy

See [PRIVACY.md](./PRIVACY.md) (or the [hosted Privacy Policy](https://9000000.github.io/NuvioMobile-Fast/privacy/)) for details on how NuvioMobile-Fast handles Trakt and user data.

## Get Nuvio Mobile

- [Android APK](https://github.com/9000000/NuvioMobile-Fast/releases/latest)
- iOS via AltStore or SideStore: add [this source URL](https://raw.githubusercontent.com/9000000/NuvioMobile-Fast/main/store.json) in the app's Sources section, then install Nuvio.

## Build from source

```bash
git clone https://github.com/9000000/NuvioMobile-Fast.git
cd NuvioMobile-Fast
```

### Android

Android development requires Android Studio and the Android SDK.

```bash
./gradlew :androidApp:assembleFullDebug
```

### iOS

iOS development requires macOS and Xcode.

```bash
env NUVIO_IOS_DISTRIBUTION=full xcodebuild \
  -project iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -configuration Debug \
  -sdk iphonesimulator \
  -derivedDataPath build/ios-derived-full-simulator \
  CODE_SIGNING_ALLOWED=NO \
  build
```

The shared app is built with Kotlin Multiplatform and Compose Multiplatform.

## License

[GNU General Public License v3.0](./LICENSE)
