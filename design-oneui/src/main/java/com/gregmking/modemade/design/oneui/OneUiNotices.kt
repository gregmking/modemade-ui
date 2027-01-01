package com.gregmking.modemade.design.oneui

import android.content.Context

object OneUiNotices {
    fun figtreeLicense(context: Context): String =
        context.resources.openRawResource(R.raw.license_figtree_ofl).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
