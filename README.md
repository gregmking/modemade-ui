# Modemade UI

Modemade UI is the shared Android/Jetpack Compose design-system foundation for [Modemade Music](https://github.com/gregmking/modemade-music) and [Modemade Podcasts](https://github.com/gregmking/modemade-podcasts).

**Status:** Stage 2 prototype — the neutral API and Material 3 Expressive implementation are available for review, with an interactive fixture showcase. Nothing-inspired rendering and app integration are not implemented yet.

## Project structure

| Module | Intended responsibility |
| --- | --- |
| `:design-api` | Skin-independent semantic tokens and composable contracts |
| `:design-material` | Pixel-style Material 3 Expressive implementation |
| `:design-nothing` | Independent Nothing OS-inspired implementation |
| `:showcase` | Installable component catalog and side-by-side visual review |

The shared library will remain independent of music and podcast feature logic, and each app will select a design implementation in its own build. See [the architecture decision](docs/adr/0001-design-system-boundaries.md) for the proposed boundaries and [the foundation roadmap](docs/foundation-roadmap.md) for the review gates.

## Using the prototype

```kotlin
ModemadeTheme(MaterialSkin, mode = ThemeMode.System, dynamicColor = true) {
    AppButton("Example", onClick = { /* app-owned action */ })
}
```

Consumers must explicitly supply a skin. See [component contracts](docs/component-contracts.md) for what the facade covers, state and inset ownership, and how another implementation can use the same API. The Showcase opens a separate fixture selector, then a realistic Pixel-first Music library/album/player or Podcasts shows/episodes/player flow plus a distinct component catalog. Its synthetic artwork and media actions are local simulations (not audio playback). The default studio uses wallpaper dynamic color; choose System/Light/Dark and optional fixed colors from the fixture selector. See [Pixel design rationale](docs/pixel-design.md).

## Build

Requires Android 13+ for the showcase, Android SDK 37.2 and JDK 21 to build. From the repository root:

```sh
./gradlew lintRelease testDebugUnitTest assembleRelease :showcase:bundleRelease :showcase:assembleDebug --console=plain
./gradlew :showcase:installDebug
```

Use `gradlew.bat` on Windows. CI builds unsigned release artifacts and retains the debug Showcase APK and actual Robolectric render captures as short-lived workflow artifacts, not published releases. No credentials or release signing material are required. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Modemade UI is an independent, MIT-licensed project. It is not affiliated with or endorsed by Google, Nothing, or any OEM. See [LICENSE](LICENSE), [NOTICES.md](NOTICES.md) and [PRIVACY.md](PRIVACY.md).
