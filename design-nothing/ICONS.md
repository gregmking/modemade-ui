# Nothing-inspired icon provenance

This module adapts the public [Lucide Icons](https://github.com/lucide-icons/lucide) set, not any Nothing OS/OEM icon asset. Source is pinned to official upstream commit [`d12716834ef2abe45c351e72f023ab69b6738fe2`](https://github.com/lucide-icons/lucide/tree/d12716834ef2abe45c351e72f023ab69b6738fe2); each source file's Git blob ID is below.

Upstream's [exact LICENSE](https://github.com/lucide-icons/lucide/blob/d12716834ef2abe45c351e72f023ab69b6738fe2/LICENSE) (blob `718bb3f0e44153809972abed31839375804bf652`) contains **ISC © 2026 Lucide Icons and Contributors** and the **MIT License © 2013–present Cole Bemis** for its Feather-derived subset. We redistribute the complete, byte-identical combined text in [`licenses/Lucide-ISC-MIT.txt`](../licenses/Lucide-ISC-MIT.txt) and `design-nothing/src/main/res/raw/license_lucide_isc_mit.txt`. Consumers distributing these icons must keep that notice; the module's release packaging must retain the raw resource and expose it in open-source notices. This is separate from Modemade's own MIT code license.

## Adaptations

- Converted official 24×24 SVG geometry into Android VectorDrawable paths, preserving paths and converting circles, rounded rectangles, polylines and lines to equivalent path commands. No external SVG, fonts, transforms or Material symbol dependency is required.
- Changed stroke width from the upstream 2 to **1.65** viewport units for a quieter outline; rounded stroke caps/joins are retained. Vectors render in white with transparent fill and are tinted by the active skin/content color.
- Like and Bookmark have filled-state variants using the same upstream outline geometry with opaque fill. The seven selected destination pairs intentionally share geometry; the independent navigation renderer supplies selected shape and foreground/background state.
- Back and ChevronRight alone use Android's RTL auto-mirroring. Transport direction, seek, skip and all other icon geometry remain unchanged in RTL.

| Neutral symbol(s) | Source SVG | Exact upstream blob | Vector resource |
| --- | --- | --- | --- |
| Albums, AlbumsSelected | `icons/disc-3.svg` | `538f576a09d93add59139b52db1d57b327baab90` | `modemade_n_disc_3` |
| Artists, ArtistsSelected | `icons/user-round.svg` | `5f27e339cd3b279270e94700634dd9ba91df8974` | `modemade_n_user_round` |
| Songs, SongsSelected | `icons/audio-waveform.svg` | `6302ea8d9c39cce003ae33818568e1c2b0a1dbf3` | `modemade_n_audio_waveform` |
| Playlists, PlaylistsSelected | `icons/list-music.svg` | `658341c3c5d92a407aaa969599e16d64135d1994` | `modemade_n_list_music` |
| Podcast, Mic | `icons/mic.svg` | `2a1698d75fb786209ce79b44dd050b9e1e33f62a` | `modemade_n_mic` |
| New, NewSelected | `icons/inbox.svg` | `5a6f58b6c8767bafacadf4d9a446b29fb82fbef7` | `modemade_n_inbox` |
| History, HistorySelected | `icons/clock.svg` | `b6ae2834e60fc09547007a89067994e8b5ea55b5` | `modemade_n_clock` |
| Search | `icons/search.svg` | `03e442a5440cff92c219fe3a3c1f2b0788d30701` | `modemade_n_search` |
| Settings | `icons/settings.svg` | `4c6263af909841a3911f41a385021778eacba736` | `modemade_n_settings` |
| Palette | `icons/palette.svg` | `25fb773a61740a8605325a8be1b9b72813d937a2` | `modemade_n_palette` |
| Back | `icons/arrow-left.svg` | `b40bff851c85eff44f678eb7984fc6070d7ea721` | `modemade_n_arrow_left` |
| ChevronRight | `icons/chevron-right.svg` | `db62a0c20181edd6173722b2a483e0b85e30f240` | `modemade_n_chevron_right` |
| More | `icons/ellipsis-vertical.svg` | `1de61600dd58dae78ff16549ce7ab62b54afba5c` | `modemade_n_ellipsis_vertical` |
| Grid | `icons/layout-grid.svg` | `f8eca3a721201b652dbbc3b76c15e92fd271c9f9` | `modemade_n_layout_grid` |
| List | `icons/list.svg` | `0d88fb189cde6db143ee290aa12c255d7344f13c` | `modemade_n_list` |
| Play | `icons/play.svg` | `199743ed2e546fdcef48f9ebbe4030e8f75c59c1` | `modemade_n_play` |
| Pause | `icons/pause.svg` | `ea5762fdbcccbf1f73bb2b46178bb1bafd1e373f` | `modemade_n_pause` |
| Shuffle | `icons/shuffle.svg` | `0abb32419f56fbc4f55e8b67470132413b86721a` | `modemade_n_shuffle` |
| Previous | `icons/skip-back.svg` | `bf6b2cc9fdc208a4031f495bfe5e0f998ed26439` | `modemade_n_skip_back` |
| Next | `icons/skip-forward.svg` | `2d6ba0494671b7e64f88038b9809c8a63aea5029` | `modemade_n_skip_forward` |
| Like | `icons/heart.svg` | `9e0ba0601acd8d872c1e31ab21bab3bee8f96feb` | `modemade_n_heart` |
| LikeFilled | `icons/heart.svg` | `9e0ba0601acd8d872c1e31ab21bab3bee8f96feb` | `modemade_n_heart_filled` |
| Repeat | `icons/repeat.svg` | `b8dccd713923a2d2f254b303458df2bb2cd60af9` | `modemade_n_repeat` |
| RepeatOne | `icons/repeat-1.svg` | `4b7fa561fce697ef12725f06d7decf65c43ea931` | `modemade_n_repeat_1` |
| Queue | `icons/list-ordered.svg` | `0a45e2f670dd3e8774189f504dc1fbbd5adcd1d4` | `modemade_n_list_ordered` |
| Output | `icons/speaker.svg` | `387baab0e8c35241e374df71caf42742e3366a28` | `modemade_n_speaker` |
| Timer | `icons/moon-star.svg` | `1e37e033fb841e9d5decf996df5ceb4f8731cd68` | `modemade_n_moon_star` |
| Down | `icons/chevron-down.svg` | `e70d30b88399a721cd5d20d0d26756608cf8c42b` | `modemade_n_chevron_down` |
| Lyrics | `icons/text-quote.svg` | `7a94f0c970f3ed526d3cb9a111b20b6b28c0442a` | `modemade_n_text_quote` |
| Download | `icons/download.svg` | `5c75527bde1fe8259efb72c5b590bedfae28c05e` | `modemade_n_download` |
| Downloaded | `icons/circle-check.svg` | `14e45c58c9ece47f2204e89d19d8463f485325a0` | `modemade_n_circle_check` |
| Bookmark | `icons/bookmark.svg` | `f0112a912801351a525cbceacf60eb774b42fd74` | `modemade_n_bookmark` |
| BookmarkFilled | `icons/bookmark.svg` | `f0112a912801351a525cbceacf60eb774b42fd74` | `modemade_n_bookmark_filled` |
| Chapters | `icons/list-tree.svg` | `c5d33efc2452bb1cd1d91f3f15215ab6e7ddaa09` | `modemade_n_list_tree` |
| Info | `icons/info.svg` | `2a46eac2b55a1ead226035d1efa8721f6f08bd17` | `modemade_n_info` |
| Check | `icons/check.svg` | `5abe1527434e7b251bde0661f99af96178976d8c` | `modemade_n_check` |
| Close | `icons/x.svg` | `e31794349d3eecea1b3ae8e974b68bb8f4becda7` | `modemade_n_x` |
| SkipBack | `icons/rotate-ccw.svg` | `eb0fe3491a9aec6af3b5fabac23d24493bde720f` | `modemade_n_rotate_ccw` |
| SkipForward | `icons/rotate-cw.svg` | `6795f15767d8ae1b56f669aa7a3fe2e99adae6f1` | `modemade_n_rotate_cw` |
| Volume | `icons/volume-2.svg` | `519e6cbd4d2693a38f7db0e396354cc07b9f4e26` | `modemade_n_volume_2` |
| Sort | `icons/arrow-down-wide-narrow.svg` | `4b9401b5472f7b38c4d9c20d8c8077849d4be8dd` | `modemade_n_arrow_down_wide_narrow` |
| Add | `icons/plus.svg` | `41f92bb93eb6626368d71c9884127bbcf7d3ccdf` | `modemade_n_plus` |
| Headphones | `icons/headphones.svg` | `4cee5b50ab8d19e0136b97646db9b017c55775d7` | `modemade_n_headphones` |
| Folder | `icons/folder.svg` | `ef69b345f200f1542ad9a2dfca7d41d036910f4b` | `modemade_n_folder` |
| Video | `icons/video.svg` | `c198f49510f9d0c5af8c5533c32bab607d81abba` | `modemade_n_video` |
| Cast | `icons/cast.svg` | `6ebddbe006a12db9c6321ee69b09499556881139` | `modemade_n_cast` |
| PlaylistsAdd | `icons/list-plus.svg` | `96fae02cc713f1ac111ca9454bf27859546d654c` | `modemade_n_list_plus` |
| Equalizer | `icons/audio-lines.svg` | `bb80d6e56f9bcf32695ee6eca79a870b8fea5e0c` | `modemade_n_audio_lines` |
| Send | `icons/arrow-up.svg` | `50a81cb370d77bccdab4e91c1aeff36b763cdfbf` | `modemade_n_arrow_up` |

## Added since

From the npm package `lucide-static` 1.96.0, under the same license, with the same adaptations. The blob is of the file in that package.

| Neutral symbol | Source SVG | Blob | Vector resource |
| --- | --- | --- | --- |
| Link | `icons/link.svg` | `5f20fc58449641e40175362b518a7b5ca2cfe76b` | `modemade_n_link` |
| Photo | `icons/image.svg` | `0bb833bef7d24153d2df7dc501b0c15f04238945` | `modemade_n_image` |
| File | `icons/file-text.svg` | `d08e6c3a1bc9c1d1b985171f11837e005caf372c` | `modemade_n_file_text` |
| Screen | `icons/smartphone.svg` | `4da740560c60d96264e6104f15ead00dd8c7b028` | `modemade_n_smartphone` |

From `lucide-static` 1.98.0, in the same way:

| Neutral symbol | Source SVG | Blob | Vector resource |
| --- | --- | --- | --- |
| Sites | `icons/globe.svg` | `71d27e2c049114f21fa034ce9d638a7bd052d6d8` | `modemade_n_globe` |
| Archive | `icons/archive.svg` | `7aa978445e75a8d68a7b9e7c621cee311c6ad9ca` | `modemade_n_archive` |
| MarkAllRead | `icons/check-check.svg` | `5bdee74e034e4002b83b14f5957911570d46b5a5` | `modemade_n_check_check` |
| TextSettings | `icons/case-sensitive.svg` | `b5b5fd37e0581f46cfd73b12e38c404eea63bc0b` | `modemade_n_case_sensitive` |
| Notify | `icons/bell.svg` | `0d349e2412a1df959bb4072eceb9ee8c16b64800` | `modemade_n_bell` |

## Original drawings

These are simple Modemade shapes in the same 24×24 grid and 1.65 stroke, not taken from Lucide: Remove (`modemade_n_minus`), Muted (`modemade_n_muted`), Share (`modemade_n_share`), Delete (`modemade_n_delete`), OpenLink (`modemade_n_open_link`), QueueRemove (`modemade_n_list_remove`), DragHandle (`modemade_n_drag`), Refresh (`modemade_n_refresh`), Fullscreen (`modemade_n_fullscreen`), FullscreenExit (`modemade_n_fullscreen_exit`). Muted and QueueRemove reuse the outlines of the Lucide `volume-2` and `list-plus` files above, so the Lucide notice covers those two.

Static validation: at the time of the Lucide import, 54 neutral symbols mapped to 47 vectors. All vector XMLs parsed successfully; every one of the 131 paths parsed as non-empty SVG geometry within 24×24 viewport including stroke bounds. Android compilation/rendering and contrast checks are part of the integrated showcase, not claimed from this static validation alone.
