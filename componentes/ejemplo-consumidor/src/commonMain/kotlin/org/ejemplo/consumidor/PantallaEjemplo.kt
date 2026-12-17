package org.ejemplo.consumidor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.tapandgo.componentes.BuscadorProductos

@Composable
fun PantallaEjemplo() {
    val productos = listOf("Agua mineral", "Café solo", "Café con leche", "Té verde", "Té negro")
    var texto by remember { mutableStateOf("") }
    var elegido by remember { mutableStateOf<String?>(null) }
    val filtrados = productos.filter { it.contains(texto, ignoreCase = true) }
    MaterialTheme(colorScheme = darkColorScheme()) {
        androidx.compose.material3.Surface {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Catálogo de ejemplo", style = MaterialTheme.typography.headlineSmall)
                BuscadorProductos(
                    texto = texto,
                    sugerencias = if (texto.isBlank()) emptyList() else filtrados,
                    onTextoCambia = { texto = it; elegido = null },
                    onElegir = { texto = it; elegido = it },
                )
                Text(elegido?.let { "Elegido: $it" } ?: "Resultados: ${filtrados.size}")
                filtrados.forEach { Text(it) }
            }
        }
    }
}
