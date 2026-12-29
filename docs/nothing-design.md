# Nothing-inspired design direction

Stage 3 implements a separate Foundation Compose skin, not re-themed Material components. The user selected modern Nothing OS 5, default monochrome/red with optional wallpaper accents, restrained dot motifs and full-color media art. Modemade is independent; these are inferred visual principles and original open-source implementation choices, not official Nothing tokens or a claim of exact OEM reproduction.

## Reference and translation

- [Nothing's OS 5 design evolution](https://nothing.community/d/61774) describes a restrained, modern design; [Settings](https://cdn.nothing.community/2026-08-25/1787655274-909675-imag3-1.png) illustrates quiet editorial heading hierarchy and contiguous monochrome groups; [Gallery](https://cdn.nothing.community/2026-08-25/1787655305-797573-image-4-1.png) illustrates inset floating capsule navigation and full-color images.
- [Geist](https://github.com/vercel/geist-font/tree/d07fbc10040381664adb11ca590ba9402ee1914c) is a legitimate public OFL type family. Geist Sans handles ordinary UI, Geist Serif the selective editorial display, Geist Mono numeric metadata. Dot decoration is sparse and does not replace legible text.
- Neutral light/dark page surfaces, white/charcoal grouped rows, subtle dividers, 8–12dp artwork corners, contrasting dark/light capsule buttons, a red active accent, one floating dock for the navigation and mini-player, lightly frosted over the page where an app lets its pages run behind it and solid in battery saver. No artwork-tinted chrome. Wallpaper colors are off by default; a contrast-invalid system accent falls back to the fixed red.
- Straight thin seek with distinct chapter ticks/range stripes, dominant circular play control and independent 48dp system-friendly touch targets. Preserve seek/session cancellation, one commit on release, previews, keyboard, accessibility, LTR playback chronology, and explicit optional gestures. Use semantic system haptics rather than custom vibration. Material's personalized palette and wave-when-playing remain unchanged.
- Music and Podcasts retain common fictional state and actions while independent Nothing compositions adapt their browsing, detail, player and supporting flows. Expanded layouts, fonts and controls should work without relying on Material widgets.

## Review

Inspect the actual Showcase APK, host render PNGs, both variants' behavior tests and contrast tests. Host previews are not evidence of physical TalkBack, dynamic wallpaper, OEM hardware, gesture arbitration, system animations, IME or device behavior; those require direct device testing. No app backend, network, audio or user media is part of this stage.

[Notices and provenance](../NOTICES.md) records exact redistributed fonts and vector attribution.
