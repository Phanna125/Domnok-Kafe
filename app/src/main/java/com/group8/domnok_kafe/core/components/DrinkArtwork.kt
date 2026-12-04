package com.group8.domnok_kafe.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.group8.domnok_kafe.R
import com.group8.domnok_kafe.ui.theme.DomNokColors
import kotlin.math.abs

@Composable
fun LatteHeroArtwork(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp
) {
    Image(
        painter = painterResource(id = R.drawable.photo_latte_hero),
        contentDescription = "Latte coffee photograph",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(cornerRadius))
    )
}

@Composable
fun DrinkArtwork(
    imageKey: String,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp
) {
    val photoRes: Int? = when {
        imageKey.contains("iced_latte") -> R.drawable.photo_iced_latte
        imageKey.contains("iced_americano") -> R.drawable.photo_iced_americano
        imageKey.contains("cappuccino") -> R.drawable.photo_cappuccino
        imageKey.contains("flat_white") -> R.drawable.photo_cappuccino
        imageKey.contains("mocha") && !imageKey.contains("frappe") -> R.drawable.photo_latte_hero
        imageKey.contains("macchiato") -> R.drawable.photo_iced_latte
        else -> null
    }

    if (photoRes != null) {
        Image(
            painter = painterResource(id = photoRes),
            contentDescription = imageKey,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(cornerRadius))
        )
        return
    }

    val palette = when {
        imageKey.contains("matcha") -> listOf(Color(0xFFE1ECD8), Color(0xFF5D8A4E), Color(0xFFF4F0E6))
        imageKey.contains("frappe") -> listOf(Color(0xFFEBE0D4), Color(0xFF6B4226), Color(0xFFFDF8F2))
        imageKey.contains("tea") || imageKey.contains("peach") -> listOf(Color(0xFFF5E3CE), Color(0xFFC86D3B), Color(0xFFFBEAD4))
        imageKey.contains("croissant") || imageKey.contains("muffin") -> listOf(Color(0xFFF3E4CE), Color(0xFFB5763C), Color(0xFF75441E))
        else -> listOf(Color(0xFFEEE5D9), Color(0xFF704A35), Color(0xFFF8F4ED))
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(palette[0])
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (imageKey.contains("croissant") || imageKey.contains("muffin")) {
                drawOval(
                    color = palette[1],
                    topLeft = Offset(w * 0.18f, h * 0.30f),
                    size = Size(w * 0.64f, h * 0.42f)
                )
                drawOval(
                    color = palette[2],
                    topLeft = Offset(w * 0.30f, h * 0.38f),
                    size = Size(w * 0.40f, h * 0.24f)
                )
            } else {
                val cupLeft = w * 0.27f
                val cupWidth = w * 0.46f
                val cupTop = h * 0.24f
                val cupHeight = h * 0.60f

                drawLine(
                    color = DomNokColors.EspressoDark,
                    start = Offset(w * 0.56f, h * 0.10f),
                    end = Offset(w * 0.48f, h * 0.50f),
                    strokeWidth = w * 0.055f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = palette[1],
                    topLeft = Offset(cupLeft, cupTop),
                    size = Size(cupWidth, cupHeight),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                )
                drawRoundRect(
                    color = palette[2],
                    topLeft = Offset(cupLeft, cupTop),
                    size = Size(cupWidth, cupHeight * 0.32f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
            }
        }
    }
}

@Composable
fun KhqrCodeMatrix(
    payload: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(188.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = 21
            val cell = size.minDimension / grid
            val hash = payload.hashCode()

            fun isFinder(r: Int, c: Int): Boolean {
                val topLeft = r < 7 && c < 7
                val topRight = r < 7 && c >= grid - 7
                val bottomLeft = r >= grid - 7 && c < 7
                return topLeft || topRight || bottomLeft
            }

            fun finderColor(r: Int, c: Int): Boolean {
                val lr = if (r >= grid - 7) r - (grid - 7) else r
                val lc = if (c >= grid - 7) c - (grid - 7) else c
                return lr == 0 || lr == 6 || lc == 0 || lc == 6 || (lr in 2..4 && lc in 2..4)
            }

            for (r in 0 until grid) {
                for (c in 0 until grid) {
                    val filled = if (isFinder(r, c)) {
                        finderColor(r, c)
                    } else {
                        val charCode = if (payload.isEmpty()) 0 else {
                            payload.getOrNull((r * grid + c) % payload.length)?.code ?: 0
                        }
                        val seed = abs((r * 31 + c * 17) xor hash + charCode)
                        seed % 3 != 0
                    }
                    if (filled) {
                        drawRect(
                            color = DomNokColors.EspressoDark,
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell * 0.92f, cell * 0.92f)
                        )
                    }
                }
            }
        }
    }
}
