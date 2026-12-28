# Initial groundwork and review gates

Baseline reference: [Refrain v1.9.3](https://github.com/gregmking/Refrain/tree/v1.9.3) and [Earnest v1.4.4](https://github.com/gregmking/Earnest/tree/v1.4.4). Those apps remain independent and operational.

- [x] 1. Repository scaffolds, core Gradle/Android configuration, CI and technical decisions.
- [ ] 2. Narrow semantic design contracts and Material 3 Expressive implementation. The contract/Material prototype and actual fixture Showcase are implemented on the Stage 2 branch; review scope and rendered evidence before merging/expanding.
- [ ] 3. Nothing-inspired implementation and interactive showcase. Review visual identity, typography/asset licensing, original control designs and contrast with Greg before broadening component coverage.
- [ ] 4. Music vertical slice, both styles: library scan/browse and Now Playing, selection, play/pause, seek and queue.
- [ ] 5. Podcasts vertical slice, both styles: feed/episode browse and Now Playing using fixture data and real playback.
- [ ] 6. Cross-app integration and verification: both style APKs each, showcase, accessible and adaptive layouts, background playback, persistence and release-style replacement. Independent PR review and physical-device limitations reported.

This document records the initial proposed work, not a list of existing features. The consumer repositories own their feature-parity checklists. Full parity (lyrics, backups, histories, downloads/transcripts, widgets, Auto, Cast, etc.), additional skins, production signing, public APK releases and package publication are deferred pending the foundation review.

Verification targets when designs are available: deterministic screenshot/preview comparisons in light/dark and normal/large font scales; phone/expanded windows; accessibility semantics and 48dp touch targets; contrast; RTL/pseudolocales; functional state/action tests; unsigned CI builds. Real hardware testing, in particular Nothing and Pixel devices, remains separate from headless CI.
