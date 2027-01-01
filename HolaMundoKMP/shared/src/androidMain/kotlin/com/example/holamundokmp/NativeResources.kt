package com.example.holamundokmp

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
// Asegúrate de importar la clase R de tu módulo shared
import com.example.holamundokmp.shared.R

@Composable
actual fun getNativeGreetingText(): String {
    return stringResource(id = R.string.texto_saludo)
}

@Composable
actual fun getNativeTextColor(): Color {
    return colorResource(id = R.color.color_fuente)
}

@Composable
actual fun getNativeBackgroundColor(): Color {
    return colorResource(id = R.color.color_fondo)
}