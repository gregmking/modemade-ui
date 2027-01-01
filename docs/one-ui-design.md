# One UI-inspired design direction

`:design-oneui` is a Foundation Compose skin after Samsung's own apps in One UI 9.5, in the version that was still a beta when it was drawn. Greg approved the mockups on January 1, 2027. Compare them again when 9.5 is final. Modemade is independent: these are our reading of the look and our own code, not Samsung's components or measurements.

## Translation

- **Page and cards.** A gray page in light and a black one in dark, with cards of 26 dp corners 12 dp from the edge. Rows in a card are cut by a thin line, 20 dp from both sides (`UiShapes.groupLine`), and not by a gap. Songs and covers lie straight on the page.
- **Header.** The app's name at the left with search beside it, and the tabs as words in a row below. Once the page has moved the name fades, and the tabs and signs float in two capsules at the top. `Scaffold` hands the name and tabs to the skin's own `SearchField`, so the header in each app's pages stays shared code. It goes by where the list is (`AppPageScroll`), not by the finger, and the page doesn't move with it. On a wide window the tabs are a rail. Tabs that don't fit move aside.
- **Low on the screen.** The search field, dialogs, panels and the mini player float at the bottom, where a thumb reaches. A dialog's answers are two words side by side with a line between them, above each other in large text. The one that takes something away is red.
- **Color.** One blue, for what is chosen, what is played and the main button. There are no wallpaper colors. What was searched for is blue on a tint. Only the player and the mini player take the cover's color. Words keep a contrast of 4.5 to 1: where the blue alone falls short it is darkened as little as needed (`readable`).
- **Type.** Figtree stands in for Samsung's font, which can't be shipped. Names of pages are large and bold, rows medium. The icons are drawn for Modemade.
- **Player.** Plain signs with a larger play sign and no circle behind it. The progress bar is a thin line with a round handle, cut where chapters start. A slider for a value is a thick track with a white handle.
- **Menus.** What the three dots or a sort open is a card of plain words over that button (`OneUiMenu`). Holding a song still opens a panel, with signs.
- **Lit from below.** The player stands on two soft lights in the cover's color (`oneUiGlow`), no stronger than quieter words can be read on. A page of the year's story has one of six skies (`OneUiStoryPage`). On the player the blue steps back: what is chosen or played is told by the page's own ink. A page that listens has one light at the middle of its foot, in the app's color (`OneUiLitPage`).
- **Asking.** A capsule at the bottom, which glows while it listens. What was asked is a message of one's own, the answer stands in a panel with the field at its foot, and sources are small numbered squares.
- **Motion.** 300 ms, fast at first and slow to settle, as Samsung's guidelines ask. Haptics are the shared patterns, with a lighter tap for pause than for play.
- **Loading.** A library waits as the rows it will have. Everything else is a ring and its words.

- **Pages without tabs.** Settings and the like have their name large in the middle (`AppPage`). Once it has scrolled away it stands small beside the back button, which stays. Settings have no icons in front of them.
- **Large screens.** An app whose main page only leads to others keeps them in a list at the side, under its name (`OneUiSideMenu`), as Samsung's Settings does. The page that is open stands beside it, its name smaller and at the side (`LocalPageBeside`), and without a back button until it leads further in.
- **Nothing there.** A quiet line and a button under it, centered, without a picture. A cover that is missing is two shades of a color picked by the title, with its initials.
- **Charts.** Round bars, light but for the one pointed out, in the app's own color where it gives one (`AppStatsChart(color)`), else in blue.
- **Widgets.** A player's card takes the cover's color, deepened until white words can be read on it, in light and dark alike. Play is a white circle, and the buttons beside it are only signs, with a circle behind one that is on. Without a cover, and in the other widgets, the card is the theme's. Corners are 28 dp.

What the shared defaults already draw as the mockups do is left to them: the theme's choice, the player's row of buttons, the launch and the way pages change. Samsung's guidelines say nothing about that last one, so look at it on a Galaxy phone.

## Review

The Showcase draws it beside the other skins, and the same tests run against it. Nobody has checked it on a Galaxy phone. Samsung's keyboard, side button, home screen and vibrations can't be seen on Google's emulator.
