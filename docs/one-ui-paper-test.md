# One UI on paper

Would a third skin fit without new branches in shared code? This walks the planned `oneui` skin through every decision and the main moments. Its parts are built in `:design-oneui`, described in [One UI-inspired design direction](one-ui-design.md); the apps come next. The answers come from mockups Greg approved on January 1, 2027, drawn after Samsung's own apps on One UI 9.5, which was still a beta. Compare them again when 9.5 is final.

## Decisions

| Decision | One UI's answer | Fits? |
| --- | --- | --- |
| `search` | `Header`: an icon at the top right. The field itself floats at the bottom of the search page | Yes, the default; `SearchPage` belongs to the skin |
| `libraryHeader` | `Buttons` | Yes, the default |
| `coverGrid` | Two columns with names, 16 dp gaps, 24 dp edges | Yes, the default |
| `recentStrip` | Off | Yes |
| `searchGallery` | Results are rows with covers, under a heading for each kind | Yes: off, with `resultFigures` off too, so a row says how much it holds in words |
| `playerInSearch` | On: the mini player floats above the search field | Added for it |
| `listsInPlayer` | On: Up next and chapters open inside the player, as lyrics do | Added for it |
| `loadsAsRows` | On: a library that opens shows the shapes of its rows | Added for it |
| `coverColors` | Off for album and show pages. The player has a backdrop blurred from the cover | Yes: the player's backdrop is the skin's |
| `paddedNumbers`, `lineTimes` | Off | Yes, the default |
| `fullBleedCover` | Off: a rounded cover with room around it | Yes |
| `aboutCard` | Off: a row under About | Yes |
| `titleInBar` | On | Yes |
| `recapFillsScreen` | On | Yes |
| `centeredIntro` | On: the words under a page's name are centered like the name | Added for it |
| `rowAction` | Words in blue at the end of a row, without a button around them | Added for it |

## Moments

| Moment | One UI's version | Fits? |
| --- | --- | --- |
| Page title | The app's name at the left of a tab's page. On other pages large and centered, above the groups | Yes. In Music and Podcasts the header is shared code, `AppPageTop` around `AppSearchField`: the skin's `Scaffold` leaves the name and tabs for its own `SearchField`. Search and Voice take theirs from `Page` |
| Choice of tabs | Words in a row across the top, the current one in a pill. They float once the page is scrolled | Yes, the same way. A page says what scrolls in it with `AppPageScroll` |
| Rows | White groups with 26 dp corners on gray, and thin inset lines between. Songs and albums lie straight on the page | Yes, `ListGroup` and `RowStack` |
| Dialogs and panels | Cards that float at the bottom, with a 12 dp margin | Yes, `Dialog`, `Panel` and, with a text field, `FormDialog`. Three in Podcasts don't go through the skin yet, two with text fields and the one that shares a quote |
| Mini player | A full-round capsule in the cover's color, with a round cover | Yes, `MiniPlayer` |
| Progress bar | A thin line with a round handle, cut where chapters begin | Yes, `SeekBar` |
| Up next and chapters | Shown inside the player, as lyrics are, and not in a panel | Yes, `listsInPlayer` |
| Asking and answers | A capsule at the bottom that glows while it listens, and a panel that grows from it | Yes, `AskOverlay` |
| Blur behind floating pieces | The same as Nothing's, with its own tint | Yes, `backdropGlass` |
| Level meter, made-up cover, chart, scroll index, page | Its own | Yes |
| Empty page, launch, page changes | The defaults | Yes |
| Haptics | Its own set behind the same `UiHaptic` names | Yes |

## What each app adds

`app/src/oneui` with `SelectedSkin`, the notices, icon, launch mark and words, the widgets, and the `Platform` functions the app asks for. Music's and Podcasts' player layouts are the largest of them. Voice needs a `CapsuleStyle`, a `Meter` and `SkinScreens`; the glow around its capsule, and buttons below the words it hears, need new settings in `CapsuleStyle`, off by default.

Voice's settings in two panes, and a player beside the page in Podcasts on a tablet, exist in no skin yet. They come last, as decisions that are off by default.

## Result

No shared page needs a branch, and `checkSkinIsolation` fails if one appears. The shared API grew in the places marked above, and by `UiShapes.groupLine`, the line between rows, and `AppPageScroll`, which the apps' pages need for the header. Settled:

- One UI's build may not use Material 3, so it goes in `modemade.foundationOnlySkins`.
- The font is Figtree (SIL OFL 1.1). Samsung's own font and icons can't be shipped, so the icons are openly licensed or drawn here.
