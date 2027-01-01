# Adding an app or a skin

An app is its own repository with this one as the submodule `modemade-ui/`, pinned to a commit. Each skin is a separate build of the app that contains only that skin: its components, fonts, icons and app icon. A new skin therefore adds nothing to the size of the existing builds.

## An app

1. Add the submodule and the build setup. `settings.gradle.kts`:

   ```kotlin
   pluginManagement {
       includeBuild("modemade-ui/build-logic")
       repositories {
           google()
           maven("https://maven-central.storage-download.googleapis.com/maven2") // Google's copy of Maven Central, first
           mavenCentral()
           gradlePluginPortal()
       }
   }
   plugins { id("modemade.settings") }
   dependencyResolutionManagement {
       repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
       repositories {
           google()
           maven("https://maven-central.storage-download.googleapis.com/maven2")
           mavenCentral()
       }
   }
   ```

   `app/build.gradle.kts`, after the Android and Compose plugins: `id("modemade.app")`. It sets the SDK levels, one flavor per skin, debug builds that install side by side, unsigned shrunk releases, the language list and `checkSkinIsolation`. The app keeps its namespace, application ID, version and libraries.

2. In `gradle.properties`, list the skins: `modemade.skins=material,nothing`. List in `modemade.foundationOnlySkins` those whose build must not contain Material 3.
3. In `app/src/<skin>`, supply `SelectedSkin`, the license notices and the two drawings of the app icon, `ic_launcher_foreground` and `ic_launcher_monochrome`, and `ic_launcher_background` where the app's looks differ in that too. Everything else goes in `app/src/main`, without asking which skin is selected.
4. Name the language of `res/values` in `app/src/main/res/resources.properties`.
5. For startup profiles, add a `:baselineprofile` module with `id("modemade.profiles")`. Copy the one in Modemade Voice, the smallest.
6. Copy the Release check and Baseline profile workflows from Modemade Voice, and list the permissions a release asks for in `tools/permissions.txt`. The steps themselves are here, in `.github/actions`, and cover every skin in `modemade.skins`; `scripts/check_release.py` checks the built apps.

Logic without a look that another app already has, such as listening stats or finding a query's words in a text, is in `:common`. Add `implementation("com.gregmking.modemade:common")` to the app to use it. An app that follows feeds also adds `implementation("com.gregmking.modemade:web")`, which reads feed XML within limits, feed dates and OPML files, and brings OkHttp with it.

Build screens from the `App…` components. A media app's player opens in `AppPlayerSheet`. If something is missing that another app could use, add it here, in every skin, rather than in the app.

Home screen widgets are laid out by each app, once per skin, in `app/src/<skin>/res/layout`. Where two skins differ only in a few sizes or icons, one layout in `src/main` can take those from each skin's `res/values`, as Music's Jump back in does. Lay them out from the shapes, fonts and colors each skin supplies as resources, and let the shared code fill in the views by id: Android skips the ones a layout doesn't have. `WidgetLooks` reads a cover and its colors, and `WidgetPaint` colors the views, in light and dark at once.

Outside Compose (widgets, tiles, overlays, icons), use the colors each skin supplies as resources: `@color/modemade_widget_*` and `@color/modemade_page`. Nothing also has its other tokens there, such as `@color/modemade_now` and `@color/modemade_accent`; use those only in `app/src/nothing`, because Material doesn't have them. An icon keeps colors of its own.

## A skin

A skin differs from another in two ways beyond its colors and components:

- **Decisions** (`SkinDecisions`): small settings that change how a shared page is put together, such as where search sits or how many covers fit a row. Shared code asks what was decided. It never asks which skin it is, and has no skin's name in it.
- **Moments**: a few things a skin draws itself, such as the progress bar, a made-up cover or an empty page. They take plain values and callbacks, never playback or data.

Every decision and moment has a default, so a new skin works before it has any of its own.

1. Add a module `design-<skin>` that implements `UiSkin`. The compiler lists what is left to draw. Include it in `settings.gradle.kts`; apps find every `design-*` module by themselves.
2. Add its `res/values/modemade_colors.xml`, and `values-night`, with `modemade_page` and, in both, exactly the `modemade_widget_*` names the other skins have. `SkinColorsTest` compares Nothing's page and token colors with its theme; add the new skin's if it has them. Add the widget fonts too, `@font/modemade_widget_title`, `_text`, `_headline` and `_number`, and name the colors in `UiSkin.widgetColors`. The widget shapes (`@drawable/modemade_widget_card`, `_pill`, `_play` and so on) are for that skin's own layouts, so add the ones they need. A color only one skin's shapes use carries its name, as `modemade_material_widget_row` does.
3. Put it in the Showcase, as an entry of `ShowcaseSkin`, and in its tests, which run the same contracts against every skin. A test never asks which skin it has: where skins behave differently on purpose, the test class has a value that each skin's subclass sets.
4. In each app, add the name to `modemade.skins`, create `app/src/<skin>`, and add its license texts to `scripts/check_release.py`. The shared workflows here read the list of skins from `modemade.skins`. An app's own workflows and tools may still name each skin, in tasks, loops and uploads: add the new one everywhere, or take the tasks from `scripts/skin-tasks.sh`. Nothing fails when one is missed. Lay out the app's widgets there too, and add the `res/values` files the other skins have.

Use only fonts and artwork whose license allows it, and record them in `NOTICES.md`.

Podcasts keeps the Material 3 parts it came with for its Pixel build, in `app/src/material`. Its other skins share `app/src/plain`, made from the components here, and a new skin does too.

`checkSkinIsolation` also reads `app/src/main` and fails where it asks which skin it is in. [One UI on paper](one-ui-paper-test.md) walks a third skin through all of this. [Glyph Matrix](glyph-matrix.md) covers the lights on the back of some Nothing phones.
