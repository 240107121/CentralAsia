package com.centralasia.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.centralasia.app.ui.theme.BrandColors
import com.centralasia.app.ui.theme.CentralAsiaTheme

/**
 * Code-drawn version of the brand logo:
 * red vertical "C / A", an abstract Kazakh ram-horn (koshkar-muiz) ornament,
 * and a small "CENTRAL ASIA" line underneath.
 *
 * The final calligraphy artwork should come from a designer; when it is ready,
 * export it as a vector drawable and replace the body of this composable with an Image.
 */
@Composable
fun BrandLogo(modifier: Modifier = Modifier, glyphSize: Dp = 56.dp, showEnglish: Boolean = true) {
    val glyphStyle = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Black,
        fontSize = (glyphSize.value * 0.92f).sp,
        lineHeight = (glyphSize.value * 0.98f).sp,
        color = BrandColors.Red,
    )
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("C", style = glyphStyle)
                Text("A", style = glyphStyle)
            }
            KazakhOrnament(
                modifier = Modifier
                    .size(glyphSize * 0.42f)
                    .align(Alignment.TopEnd)
                    .offset(x = glyphSize * 0.36f, y = -(glyphSize * 0.06f)),
            )
        }
        if (showEnglish) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "CENTRAL ASIA",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                color = BrandColors.Red,
            )
        }
    }
}

/** Compact horizontal brand mark for the Home header. */
@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        val small = TextStyle(
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Black,
            fontSize = 17.sp,
            lineHeight = 18.sp,
            color = BrandColors.Red,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("C", style = small)
            Text("A", style = small)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text("Central Asia", style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink)
            Text(
                "TRAVEL · BUSINESS · LIFE",
                style = MaterialTheme.typography.labelSmall,
                color = BrandColors.Red,
            )
        }
    }
}

/** Abstract ram-horn motif common in Kazakh ornament, drawn as two mirrored curls. */
@Composable
fun KazakhOrnament(modifier: Modifier = Modifier, color: Color = BrandColors.Red) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        val path = Path().apply {
            // stem
            moveTo(p(12f, 22f).x, p(12f, 22f).y)
            lineTo(p(12f, 13f).x, p(12f, 13f).y)
            // left curl
            cubicTo(p(12f, 8f).x, p(12f, 8f).y, p(8f, 5f).x, p(8f, 5f).y, p(5f, 6f).x, p(5f, 6f).y)
            cubicTo(p(2f, 7f).x, p(2f, 7f).y, p(2.5f, 12f).x, p(2.5f, 12f).y, p(6f, 12f).x, p(6f, 12f).y)
            cubicTo(p(8f, 12f).x, p(8f, 12f).y, p(8.5f, 10f).x, p(8.5f, 10f).y, p(7f, 9f).x, p(7f, 9f).y)
            // right curl
            moveTo(p(12f, 13f).x, p(12f, 13f).y)
            cubicTo(p(12f, 8f).x, p(12f, 8f).y, p(16f, 5f).x, p(16f, 5f).y, p(19f, 6f).x, p(19f, 6f).y)
            cubicTo(p(22f, 7f).x, p(22f, 7f).y, p(21.5f, 12f).x, p(21.5f, 12f).y, p(18f, 12f).x, p(18f, 12f).y)
            cubicTo(p(16f, 12f).x, p(16f, 12f).y, p(15.5f, 10f).x, p(15.5f, 10f).y, p(17f, 9f).x, p(17f, 9f).y)
        }
        drawPath(path, color = color, style = Stroke(width = 1.8f * s, cap = StrokeCap.Round))
    }
}

@Preview(showBackground = true)
@Composable
private fun BrandLogoPreview() {
    CentralAsiaTheme { BrandLogo() }
}
