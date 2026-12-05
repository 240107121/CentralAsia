package com.centralasia.app.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.FormTextField
import com.centralasia.app.ui.components.FullWidthPrimaryButton
import com.centralasia.app.ui.navigation.InfoDoc
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Sizes
import com.centralasia.app.ui.theme.Spacing

/** Pure-white login: centred avatar, nickname field, one button, agreements at the bottom. */
@Composable
fun LoginScreen(
    onClose: () -> Unit,
    onOpenInfo: (InfoDoc) -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) onClose()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        IconButton(onClick = onClose, modifier = Modifier.padding(Spacing.sm)) {
            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = BrandColors.Ink)
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(Sizes.avatarLarge)
                    .background(BrandColors.SurfaceMuted, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Person, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(Spacing.lg))
            Text("Welcome to Central Asia", style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink)
            Spacer(Modifier.height(Spacing.xs))
            Text("Making travel and business in Central Asia simple", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
            Spacer(Modifier.height(Spacing.xxl))
            FormTextField(
                label = "Nickname",
                value = state.nickname,
                onValueChange = viewModel::onNicknameChange,
                placeholder = "Enter a nickname (max ${LoginViewModel.MAX_LENGTH} characters)",
            )
            Spacer(Modifier.height(Spacing.lg))
            FullWidthPrimaryButton(text = "Log in", onClick = viewModel::login)
            Box(Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                state.error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = BrandColors.Error, textAlign = TextAlign.Center)
                }
            }
        }
        // Agreements
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Checkbox(
                checked = state.agreed,
                onCheckedChange = viewModel::onAgreeChange,
                colors = CheckboxDefaults.colors(checkedColor = BrandColors.Red),
            )
            Text("I have read and agree to the ", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            Text(
                "Terms of Service",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.Red,
                modifier = Modifier.clickable { onOpenInfo(InfoDoc.AGREEMENT) },
            )
            Text(" and ", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
            Text(
                "Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.Red,
                modifier = Modifier.clickable { onOpenInfo(InfoDoc.PRIVACY) },
            )
        }
    }
}
