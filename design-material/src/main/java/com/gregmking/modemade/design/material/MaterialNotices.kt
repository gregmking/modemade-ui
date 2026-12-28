package com.gregmking.modemade.design.material

import android.content.Context

/** Read the font's exact redistributed copyright and license for app notices. */
object MaterialNotices {
    fun googleSansFlexLicense(context: Context): String =
        context.resources.openRawResource(R.raw.license_google_sans_flex_ofl).bufferedReader(Charsets.UTF_8).use { it.readText() }
    fun materialSymbolsLicense(context: Context): String =
        context.resources.openRawResource(R.raw.license_material_symbols_apache_2_0).bufferedReader(Charsets.UTF_8).use { it.readText() }
    fun materialKolorLicense(context: Context): String =
        context.resources.openRawResource(R.raw.license_materialkolor_mit).bufferedReader(Charsets.UTF_8).use { it.readText() }
}


