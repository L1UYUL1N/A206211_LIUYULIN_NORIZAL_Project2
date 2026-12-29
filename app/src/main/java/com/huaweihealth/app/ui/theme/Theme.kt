package com.huaweihealth.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HuaweiDarkScheme = darkColorScheme(
    primary = Orange,
    onPrimary = Color(0xFF1B0D05),
    primaryContainer = Color(0xFF3A2015),
    onPrimaryContainer = Color(0xFFFFD9C7),
    secondary = Mint,
    onSecondary = Color(0xFF041B12),
    secondaryContainer = Color(0xFF123328),
    onSecondaryContainer = Color(0xFFB8F5DB),
    tertiary = Violet,
    onTertiary = Color(0xFF170A2E),
    background = Ink,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary,
    outline = Stroke,
    outlineVariant = Color(0xFF242429),
    error = Pink,
    onError = Color(0xFF2B0712)
)

private val HuaweiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)


@Composable
fun HuaweiHealthTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HuaweiDarkScheme,
        typography = HuaweiTypography,
        shapes = HuaweiShapes,
        content = content
    )
}
