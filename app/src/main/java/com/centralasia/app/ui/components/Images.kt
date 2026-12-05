package com.centralasia.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.ui.theme.BrandColors

/**
 * Network image loaded with Coil. Shows a neutral placeholder while loading
 * and a small icon if the image fails, so layouts never jump.
 */
@Composable
fun RemoteImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    var failed by remember(url) { mutableStateOf(false) }
    Box(modifier = modifier.background(BrandColors.SurfaceMuted), contentAlignment = Alignment.Center) {
        if (url == null || failed) {
            Icon(Icons.Outlined.Image, contentDescription = null, tint = BrandColors.TextTertiary)
        }
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                onState = { failed = it is AsyncImagePainter.State.Error },
            )
        }
    }
}

/** Neutral initials avatar – used instead of photos of people in demo data. */
@Composable
fun InitialsAvatar(text: String, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(BrandColors.RedTint),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = BrandColors.Red,
            fontWeight = FontWeight.SemiBold,
            fontSize = (size.value * 0.38f).sp,
        )
    }
}

/** Image area for any service item: photo if available, otherwise an initials avatar on a soft background. */
@Composable
fun ServiceItemImage(
    item: ServiceItem,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 72.dp,
    showPhotoHint: Boolean = false,
) {
    if (item.imageUrl != null) {
        RemoteImage(url = item.imageUrl, contentDescription = item.title, modifier = modifier)
    } else {
        Box(modifier = modifier.background(BrandColors.SurfaceMuted), contentAlignment = Alignment.Center) {
            InitialsAvatar(text = item.avatarText ?: item.title.take(1), size = avatarSize)
            if (showPhotoHint) Text(
                text = "Photo coming soon",
                style = MaterialTheme.typography.labelMedium,
                color = BrandColors.TextTertiary,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(BrandColors.SurfaceMuted),
            )
        }
    }
}
