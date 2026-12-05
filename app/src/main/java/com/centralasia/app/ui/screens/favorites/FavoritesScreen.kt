package com.centralasia.app.ui.screens.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.ServiceCategory
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.ChipRow
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.LoadingView
import com.centralasia.app.ui.components.ServiceListCard
import com.centralasia.app.ui.theme.Spacing

@Composable
fun FavoritesScreen(
    onOpenItem: (String) -> Unit,
    onBrowse: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(containerColor = Color.White, topBar = { AppTopBar("My Favorites") }) { padding ->
        when {
            state.loading -> LoadingView(Modifier.padding(padding))
            state.totalCount == 0 -> EmptyView(
                title = "No favorites yet",
                message = "Tap ♡ on a service page to save it here for quick access",
                icon = Icons.Outlined.FavoriteBorder,
                actionText = "Browse services",
                onAction = onBrowse,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                item {
                    ChipRow(
                        options = ServiceCategory.entries.toList(),
                        selected = state.filter,
                        label = { it.title },
                        onSelect = viewModel::setFilter,
                    )
                }
                if (state.items.isEmpty()) {
                    item { EmptyView(title = "No favorites in this category") }
                }
                items(state.items, key = { it.id }) { item ->
                    ServiceListCard(
                        item = item,
                        isFavorite = true,
                        onClick = { onOpenItem(item.id) },
                        onToggleFavorite = { viewModel.remove(item) },
                        modifier = Modifier.padding(horizontal = Spacing.page),
                    )
                }
            }
        }
    }
}
