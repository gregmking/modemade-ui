package com.gregmking.modemade.showcase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A neutral build/launch sanity check, not a preview of an approved design language.
 */
class ShowcaseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val dark = isSystemInDarkTheme()
            Box(
                Modifier
                    .fillMaxSize()
                    .background(if (dark) Color.Black else Color.White)
                    .safeDrawingPadding()
                    .padding(24.dp),
            ) {
                BasicText(
                    stringResource(R.string.showcase_placeholder),
                    style = TextStyle(
                        color = if (dark) Color.White else Color.Black,
                        fontSize = 16.sp,
                    ),
                )
            }
        }
    }
}
