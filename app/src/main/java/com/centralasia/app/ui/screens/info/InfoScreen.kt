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
                DemoDataNotice(Modifier.fillMaxWidth(), text = "本页为原型占位文本，正式版本以法务审核后的文本为准。")
            }
        }
    }
}

private fun sectionsFor(doc: InfoDoc): List<Pair<String, String>> = when (doc) {
    InfoDoc.ABOUT -> listOf(
        "品牌定位" to "中亚易行（CENTRAL ASIA）是连接中国用户与中亚本地优质服务资源的数字化平台，让语言沟通、商务出行、本地生活及资源对接变得更加简单。",
        "核心服务" to "专业翻译 · 品牌车队 · 精选房产 · 本地服务",
        "服务范围" to "第一阶段重点服务哈萨克斯坦阿拉木图与阿斯塔纳，后续逐步拓展至中亚其他城市。",
        "品牌理念" to "专业、可信赖、高效率、国际化。",
    )
    InfoDoc.AGREEMENT -> listOf(
        "1. 服务说明" to "平台提供服务信息展示与预约咨询对接。用户提交的预约与咨询需经平台客服人工确认后方可生效。",
        "2. 用户责任" to "用户应提供真实、准确的联系信息，并合理使用平台服务。",
        "3. 费用说明" to "页面展示的价格仅供参考，最终价格以客服确认为准。确认前不会产生任何费用。",
        "4. 协议变更" to "平台可根据业务发展更新本协议，更新后将在应用内公示。",
    )
    InfoDoc.PRIVACY -> listOf(
        "我们收集的信息" to "您在登录和预约时主动填写的昵称、联系方式、服务需求等信息。",
        "信息存储" to "当前版本中，上述信息仅保存在您的设备本地（Room 数据库与 DataStore），不会上传到服务器。",
        "网络请求" to "应用会向公开接口（Open-Meteo、ExchangeRate-API、World Bank）请求天气、汇率与国家数据，这些请求不包含您的个人信息。",
        "您的权利" to "您可以随时在“我的预约 / 我的咨询”中修改或删除记录，或退出登录。",
    )
}
