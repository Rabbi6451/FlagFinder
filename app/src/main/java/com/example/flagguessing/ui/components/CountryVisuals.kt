package com.example.flagguessing.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import com.example.flagguessing.model.Country

@Composable
fun CountryFlagImage(
    country: Country,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val cleanCode = country.id.lowercase().replace("-", "_")
        val localResId = rememberDrawableResId("ic_flag_$cleanCode")
            ?: rememberDrawableResId("flag_$cleanCode")
            ?: rememberDrawableResId(country.flagAssetName)
            ?: rememberDrawableResId("ic_${country.flagAssetName}")

        val flagUrl = "https://flagcdn.com/w320/${country.id.lowercase()}.png"

        AsyncImage(
            model = localResId ?: flagUrl,
            contentDescription = "${country.name} Flag",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun CountryMapImage(
    country: Country,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPrimaryError by remember(country) { mutableStateOf(false) }
    var isSecondaryError by remember(country) { mutableStateOf(false) }

    val cleanId = country.id.lowercase()
    val mapCode = cleanId.substringBefore("-")

    val primaryMapUrl = "https://raw.githubusercontent.com/djaiss/mapsicon/master/all/$mapCode/vector.svg"
    val secondaryMapUrl = "https://raw.githubusercontent.com/djaiss/mapsicon/master/all/$mapCode/preview.png"

    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                add(SvgDecoder.Factory())
            }
            .build()
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        when {
            !isPrimaryError -> {
                AsyncImage(
                    model = primaryMapUrl,
                    imageLoader = imageLoader,
                    contentDescription = "${country.name} Map Outline",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentScale = ContentScale.Fit,
                    onError = { isPrimaryError = true }
                )
            }
            !isSecondaryError -> {
                AsyncImage(
                    model = secondaryMapUrl,
                    contentDescription = "${country.name} Map Outline",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    contentScale = ContentScale.Fit,
                    onError = { isSecondaryError = true }
                )
            }
            else -> {
                ProceduralMapCanvas(country = country)
            }
        }
    }
}

@Composable
private fun rememberDrawableResId(resourceName: String?): Int? {
    if (resourceName.isNullOrEmpty()) return null
    return try {
        val field = com.example.flagguessing.R.drawable::class.java.getField(resourceName)
        field.getInt(null).takeIf { it != 0 }
    } catch (e: Exception) {
        null
    }
}

@Composable
private fun ProceduralMapCanvas(country: Country) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val path = Path().apply {
            moveTo(width * 0.25f, height * 0.2f)
            lineTo(width * 0.75f, height * 0.22f)
            lineTo(width * 0.82f, height * 0.65f)
            lineTo(width * 0.55f, height * 0.85f)
            lineTo(width * 0.2f, height * 0.65f)
            close()
        }
        drawPath(path = path, color = Color(0xFF37474F), style = Fill)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "📍 Outline: ${country.name}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
