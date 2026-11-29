package com.centralasia.app.ui.screens.countries

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.Country
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.common.UiState
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.AppSearchField
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.ErrorView
import com.centralasia.app.ui.components.InfoRow
import com.centralasia.app.ui.components.LoadingView
import com.centralasia.app.ui.components.RemoteImage
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.ImageRatio
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Spacing

@Composable
fun CountriesScreen(
    onBack: () -> Unit,
    viewModel: CountriesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar("中亚五国概览", onBack = onBack) {
                IconButton(onClick = viewModel::load) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "刷新", tint = BrandColors.Ink)
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AppSearchField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "搜索国家或首都",
                modifier = Modifier.padding(horizontal = Spacing.page, vertical = Spacing.sm),
            )
            // One composable per UI state
            when (val s = state) {
                UiState.Loading -> LoadingView(text = "正在从世界银行获取数据…")
                is UiState.Error -> ErrorView(message = s.message, onRetry = viewModel::load)
                UiState.Empty -> EmptyView(
                    title = "没有匹配的国家",
                    message = if (query.isNotBlank()) "试试其他关键词" else "接口暂未返回数据",
                    icon = Icons.Outlined.SearchOff,
                    actionText = if (query.isNotBlank()) "清除搜索" else "重新加载",
                    onAction = { if (query.isNotBlank()) viewModel.onQueryChange("") else viewModel.load() },
                )
                is UiState.Success -> LazyColumn(
                    contentPadding = PaddingValues(horizontal = Spacing.page, vertical = Spacing.md),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    items(s.data, key = { it.iso2 }) { CountryCard(it) }
                    item {
                        Text(
                            "数据来源：World Bank Open Data API · 国旗：flagcdn.com",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandColors.TextTertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountryCard(country: Country) {
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Flag image URL → loaded with Coil
                RemoteImage(
                    url = country.flagUrl,
                    contentDescription = "${country.nameZh}国旗",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(54.dp)
                        .aspectRatio(ImageRatio.Flag)
                        .clip(Radius.Small)
                        .border(BorderStroke(1.dp, BrandColors.Divider), Radius.Small),
                )
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(country.nameZh, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                    Text(country.nameEn, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
                }
            }
            Spacer(Modifier.height(Spacing.sm))
            InfoRow("首都", country.capital.ifBlank { "—" })
            InfoRow(
                "人口",
                country.population?.let { "${Formatters.population(it)}（${country.populationYear} 年）" } ?: "—",
            )
            InfoRow("收入水平", country.incomeLevel.ifBlank { "—" })
        }
    }
}
