package com.centralasia.app.ui.screens.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.AppChip
import com.centralasia.app.ui.components.AppSearchField
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.ServiceListCard
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Spacing

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                Modifier
                    .statusBarsPadding()
                    .padding(end = Spacing.page, top = Spacing.sm, bottom = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = BrandColors.Ink)
                }
                AppSearchField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = "Search translators, cars, properties or local services",
                    focusRequester = focusRequester,
                    onSearch = { keyboard?.hide() },
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            when {
                state.query.isBlank() -> item {
                    Column(Modifier.padding(horizontal = Spacing.page)) {
                        Text("Popular searches", style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                        FlowRow(
                            Modifier.padding(top = Spacing.md),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            viewModel.suggestions.forEach { word ->
                                AppChip(word, false, { viewModel.onQueryChange(word) })
                            }
                        }
                    }
                }
                state.results.isEmpty() -> item {
                    EmptyView(
                        title = "No services found for “${state.query}”",
                        message = "Try another keyword, or tell our customer service what you need",
                        icon = Icons.Outlined.SearchOff,
                    )
                }
                else -> {
                    item {
                        Text(
                            "${state.results.size} results",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.TextTertiary,
                            modifier = Modifier.padding(horizontal = Spacing.page),
                        )
                    }
                    items(state.results, key = { it.id }) { item ->
                        ServiceListCard(
                            item = item,
                            isFavorite = item.id in state.favoriteIds,
                            onClick = { onOpenItem(item.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(item) },
                            modifier = Modifier.padding(horizontal = Spacing.page),
                        )
                    }
                }
            }
        }
    }
}
