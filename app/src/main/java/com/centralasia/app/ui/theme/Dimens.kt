package com.centralasia.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing scale (4dp grid). */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Horizontal page margin used by every screen. */
    val page = 20.dp
}

/** Corner radius tokens. */
object Radius {
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp

    val Small = RoundedCornerShape(sm)
    val Medium = RoundedCornerShape(md)
    val Large = RoundedCornerShape(lg)
    val Pill = RoundedCornerShape(50)
}

/** Unified image aspect ratios (width / height). */
object ImageRatio {
    const val Hero = 16f / 9f
    const val Card = 4f / 3f
    const val Wide = 2f / 1f
    const val Flag = 3f / 2f
}

/** Common component sizes. */
object Sizes {
    val buttonHeight = 48.dp
    val iconButton = 40.dp
    val categoryIcon = 52.dp
    val avatarLarge = 88.dp
    val avatarMedium = 56.dp
    val compactCardWidth = 220.dp
    val cardElevation = 1.dp
}
