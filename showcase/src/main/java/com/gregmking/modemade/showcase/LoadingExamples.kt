package com.gregmking.modemade.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gregmking.modemade.design.api.AppBusyMark
import com.gregmking.modemade.design.api.AppLoading
import com.gregmking.modemade.design.api.AppProgressLine
import com.gregmking.modemade.design.api.AppText

/** Every kind of wait below a whole page: one that can be measured, one in a row and one on a line. */
@Composable
internal fun LoadingExamples(modifier: Modifier = Modifier) = Column(modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
    AppLoading(stringResource(R.string.loading_songs), Modifier.fillMaxWidth(), stringResource(R.string.loading_songs_count), { 0.62f }, wait = false)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AppBusyMark()
        AppText(stringResource(R.string.loading_covers))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        AppBusyMark(progress = { 0.62f })
        AppText(stringResource(R.string.loading_covers))
    }
    AppProgressLine({ 0.62f })
    AppProgressLine(null)
}
