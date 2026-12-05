package com.centralasia.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Spacing

/** Loading state – progress indicator. */
@Composable
fun LoadingView(modifier: Modifier = Modifier, text: String = "Loading…") {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = BrandColors.Red, strokeWidth = 2.5.dp, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(Spacing.md))
        Text(text, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
    }
}

/** Error state – message + Retry button. */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageView(
        icon = Icons.Outlined.CloudOff,
        title = "Failed to load",
        message = message,
        modifier = modifier,
        actionText = "Retry",
        onAction = onRetry,
    )
}

/** Empty state – message + optional action. */
@Composable
fun EmptyView(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    MessageView(icon, title, message, modifier, actionText, onAction)
}

@Composable
private fun MessageView(
    icon: ImageVector,
    title: String,
    message: String?,
    modifier: Modifier,
    actionText: String?,
    onAction: (() -> Unit)?,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl, vertical = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .background(BrandColors.SurfaceMuted, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(title, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
        if (message != null) {
            Spacer(Modifier.height(Spacing.xs))
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = BrandColors.TextSecondary,
                textAlign = TextAlign.Center,
            )
        }
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(Spacing.lg))
            PrimaryButton(text = actionText, onClick = onAction, modifier = Modifier.padding(horizontal = Spacing.xl))
        }
    }
}
