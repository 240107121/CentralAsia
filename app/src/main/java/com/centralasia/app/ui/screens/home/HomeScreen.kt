package com.centralasia.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.data.model.TravelInfo
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.common.UiState
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.BrandHeader
import com.centralasia.app.ui.components.CustomerServiceDialog
import com.centralasia.app.ui.components.DemoDataNotice
import com.centralasia.app.ui.components.PrimaryButton
import com.centralasia.app.ui.components.RemoteImage
import com.centralasia.app.ui.components.SearchEntry
import com.centralasia.app.ui.components.SectionHeader
import com.centralasia.app.ui.components.ServiceCompactCard
import com.centralasia.app.ui.components.ServiceItemImage
import com.centralasia.app.ui.components.SmallTag
import com.centralasia.app.ui.components.icon
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.ImageRatio
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Sizes
import com.centralasia.app.ui.theme.Spacing
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    onOpenCategory: (ServiceCategory) -> Unit,
    onOpenItem: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCountries: () -> Unit,
    onConsult: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val travelInfo by viewModel.travelInfo.collectAsStateWithLifecycle()
    var showService by remember { mutableStateOf(false) }

    if (showService) {
        CustomerServiceDialog(onDismiss = { showService = false }, onSubmitConsultation = onConsult)
    }

    Scaffold(containerColor = Color.White) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            item {
                HomeHeader(
                    city = state.city,
                    onSelectCity = viewModel::selectCity,
                    onCustomerService = { showService = true },
                )
            }
            item {
                SearchEntry(
                    placeholder = "Search translators, cars, properties or local services",
                    onClick = onOpenSearch,
                    modifier = Modifier.padding(horizontal = Spacing.page),
                )
            }
            item { HeroBanner(state.city) }
            item { CategoryEntries(onOpenCategory) }
            item {
                TravelInfoCard(
                    state = travelInfo,
                    city = state.city,
                    onRetry = viewModel::loadTravelInfo,
                    modifier = Modifier.padding(horizontal = Spacing.page),
                )
            }
            item {
                CarouselSection("Recommended Translators", "Chinese · Russian · Kazakh", state.translators, { onOpenCategory(ServiceCategory.TRANSLATION) }, onOpenItem)
            }
            item {
                CarouselSection("Recommended Fleet", "Airport transfers & business travel", state.vehicles, { onOpenCategory(ServiceCategory.FLEET) }, onOpenItem)
            }
            item {
                CarouselSection("Featured Properties", "Apartments · Rentals · Commercial", state.properties, { onOpenCategory(ServiceCategory.PROPERTY) }, onOpenItem)
            }
            item { HotCities(selected = state.city, onSelect = viewModel::selectCity) }
            item { CountriesEntry(onOpenCountries, Modifier.padding(horizontal = Spacing.page)) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SectionHeader("Local Services", subtitle = "Business trips & living advice", actionText = "All", onAction = { onOpenCategory(ServiceCategory.LOCAL) })
                    state.localServices.forEach { item ->
                        LocalServiceRow(item, onClick = { onOpenItem(item.id) })
                    }
                }
            }
            item { CustomerServiceCard(onClick = { showService = true }, modifier = Modifier.padding(horizontal = Spacing.page)) }
            item { DemoDataNotice(Modifier.padding(horizontal = Spacing.page)) }
        }
    }
}

@Composable
private fun HomeHeader(city: City, onSelectCity: (City) -> Unit, onCustomerService: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = Spacing.page, end = Spacing.sm, top = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandHeader(Modifier.weight(1f))
        Box {
            Row(
                modifier = Modifier
                    .clip(Radius.Pill)
                    .clickable { expanded = true }
                    .padding(horizontal = Spacing.sm, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.LocationOn, null, tint = BrandColors.Red, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(2.dp))
                Text(city.zh, style = MaterialTheme.typography.titleSmall, color = BrandColors.Ink)
                Icon(Icons.Outlined.KeyboardArrowDown, null, tint = BrandColors.TextSecondary, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                City.entries.forEach { option ->
                    DropdownMenuItem(
                        enabled = option.available,
                        text = {
                            Text(if (option.available) option.zh else "${option.zh} (coming soon)")
                        },
                        onClick = {
                            onSelectCity(option)
                            expanded = false
                        },
                    )
                }
            }
        }
        IconButton(onClick = onCustomerService) {
            Icon(Icons.Outlined.SupportAgent, contentDescription = "Customer Service", tint = BrandColors.Ink)
        }
    }
}

