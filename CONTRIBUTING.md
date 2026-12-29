# Contributing

## Prerequisites

- JDK 21 (CI uses Temurin); Java/Kotlin bytecode targets Java 17.
- Android SDK 37.2, matching compileSdk and the Compose dependencies in the current Refrain and Earnest release baselines.
- The checked-in Gradle wrapper, using the checksum-pinned distribution in `gradle/wrapper/gradle-wrapper.properties`.
- Android 13 (API 33) or newer to run the showcase.

Use Android Studio or the CLI. Set the SDK path with the Android SDK environment variable or your ignored `local.properties`. There are no app credentials or release keystores to configure.

## Checks

```sh
./gradlew lintDebug testDebugUnitTest :showcase:assembleDebug --console=plain
./gradlew :showcase:assembleDebug
./gradlew :showcase:installDebug
```

Use `gradlew.bat` on Windows. The first command matches CI; the next two build/install the debug showcase beside a future release. The API has JVM tests for seek normalization and draft behavior; Material tests cover contrast and magnetic physics, and the showcase runs Robolectric Compose interaction/semantics and actual fixture render capture tests. Nothing includes its own contrast tests; the same semantic and gesture tests run against both skins. Both fixture renderers have light/dark, compact/expanded and large-font capture coverage. All redistributed font/vector/MaterialKolor notices are byte-verified in the debug APK, and in the shrunk release APK by the release check. Release builds are made only for a release, by the Release check workflow: start it from the Actions tab on `main`, or push a version tag. It signs and publishes nothing. Host renders are review previews, not screenshot goldens or physical device evidence. See `docs/component-contracts.md`.

## Boundaries

- Design API: semantic data/contracts, no application-specific state, services, networking, persistence or playback.
- Implementations: style-specific tokens and controls; never expose Material-specific types in neutral public contracts.
- Showcase: test data and examples only. Use fictional/sample content, not user media or feeds.
- Document accessibility and adaptive layout behavior; use resources for display strings. Check light/dark, large text, touch targets, RTL/pseudolocales and narrow/expanded windows, with actual device testing clearly distinguished from host tests.
- Use only assets and fonts with verified redistribution rights. Keep copyright/license notices and don't imply OEM endorsement.
- Keep build output, credentials, keystores and local configs off Git.

Open a focused PR against `main`, with the scope, verification performed, limitations and any proposed architecture change described. Include screenshots for visual changes and don't introduce additional design languages without an agreed direction. Changes to shared contracts should be demonstrated in the showcase and checked against consumer apps once integrated.
