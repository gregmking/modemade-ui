package com.gregmking.modemade.design.oneui

import android.content.Context

object OneUiNotices {
    /** Each by the name of what it is for, in the order to list them. */
    val all: List<Pair<String, (Context) -> String>> = listOf(
        "Figtree" to ::figtreeLicense,
    )

    fun figtreeLicense(context: Context): String =
        context.resources.openRawResource(R.raw.license_figtree_ofl).bufferedReader(Charsets.UTF_8).use { it.readText() }
}
