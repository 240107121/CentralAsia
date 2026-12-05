package com.centralasia.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.centralasia.app.ui.theme.BrandColors

/**
 * Customer-service entry. Phase 1 has no live chat or phone line yet, so the dialog
 * routes the user to the consultation form, which creates a record for manual follow-up.
 */
@Composable
fun CustomerServiceDialog(onDismiss: () -> Unit, onSubmitConsultation: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        icon = { Icon(Icons.Outlined.SupportAgent, null, tint = BrandColors.Red) },
        title = { Text("Customer Service") },
        text = {
            Text(
                "Live chat and phone support will be available after launch.\nFor now you can send an inquiry and our team will follow up with you.",
                color = BrandColors.TextSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onSubmitConsultation()
            }) { Text("Send an Inquiry", color = BrandColors.Red) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = BrandColors.TextSecondary) }
        },
    )
}
