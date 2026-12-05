package com.centralasia.app.ui.screens.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.local.BookingEntity
import com.centralasia.app.data.model.BookingStatus
import com.centralasia.app.data.model.City
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.EmptyView
import com.centralasia.app.ui.components.HorizontalDividerLine
import com.centralasia.app.ui.components.InfoRow
import com.centralasia.app.ui.components.LoadingView
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip

@Composable
fun RecordsScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onBrowse: () -> Unit,
    viewModel: RecordsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDelete by remember { mutableStateOf<BookingEntity?>(null) }
    val label = viewModel.kind.label

    Scaffold(containerColor = Color.White, topBar = { AppTopBar("My ${label}s", onBack = onBack) }) { padding ->
        when {
            state.loading -> LoadingView(Modifier.padding(padding))
            state.records.isEmpty() -> EmptyView(
                title = "No ${label.lowercase()} records yet",
                message = "Your submitted ${label.lowercase()}s are saved here, even after you close the app",
                icon = Icons.Outlined.CalendarMonth,
                actionText = "Browse services",
                onAction = onBrowse,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = Spacing.page, vertical = Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                items(state.records, key = { it.id }) { record ->
                    RecordCard(
                        record = record,
                        onEdit = { onEdit(record.id) },
                        onCancel = { viewModel.cancel(record.id) },
                        onDelete = { pendingDelete = record },
                    )
                }
            }
        }
    }

    pendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Color.White,
            title = { Text("Delete record") },
            text = { Text("Delete ${label.lowercase()} record #${record.id}? This cannot be undone.", color = BrandColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.delete(record.id)
                    pendingDelete = null
                }) { Text("Delete", color = BrandColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel", color = BrandColors.TextSecondary) }
            },
        )
    }
}

@Composable
private fun RecordCard(record: BookingEntity, onEdit: () -> Unit, onCancel: () -> Unit, onDelete: () -> Unit) {
    val status = BookingStatus.fromName(record.status)
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Spacing.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(record.serviceType, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink, modifier = Modifier.weight(1f))
                StatusBadge(status)
            }
            record.itemTitle?.let {
                Spacer(Modifier.height(2.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            }
            Spacer(Modifier.height(Spacing.sm))
            InfoRow("City", City.fromKey(record.city)?.zh ?: record.city)
            InfoRow("Date & time", "${record.date}  ${record.time}")
            InfoRow("Location", record.location)
            if (record.requirement.isNotBlank()) InfoRow("Requirements", record.requirement)
            InfoRow("Contact", "${record.contactName} · ${record.contactPhone}")
            Spacer(Modifier.height(Spacing.sm))
            HorizontalDividerLine()
            Row(Modifier.fillMaxWidth().padding(top = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "No. #${record.id} · ${Formatters.dateTime(record.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = BrandColors.TextTertiary,
                    modifier = Modifier.weight(1f),
                )
                if (status == BookingStatus.PENDING) {
                    TextButton(onClick = onEdit) { Text("Edit", color = BrandColors.Ink) }
                    TextButton(onClick = onCancel) { Text("Cancel", color = BrandColors.TextSecondary) }
                }
                TextButton(onClick = onDelete) { Text("Delete", color = BrandColors.Red) }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: BookingStatus) {
    val (bg, fg) = when (status) {
        BookingStatus.PENDING -> BrandColors.WarningTint to BrandColors.Warning
        BookingStatus.CONFIRMED -> BrandColors.SuccessTint to BrandColors.Success
        BookingStatus.CANCELLED -> BrandColors.SurfaceMuted to BrandColors.TextTertiary
    }
    Text(
        status.label,
        style = MaterialTheme.typography.labelMedium,
        color = fg,
        modifier = Modifier
            .clip(Radius.Small)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
