# Modemade UI Stage 2 contract

The public API is Compose-native, not a generic abstraction over every Compose primitive. It has no Material types, navigation stack, domain IDs, media/persistence/networking dependencies, artwork loader or localized application strings. Apps own immutable presentation state, data, labels and callbacks and can build bespoke layouts using neutral Compose or skin-specific renderers. The API's module and package are `design-api` / `com.gregmking.modemade.design.api`.

## Theme and boundaries

Use `ModemadeTheme(skin, mode, dynamicColor) { ... }`. `UiSkin.Theme` provides the skin-specific environment and typed semantic `UiTokens`; facade calls and token reads fail fast outside that provider. `Modemade.tokens` exposes semantic colors, typography, shapes, spacing and motion durations. Material's actual components use MaterialExpressiveTheme and its expressive springs. UI typography preserves the original Google Sans Flex weights and tighter semibold headings. The theme mode is explicit; wallpaper color is a separate preference, not a requirement for every skin or a per-album artwork color. Stage 2 Material supports dynamic colors and a deterministic fixed Material palette; Stage 3 Nothing defaults to monochrome/red with optional wallpaper-derived colors, as approved.

| Facade | Contract |
| --- | --- |
| AppScaffold | Title, semantic destinations (caller-localized label and decorative icon slot), selected index/action, optional top actions and bottom accessory. Navigation placement Auto/Bottom/Rail, or empty destinations. No routing. The Material implementation consumes safe system and chrome insets; the content is inside these bounds and owns scrolling/IME handling. A full-screen app-owned overlay may omit the scaffold. |
| AppSurface / AppText | Semantic surface and text roles, normal Compose modifiers and font scaling. Content tone follows the containing skin surface; no fixed forced font sizes. |
| AppButton / AppToggle | Label, enabled and selected/checked state, caller actions. |
| AppListRow / AppMediaTile | Independent artwork/leading/trailing slots; optional row click/long click, localized state description (e.g. playing), optional selection distinct from playback state. Do not imply that every row is selectable or clickable. Trailing actions remain separate. Skin owns rendering rather than loading media. |
| AppDialog / AppStatus | Caller-supplied strings and actions; empty/loading/error are explicit kinds. |
| AppSlider | Continuous normalized 0..1 setting; app owns value. Invalid nonfinite values disable it. |
| AppSeekBar | Position provider and localized label/formatter for displayed position; null/nonfinite disables seeking. Optional normalized marks/highlights (no domain meaning). Shared `rememberSeekInteraction` allows skin-specific drawing and provides one commit on successful tap, drag release, keyboard or accessibility change. Drag state is local preview; optional onPreviewChange emits the live touch fraction and null on finish/cancel for external elapsed text and sheet stabilization. Provide stable interactionKey for current media identity; changes cancel old sessions before any new item can be sought. Parent vertical scroll/cancellation or disposal clears it without committing. Focus is explicit and Material draws a visible focus ring. Material highlights use narrow contrast-distinct stripes over the underlying track, mark ticks extend outside it, and mark dots choose a foreground with measurable contrast; neither meaning depends solely on hue. Keep timeline chronology LTR in RTL; navigation can mirror. Target at least 48dp height. The app maps normalized values to media time and owns player state. |
| AppSegmented | A list of labels and selected index/action; no filter domain logic. |
| AppMiniPlayer / AppTransport | Artwork, title/subtitle, play/pause state and caller-localized action labels; open and transport actions independent. Optional leading/trailing actions default to previous/next glyphs, custom icon slot supports podcast skip/chapter/speed controls. Apps own the meaning, enabled state, and actual media. |

Preserve interaction semantics (selected, disabled, role, progress semantics, distinct action targets). Expose necessary behavior but do not force the same layout between skins. Keep tap target >=48dp; avoid unnecessarily repeated semantics or animated decorative motion.

## Verification and evaluation

```sh
./gradlew lintRelease testDebugUnitTest assembleRelease :showcase:bundleRelease :showcase:assembleDebug --console=plain
./gradlew :showcase:installDebug
```

The showcase uses no app data or network. Its Library, Player and Components views share fictional fixture state and original full-color geometric artwork. Track changes, play/pause, seeks, selection, dialog/reset and status states are simulated, not real media playback. The default fixed palette makes the example reproducible; Components can switch System/Light/Dark and enable wallpaper colors. For physical review install the debug APK from the PR's CI artifact.

JVM and host Compose tests cover normalization, canceled/committed seek interactions, RTL timeline, disabled/selected states, minimum control size, independent list/trailing actions and a showcase navigation flow. The accessory is inset horizontally for safe-drawing/cutouts; its bottom inset is handled once by the navigation bar or by the accessory when there is no bottom navigation. CI retains actual host-rendered screenshots of representative screens and a debug APK; these host images are not a golden-baseline comparison or physical device proof. Before app integration, test real devices, larger font settings, RTL, narrow/expanded windows and TalkBack/contrast. The Nothing implementation is empty; do not treat the Material showcase as a preview of it.
