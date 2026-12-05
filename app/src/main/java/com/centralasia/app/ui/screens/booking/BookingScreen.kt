package com.centralasia.app.ui.screens.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.City
import com.centralasia.app.data.model.ServiceItem
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.common.Formatters
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.AppChip
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.FieldLabel
import com.centralasia.app.ui.components.FormTextField
import com.centralasia.app.ui.components.LoadingView
import com.centralasia.app.ui.components.PriceText
import com.centralasia.app.ui.components.PrimaryButton
import com.centralasia.app.ui.components.SelectField
import com.centralasia.app.ui.components.ServiceItemImage
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Spacing
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    onBack: () -> Unit,
    onViewRecords: (BookingKind) -> Unit,
    viewModel: BookingViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }

    val title = when {
        state.isEdit -> "Edit ${state.kind.label}"
        state.kind == BookingKind.BOOKING -> "Book a Service"
        else -> "Send an Inquiry"
    }

    Scaffold(
        containerColor = Color.White,
        topBar = { AppTopBar(title, onBack = onBack) },
        bottomBar = {
            if (!state.loading) {
                Surface(color = Color.White, shadowElevation = 8.dp) {
                    Column(
                        Modifier
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = Spacing.page, vertical = Spacing.md),
                    ) {
                        PrimaryButton(
                            text = if (state.isEdit) "Save changes" else "Submit ${state.kind.label}",
                            onClick = viewModel::submit,
                            loading = state.submitting,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        },
    ) { padding ->
        if (state.loading) {
            LoadingView(Modifier.padding(padding))
            return@Scaffold
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page, vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            state.item?.let { SelectedItemCard(it) }

            SelectField(
                label = "Service type",
                value = state.serviceType,
                placeholder = "Choose a ${state.category.title} type",
                options = state.category.subCategories,
                onSelect = viewModel::onServiceType,
                error = state.errors[BookingField.SERVICE_TYPE],
            )

            Column {
                FieldLabel("City")
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    City.serviceCities.forEach { city ->
                        AppChip(city.zh, state.city == city, { viewModel.onCity(city) })
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                SelectField(
                    label = "Service date",
                    value = state.date,
                    placeholder = "Choose a date",
                    onClick = { showDatePicker = true },
                    error = state.errors[BookingField.DATE],
                    modifier = Modifier.weight(1f),
                )
                SelectField(
                    label = "Date & time",
                    value = state.time,
                    placeholder = "Choose a time",
                    options = viewModel.timeOptions,
                    onSelect = viewModel::onTime,
                    error = state.errors[BookingField.TIME],
                    modifier = Modifier.weight(1f),
                )
            }

            FormTextField(
                label = "Location",
                value = state.location,
                onValueChange = viewModel::onLocation,
                placeholder = "e.g. Almaty International Airport / hotel name",
                error = state.errors[BookingField.LOCATION],
            )
            FormTextField(
                label = "Requirements (optional)",
                value = state.requirement,
                onValueChange = viewModel::onRequirement,
                placeholder = "Number of people, luggage, language, itinerary or other needs",
                singleLine = false,
                minLines = 3,
            )
            FormTextField(
                label = "Contact name",
                value = state.contactName,
                onValueChange = viewModel::onContactName,
                placeholder = "Your name",
                error = state.errors[BookingField.CONTACT_NAME],
            )
            FormTextField(
                label = "Contact",
                value = state.contactPhone,
                onValueChange = viewModel::onContactPhone,
                placeholder = "Phone number or WeChat ID",
                keyboardType = KeyboardType.Phone,
                error = state.errors[BookingField.CONTACT_PHONE],
            )
            Text(
                "Submitting creates a ${state.kind.label.lowercase()} record. Our team will confirm it manually; nothing is charged before confirmation.",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextTertiary,
            )
            Spacer(Modifier.height(Spacing.md))
        }
    }

    if (showDatePicker) {
        val today = remember { LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
        val dateState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= today
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { viewModel.onDate(Formatters.utcDate(it)) }
                    showDatePicker = false
                }) { Text("OK", color = BrandColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = BrandColors.TextSecondary) }
            },
            colors = DatePickerDefaults.colors(containerColor = Color.White),
        ) {
            DatePicker(
                state = dateState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    selectedDayContainerColor = BrandColors.Red,
                    todayDateBorderColor = BrandColors.Red,
                    todayContentColor = BrandColors.Red,
                ),
            )
        }
    }

    // Submit feedback
    state.submittedId?.let { id ->
        AlertDialog(
            onDismissRequest = onBack,
            containerColor = Color.White,
            icon = { Icon(Icons.Outlined.CheckCircle, null, tint = BrandColors.Success) },
            title = { Text(if (state.isEdit) "Changes saved" else "Submitted") },
            text = {
                Text(
                    "${state.kind.label} #$id\nOur team will contact you soon to confirm the time and details.",
                    color = BrandColors.TextSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = { onViewRecords(state.kind) }) { Text("View my ${state.kind.label.lowercase()}s", color = BrandColors.Red) }
            },
            dismissButton = {
                TextButton(onClick = onBack) { Text("Done", color = BrandColors.TextSecondary) }
            },
        )
    }
}

@Composable
private fun SelectedItemCard(item: ServiceItem) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            ServiceItemImage(
                item,
                Modifier
                    .size(64.dp)
                    .clip(Radius.Medium),
                avatarSize = 40.dp,
            )
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = BrandColors.Ink)
                Text("${item.category.title} · ${item.city.zh}", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
                PriceText(item)
            }
        }
    }
}
