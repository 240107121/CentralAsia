package com.centralasia.app.ui.screens.profile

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centralasia.app.data.model.BookingKind
import com.centralasia.app.data.model.City
import com.centralasia.app.ui.AppViewModelProvider
import com.centralasia.app.ui.components.AppCard
import com.centralasia.app.ui.components.CustomerServiceDialog
import com.centralasia.app.ui.components.HorizontalDividerLine
import com.centralasia.app.ui.components.InitialsAvatar
import com.centralasia.app.ui.components.SecondaryButton
import com.centralasia.app.ui.navigation.InfoDoc
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Sizes
import com.centralasia.app.ui.theme.Spacing

@Composable
fun ProfileScreen(
    onLogin: () -> Unit,
    onOpenRecords: (BookingKind) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenInfo: (InfoDoc) -> Unit,
    onConsult: () -> Unit,
    onOpenBackgroundTasks: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    var showService by remember { mutableStateOf(false) }
    var showCity by remember { mutableStateOf(false) }
    var showLanguage by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }

    Scaffold(containerColor = Color.White) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            // Header: avatar + nickname (or login prompt)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !prefs.isLoggedIn, onClick = onLogin)
                    .padding(vertical = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (prefs.isLoggedIn) {
                    InitialsAvatar(prefs.nickname!!.take(1), Sizes.avatarMedium + 8.dp)
                } else {
                    Box(
                        Modifier
                            .size(Sizes.avatarMedium + 8.dp)
                            .background(BrandColors.SurfaceMuted, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Outlined.Person, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(32.dp)) }
                }
                Spacer(Modifier.width(Spacing.lg))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (prefs.isLoggedIn) prefs.nickname!! else "点击登录",
                        style = MaterialTheme.typography.headlineSmall,
                        color = BrandColors.Ink,
                    )
                    Text(
                        if (prefs.isLoggedIn) "欢迎使用中亚易行" else "登录后同步您的预约与收藏",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandColors.TextSecondary,
                    )
                }
                if (!prefs.isLoggedIn) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary)
            }

            // Counters
            AppCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(vertical = Spacing.lg)) {
                    Counter("我的预约", state.bookingCount, Modifier.weight(1f)) { onOpenRecords(BookingKind.BOOKING) }
                    Counter("我的咨询", state.consultCount, Modifier.weight(1f)) { onOpenRecords(BookingKind.CONSULT) }
                    Counter("我的收藏", state.favoriteCount, Modifier.weight(1f), onOpenFavorites)
                }
            }

            MenuGroup {
                MenuItem(Icons.Outlined.CalendarMonth, "我的预约") { onOpenRecords(BookingKind.BOOKING) }
                MenuItem(Icons.Outlined.QuestionAnswer, "我的咨询") { onOpenRecords(BookingKind.CONSULT) }
                MenuItem(Icons.Outlined.FavoriteBorder, "我的收藏", onClick = onOpenFavorites)
            }

            MenuGroup {
                MenuItem(Icons.Outlined.LocationOn, "默认城市", value = prefs.city.zh) { showCity = true }
                MenuItem(Icons.Outlined.Language, "语言", value = "简体中文") { showLanguage = true }
                MenuItem(Icons.Outlined.Sync, "后台任务", value = "同步与提醒", onClick = onOpenBackgroundTasks)
                MenuItem(Icons.Outlined.SupportAgent, "联系客服") { showService = true }
            }

            MenuGroup {
                MenuItem(Icons.Outlined.Description, InfoDoc.AGREEMENT.title) { onOpenInfo(InfoDoc.AGREEMENT) }
                MenuItem(Icons.Outlined.Shield, InfoDoc.PRIVACY.title) { onOpenInfo(InfoDoc.PRIVACY) }
                MenuItem(Icons.Outlined.Info, InfoDoc.ABOUT.title) { onOpenInfo(InfoDoc.ABOUT) }
            }

            if (prefs.isLoggedIn) {
                SecondaryButton("退出登录", onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth())
            }
            Text(
                "中亚易行 · CENTRAL ASIA  v1.0",
                style = MaterialTheme.typography.bodySmall,
                color = BrandColors.TextTertiary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (showService) CustomerServiceDialog(onDismiss = { showService = false }, onSubmitConsultation = onConsult)

    if (showCity) {
        ChoiceDialog(
            title = "默认城市",
            options = City.entries.map { it.zh to it.available },
            selected = prefs.city.zh,
            onSelect = { name ->
                City.entries.firstOrNull { it.zh == name }?.let(viewModel::setCity)
                showCity = false
            },
            onDismiss = { showCity = false },
            disabledSuffix = "（即将开通）",
        )
    }

    if (showLanguage) {
        // Architecture is ready for more locales (values-en / values-ru / values-kk);
        // phase 1 only ships Simplified Chinese.
        ChoiceDialog(
            title = "语言",
            options = listOf("简体中文" to true, "English" to false, "Русский" to false, "Қазақша" to false),
            selected = "简体中文",
            onSelect = { showLanguage = false },
            onDismiss = { showLanguage = false },
            disabledSuffix = "（即将支持）",
        )
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            containerColor = Color.White,
            title = { Text("退出登录") },
            text = { Text("退出后本机保存的预约与收藏仍会保留。", color = BrandColors.TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logout()
                    confirmLogout = false
                }) { Text("退出", color = BrandColors.Red) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("取消", color = BrandColors.TextSecondary) } },
        )
    }
}

@Composable
private fun Counter(label: String, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", style = MaterialTheme.typography.headlineSmall, color = BrandColors.Ink)
        Text(label, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextSecondary)
    }
}

@Composable
private fun MenuGroup(content: @Composable () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) { content() }
}

@Composable
private fun MenuItem(icon: ImageVector, title: String, value: String? = null, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = BrandColors.Ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(Spacing.md))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = BrandColors.Ink, modifier = Modifier.weight(1f))
        if (value != null) {
            Text(value, style = MaterialTheme.typography.bodySmall, color = BrandColors.TextTertiary)
            Spacer(Modifier.width(Spacing.xs))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = BrandColors.TextTertiary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<Pair<String, Boolean>>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    disabledSuffix: String,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title) },
        text = {
            Column {
                options.forEachIndexed { index, (name, enabled) ->
                    if (index > 0) HorizontalDividerLine()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable(enabled = enabled) { onSelect(name) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = name == selected,
                            onClick = if (enabled) ({ onSelect(name) }) else null,
                            enabled = enabled,
                            colors = RadioButtonDefaults.colors(selectedColor = BrandColors.Red),
                        )
                        Text(
                            if (enabled) name else name + disabledSuffix,
                            color = if (enabled) BrandColors.Ink else BrandColors.TextTertiary,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("关闭", color = BrandColors.TextSecondary) } },
    )
}
