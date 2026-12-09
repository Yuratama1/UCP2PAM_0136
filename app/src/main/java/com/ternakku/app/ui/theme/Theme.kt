package com.ternakku.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.ternakku.app.R

@Composable
fun TernakKUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val lightColors = lightColorScheme(
        primary = colorResource(R.color.primary_green),
        secondary = colorResource(R.color.dark_green),
        tertiary = colorResource(R.color.light_green),
        background = colorResource(R.color.background_green),
        surface = colorResource(R.color.surface_white),
        onPrimary = colorResource(R.color.surface_white),
        onSecondary = colorResource(R.color.surface_white),
        onTertiary = colorResource(R.color.text_primary),
        onBackground = colorResource(R.color.text_primary),
        onSurface = colorResource(R.color.text_primary),
        error = colorResource(R.color.error_red)
    )

    val darkColors = darkColorScheme(
        primary = colorResource(R.color.light_green),
        secondary = colorResource(R.color.primary_green),
        tertiary = colorResource(R.color.border_green),
        background = colorResource(R.color.text_primary),
        surface = colorResource(R.color.dark_green),
        onPrimary = colorResource(R.color.text_primary),
        onSecondary = colorResource(R.color.surface_white),
        onTertiary = colorResource(R.color.text_primary),
        onBackground = colorResource(R.color.surface_white),
        onSurface = colorResource(R.color.surface_white),
        error = colorResource(R.color.error_red)
    )

    val colorScheme = if (darkTheme) darkColors else lightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}