package com.centralasia.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Radius
import com.centralasia.app.ui.theme.Spacing

/** Real search input (Listing, Search, Countries). */
@Composable
fun AppSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onSearch: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(Radius.Medium)
            .background(BrandColors.SurfaceMuted)
            .padding(start = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Spacing.sm))
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextTertiary)
            }
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = BrandColors.Ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(BrandColors.Red),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
            )
        }
        if (value.isNotEmpty()) {
            IconButton(onClick = { onValueChange("") }) {
                Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = BrandColors.TextTertiary, modifier = Modifier.size(18.dp))
            }
        } else {
            Spacer(Modifier.width(Spacing.md))
        }
    }
}

/** Non-editable search bar on Home that opens the Search screen. */
@Composable
fun SearchEntry(placeholder: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(Radius.Medium)
            .background(BrandColors.SurfaceMuted)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Spacing.sm))
        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextTertiary)
    }
}

/** Single selectable chip (filters, city, time slots). */
@Composable
fun AppChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = Radius.Pill,
        color = if (selected) BrandColors.RedTint else Color.White,
        border = BorderStroke(1.dp, if (selected) BrandColors.Red.copy(alpha = 0.4f) else BrandColors.Divider),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = when {
                !enabled -> BrandColors.TextTertiary
                selected -> BrandColors.Red
                else -> BrandColors.TextSecondary
            },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

/** Horizontally scrolling chip row with a "All" option (value = null). */
@Composable
fun <T> ChipRow(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    allLabel: String? = "All",
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.page),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        if (allLabel != null) {
            item { AppChip(allLabel, selected == null, { onSelect(null) }) }
        }
        items(options) { option ->
            AppChip(label(option), selected == option, { onSelect(option) })
        }
    }
}

private val fieldColors
    @Composable get() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandColors.Ink,
        unfocusedBorderColor = BrandColors.Divider,
        errorBorderColor = BrandColors.Error,
        cursorColor = BrandColors.Red,
        focusedLabelColor = BrandColors.Ink,
        unfocusedContainerColor = Color.White,
        focusedContainerColor = Color.White,
    )

/** Form text field with label, error message and consistent styling. */
@Composable
fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(modifier.fillMaxWidth()) {
        FieldLabel(label)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            placeholder = placeholder?.let { { Text(it, color = BrandColors.TextTertiary) } },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = singleLine,
            minLines = minLines,
            shape = Radius.Medium,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            colors = fieldColors,
        )
    }
}

/** Read-only field that opens a dropdown or a dialog when tapped. */
@Composable
fun SelectField(
    label: String,
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    options: List<String>? = null,
    onSelect: (String) -> Unit = {},
    onClick: (() -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth()) {
        FieldLabel(label)
        Box {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(placeholder, color = BrandColors.TextTertiary) },
                trailingIcon = { Icon(Icons.Outlined.KeyboardArrowDown, null, tint = BrandColors.TextTertiary) },
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                singleLine = true,
                shape = Radius.Medium,
                textStyle = MaterialTheme.typography.bodyMedium,
                colors = fieldColors,
            )
            // Transparent overlay captures the tap (read-only text fields swallow clicks).
            Box(
                Modifier
                    .matchParentSize()
                    .padding(bottom = if (error != null) 20.dp else 0.dp)
                    .clip(Radius.Medium)
                    .clickable {
                        if (onClick != null) onClick() else expanded = true
                    },
            )
            if (options != null) {
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onSelect(option)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = BrandColors.Ink,
        modifier = Modifier.padding(bottom = 6.dp),
    )
}
