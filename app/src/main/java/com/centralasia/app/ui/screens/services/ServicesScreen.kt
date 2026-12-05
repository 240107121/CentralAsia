package com.centralasia.app.ui.screens.services

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.centralasia.app.data.mock.MockData
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.RemoteImage
import com.centralasia.app.ui.components.icon
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.ImageRatio
import com.centralasia.app.ui.theme.Spacing

/** Services tab: the four business lines as large cards, each opening its own listing. */
@Composable
fun ServicesScreen(
    onOpenCategory: (ServiceCategory) -> Unit,
    onOpenCountries: () -> Unit,
) {
    Scaffold(containerColor = Color.White, topBar = { AppTopBar("All Services") }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = Spacing.page, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            items(ServiceCategory.entries) { category ->
                CategoryCard(category, onClick = { onOpenCategory(category) })
            }
            item {
                AppCard(Modifier.fillMaxWidth(), onClick = onOpenCountries) {
                    Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Public, null, tint = BrandColors.Red)
                        Spacer(Modifier.width(Spacing.md))
                        Column(Modifier.weight(1f)) {
                            Text("Central Asia at a Glance", style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                            Text("Learn about your destination before you go", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(category: ServiceCategory, onClick: () -> Unit) {
    AppCard(Modifier.fillMaxWidth(), onClick = onClick) {
        RemoteImage(
            url = MockData.categoryImages[category],
            contentDescription = category.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ImageRatio.Wide),
        )
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(category.icon, null, tint = BrandColors.Red, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(Spacing.sm))
                Text(category.title, style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary)
            }
            Spacer(Modifier.height(Spacing.xs))
            Text(category.subtitle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
            Spacer(Modifier.height(Spacing.sm))
            Text(
                category.subCategories.joinToString("  ·  "),
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextTertiary,
            )
        }
    }
}
