package com.gregmking.modemade.design.nothing

import android.content.Context

object NothingNotices {
    /** Each by the name of what it is for, in the order to list them. */
    val all: List<Pair<String, (Context) -> String>> = listOf(
        "Geist" to ::geistLicense,
        "Geist Serif" to ::geistLegacyLicense,
        "Lucide" to ::lucideLicense,
    )

    fun geistLicense(context:Context):String = context.resources.openRawResource(R.raw.license_geist_ofl).bufferedReader(Charsets.UTF_8).use{it.readText()}
    fun geistLegacyLicense(context:Context):String = context.resources.openRawResource(R.raw.license_geist_legacy_ofl).bufferedReader(Charsets.UTF_8).use{it.readText()}
    fun lucideLicense(context:Context):String = context.resources.openRawResource(R.raw.license_lucide_isc_mit).bufferedReader(Charsets.UTF_8).use{it.readText()}
}
