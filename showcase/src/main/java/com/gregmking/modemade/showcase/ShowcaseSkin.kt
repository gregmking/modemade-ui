package com.gregmking.modemade.showcase

import android.content.Context
import androidx.annotation.StringRes
import com.gregmking.modemade.design.api.UiSkin
import com.gregmking.modemade.design.material.MaterialNotices
import com.gregmking.modemade.design.material.MaterialSkin
import com.gregmking.modemade.design.nothing.NothingNotices
import com.gregmking.modemade.design.nothing.NothingSkin
import com.gregmking.modemade.design.oneui.OneUiNotices
import com.gregmking.modemade.design.oneui.OneUiSkin

/** The skins to choose from here. Each has example screens of its own, so the compiler asks for a new one's. */
internal enum class ShowcaseSkin(
    val skin: UiSkin, @param:StringRes val label: Int,
    /** What the button for its font's license says. */
    @param:StringRes val fontLicenseLabel: Int,
    val fontLicense: (Context) -> String,
    val otherLicenses: List<(Context) -> String>,
    /** Whether it can take its colors from the wallpaper. */
    val takesWallpaper: Boolean = true,
) {
    Pixel(
        MaterialSkin, R.string.skin_pixel, R.string.font_license, MaterialNotices::googleSansFlexLicense,
        listOf(MaterialNotices::materialSymbolsLicense, MaterialNotices::materialKolorLicense),
    ),
    Nothing(
        NothingSkin, R.string.skin_nothing, R.string.geist_license, NothingNotices::geistLicense,
        listOf(NothingNotices::geistLegacyLicense, NothingNotices::lucideLicense),
    ),
    OneUi(OneUiSkin, R.string.skin_oneui, R.string.figtree_license, OneUiNotices::figtreeLicense, emptyList(), takesWallpaper = false);

    val licenses get() = listOf(fontLicense) + otherLicenses
}
