package ir.unofficial.eitaaplus

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class PlusPalette(
    val id: String,
    val labelFa: String,
    val isLight: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceGlass: Color,
    val border: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentGlow: Color,
    val bubbleOutTop: Color,
    val bubbleOutBottom: Color,
    val bubbleIn: Color,
    val bubbleOutText: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
)

val ACCENT_SWATCHES = listOf(
    "#EA6A2A" to "نارنجی ایتا",
    "#D97706" to "کهربایی",
    "#0F766E" to "فیروزه‌ای",
    "#0284C7" to "آبی",
    "#E11D48" to "یاقوتی",
    "#00A884" to "زمرد",
    "#4F6EF7" to "کبالت",
    "#8B5CF6" to "بنفش",
)

object ThemeEngine {
    val skins: List<PlusPalette> = listOf(
        PlusPalette(
            id = "eitaa_warm_dark",
            labelFa = "شبانه گرم ایتا",
            isLight = false,
            bg = Color(0xFF131110),
            surface = Color(0xFF1C1816),
            surfaceElevated = Color(0xFF26201D),
            surfaceGlass = Color(0xF21C1816),
            border = Color(0xFF332B26),
            textPrimary = Color(0xFFF6F1EC),
            textMuted = Color(0xFFB3A499),
            accent = Color(0xFFEA6A2A),
            accentSoft = Color(0xFF3F2213),
            accentGlow = Color(0xFFFF8F57),
            bubbleOutTop = Color(0xFF9C4217),
            bubbleOutBottom = Color(0xFF7E3411),
            bubbleIn = Color(0xFF221D1A),
            bubbleOutText = Color(0xFFFFF8F4),
            danger = Color(0xFFF43F5E),
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
        ),
        PlusPalette(
            id = "eitaa_sand_light",
            labelFa = "ماسه روشن",
            isLight = true,
            bg = Color(0xFFFAF8F5),
            surface = Color(0xFFFFFFFF),
            surfaceElevated = Color(0xFFF3EFE9),
            surfaceGlass = Color(0xFAFFFFFF),
            border = Color(0xFFE6DFD5),
            textPrimary = Color(0xFF1E1916),
            textMuted = Color(0xFF6B5E55),
            accent = Color(0xFFD95B1A),
            accentSoft = Color(0xFFFCEADF),
            accentGlow = Color(0xFFEA6A2A),
            bubbleOutTop = Color(0xFFEA6A2A),
            bubbleOutBottom = Color(0xFFD15719),
            bubbleIn = Color(0xFFFFFFFF),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
        PlusPalette(
            id = "oled_pure",
            labelFa = "مشکی مطلق OLED",
            isLight = false,
            bg = Color(0xFF000000),
            surface = Color(0xFF0B0A0A),
            surfaceElevated = Color(0xFF161312),
            surfaceGlass = Color(0xF50B0A0A),
            border = Color(0xFF241F1D),
            textPrimary = Color(0xFFF8FAFC),
            textMuted = Color(0xFF968E88),
            accent = Color(0xFFEA6A2A),
            accentSoft = Color(0xFF381E12),
            accentGlow = Color(0xFFFF8F57),
            bubbleOutTop = Color(0xFF9E441A),
            bubbleOutBottom = Color(0xFF7D3311),
            bubbleIn = Color(0xFF141211),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFFB7185),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
        ),
        PlusPalette(
            id = "sepia_reader",
            labelFa = "مطالعه سپیا",
            isLight = true,
            bg = Color(0xFFF3EBD9),
            surface = Color(0xFFFBF6EA),
            surfaceElevated = Color(0xFFEBE0CB),
            surfaceGlass = Color(0xFAFBF6EA),
            border = Color(0xFFD9CCB3),
            textPrimary = Color(0xFF2B2118),
            textMuted = Color(0xFF726150),
            accent = Color(0xFFC25E00),
            accentSoft = Color(0xFFF5E2CC),
            accentGlow = Color(0xFFD97706),
            bubbleOutTop = Color(0xFFB45309),
            bubbleOutBottom = Color(0xFF92400E),
            bubbleIn = Color(0xFFFFFCF5),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFDC2626),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        ),
        PlusPalette(
            id = "slate_nordic",
            labelFa = "نوردیک تیره",
            isLight = false,
            bg = Color(0xFF11161D),
            surface = Color(0xFF18202A),
            surfaceElevated = Color(0xFF212B38),
            surfaceGlass = Color(0xF518202A),
            border = Color(0xFF2A3646),
            textPrimary = Color(0xFFF1F5F9),
            textMuted = Color(0xFF94A3B8),
            accent = Color(0xFFEA6A2A),
            accentSoft = Color(0xFF3A241A),
            accentGlow = Color(0xFFFF8F57),
            bubbleOutTop = Color(0xFFC2521D),
            bubbleOutBottom = Color(0xFF9E4014),
            bubbleIn = Color(0xFF1E2835),
            bubbleOutText = Color(0xFFFFFFFF),
            danger = Color(0xFFF43F5E),
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
        ),
    )

    fun paletteFor(id: String, accentHex: String = ""): PlusPalette {
        val mapped = when (id) {
            "editorial_paper" -> "sepia_reader"
            "atelier", "liquid_glass" -> "eitaa_warm_dark"
            "noir_oled" -> "oled_pure"
            "nordic_frost" -> "eitaa_sand_light"
            else -> id
        }
        val base = skins.find { it.id == mapped } ?: skins.first()
        if (accentHex.isBlank()) return base
        val acc = parseHexColor(accentHex, base.accent)
        val soft = if (base.isLight) acc.copy(alpha = 0.13f) else acc.copy(alpha = 0.20f)
        val outTop = if (base.isLight) acc else Color(
            red = (acc.red * 0.64f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.64f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.64f).coerceIn(0.05f, 0.9f),
        )
        val outBottom = if (base.isLight) Color(
            red = (acc.red * 0.85f).coerceIn(0.05f, 0.9f),
            green = (acc.green * 0.85f).coerceIn(0.05f, 0.9f),
            blue = (acc.blue * 0.85f).coerceIn(0.05f, 0.9f),
        ) else Color(
            red = (acc.red * 0.48f).coerceIn(0.04f, 0.85f),
            green = (acc.green * 0.48f).coerceIn(0.04f, 0.85f),
            blue = (acc.blue * 0.48f).coerceIn(0.04f, 0.85f),
        )
        return base.copy(
            accent = acc,
            accentSoft = soft,
            accentGlow = acc,
            bubbleOutTop = outTop,
            bubbleOutBottom = outBottom,
        )
    }

    fun <T> fastSpring(fastMotion: Boolean) = spring<T>(
        dampingRatio = if (fastMotion) 0.84f else Spring.DampingRatioNoBouncy,
        stiffness = if (fastMotion) 620f else 380f,
    )

    fun parseHexColor(hex: String, fallback: Color = Color(0xFFEA6A2A)): Color {
        return try {
            val cleaned = hex.removePrefix("#")
            val value = cleaned.toLong(16)
            if (cleaned.length == 6) Color(0xFF000000 or value) else Color(value)
        } catch (_: Throwable) {
            fallback
        }
    }
}

