package com.example.flagguessing.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flagguessing.model.Country

@Composable
fun WorldMapHighlightView(
    targetCountry: Country,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val state = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 4f)
        offset += offsetChange
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .transformable(state = state),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            val width = size.width
            val height = size.height

            val neutralColor = Color(0xFFCFD8DC)
            val highlightColor = Color(0xFF4A4A4A) // Dark Gray Accent
            val targetId = targetCountry.id.lowercase()

            // North America
            val naPath = Path().apply {
                moveTo(width * 0.15f, height * 0.25f)
                lineTo(width * 0.35f, height * 0.2f)
                lineTo(width * 0.4f, height * 0.5f)
                lineTo(width * 0.2f, height * 0.55f)
                close()
            }
            drawPath(path = naPath, color = if (targetId == "us" || targetId == "ca" || targetId == "mx") highlightColor else neutralColor)

            // South America
            val saPath = Path().apply {
                moveTo(width * 0.3f, height * 0.6f)
                lineTo(width * 0.42f, height * 0.65f)
                lineTo(width * 0.38f, height * 0.9f)
                lineTo(width * 0.28f, height * 0.8f)
                close()
            }
            drawPath(path = saPath, color = if (targetId == "br" || targetId == "ar" || targetId == "co") highlightColor else neutralColor)

            // Europe
            val euPath = Path().apply {
                moveTo(width * 0.48f, height * 0.22f)
                lineTo(width * 0.58f, height * 0.2f)
                lineTo(width * 0.55f, height * 0.38f)
                lineTo(width * 0.46f, height * 0.35f)
                close()
            }
            drawPath(path = euPath, color = if (targetId == "fr" || targetId == "de" || targetId == "gb" || targetId == "it" || targetId == "es") highlightColor else neutralColor)

            // Africa
            val afPath = Path().apply {
                moveTo(width * 0.48f, height * 0.42f)
                lineTo(width * 0.60f, height * 0.45f)
                lineTo(width * 0.56f, height * 0.78f)
                lineTo(width * 0.44f, height * 0.7f)
                close()
            }
            drawPath(path = afPath, color = if (targetId == "eg" || targetId == "za" || targetId == "ng") highlightColor else neutralColor)

            // Asia
            val asPath = Path().apply {
                moveTo(width * 0.6f, height * 0.18f)
                lineTo(width * 0.88f, height * 0.2f)
                lineTo(width * 0.85f, height * 0.6f)
                lineTo(width * 0.58f, height * 0.45f)
                close()
            }
            drawPath(path = asPath, color = if (targetId == "jp" || targetId == "cn" || targetId == "in") highlightColor else neutralColor)

            // Oceania / Australia
            val ocPath = Path().apply {
                moveTo(width * 0.78f, height * 0.7f)
                lineTo(width * 0.9f, height * 0.72f)
                lineTo(width * 0.88f, height * 0.9f)
                lineTo(width * 0.75f, height * 0.85f)
                close()
            }
            drawPath(path = ocPath, color = if (targetId == "au" || targetId == "nz") highlightColor else neutralColor)

            val targetPath = when (targetCountry.continent.lowercase()) {
                "north america" -> naPath
                "south america" -> saPath
                "europe" -> euPath
                "africa" -> afPath
                "asia" -> asPath
                else -> ocPath
            }
            drawPath(path = targetPath, color = Color.White, style = Stroke(width = 3f))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "📍 Pinch to Zoom & Pan",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
