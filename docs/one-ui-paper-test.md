# One UI on paper

Would a third skin fit without new branches in shared code? This walks a possible `oneui` skin through every decision and the main moments. Nothing here is built, and Samsung's current guidance should be read again, with screenshots from a phone, before it is.

## Decisions

| Decision | One UI's answer | Fits? |
| --- | --- | --- |
| `search` | `Header`: an icon at the top right, by the title | Yes, the default |
| `libraryHeader` | `Buttons` | Yes, the default |
| `coverGrid` | Three columns, 12 dp gaps, 24 dp edges | Yes, plain values |
| `recentStrip` | On | Yes |
| `searchGallery` | On, in rounded groups | Yes |
| `coverColors` | On, as a blurred backdrop in the player rather than a full palette | Yes: `ArtworkTheme` decides how much color a page takes |
| `paddedNumbers`, `lineTimes` | Off | Yes |
| `fullBleedCover` | Off: a large rounded cover with room around it | Yes |
| `aboutCard` | On | Yes, the default |
| `titleInBar` | On: the title is small in the bar once scrolled | Yes |
| `recapFillsScreen` | Off to begin with | Yes, the default |

## Moments

| Moment | One UI's version | Fits? |
| --- | --- | --- |
| Page title | Large and low on the screen, so that lists start within reach, and small once scrolled | Yes, in `Scaffold`: it already owns the title and hears the scroll |
| Progress bar | A plain thick line that swells while it is dragged | Yes, `SeekBar` |
| Choice of tabs | Text tabs in a floating pill | Yes, `Scaffold` |
| Rows | White groups with 26 dp corners on gray, and thin lines between | Yes, `ListGroup` and `RowStack` |
| Level meter, empty page, made-up cover, launch | The defaults to begin with | Yes |
| Setting icons, the app's card, theme pictures, charts | The defaults to begin with; Samsung tints its setting icons, so `SettingTone` maps to its own hues | Yes |
| Haptics | Its own set behind the same `UiHaptic` names | Yes |

## What each app adds

`app/src/oneui` with `SelectedSkin`, the notices, icon, launch mark and words, and the `Platform` functions the app asks for. Music's and Podcasts' player layouts are the largest of them. In Podcasts the skin also joins the line that hands out `src/plain`. Voice needs a `CapsuleStyle`, a `Meter` and `SkinScreens`.

## Result

No shared page would need a branch, and `checkSkinIsolation` fails if one appears. Two things to settle first:

- Whether One UI's build may use Material 3. If not, add it to `modemade.foundationOnlySkins`.
- Fonts and icons. Samsung's own can't be shipped, so it needs openly licensed ones, as Nothing did.
