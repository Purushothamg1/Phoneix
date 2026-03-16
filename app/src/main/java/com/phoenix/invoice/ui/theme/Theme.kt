package com.phoenix.invoice.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary            = md_primary,
    onPrimary          = md_onPrimary,
    primaryContainer   = md_primaryContainer,
    onPrimaryContainer = md_onPrimaryContainer,
    secondary          = md_secondary,
    onSecondary        = md_onSecondary,
    tertiary           = md_tertiary,
    onTertiary         = md_onTertiary,
    background         = md_background,
    onBackground       = md_onBackground,
    surface            = md_surface,
    onSurface          = md_onSurface,
    surfaceVariant     = Color(0xFFF5F7FA),
    onSurfaceVariant   = OnSurfaceVar,
    error              = md_error,
    onError            = md_onError,
    outline            = DividerColor,
    outlineVariant     = CardBorder,
)

@Composable
fun PhoenixInvoiceTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography  = Typography,
        content     = content
    )
}
