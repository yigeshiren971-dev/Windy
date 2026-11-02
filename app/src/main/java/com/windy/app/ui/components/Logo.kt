package com.windy.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.windy.app.R
import com.windy.app.ui.theme.MikaTheme

/** Airflow mark. Tint defaults to the theme mark (silver on dark, ink-gray on light). */
@Composable
fun AirflowMark(size: Dp, modifier: Modifier = Modifier, tint: Color = MikaTheme.colors.mark) {
    Icon(painterResource(R.drawable.ic_airflow), contentDescription = null, modifier.size(size), tint = tint)
}

/**
 * Windy mark. [corner] remains so existing call sites compile.
 * The stroke is not clipped; About and the launcher draw the rounded square themselves.
 */
@Composable
fun MikaLogo(size: Dp, modifier: Modifier = Modifier, corner: Dp = size * 0.22f) {
    corner.hashCode()
    AirflowMark(size, modifier)
}
