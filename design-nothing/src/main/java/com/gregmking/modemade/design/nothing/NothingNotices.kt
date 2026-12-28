package com.gregmking.modemade.design.nothing

import android.content.Context

object NothingNotices {
    fun geistLicense(context:Context):String = context.resources.openRawResource(R.raw.license_geist_ofl).bufferedReader(Charsets.UTF_8).use{it.readText()}
    fun geistLegacyLicense(context:Context):String = context.resources.openRawResource(R.raw.license_geist_legacy_ofl).bufferedReader(Charsets.UTF_8).use{it.readText()}
    fun lucideLicense(context:Context):String = context.resources.openRawResource(R.raw.license_lucide_isc_mit).bufferedReader(Charsets.UTF_8).use{it.readText()}
}
