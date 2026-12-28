# Modemade UI

Modemade UI is the shared Android/Jetpack Compose design-system foundation for [Modemade Music](https://github.com/gregmking/modemade-music) and [Modemade Podcasts](https://github.com/gregmking/modemade-podcasts).

**Status:** initial scaffold. The modules build independently and the showcase is a placeholder; no design tokens, components, OEM-inspired styles, or supported application integrations are implemented yet.

## Project structure

| Module | Intended responsibility |
| --- | --- |
| `:design-api` | Skin-independent semantic tokens and composable contracts |
| `:design-material` | Pixel-style Material 3 Expressive implementation |
| `:design-nothing` | Independent Nothing OS-inspired implementation |
| `:showcase` | Installable component catalog and side-by-side visual review |

The shared library will remain independent of music and podcast feature logic, and each app will select a design implementation in its own build. See [the architecture decision](docs/adr/0001-design-system-boundaries.md) for the proposed boundaries and [the foundation roadmap](docs/foundation-roadmap.md) for the review gates.

## Build

Requires Android 13+ for the showcase, Android SDK 37.2 and JDK 21 to build. From the repository root:

```sh
./gradlew lintRelease testDebugUnitTest assembleRelease :showcase:bundleRelease --console=plain
./gradlew :showcase:installDebug
```

Use `gradlew.bat` on Windows. Build output is unsigned for release; no credentials or signing material is required for CI. See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

Modemade UI is an independent, MIT-licensed project. It is not affiliated with or endorsed by Google, Nothing, or any OEM. See [LICENSE](LICENSE), [NOTICES.md](NOTICES.md) and [PRIVACY.md](PRIVACY.md).
