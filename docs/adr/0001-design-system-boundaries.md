# ADR 0001 — Shared design system and consumer boundaries

**Status:** accepted and implemented foundation scope: two independent renderers use the [component contracts](../component-contracts.md). Consumer repos own their integrations and pin shared UI revisions. Modemade Voice and Modemade Search joined Music and Podcasts after this decision.

## Context

Refrain 1.9.3 (`711d7d3b56832b8f6f97a116242ef65b163a1960`) and Earnest 1.4.4 (`912af6a6726570c2b9c0cd25814bc62f30ea5088`) use closely related Compose/Material 3 Expressive foundations but contain app-specific screens, playback and persistence. Modemade will start as three independent repositories, retaining proven behavior where appropriate. (The Refrain and Earnest repositories have since been deleted.)

## Decision

- Keep six modules in this repository: `:design-api`, `:design-material`, `:design-nothing`, `:design-oneui`, `:common` and `:showcase`. `:common` was added after the first apps, when Music and Podcasts turned out to keep the same calendar and search logic twice. It takes only plain logic that two or more apps already share: no Compose, no resources, no storage, networking or playback.
- Neutral API owns semantic colors, typography, dimensions, shapes, motion and interaction/component contracts. Use Compose types where appropriate, but not Material-specific types or either consumer's data models. Implementations depend on the API, never on one another; showcase may use all implementations.
- Prefer shared controls and semantic state/actions; app feature screens, ViewModels, repository/data/playback behavior and persistence stay in the consumer repos. If a screen genuinely needs different layout or composition for a given skin, scope the implementation to that screen; avoid UI-wide forks or feature/backend duplication.
- Material 3 Expressive is the Pixel-style implementation. Nothing-inspired is independently implemented with original, legally redistributable assets (not official Nothing OS components). Greg selected a modern Nothing OS 5-inspired design: restrained dot accents, licensed Geist typography, full-color artwork, monochrome/red by default with optional wallpaper-derived colors. Stage 3 evaluates the independent Foundation-only implementation, contrast and motion before expanding. Material honors dynamic colors by default; Nothing defaults off, as indicated by the skin's defaultDynamicColor. Each consumer may override/persist this choice. Artwork colors are separate from wallpaper preference. Same state and action must mean the same thing to a user across skins.
- Initial dependencies use pinned Git submodules and Gradle composite builds from the consumer repositories. The library module naming/group is `com.gregmking.modemade:design-api`, `com.gregmking.modemade:design-material`, `com.gregmking.modemade:design-nothing`, `com.gregmking.modemade:design-oneui`, `com.gregmking.modemade:common`. The showcase is an app, not a consumable library. A consumer may use explicit `includeBuild` dependency substitution if automatic coordinate matching is insufficient. App repos should pin exact Git commits; no mutable branch fetch during normal build. Document recursive clone/update and validate every consumer whenever its pin changes. Maven publication is out of scope until the API stabilizes.
- Consumer apps have `material` and `nothing` release flavors selected at build time. Both release flavors of a given app share the app's application ID and signing identity, allowing a style replacement with preserved private data when the version/signature permit; they cannot coexist. Debug flavors have distinct IDs and clear labels for side-by-side testing. Original app IDs remain separate. No runtime chooser is required in the foundation, but contracts should not prohibit one later.
- Reuse appropriate tested design helpers and behavior from the original MIT-licensed projects with provenance; avoid copying entire application modules or their credentials. Preserve privacy, accessibility, adaptive layout, dark/light, font scaling and internationalization as first-class design concerns.

## Consequences

The design API is a compatibility surface across four apps (Music, Podcasts, Voice and Search); evolve it intentionally with verification and pinned consumer upgrades. Each skin can be independently implemented while retaining consistent semantics, reducing duplication. This is not a blanket abstraction of every Compose primitive and is not a requirement that every screen have identical structure. New skins are future work contingent on validating the first two.

## References

- [Compose custom design systems](https://developer.android.com/develop/ui/compose/designsystems/custom)
- [Gradle composite builds](https://docs.gradle.org/current/userguide/composite_builds.html)
- [Android build variants](https://developer.android.com/build/build-variants)
