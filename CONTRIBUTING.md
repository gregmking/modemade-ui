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

Use `gradlew.bat` on Windows. The first command matches CI; the next two build/install the debug showcase beside a future release. The API has JVM tests for seek normalization and draft behavior; Material tests cover contrast and magnetic physics, and the showcase runs Robolectric Compose interaction/semantics and actual fixture render capture tests. Nothing includes its own contrast tests; the same semantic and gesture tests run against both skins. Both fixture renderers have light/dark, compact/expanded and large-font capture coverage. All redistributed font/vector/MaterialKolor notices are byte-verified in the debug APK, and in the shrunk release APK by the release check. Release builds are made only for a release, by the Release check workflow: start it from the Actions tab on `main`, or push a version tag. It signs and publishes nothing. CI compares the host renders with approved images; they are not physical device evidence. See `docs/component-contracts.md`.

## Visual changes

The render tests draw the Showcase screens in the Pixel and Nothing looks. CI compares each one, pixel for pixel, with the approved image of the same name in `showcase/approved-renders/`. It fails if a screen changed, is missing, or has no approved image.

When it fails, open the run from the pull request. The run's summary lists the screens, and its `visual-changes.html` artifact shows the approved image, the new one and the changed pixels side by side.

If you did not mean to change them, fix the code. If you did, take the new images from that same run and commit them, from the repository root:

```sh
rm -r showcase/approved-renders
gh run download <run-id> -n modemade-showcase-renders -D showcase/approved-renders
git add showcase/approved-renders
```

The run ID is the number after `/actions/runs/` in the run's address. Without the GitHub CLI, download the `modemade-showcase-renders` artifact from the run page and replace the folder's contents with it. Look at the images in the pull request before merging: committing them is the approval. Adding, renaming or removing a screen works the same way.

Take the images from CI, not from your own machine, because text and edges can be drawn slightly differently on another operating system. A Compose, Robolectric or font update can also change many screens at once; review and approve those the same way.

To compare local renders anyway:

```sh
./gradlew :showcase:testDebugUnitTest
java scripts/CompareRenders.java showcase/approved-renders showcase/build/showcase-renders showcase/build/visual-changes
```

## Boundaries

- Design API: semantic data/contracts, no application-specific state, services, networking, persistence or playback.
- Implementations: style-specific tokens and controls; never expose Material-specific types in neutral public contracts.
- Showcase: test data and examples only. Use fictional/sample content, not user media or feeds.
- Document accessibility and adaptive layout behavior; use resources for display strings. Check light/dark, large text, touch targets, RTL/pseudolocales and narrow/expanded windows, with actual device testing clearly distinguished from host tests.
- Use only assets and fonts with verified redistribution rights. Keep copyright/license notices and don't imply OEM endorsement.
- Keep build output, credentials, keystores and local configs off Git.

Open a focused PR against `main`, with the scope, verification performed, limitations and any proposed architecture change described. Include screenshots for visual changes and don't introduce additional design languages without an agreed direction. Changes to shared contracts should be demonstrated in the showcase and checked against consumer apps once integrated.
