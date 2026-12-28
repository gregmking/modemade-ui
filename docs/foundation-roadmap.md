# Initial groundwork and review gates

Baseline reference: [Refrain v1.9.3](https://github.com/gregmking/Refrain/tree/v1.9.3) and [Earnest v1.4.4](https://github.com/gregmking/Earnest/tree/v1.4.4). Those apps remain independent and operational.

- [x] 1. Repository scaffolds, core Gradle/Android configuration, CI and technical decisions.
- [x] 2. Narrow semantic design contracts and Material 3 Expressive implementation; reviewed interactive fixtures and host-rendered Pixel screens merged.
- [x] 3. Nothing-inspired Foundation implementation and interactive showcase; reviewed visuals and merged both skins. CI builds the debug and unsigned release showcase, verifies licensing, runs unit/interaction tests and captures 34 fixture screens.
- [ ] 4. Music vertical slice, both styles: library scan/browse and Now Playing, selection, play/pause, seek and queue.
- [ ] 5. Podcasts vertical slice, both styles: feed/episode browse and Now Playing using fixture data and real playback.
- [ ] 6. Cross-app integration and verification: both style APKs each, showcase, accessible and adaptive layouts, background playback, persistence and release-style replacement. Independent PR review and physical-device limitations reported.

This document records foundation gates, not a list of delivered app features. The showcase uses synthetic local state, not production playback or storage. The consumer repositories own their feature-parity checklists. Full parity (lyrics, backups, histories, downloads/transcripts, widgets, Auto, Cast, etc.), additional skins, production signing, public APK releases and package publication remain consumer-repository responsibilities or separate release decisions.

Verification targets when designs are available: deterministic screenshot/preview comparisons in light/dark and normal/large font scales; phone/expanded windows; accessibility semantics and 48dp touch targets; contrast; RTL/pseudolocales; functional state/action tests; unsigned CI builds. Real hardware testing, in particular Nothing and Pixel devices, remains separate from headless CI.
