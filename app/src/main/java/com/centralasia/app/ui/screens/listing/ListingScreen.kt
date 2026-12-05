package com.centralasia.app.ui.screens.listing

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.SortOrder
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.AppSearchField
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.ChipRow
import com.centralasia.app.ui.components.DemoDataNotice
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.ServiceListCard
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Spacing

@Composable
fun ListingScreen(
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    viewModel: ListingViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.White, topBar = { AppTopBar(state.category.title, onBack = onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                AppSearchField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = "Search in ${state.category.title}",
                    modifier = Modifier.padding(horizontal = Spacing.page),
                )
            }
            item {
                ChipRow(
                    options = City.serviceCities,
                    selected = state.city,
                    label = { it.zh },
                    onSelect = viewModel::onCityChange,
                    allLabel = "All cities",
                )
            }
            item {
                ChipRow(
                    options = state.category.subCategories,
                    selected = state.tag,
                    label = { it },
                    onSelect = viewModel::onTagChange,
                    allLabel = "All types",
                )
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.page),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${state.items.size} items",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandColors.TextTertiary,
                        modifier = Modifier.weight(1f),
                    )
                    SortSelector(state.sortOrder, viewModel::onSortChange)
                }
            }
            if (state.items.isEmpty()) {
                item {
                    EmptyView(
                        title = "No matching services",
                        message = "Try another city or type, or clear the filters",
                        icon = Icons.Outlined.SearchOff,
                        actionText = if (state.hasFilters) "Clear filters" else null,
                        onAction = viewModel::clearFilters,
                    )
                }
            } else {
                items(state.items, key = { it.id }) { item ->
                    ServiceListCard(
                        item = item,
                        isFavorite = item.id in state.favoriteIds,
                        onClick = { onOpenItem(item.id) },
                        onToggleFavorite = { viewModel.toggleFavorite(item) },
                        modifier = Modifier.padding(horizontal = Spacing.page),
                    )
                }
            }
            item { DemoDataNotice(Modifier.padding(horizontal = Spacing.page)) }
        }
    }
}

@Composable
private fun SortSelector(current: SortOrder, onChange: (SortOrder) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(Radius.Small)
                .clickable { expanded = true }
                .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Outlined.Sort, null, tint = BrandColors.TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(current.label, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.entries.forEach { order ->
                DropdownMenuItem(
                    text = { Text(order.label) },
                    trailingIcon = {
                        if (order == current) Icon(Icons.Outlined.Check, null, tint = BrandColors.Red)
                    },
                    onClick = {
                        onChange(order)
                        expanded = false
                    },
                )
            }
        }
    }
}
