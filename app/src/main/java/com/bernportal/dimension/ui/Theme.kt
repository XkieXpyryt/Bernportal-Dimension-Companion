@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.bernportal.dimension.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bernportal.dimension.engine.Bible
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val Navy = Color(0xFF0A1433)
val NavyDeep = Color(0xFF060C22)
val NavyCard = Color(0xFF14204A)
val Gold = Color(0xFFE7B84A)
val GoldLight = Color(0xFFF6DB8C)
val WarmWhite = Color(0xFFFFF8EC)
val Violet = Color(0xFF7B5CD6)
val Sunrise = Color(0xFFF2994A)
val Muted = Color(0xFFB9C0D9)
val Danger = Color(0xFFE5675C)
val Ok = Color(0xFF5BC489)

val BgBrush = Brush.verticalGradient(listOf(NavyDeep, Navy, Color(0xFF1B1550)))
val GoldBrush = Brush.linearGradient(listOf(GoldLight, Gold, Color(0xFFB8862B)))
val CardBrush = Brush.linearGradient(listOf(Color(0xFF1A2860), Color(0xFF15204C), Color(0xFF231A5C)))

private val Serif = FontFamily.Serif

val BdcTypography = Typography(
    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = GoldLight),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = WarmWhite),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, color = WarmWhite),
    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, color = WarmWhite),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = WarmWhite),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, color = WarmWhite),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp, color = WarmWhite),
    labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
)

@Composable
fun BdcTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold, onPrimary = NavyDeep, secondary = Violet, onSecondary = WarmWhite, tertiary = Sunrise,
            background = Navy, onBackground = WarmWhite, surface = NavyCard, onSurface = WarmWhite,
            surfaceVariant = Color(0xFF1E2A5A), onSurfaceVariant = Muted, error = Danger, outline = Color(0xFF3A4780),
            primaryContainer = Color(0xFF3A2E10), onPrimaryContainer = GoldLight, secondaryContainer = Color(0xFF2E2462), onSecondaryContainer = WarmWhite,
        ),
        typography = BdcTypography,
        content = content
    )
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val m = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
    Card(
        modifier = if (onClick != null) m.clickable { onClick() } else m,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent, contentColor = WarmWhite),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(Gold.copy(alpha = .55f), Violet.copy(alpha = .35f), Gold.copy(alpha = .15f)))),
    ) {
        Box(Modifier.fillMaxWidth().background(CardBrush).padding(16.dp)) { content() }
    }
}

@Composable
fun IconBadge(icon: ImageVector, tint: Color = Gold, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Brush.radialGradient(listOf(tint.copy(alpha = .45f), tint.copy(alpha = .12f)))),
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.55).dp)) }
}

@Composable
fun SectionTitle(text: String, sub: String? = null) {
    Column(Modifier.padding(top = 8.dp, bottom = 4.dp)) {
        Text(text, style = MaterialTheme.typography.titleLarge, color = GoldLight)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodyMedium, color = Muted)
    }
}

@Composable
fun Para(text: String, color: Color = WarmWhite) = Text(text, style = MaterialTheme.typography.bodyLarge, color = color)

@Composable
fun Small(text: String, color: Color = Muted) = Text(text, style = MaterialTheme.typography.bodyMedium, color = color)

@Composable
fun Bullets(items: List<String>, color: Color = WarmWhite) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { Row { Text("✦  ", color = Gold); Text(it, style = MaterialTheme.typography.bodyLarge, color = color) } }
    }
}

@Composable
fun WarningBox(text: String, color: Color = Sunrise) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(color.copy(alpha = .14f)).padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(Icons.Filled.Warning, null, tint = color, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = WarmWhite)
    }
}

@Composable
fun Chips(options: List<String>, selected: String, onSelect: (String) -> Unit, label: (String) -> String = { it }) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { o ->
            FilterChip(
                selected = o == selected, onClick = { onSelect(o) }, label = { Text(label(o)) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Gold, selectedLabelColor = NavyDeep, labelColor = WarmWhite)
            )
        }
    }
}

/** Shows exact KJV text for a reference (never paraphrased). */
@Composable
fun VerseBlock(ref: String, onOpen: ((String) -> Unit)? = null, maxChars: Int = 1200) {
    val text by produceState(initialValue = "", ref) {
        while (!Bible.loaded) kotlinx.coroutines.delay(150)
        value = withContext(Dispatchers.Default) { Bible.text(ref) }
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0x22E7B84A))
            .then(if (onOpen != null) Modifier.clickable { onOpen(ref) } else Modifier).padding(12.dp)
    ) {
        Text(if (text.isBlank()) "Loading Scripture…" else "“" + (if (text.length > maxChars) text.take(maxChars) + "…" else text) + "”",
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = Serif, fontStyle = FontStyle.Italic), color = WarmWhite)
        Spacer(Modifier.height(4.dp))
        Text("— $ref (${Bible.TRANSLATION})", style = MaterialTheme.typography.labelLarge, color = Gold)
    }
}

@Composable
fun Screen(padding: PaddingValues = PaddingValues(16.dp), content: LazyListScope.() -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = padding, verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

fun fmtDuration(ms: Long): String {
    val s = ms / 1000
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, sec) else String.format("%02d:%02d", m, sec)
}

fun fmtDate(t: Long, pattern: String = "EEE d MMM, HH:mm"): String = java.text.SimpleDateFormat(pattern, java.util.Locale.UK).format(java.util.Date(t))
