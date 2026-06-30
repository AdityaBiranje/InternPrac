package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object GlassTheme {
    // Beautiful palette aligned with the Frosted Glass theme HTML
    val PurplePrimary = Color(0xFF6750A4)
    val PaleBlueBackground = Color(0xFFF3F6FF)
    val PaleVioletBackground = Color(0xFFECEFFC)
    
    // Transparent White and Obsidian overlays
    val GlassLightFill = Color(0x99FFFFFF)
    val GlassLightBorder = Color(0x66FFFFFF)
    
    val GlassDarkFill = Color(0x2B1E293B)
    val GlassDarkBorder = Color(0x22FFFFFF)
}

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    isDark: Boolean = isSystemInDarkTheme(),
    content: @Composable BoxScope.() -> Unit
) {
    // Elegant, glowing neon radial auras behind standard gradient background
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                val width = size.width
                val height = size.height

                if (!isDark) {
                    // Soft light glassmorphism palette
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF3F6FF),
                                Color(0xFFE8EEFF),
                                Color(0xFFECE5FC)
                            )
                        )
                    )
                    
                    // Top-right glowing violet circle
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFE3DCF7), Color(0x00E3DCF7)),
                            radius = width * 0.7f,
                            center = Offset(width * 0.9f, height * 0.15f)
                        )
                    )

                    // Bottom-left glowing teal circle
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFE2F4EE), Color(0x00E2F4EE)),
                            radius = width * 0.62f,
                            center = Offset(width * 0.1f, height * 0.85f)
                        )
                    )
                } else {
                    // Dark luxury glassy palette
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF131131),
                                Color(0xFF0C101D)
                            )
                        )
                    )

                    // Top-right deep purple aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x3B6750A4), Color(0x006750A4)),
                            radius = width * 0.85f,
                            center = Offset(width * 0.95f, height * 0.1f)
                        )
                    )

                    // Bottom-left deep indigo/teal aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x2E10B981), Color(0x0010B981)),
                            radius = width * 0.65f,
                            center = Offset(width * 0.05f, height * 0.85f)
                        )
                    )
                }
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    isDark: Boolean = isSystemInDarkTheme(),
    elevation: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = if (isDark) GlassTheme.GlassDarkFill else GlassTheme.GlassLightFill
    val borderColor = if (isDark) GlassTheme.GlassDarkBorder else GlassTheme.GlassLightBorder

    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
        ),
        border = BorderStroke(1.2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        content = content
    )
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = GlassTheme.PurplePrimary,
            contentColor = Color.White,
            disabledContainerColor = GlassTheme.PurplePrimary.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        content = content
    )
}
