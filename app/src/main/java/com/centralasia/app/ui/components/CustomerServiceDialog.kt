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
        title = { Text("联系客服") },
        text = {
            Text(
                "在线客服与客服电话将在正式上线后开通。\n现在您可以提交一份咨询，平台客服会人工跟进并与您确认。",
                color = BrandColors.TextSecondary,
            )
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onSubmitConsultation()
            }) { Text("提交咨询", color = BrandColors.Red) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消", color = BrandColors.TextSecondary) }
        },
    )
}
