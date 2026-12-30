package com.ciro.superenalotto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val VerdeSmeraldo = Color(0xFF0F6E56)
val VerdeSmeraldoChiaro = Color(0xFF9FE1CB)
val Corallo = Color(0xFFD85A30)
val Ambra = Color(0xFFBA7517)
val Blu = Color(0xFF378ADD)

private val SchemaChiaro = lightColorScheme(
    primary = VerdeSmeraldo,
    secondary = Blu,
    tertiary = Corallo,
    background = Color(0xFFF7F7F5),
    surface = Color.White
)

private val SchemaScuro = darkColorScheme(
    primary = VerdeSmeraldoChiaro,
    secondary = Blu,
    tertiary = Corallo,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

@Composable
fun SuperEnalottoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colori = if (darkTheme) SchemaScuro else SchemaChiaro
    MaterialTheme(
        colorScheme = colori,
        typography = Typografia,
        content = content
    )
}
