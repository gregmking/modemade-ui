# Pixel-first Material direction

The Pixel implementation is intended to feel at home alongside current first-party Google apps, not to reproduce a particular proprietary app or present itself as Google software. There is no canonical first-party local music/podcast app specification; the media-specific compositions here are informed design choices, with two separately reviewable fixture flows.

## Evidence and implementation

- [Material 3 Expressive and stable 1.5.0 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3): expressive type, shape morphs, spatial/effects motion, short navigation bar/wide rail, connected action/choice components, grouped lists, search and current APIs. The renderer uses these components where they fit; not every control needs a decorative effect. We stay on the existing stable dependencies instead of taking an alpha for convenience.
- Pixel-era first-party examples: [Recorder](https://play.google.com/store/apps/details?id=com.google.android.apps.recorder), [Clock](https://play.google.com/store/apps/details?id=com.google.android.deskclock), [Files by Google](https://play.google.com/store/apps/details?id=com.google.android.apps.nbu.files). Their visual hierarchy, native navigation, large state-dependent controls, intelligent use of surface/container shapes and restrained application of artwork are reference patterns, not copied assets. The music and podcast screens deliberately adapt those design principles.
- [Media3 Compose UI](https://developer.android.com/media/media3/ui/compose) and [Media3 release notes](https://developer.android.com/jetpack/androidx/releases/media3): the 1.11 mini-controller reinforces a coherent artwork/title/subtitle/transport/progress card; the neutral design library intentionally has no Media3/player dependency. Official playback examples often use a straight, gapped timeline. Greg chose the existing apps' wave-while-playing and straight-while-idle option for Modemade, with chronological physical LTR playback even in RTL. The wave also shows while the bar is dragged. Wave artwork is not a passive progress indicator masquerading as an interactive seek control: the tested pointer, disabled, focus, keyboard and accessibility contract remains separate from the drawing.
- [Android adaptive layouts](https://developer.android.com/develop/ui/compose/layouts/adaptive): short navigation in compact windows, wide rail in appropriate expanded space, then pane layouts based on real available width and height; avoid stretched controls or clipped targets. Consumer content owns scrolling and IME; system-safe navigation and accessory insets are handled once.
- [Predictive back guidance](https://developer.android.com/design/ui/mobile/guides/patterns/predictive-back) and [touch feedback](https://developer.android.com/develop/ui/views/haptics/haptic-feedback): named Material spatial/effects springs distinguish large surfaces, small controls, fades and color changes. Native click/gesture handling and permission-free LocalHapticFeedback are preferred to bypassing device settings with custom vibrations. Only distinct media actions/selection/threshold/scrub feedback are added. Real predictive back gesture and physical haptic behavior still need device testing.
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility): localized labels, correct selected/disabled/state semantics, meaningful action alternatives, natural font scaling/large-text layout, minimum interactive size and contrast-safe informational marks. A waveform stops when animation duration scale is zero; the track is straight when idle.

## One look for every app

`MaterialParts.kt`, `MaterialPage.kt`, `MaterialPoster.kt` and `MaterialWelcome.kt` hold what the apps' own Pixel screens are put together from. Use these before drawing anything new.

- **Lists:** rows are grouped, 2 dp apart, 16 dp corners outside and 4 dp inside. The heading over a group is small and in the main color. Whatever belongs to the row is in it: a picture, an icon, a switch with a tick.
- **Page names:** a tab's name stands beside its buttons (`MaterialTabHead`). A page's name is large under the bar and moves into it as the page scrolls. Back and More are plain icons.
- **One album, artist or show:** the cover beside the name, then two joined buttons (`MaterialCoverHead`). The page takes one set of colors from the cover.
- **Player:** a framed cover on one quiet color, the name in as many lines as it needs, the wave, three joined buttons and a floating toolbar (`MaterialPlayer`).
- **Sheets** have a handle, one title and what's in them (`MaterialSheet`). **Search** is a field in a bar, with Settings beside it and not in it.
- **Welcome and setup:** a picture, a short name, a sentence or two, and the button at the bottom. Setup shows its progress in the bar.
- **Loading:** a wait of unknown length has Material's changing shape in a tinted circle, in the middle of the page. One that can be measured closes a wavy ring around a sign of what is on its way (`AppLoadingPage`). In a row or button it is a small wavy ring in place of the icon. Never words alone.
- **Asking over another app:** one surface. The box a question is typed in stretches into the sheet its answer comes in, and a pull drops the sheet. Opening rises into a click, sending is one click, the first words of an answer one soft tick, and nothing is felt while the rest arrives.
- **Recap** is a set of posters in flat colors to the edges of the screen, the same by day and by night (`Poster`). The status bar's icons follow the page.
- **Icons:** one or two thick, simple shapes on white, with a gradient that runs along the shape. No outlines, see-through parts or small signs inside other shapes.

Where Google's own apps differ from each other, follow current Material 3 Expressive guidance or an app that was redesigned for it, not the older app.

A setting only this look needs goes in `SkinDecisions` with a default that leaves other skins as they are (`titleInBar`, `recapFillsScreen`).

## The wave and the shapes

- One wave runs through the skin: the progress bar and the level meter. On a progress bar and in the widget it is even all the way along, with Material 3 Expressive's own height and length (3 dp and 40 dp), and lies flat when paused. It never follows how loud a song was: that made it jagged. Only the level meter moves with a sound, the one being recorded.
- Play is round at rest and squares up while sound plays. The pressed button takes room from its neighbours, which give way.
- Widgets take their colors from the cover, or from the wallpaper without one. The smallest are a single shape: a flower for a song, a soft square for an episode, a cookie for a button. Play is the widest button and squares up while sound plays.
- Pages grow from what was tapped and the old one steps back. Haptics rise into a click.
- Made-up covers, people's pictures and empty pages use the same family of soft shapes. A cover is three tones of one color, one shape over another.
- A setting's icon sits on a round, tinted ground. The hue says what the setting is about and stays the same whatever the wallpaper: the accent for how the app looks, warm for sound, green for what the app reads, blue for files and what is kept on the phone, neutral for the app itself.

## Reuse and boundaries

Exact source references are [Refrain 1.9.3 / 711d7d3](https://github.com/gregmking/Refrain/tree/711d7d3b56832b8f6f97a116242ef65b163a1960) and [Earnest 1.4.4 / 912af6a](https://github.com/gregmking/Earnest/tree/912af6a6726570c2b9c0cd25814bc62f30ea5088). Particularly useful source paths: `core/design/{Theme,Type,Surfaces,AlbumTheme,AlbumColors,ArtColor}.kt` (Earnest CoverTheme/CoverColors), `core/motion/Motion.kt`, `core/ui/{MediaRow,MagneticSwipeRow,SegmentedList,PlayShuffleButtons}.kt`, `feature/player/{MiniPlayer,NowPlayingControls,NowPlayingScreen,WavySeekBar,PlayPauseIcon}.kt`, and both `navigation/AppShell.kt` and search/library/show screens. Reuse tested visual techniques and MIT code with attribution. Do not copy domain-bound ViewModels, playback, app IDs, databases, credentials, or proprietary branding into shared UI.

The neutral API is deliberately pragmatic. Apps may compose bespoke skin-specific screen layouts around neutral state/actions where a shared component would flatten a design. Material alone depends on Material3, its adaptive APIs, MaterialKolor HCT content colors and Rounded Symbols. Artwork seed extraction may use MaterialArtPalette on an already-loaded bitmap (caller owns loading/threading); fixture colors are static from source artwork. Nested artwork themes preserve remembered content as the seed loads/changes or the preference toggles, independently of wallpaper coloring and light/dark mode. The fixture host exposes wallpaper dynamic colors by default; fixed palettes are used only by deterministic review captures or when the user disables dynamic color.

The Music fixture uses the invented album/artist/track dataset and original geometric art from [Refrain's tools/make_showcase.py](https://github.com/gregmking/Refrain/blob/711d7d3b56832b8f6f97a116242ef65b163a1960/tools/make_showcase.py); adapt the visual formulas only, never generate or fetch audio. Podcast data uses fictional shows, episodes and geometric covers/chapters, informed by Earnest layouts and synthetic test fixtures (not real podcast cover art). The fixtures simulate listening state and settings; they do not play audio, access the media library, fetch feeds, or implement full app backends. The component catalog is a separate fixture at the host, not a fake Media app navigation tab.

Nothing is a separate skin, implemented in `:design-nothing` and described in [Nothing-inspired design direction](nothing-design.md). It is modern Nothing OS 5-inspired (licensed Geist, restrained dot accents, full-color artwork, monochrome/red default and optional wallpaper-derived color). The same neutral state/actions need not have identical screen composition or visuals across the skins.

## Verification limits

The actual host-rendered compact/expanded, light/dark and enlarged text previews are compared with approved images in CI; they are not a claim of exact Pixel OS rendering. Compare the original pinned apps' screenshots as cropped references; do not use them as current goldens. Physical tests still needed: Pixel and Nothing device visual parity, TalkBack with live playback progress, large text/display settings, real cutouts/IME, fold/hinge/adaptive navigation and predictive back/haptics. The v0.1.0 releases do not settle these: before them, Music and Podcasts were looked through on a Nothing phone in light and dark, and no check on a Pixel phone is recorded.
