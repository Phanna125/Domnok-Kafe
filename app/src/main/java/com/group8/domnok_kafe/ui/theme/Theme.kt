package com.group8.domnok_kafe.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = DomNokColors.EspressoDark,
    onPrimary = DomNokColors.CreamBackground,
    secondary = DomNokColors.RoastBrown,
    onSecondary = Color.White,
    background = DomNokColors.CreamBackground,
    onBackground = DomNokColors.EspressoDark,
    surface = DomNokColors.PaperWhite,
    onSurface = DomNokColors.EspressoDark,
    surfaceVariant = DomNokColors.WarmSand,
    onSurfaceVariant = DomNokColors.MutedTaupe,
    outline = DomNokColors.BorderWarm,
    error = DomNokColors.ErrorRed
)

/** App theme. dynamicColor is intentionally disabled so wallpapers never override the café brand. */
@Composable
fun DomNokKafeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColorScheme, typography = Typography, content = content)
}

@Composable
fun DomNokBrandHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DomNokColors.EspressoDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.LocalCafe,
                contentDescription = "DomNok logo",
                tint = DomNokColors.CreamBackground,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text("DomNok", fontSize = 19.sp, color = DomNokColors.EspressoDark, lineHeight = 20.sp)
            Text(
                "kafe",
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                color = DomNokColors.RoastBrown,
                lineHeight = 10.sp
            )
        }
    }
}
