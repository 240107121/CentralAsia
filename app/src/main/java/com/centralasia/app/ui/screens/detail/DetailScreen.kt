package com.centralasia.app.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.CityLabel
import com.centralasia.app.ui.components.CustomerServiceDialog
import com.centralasia.app.ui.components.DemoDataNotice
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.FavoriteIconButton
import com.centralasia.app.ui.components.HorizontalDividerLine
import com.centralasia.app.ui.components.InfoRow
import com.centralasia.app.ui.components.PriceText
import com.centralasia.app.ui.components.PrimaryButton
import com.centralasia.app.ui.components.ServiceItemImage
import com.centralasia.app.ui.components.SmallTag
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.ImageRatio
import com.centralasia.app.ui.theme.Spacing

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    onBook: (ServiceItem) -> Unit,
    onConsult: () -> Unit,
    viewModel: DetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val item = viewModel.item
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    var showService by remember { mutableStateOf(false) }

    if (item == null) {
        Scaffold(containerColor = Color.White, topBar = { AppTopBar("Details", onBack = onBack) }) { padding ->
            EmptyView(title = "This service does not exist or is no longer available", modifier = Modifier.padding(padding))
        }
        return
    }

    if (showService) {
        CustomerServiceDialog(onDismiss = { showService = false }, onSubmitConsultation = onConsult)
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            DetailBottomBar(
                item = item,
                isFavorite = isFavorite,
                onToggleFavorite = viewModel::toggleFavorite,
                onCustomerService = { showService = true },
                onBook = { onBook(item) },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            // Large hero image with floating back / favorite buttons
            Box {
                ServiceItemImage(
                    item = item,
                    avatarSize = 112.dp,
                    showPhotoHint = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ImageRatio.Card),
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.92f), CircleShape),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = BrandColors.Ink)
                    }
                    FavoriteIconButton(isFavorite, viewModel::toggleFavorite, onImage = true)
                }
            }

            Column(Modifier.padding(horizontal = Spacing.page, vertical = Spacing.lg)) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SmallTag(item.category.title, highlighted = true)
                    item.tags.take(3).forEach { SmallTag(it) }
                }
                Spacer(Modifier.height(Spacing.md))
                Text(item.title, style = MaterialTheme.typography.headlineSmall, color = BrandColors.Ink)
                Spacer(Modifier.height(Spacing.xs))
                Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                Spacer(Modifier.height(Spacing.sm))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CityLabel(item.city.zh)
                    Spacer(Modifier.width(Spacing.md))
                    Text(
                        if (item.rating != null) "Rating ${item.rating} · ${item.reviewCount} reviews" else "No reviews yet",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandColors.TextTertiary,
                    )
                }
                Spacer(Modifier.height(Spacing.lg))
                PriceText(item, large = true)

                SectionDivider()
                DetailSectionTitle(infoTitle(item.category))
                item.specs.forEach { InfoRow(it.label, it.value) }

                SectionDivider()
                DetailSectionTitle("About this service")
                Text(item.description, style = MaterialTheme.typography.bodyLarge, color = BrandColors.TextSecondary)

                SectionDivider()
                DetailSectionTitle("Highlights")
                item.highlights.forEach { text ->
                    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CheckCircle, null, tint = BrandColors.Red, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(Spacing.sm))
                        Text(text, style = MaterialTheme.typography.bodyMedium, color = BrandColors.Ink)
                    }
                }

                SectionDivider()
                DetailSectionTitle("How booking works")
                Text(
                    "After you submit a ${item.category.bookingKind.label.lowercase()}, our team will confirm the time, price and details. Nothing is charged before confirmation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandColors.TextSecondary,
                )
                Spacer(Modifier.height(Spacing.lg))
                DemoDataNotice()
            }
        }
    }
}

private fun infoTitle(category: ServiceCategory) = when (category) {
    ServiceCategory.TRANSLATION -> "Translator info"
    ServiceCategory.FLEET -> "Vehicle info"
    ServiceCategory.PROPERTY -> "Property info"
    ServiceCategory.LOCAL -> "Service info"
}

@Composable
private fun SectionDivider() {
    Spacer(Modifier.height(Spacing.xl))
    HorizontalDividerLine()
    Spacer(Modifier.height(Spacing.xl))
}

@Composable
private fun DetailSectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
    Spacer(Modifier.height(Spacing.sm))
}

@Composable
private fun DetailBottomBar(
    item: ServiceItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onCustomerService: () -> Unit,
    onBook: () -> Unit,
) {
    Surface(color = Color.White, shadowElevation = 8.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.page, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomAction(label = if (isFavorite) "Saved" else "Save") {
                FavoriteIconButton(isFavorite, onToggleFavorite)
            }
            BottomAction(label = "Support") {
                IconButton(onClick = onCustomerService) {
                    Icon(Icons.Outlined.SupportAgent, contentDescription = "Customer Service", tint = BrandColors.Ink)
                }
            }
            Spacer(Modifier.width(Spacing.md))
            PrimaryButton(text = item.category.actionLabel, onClick = onBook, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BottomAction(label: String, icon: @Composable () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) { icon() }
        Text(label, style = MaterialTheme.typography.labelMedium, color = BrandColors.TextSecondary)
    }
}
