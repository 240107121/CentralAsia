package com.centralasia.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.ImageRatio
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Sizes
import com.centralasia.app.ui.theme.Spacing

private val SoftShadow = Color(0x14000000)

/** Base card: white, large radius, hairline border and a very light shadow. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shaped = modifier.shadow(6.dp, Radius.Large, ambientColor = SoftShadow, spotColor = SoftShadow)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = shaped,
            shape = Radius.Large,
            color = Color.White,
            border = BorderStroke(1.dp, BrandColors.Divider),
        ) { Column(content = content) }
    } else {
        Surface(
            modifier = shaped,
            shape = Radius.Large,
            color = Color.White,
            border = BorderStroke(1.dp, BrandColors.Divider),
        ) { Column(content = content) }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.page),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
            }
        }
        if (actionText != null && onAction != null) {
            Row(
                modifier = Modifier
                    .clip(Radius.Small)
                    .clickable(onClick = onAction)
                    .padding(vertical = Spacing.xs, horizontal = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(actionText, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = BrandColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/** "¥1,200 / day" with the number emphasised in brand red. */
@Composable
fun PriceText(item: ServiceItem, modifier: Modifier = Modifier, large: Boolean = false) {
    val numberStyle = if (large) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = BrandColors.Red, fontWeight = FontWeight.SemiBold, fontSize = numberStyle.fontSize)) {
                append(Formatters.price(item))
            }
            withStyle(SpanStyle(color = BrandColors.TextTertiary, fontSize = MaterialTheme.typography.bodySmall.fontSize)) {
                append(Formatters.priceUnit(item))
                if (item.price != null) append(" · est.")
            }
        },
    )
}

@Composable
fun SmallTag(text: String, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (highlighted) BrandColors.Red else BrandColors.TextSecondary,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .clip(Radius.Small)
            .background(if (highlighted) BrandColors.RedTint else BrandColors.SurfaceMuted)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun CityLabel(text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.LocationOn, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(2.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
    }
}

@Composable
fun FavoriteIconButton(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, onImage: Boolean = false) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(Sizes.iconButton)
            .then(if (onImage) Modifier.background(Color.White.copy(alpha = 0.92f), CircleShape) else Modifier),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove from favorites" else "Save",
            tint = if (isFavorite) BrandColors.Red else BrandColors.Ink,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Horizontal card used in Listing, Favorites and Search results. */
@Composable
fun ServiceListCard(
    item: ServiceItem,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(Spacing.md)) {
            ServiceItemImage(
                item = item,
                avatarSize = 52.dp,
                modifier = Modifier
                    .width(112.dp)
                    .aspectRatio(ImageRatio.Card * 0.85f)
                    .clip(Radius.Medium),
            )
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandColors.Ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    FavoriteIconButton(isFavorite, onToggleFavorite, Modifier.padding(start = Spacing.xs))
                }
                Text(
                    item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.tags.take(2).forEach { SmallTag(it) }
                }
                Spacer(Modifier.height(Spacing.sm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PriceText(item, Modifier.weight(1f))
                    CityLabel(item.city.zh)
                }
            }
        }
    }
}

/** Vertical card for horizontal carousels on Home. */
@Composable
fun ServiceCompactCard(item: ServiceItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier.width(Sizes.compactCardWidth), onClick = onClick) {
        ServiceItemImage(
            item = item,
            avatarSize = 64.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ImageRatio.Card),
        )
        Column(Modifier.padding(Spacing.md)) {
            Text(
                item.title,
                style = MaterialTheme.typography.titleSmall,
                color = BrandColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PriceText(item, Modifier.weight(1f))
                CityLabel(item.city.zh)
            }
        }
    }
}

/** Label / value row used on detail pages and booking records. */
@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextTertiary, modifier = Modifier.width(84.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = BrandColors.Ink, modifier = Modifier.weight(1f))
    }
}

/** Honest notice that phase-1 content is demo data. */
@Composable
fun DemoDataNotice(modifier: Modifier = Modifier, text: String = "Demo data: translators, vehicles, properties and prices are examples only. Final details are confirmed by our team.") {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Radius.Medium)
            .background(BrandColors.SurfaceMuted)
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(Icons.Outlined.Info, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(16.dp).padding(top = 1.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
    }
}

@Composable
fun HorizontalDividerLine(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BrandColors.Divider),
    )
}
