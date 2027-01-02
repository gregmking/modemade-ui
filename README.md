# Modemade UI

**The shared look of the Modemade apps, written in Kotlin and Jetpack Compose.**

[Modemade Music](https://github.com/gregmking/modemade-music), [Podcasts](https://github.com/gregmking/modemade-podcasts), [Voice](https://github.com/gregmking/modemade-voice), [Search](https://github.com/gregmking/modemade-search) and [Reader](https://github.com/gregmking/modemade-reader) are built from the same parts. Each app comes in three looks: one follows Google's Material 3 Expressive design, one is made for Nothing phones, and one follows Samsung's One UI. An app is written once and picks its look when it is built.

[![Latest release](https://img.shields.io/github/v/release/gregmking/modemade-ui?style=flat-square&label=release&color=3DDC84)](https://github.com/gregmking/modemade-ui/releases/latest) [![MIT license](https://img.shields.io/badge/license-MIT-222222?style=flat-square)](LICENSE) [![Build status](https://github.com/gregmking/modemade-ui/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/gregmking/modemade-ui/actions/workflows/ci.yml)

| Pixel | Nothing | One UI |
| :---: | :---: | :---: |
| <img src="docs/readme/pixel-player.png" width="240" alt="Music player in the Pixel look"> | <img src="docs/readme/nothing-player.png" width="240" alt="Music player in the Nothing look"> | <img src="docs/readme/oneui-player.png" width="240" alt="Music player in the One UI look"> |

*Modemade Music in the three looks, with example music.*

To use one of the apps, download it from its own page. This repository is for people who want to build with the design system or change it.

## What's inside

| Module | What it holds |
| --- | --- |
| `:design-api` | The parts an app uses, without a look of their own |
| `:design-material` | The Pixel look |
| `:design-nothing` | The Nothing look |
| `:design-oneui` | The One UI look |
| `:common` | Logic without a look that more than one app uses, such as listening stats and the voice that reads aloud |
| `:web` | Reading feeds and OPML files, and asking for web addresses, for apps that follow something |
| `build-logic` | The Gradle setup every app shares |
| `:showcase` | An app that shows every part in each look |

## Using it

Add this repository as a Git submodule and choose a look for each build. [Adding an app or a skin](docs/adding-apps-and-skins.md) has the steps.

```kotlin
ModemadeTheme(MaterialSkin, mode = ThemeMode.System, dynamicColor = true) {
    AppButton("Example", onClick = { })
}
```

More about how it works:

- [Component contracts](docs/component-contracts.md)
- [Pixel](docs/pixel-design.md), [Nothing](docs/nothing-design.md) and [One UI design notes](docs/one-ui-design.md)
- [Why the modules are split this way](docs/adr/0001-design-system-boundaries.md)

## Try the Showcase

You need JDK 21, Android SDK 37.2 and a phone with Android 13 or newer.

```sh
git clone https://github.com/gregmking/modemade-ui.git
cd modemade-ui
./gradlew :showcase:installDebug
```

On Windows, use `gradlew.bat`. The music and podcasts in the Showcase are examples and play no sound. See [CONTRIBUTING.md](CONTRIBUTING.md) for the checks to run before a pull request.

[MIT license](LICENSE) · [Third-party notices](NOTICES.md) · [Privacy](PRIVACY.md) · Not affiliated with Google, Nothing or Samsung.