@Composable
private fun HeroBanner(city: City) {
    Box(
        modifier = Modifier
            .padding(horizontal = Spacing.page)
            .fillMaxWidth()
            .aspectRatio(ImageRatio.Hero)
            .clip(Radius.Large),
    ) {
        RemoteImage(url = city.imageUrl, contentDescription = city.zh, modifier = Modifier.fillMaxSize())
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.6f))),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(Spacing.lg),
        ) {
            Text("Making travel and business in Central Asia simple", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text("${city.zh} · ${city.country}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
private fun CategoryEntries(onOpenCategory: (ServiceCategory) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.page),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ServiceCategory.entries.forEach { category ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(Radius.Medium)
                    .clickable { onOpenCategory(category) }
                    .padding(vertical = Spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .size(Sizes.categoryIcon)
                        .background(BrandColors.RedTint, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(category.icon, contentDescription = null, tint = BrandColors.Red, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(category.title, style = MaterialTheme.typography.bodySmall, color = BrandColors.Ink)
            }
        }
    }
}

/** Requirement 8 UI: one composable per state (Loading / Success / Error / Empty). */
@Composable
private fun TravelInfoCard(state: UiState<TravelInfo>, city: City, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Live Travel Info · ${city.zh}", style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink, modifier = Modifier.weight(1f))
                val cached = (state as? UiState.Success)?.data?.cachedAt != null
                SmallTag(if (cached) "Offline cache" else "Live data", highlighted = !cached)
            }
            Spacer(Modifier.height(Spacing.md))
            when (state) {
                UiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
                    CircularProgressIndicator(color = BrandColors.Red, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.md))
                    Text("Loading weather and exchange rate…", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                }
                is UiState.Error -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
                    Text(state.message, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary, modifier = Modifier.weight(1f))
                    TextButton(onClick = onRetry) { Text("Retry", color = BrandColors.Red) }
                }
                UiState.Empty -> Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
                    Text("No data to show right now", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary, modifier = Modifier.weight(1f))
                    TextButton(onClick = onRetry) { Text("Refresh", color = BrandColors.Red) }
                }
                is UiState.Success -> {
                    TravelInfoContent(state.data)
                    state.data.cachedAt?.let { cachedAt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "No network, showing data synced in the background at ${Formatters.dateTime(cachedAt)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandColors.TextSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onRetry) { Text("Retry", color = BrandColors.Red) }
                        }
                    }
                }
            }
            Spacer(Modifier.height(Spacing.sm))
            Text("Source: Open-Meteo · ExchangeRate-API", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
        }
    }
}

@Composable
private fun TravelInfoContent(info: TravelInfo) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(56.dp)) {
        Column(Modifier.weight(1f)) {
            Text("${info.temperature.roundToInt()}°C  ${info.weatherText}", style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Air, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Wind ${info.windSpeed.roundToInt()} km/h", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            }
        }
        Box(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(BrandColors.Divider),
        )
        Column(
            Modifier
                .weight(1f)
                .padding(start = Spacing.lg),
        ) {
            Text(
                info.cnyToKzt?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                style = MaterialTheme.typography.titleLarge,
                color = BrandColors.Ink,
            )
            Text("KZT per 1 CNY", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
        }
    }
}

@Composable
private fun CarouselSection(
    title: String,
    subtitle: String,
    items: List<ServiceItem>,
    onMore: () -> Unit,
    onOpenItem: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SectionHeader(title, subtitle = subtitle, actionText = "See all", onAction = onMore)
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.page, vertical = Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(items, key = { it.id }) { item ->
                ServiceCompactCard(item, onClick = { onOpenItem(item.id) })
            }
        }
    }
}

@Composable
private fun HotCities(selected: City, onSelect: (City) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        SectionHeader("Popular Cities in Central Asia", subtitle = "Phase 1 covers Kazakhstan")
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.page),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(City.entries) { city ->
                Box(
                    Modifier
                        .width(150.dp)
                        .aspectRatio(3f / 4f)
                        .clip(Radius.Large)
                        .clickable(enabled = city.available) { onSelect(city) },
                ) {
                    RemoteImage(city.imageUrl, city.zh, Modifier.fillMaxSize())
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.65f))),
                    )
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(Spacing.md),
                    ) {
                        Text(city.zh, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            when {
                                city == selected -> "Current"
                                city.available -> "Available"
                                else -> "Coming soon"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                    if (city == selected) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(Spacing.sm)
                                .size(8.dp)
                                .background(BrandColors.Red, CircleShape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountriesEntry(onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .background(BrandColors.RedTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Public, null, tint = BrandColors.Red) }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text("Central Asia at a Glance", style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                Text("Capitals, population and more · World Bank data", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary)
        }
    }
}

@Composable
private fun LocalServiceRow(item: ServiceItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.page, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ServiceItemImage(
            item,
            Modifier
                .size(64.dp)
                .clip(Radius.Medium),
        )
        Spacer(Modifier.width(Spacing.md))
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall, color = BrandColors.Ink)
            Text(
                item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary)
    }
}

@Composable
private fun CustomerServiceCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Need help?", style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                Spacer(Modifier.height(2.dp))
                Text("Tell us what you need and an advisor will follow up", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            }
            PrimaryButton(text = "Customer Service", onClick = onClick)
        }
    }
}
