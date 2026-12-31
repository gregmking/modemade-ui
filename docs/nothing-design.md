# Nothing-inspired design direction

`:design-nothing` is a separate Foundation Compose skin, not re-themed Material components. The user selected modern Nothing OS 5, default monochrome/red with optional wallpaper accents, restrained dot motifs and full-color media art. Modemade is independent; these are inferred visual principles and original open-source implementation choices, not official Nothing tokens or a claim of exact OEM reproduction.

## Reference and translation

- [Nothing's OS 5 design evolution](https://nothing.community/d/61774) describes a restrained, modern design; [Settings](https://cdn.nothing.community/2026-08-25/1787655274-909675-imag3-1.png) illustrates quiet editorial heading hierarchy and contiguous monochrome groups; [Gallery](https://cdn.nothing.community/2026-08-25/1787655305-797573-image-4-1.png) illustrates inset floating capsule navigation and full-color images.
- [Geist](https://github.com/vercel/geist-font/tree/d07fbc10040381664adb11ca590ba9402ee1914c) is a legitimate public OFL type family. Geist Sans handles ordinary UI, Geist Serif the selective editorial display, Geist Mono numeric metadata. Dot decoration is sparse and does not replace legible text.
- Neutral light/dark page surfaces, rows grouped in cards (16dp outside corners, 4dp inside, a 1dp gap between rows) on a page 12dp from the edge, a modest serif title, small grey section labels with no line, covers with 8dp corners (16dp when large), contrasting dark/light capsule buttons, and separate pieces of glass for the tabs, search and mini player. They are lightly frosted where an app lets its pages run behind them and solid in battery saver. No artwork-tinted chrome. Wallpaper colors are off by default; a contrast-invalid system accent falls back to ink. Red means one thing: now. It marks where the sound is, which row is playing and the letter being held. Looking back, it marks the busiest day or hour instead, once per chart. It never decorates and never shows what is chosen. Errors keep their red.
- One dot display per page. The player shows its time in large dots, over a strip of dots. What has been heard of a song stands as tall as it was loud; an episode with chapters stays one dot high, with two where a chapter starts. A chart is columns of six dots. A Recap opens on the year, a dot a day (`NothingYearDots`), and each page ends in one figure in dots (`NothingFigure`), the same in every app. An empty page is a field of dots with a record, a microphone or a list lit in it. Everything moves in a straight line for 180 ms and stops dead. A play control that is always the same circle and independent 48dp system-friendly touch targets. Preserve seek/session cancellation, one commit on release, previews, keyboard, accessibility, LTR playback chronology, and explicit optional gestures. Haptics are single clicks, or two quick ones, built from semantic system effects. Material's personalized palette and wave-when-playing remain unchanged.
- What's current, chosen or matched is told by ink, a fill or a red mark, never by weight: bold letters are wider, so a line could wrap when its turn comes. In search results the words that match are in full ink and the rest of the title is quieter.
- Asking over another app keeps the field at the bottom of the screen and puts what there is to read in a panel over it. The panel is solid: one window can't frost the app behind only a part of itself. Words are there or they aren't; sources are numbers. An answer starting, or a problem, is two quick clicks.
- In the Showcase, Music and Podcasts retain common fictional state and actions while independent Nothing compositions adapt their browsing, detail, player and supporting flows. Expanded layouts, fonts and controls should work without relying on Material widgets.

## Widgets

Solid cards, light in the light theme and dark in the dark one, as Nothing's own are; a widget can't frost what is behind it. A cover is a record with a ring of dots for how far along it is, and red on it marks only now. The largest figure is in dots (`modemade_dots.ttf`, drawn by `scripts/make_dots_font.py`). Titles are in the serif where there is room for it. The one other red is a microphone that is on, which makes the whole button red.

## Loading

Everything that loads is drawn in dots: a record for music, a microphone for shows. A band of light crosses it while there is no telling how long; what can be measured lights it dot by dot. In a row or button three dots go round a square of nine, and a download is a line of dots. Never red, which is kept for the place in time. This is our reading of the look: Nothing publishes no guidance on loading.

## Review

Inspect the actual Showcase APK, host render PNGs, both variants' behavior tests and contrast tests. Host previews are not evidence of physical TalkBack, dynamic wallpaper, OEM hardware, gesture arbitration, system animations, IME or device behavior; those require direct device testing. The Showcase has no app backend, network, audio or user media.

[Notices and provenance](../NOTICES.md) records exact redistributed fonts and vector attribution.
