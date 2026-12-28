package com.gregmking.modemade.design.api

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** A request is an event, not an expanded-state flag. Recomposition and recreation cannot replay it. */
@Composable
fun ConsumeSearchOpenRequest(request: Long, onOpen: suspend () -> Unit) {
    var consumed by rememberSaveable { mutableLongStateOf(0L) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(request) {
        if (request != 0L && request != consumed) {
            consumed = request
            // Clearing the caller token does not cancel the accepted expansion.
            scope.launch { onOpen() }
        }
    }
}
