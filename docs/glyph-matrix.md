# Glyph Matrix

Nothing builds of Music and Podcasts can show the sleep timer, or how long is left, on the lights on the back of Phone (3) and Phone (4a) Pro. **It is off until you switch it on, and it has not been tried on a phone.**

- `GlyphPicture` in design-nothing draws the pictures. It is ordinary code with tests and needs no kit.
- `glyph/java` holds `MatrixToy`, the Glyph Toy both players share. It reads the player's own session and nothing else.
- Each app's `src/glyph` has its toy, name, preview and the kit's permission, `com.nothing.ketchum.permission.ENABLE`.

These only go into a build that has Nothing's [Glyph Matrix Developer Kit](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit) in `app/libs`. The kit is closed source and comes with a license to accept: it may not be passed on, and commercial use needs Nothing's written permission. That is the owner's decision, so the kit is not in these repositories and Git ignores it.

To switch it on:

1. Read the [license](https://github.com/Nothing-Developer-Programme/GlyphMatrix-Developer-Kit/blob/main/LICENSE.md).
2. Put `glyph-matrix-sdk-2.0.aar` in the app's `app/libs`.
3. Build the Nothing app. On the phone, add the toy under Glyph Interface in Settings. Phone (4a) Pro only shows it as the always-on toy.

Before a release with it, check on both phones: the picture matches the player, the timer counts down with the screen off, and the lights go out when the toy is left.