val APP_ICON_OPTIONS = listOf(
    "jewel" to "کهربایی اصلی",
    "obsidian" to "مشکی مات",
    "gold" to "طلایی",
    "glass" to "آبی روشن",
    "aurora" to "شفق",
    "mono" to "تک‌رنگ",
)

val WALLPAPER_OPTIONS = listOf(
    "clean_solid" to "ساده و تمیز",
    "soft_gradient" to "گرادیانت نرم",
    "dot_grid" to "نقطه‌چین مینیمال",
    "persian_girih" to "گره‌چینی ظریف",
)

@Composable
fun BrandEmblem(
    iconStyle: String,
    palette: PlusPalette,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
) {
    val (bgStart, bgEnd, strokeColor) = when (iconStyle) {
        "obsidian" -> Triple(Color(0xFF1A1614), Color(0xFF0D0B0A), Color(0xFFFF8F57))
        "gold" -> Triple(Color(0xFFD97706), Color(0xFFB45309), Color(0xFFFFFBEB))
        "glass" -> Triple(Color(0xFF0284C7), Color(0xFF2563EB), Color(0xFFFFFFFF))
        "aurora" -> Triple(Color(0xFFEA6A2A), Color(0xFFD97706), Color(0xFFFFF7ED))
        "mono" -> Triple(Color(0xFF334155), Color(0xFF1E293B), Color(0xFFE2E8F0))
        else -> Triple(palette.accent, palette.bubbleOutTop, Color(0xFFFFFFFF))
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.28f

        drawRoundRect(
            brush = Brush.linearGradient(listOf(bgStart, bgEnd), Offset.Zero, Offset(w, h)),
            cornerRadius = CornerRadius(radius, radius),
            size = Size(w, h),
        )

        // Eitaa Paper-Wing emblem
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.50f)
            lineTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.62f, h * 0.76f)
            lineTo(w * 0.48f, h * 0.56f)
            close()
        }
        drawPath(
            path = path,
            color = strokeColor,
            style = Stroke(width = w * 0.068f, cap = StrokeCap.Round),
        )
    }
}
