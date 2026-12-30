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
import com.gregmking.modemade.design.material.MaterialNotices
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.nothing.NothingNotices

/**
 * The fixture switch belongs outside each app's native navigation. Production default is
 * wallpaper-derived Material color; tests explicitly use a fixed scheme (no device wallpaper).
 */
@Composable
internal fun ShowcaseHost(
    music: @Composable (() -> Unit, Boolean) -> Unit,
    podcasts: @Composable (() -> Unit, Boolean) -> Unit,
    initialDynamicColor: Boolean = true,
    initialNothing: Boolean = false,
    onLeaveFixture: () -> Unit = {},
) {
    var fixture by rememberSaveable { mutableIntStateOf(0) }
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var nothing by rememberSaveable { mutableStateOf(initialNothing) }
    var materialDynamic by rememberSaveable { mutableStateOf(initialDynamicColor) }
    var nothingDynamic by rememberSaveable { mutableStateOf(false) }
    val dynamicColor=if(nothing)nothingDynamic else materialDynamic
    val skin=if(nothing)NothingSkin else MaterialSkin
    var notices by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val exit = { onLeaveFixture(); fixture = 0 }
    BackHandler(enabled = fixture != 0, onBack = exit)
    ModemadeTheme(skin, ThemeMode.entries[mode], dynamicColor) {
        when (fixture) {
            1 -> music(exit,nothing)
            2 -> podcasts(exit,nothing)
            3 -> {
                // The component reference remains a separate route, not part of app navigation.
                BackHandler(onBack = exit)
                ShowcaseContent(catalogOnly = true, onExit = exit, skin=skin)
            }
            4 -> AskExample(exit, nothing)
            else -> AppSurface(Modifier.fillMaxSize(), SurfaceTone.Page) {
                Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    AppText(stringResource(R.string.showcase_title), role = TextRole.Display)
                    AppText(stringResource(R.string.fixture_host_detail), tone = TextTone.Secondary)
                    AppText(stringResource(R.string.skin), role=TextRole.Title)
                    AppChoice(listOf(Choice(stringResource(R.string.skin_pixel)),Choice(stringResource(R.string.skin_nothing))),if(nothing)1 else 0,{nothing=it==1})
                    AppListGroup {
                        AppListRow(stringResource(R.string.fixture_music), subtitle = stringResource(R.string.fixture_music_detail),
                            leading = { AppSymbol(UiSymbol.Albums) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(0, 4), onClick = { fixture = 1 })
                        AppListRow(stringResource(R.string.fixture_podcasts), subtitle = stringResource(R.string.fixture_podcasts_detail),
                            leading = { AppSymbol(UiSymbol.Headphones) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(1, 4), onClick = { fixture = 2 })
                        AppListRow(stringResource(R.string.fixture_ask), subtitle = stringResource(R.string.fixture_ask_detail),
                            leading = { AppSymbol(UiSymbol.Search) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(2, 4), onClick = { fixture = 4 })
                        AppListRow(stringResource(R.string.fixture_catalog), subtitle = stringResource(R.string.fixture_catalog_detail),
                            leading = { AppSymbol(UiSymbol.Grid) }, trailing = { AppSymbol(UiSymbol.ChevronRight) },
                            groupPosition = GroupPosition(3, 4), onClick = { fixture = 3 })
                    }
                    AppText(stringResource(R.string.appearance), role = TextRole.Title)
                    AppChoice(listOf(Choice(stringResource(R.string.system)), Choice(stringResource(R.string.light)), Choice(stringResource(R.string.dark))),
                        mode, { mode = it })
                    AppToggle(stringResource(R.string.wallpaper_colors), dynamicColor, { if(nothing)nothingDynamic=it else materialDynamic=it }, detail = stringResource(R.string.wallpaper_detail))
                    AppButton(stringResource(R.string.fixture_notices), { notices = !notices }, kind = ButtonKind.Text)
                    if (notices) {
                        val text = remember(context) {
                            listOf(MaterialNotices.googleSansFlexLicense(context), MaterialNotices.materialSymbolsLicense(context),
                                MaterialNotices.materialKolorLicense(context),NothingNotices.geistLicense(context),NothingNotices.geistLegacyLicense(context),NothingNotices.lucideLicense(context)).joinToString("\n\n")
                        }
                        AppSurface { AppText(text, Modifier.padding(12.dp), role = TextRole.Caption) }
                    }
                }
            }
        }
    }
}
