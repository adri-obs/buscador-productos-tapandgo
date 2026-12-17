package org.ejemplo.consumidor

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Ejemplo consumidor - BuscadorProductos",
        state = rememberWindowState(width = 540.dp, height = 480.dp),
    ) {
        PantallaEjemplo()
    }
}
