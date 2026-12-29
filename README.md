# Modemade UI

Modemade UI is the shared Android/Jetpack Compose design-system foundation for [Modemade Music](https://github.com/gregmking/modemade-music), [Modemade Podcasts](https://github.com/gregmking/modemade-podcasts) and [Modemade Voice](https://github.com/gregmking/modemade-voice).

**Status:** Shared Pixel-first Material 3 Expressive and independent Nothing OS 5-inspired renderers are available, with interactive Music and Podcasts showcase fixtures. The consumer repositories pin this foundation and own their actual app features, integration, parity checks and releases. Physical-device verification remains separate from host tests.

## Project structure

| Module | Intended responsibility |
| --- | --- |
| `:design-api` | Skin-independent semantic tokens and composable contracts |
| `:design-material` | Pixel-style Material 3 Expressive implementation |
| `:design-nothing` | Independent Nothing OS-inspired implementation |
| `build-logic` | The Gradle setup every app shares |
| `:showcase` | Installable component catalog and side-by-side visual review |

The shared library remains independent of music and podcast feature logic, and each app will select a design implementation in its own build. See [the architecture decision](docs/adr/0001-design-system-boundaries.md) for the architecture boundaries and [the foundation roadmap](docs/foundation-roadmap.md) for the review gates.

## Using the design system

See [adding an app or a skin](docs/adding-apps-and-skins.md).

```kotlin
ModemadeTheme(MaterialSkin, mode = ThemeMode.System, dynamicColor = true) {
    AppButton("Example", onClick = { /* app-owned action */ })
}
```

Consumers must explicitly supply a skin. See [component contracts](docs/component-contracts.md) for what the facade covers, state and inset ownership, and how another implementation can use the same API. The Showcase opens a separate fixture and skin selector, then the Music library/album/player or Podcasts shows/episodes/player flow with distinct compositions for each skin, plus a component catalog. Its synthetic artwork and media actions are local simulations (not audio playback). Pixel defaults to wallpaper dynamic color; Nothing defaults to monochrome/red with optional wallpaper accent. Choose System/Light/Dark and a skin from the fixture selector. See [Pixel design rationale](docs/pixel-design.md) and [Nothing design rationale](docs/nothing-design.md).

## Build

Requires Android 13+ for the showcase, Android SDK 37.2 and JDK 21 to build. From the repository root:

```sh
./gradlew lintDebug testDebugUnitTest :showcase:assembleDebug --console=plain
./gradlew :showcase:installDebug
```

Use `gradlew.bat` on Windows. CI checks debug builds and retains the debug Showcase APK and actual Robolectric render captures as short-lived workflow artifacts, not published releases. Release builds are made only for a release, by the Release check workflow: start it from the Actions tab on `main`, or push a version tag. It signs and publishes nothing. No credentials or release signing material are required. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Modemade UI is an independent, MIT-licensed project. It is not affiliated with or endorsed by Google, Nothing, or any OEM. See [LICENSE](LICENSE), [NOTICES.md](NOTICES.md) and [PRIVACY.md](PRIVACY.md).
