# Initial groundwork and review gates

Baseline reference: [Refrain v1.9.3](https://github.com/gregmking/Refrain/tree/v1.9.3) and [Earnest v1.4.4](https://github.com/gregmking/Earnest/tree/v1.4.4). Those apps remain independent and operational.

- [x] 1. Repository scaffolds, core Gradle/Android configuration, CI and technical decisions.
- [x] 2. Narrow semantic design contracts and Material 3 Expressive implementation; reviewed interactive fixtures and host-rendered Pixel screens merged.
- [x] 3. Nothing-inspired Foundation implementation and interactive showcase; reviewed visuals and merged both skins. CI builds the debug showcase, verifies licensing, runs unit/interaction tests, and captures 38 fixture screens and compares them with approved images. The Release check workflow builds the unsigned release showcase, only for a release.
- [x] 4. Music vertical slice, both styles: library scan/browse and Now Playing, selection, play/pause, seek and queue. Released in [Music v0.1.0](https://github.com/gregmking/modemade-music/releases/tag/v0.1.0). An emulator test in its CI plays, pauses and seeks a local file in both styles.
- [x] 5. Podcasts vertical slice, both styles: feed/episode browse and Now Playing using fixture data and real playback. Released in [Podcasts v0.1.0](https://github.com/gregmking/modemade-podcasts/releases/tag/v0.1.0). Its unit tests run the real playback service with episodes that never load. The emulator run that records its startup profiles starts an episode from a public feed and opens Now Playing in both styles, but does not check that it plays. Listening on a phone is still an open check there.
- [ ] 6. Cross-app integration and verification: both style APKs each, showcase, accessible and adaptive layouts, background playback, persistence and release-style replacement. Independent PR review and physical-device limitations reported.
  - Done: v0.1.0 of Music, Podcasts and Voice each has a signed APK per style, with one application ID and signing certificate per app. All three pinned the same commit of this repository.
  - Open: the physical-device checks, among them TalkBack, background playback and replacing one style with the other. No pass is recorded for any of them, nor any check of the Pixel style on a Pixel phone.

Voice and Search were not part of these gates. They joined later as the third and fourth apps, in both styles.

This document records foundation gates, not a list of delivered app features. The showcase uses synthetic local state, not production playback or storage. The consumer repositories own their feature-parity checklists. Full parity (lyrics, backups, histories, downloads/transcripts, widgets, Auto, Cast, etc.), production signing and public APK releases are the consumer repositories' responsibility; their first signed APKs are v0.1.0. Additional skins and package publication remain separate decisions.

Verification targets: deterministic screenshot/preview comparisons in light/dark and normal/large font scales; phone/expanded windows; accessibility semantics and 48dp touch targets; contrast; RTL/pseudolocales; functional state/action tests; debug builds in CI and unsigned release builds in the Release check. Real hardware testing, in particular Nothing and Pixel devices, remains separate from headless CI.
