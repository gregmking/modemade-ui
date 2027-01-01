package com.gregmking.modemade.showcase

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppButton
import com.gregmking.modemade.design.api.AppChoice
import com.gregmking.modemade.design.api.AppListGroup
import com.gregmking.modemade.design.api.AppListRow
import com.gregmking.modemade.design.api.AppSurface
import com.gregmking.modemade.design.api.AppSymbol
import com.gregmking.modemade.design.api.AppText
import com.gregmking.modemade.design.api.AppToggle
import com.gregmking.modemade.design.api.ButtonKind
import com.gregmking.modemade.design.api.Choice
import com.gregmking.modemade.design.api.GroupPosition
import com.gregmking.modemade.design.api.ModemadeTheme
import com.gregmking.modemade.design.api.SurfaceTone
import com.gregmking.modemade.design.api.TextRole
import com.gregmking.modemade.design.api.TextTone
import com.gregmking.modemade.design.api.ThemeMode
import com.gregmking.modemade.design.api.UiSymbol

/**
 * The fixture switch belongs outside each app's native navigation. Production default is
 * wallpaper-derived Material color; tests explicitly use a fixed scheme (no device wallpaper).
 */
@Composable
internal fun ShowcaseHost(
    music: @Composable (() -> Unit, ShowcaseSkin) -> Unit,
    podcasts: @Composable (() -> Unit, ShowcaseSkin) -> Unit,
    initialDynamicColor: Boolean = true,
    initialSkin: ShowcaseSkin = ShowcaseSkin.Pixel,
    onLeaveFixture: () -> Unit = {},
) {
    var fixture by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var look by rememberSaveable { mutableStateOf(initialSkin) }
    // The skins with wallpaper colors on. Each keeps its own choice, and starts with its default.
    var dynamic by rememberSaveable { mutableStateOf(ShowcaseSkin.entries.filter { initialDynamicColor && it.skin.defaultDynamicColor }.map { it.name }) }
    val dynamicColor = look.name in dynamic
    var notices by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val exit = { onLeaveFixture(); fixture = 0 }
    BackHandler(enabled = fixture != 0, onBack = exit)
    ModemadeTheme(look.skin, ThemeMode.entries[mode], dynamicColor) {
        when (fixture) {
            1 -> music(exit, look)
            2 -> podcasts(exit, look)
            3 -> {
                // The component reference remains a separate route, not part of app navigation.
                BackHandler(onBack = exit)
                ShowcaseContent(catalogOnly = true, onExit = exit, look = look)
            }
            4 -> AskExample(exit, look)
            5 -> ArticleExample(exit)
            else -> AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
                Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    AppText(stringResource(R.string.showcase_title), role = TextRole.Display)
                    AppText(stringResource(R.string.fixture_host_detail), tone = TextTone.Secondary)
                    AppText(stringResource(R.string.skin), role=TextRole.Title)
                    AppChoice(ShowcaseSkin.entries.map { Choice(stringResource(it.label)) }, look.ordinal, { look = ShowcaseSkin.entries[it] })
                    AppListGroup {
                        AppListRow(stringResource(R.string.fixture_music), subtitle = stringResource(R.string.fixture_music_detail),
                            leading = { AppSymbol(UiSymbol.Albums) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(0, 5), onClick = { fixture = 1 })
                        AppListRow(stringResource(R.string.fixture_podcasts), subtitle = stringResource(R.string.fixture_podcasts_detail),
                            leading = { AppSymbol(UiSymbol.Headphones) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(1, 5), onClick = { fixture = 2 })
                        AppListRow(stringResource(R.string.fixture_ask), subtitle = stringResource(R.string.fixture_ask_detail),
                            leading = { AppSymbol(UiSymbol.Search) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(2, 5), onClick = { fixture = 4 })
                        AppListRow(stringResource(R.string.fixture_catalog), subtitle = stringResource(R.string.fixture_catalog_detail),
                            leading = { AppSymbol(UiSymbol.Grid) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(3, 5), onClick = { fixture = 3 })
                        AppListRow(stringResource(R.string.fixture_articles), subtitle = stringResource(R.string.fixture_articles_detail),
                            leading = { AppSymbol(UiSymbol.Sites) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(4, 5), onClick = { fixture = 5 })
                    }
                    AppText(stringResource(R.string.appearance), role = TextRole.Title)
                    AppChoice(listOf(Choice(stringResource(R.string.system)), Choice(stringResource(R.string.light)), Choice(stringResource(R.string.dark))),
                        mode, { mode = it })
                    if (look.takesWallpaper) AppToggle(stringResource(R.string.wallpaper_colors), dynamicColor, { on -> dynamic = if (on) dynamic + look.name else dynamic - look.name }, detail = stringResource(R.string.wallpaper_detail))
                    AppButton(stringResource(R.string.fixture_notices), { notices = !notices }, kind = ButtonKind.Text)
                    if (notices) {
                        val text = remember(context) {
                            ShowcaseSkin.entries.flatMap { it.licenses }.joinToString("\n\n") { it(context) }
                        }
                        AppSurface { AppText(text, Modifier.padding(12.dp), role = TextRole.Caption) }
                    }
                }
            }
        }
    }
}
