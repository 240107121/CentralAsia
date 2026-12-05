package com.centralasia.app.ui.screens.info

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.centralasia.app.ui.components.AppTopBar
import com.centralasia.app.ui.components.BrandLogo
import com.centralasia.app.ui.components.DemoDataNotice
import com.centralasia.app.ui.navigation.InfoDoc
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.Spacing

/** User agreement / privacy policy / about us. Legal texts are placeholders until reviewed. */
@Composable
fun InfoScreen(doc: InfoDoc, onBack: () -> Unit) {
    Scaffold(containerColor = Color.White, topBar = { AppTopBar(doc.title, onBack = onBack) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.page, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (doc == InfoDoc.ABOUT) {
                BrandLogo(Modifier.align(Alignment.CenterHorizontally).padding(vertical = Spacing.xl))
            }
            sectionsFor(doc).forEach { (title, body) ->
                Text(title, style = MaterialTheme.typography.titleMedium, color = BrandColors.Ink)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                Spacer(Modifier.height(Spacing.xs))
            }
            if (doc != InfoDoc.ABOUT) {
                DemoDataNotice(Modifier.fillMaxWidth(), text = "This page is placeholder text for the prototype. The final version will be reviewed by legal.")
            }
        }
    }
}

private fun sectionsFor(doc: InfoDoc): List<Pair<String, String>> = when (doc) {
    InfoDoc.ABOUT -> listOf(
        "Brand" to "Central Asia connects Chinese travellers with trusted local services in Central Asia, making communication, business travel, daily life and local connections simpler.",
        "Core services" to "Translation · Fleet · Properties · Local Services",
        "Coverage" to "Phase 1 focuses on Almaty and Astana in Kazakhstan, expanding to other Central Asian cities later.",
        "Values" to "Professional, trustworthy, efficient, international.",
    )
    InfoDoc.AGREEMENT -> listOf(
        "1. Services" to "The platform shows service information and handles booking and inquiry requests. Requests become valid only after our team confirms them manually.",
        "2. User responsibilities" to "Users should provide real and accurate contact details and use the platform reasonably.",
        "3. Pricing" to "Prices shown are for reference only; the final price is confirmed by our team. Nothing is charged before confirmation.",
        "4. Changes" to "We may update these terms as the service grows; updates will be announced in the app.",
    )
    InfoDoc.PRIVACY -> listOf(
        "Information we collect" to "The nickname, contact details and service needs you enter when logging in or booking.",
        "Storage" to "In this version, this information is stored only on your device (Room database and DataStore) and is never uploaded to a server.",
        "Network requests" to "The app requests weather, exchange-rate and country data from public APIs (Open-Meteo, ExchangeRate-API, World Bank). These requests contain no personal information.",
        "Your rights" to "You can edit or delete your records in “My Bookings / My Inquiries” at any time, or log out.",
    )
}
