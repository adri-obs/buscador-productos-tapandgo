package org.tapandgo.componentes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.use
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat

class BuscadorProductosTest {
    @Test
    fun textoSugerenciaYBorrado() {
        var texto by mutableStateOf("")
        var elegido: String? = null
        val datos = listOf("Café solo", "Café con leche", "Agua mineral")
        ImageComposeScene(480, 340) {
            MaterialTheme {
                Surface {
                    Column(Modifier.fillMaxSize().padding(24.dp)) {
                        Text("BuscadorProductos", style = MaterialTheme.typography.headlineSmall)
                        BuscadorProductos(
                            texto = texto,
                            sugerencias = datos.filter { texto.isNotBlank() && it.contains(texto, ignoreCase = true) },
                            onTextoCambia = { texto = it },
                            onElegir = { elegido = it; texto = it },
                        )
                    }
                }
            }
        }.use { escena ->
            var tiempo = 0L
            fun render() {
                repeat(5) { escena.render(tiempo).close(); tiempo += 100_000_000L }
            }
            fun nodos() = escena.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
            render()
            val campo = nodos().first { it.config.getOrNull(SemanticsActions.SetText) != null }
            escena.sendPointerEvent(PointerEventType.Press, Offset(120f, 85f))
            escena.sendPointerEvent(PointerEventType.Release, Offset(120f, 85f))
            render()
            assertTrue(campo.config[SemanticsActions.SetText].action!!.invoke(AnnotatedString("Café")))
            render()
            assertEquals("Café", texto)
            val opcion = nodos().firstOrNull {
                it.config.getOrNull(SemanticsProperties.Text)?.any { texto -> texto.text == "Café con leche" } == true &&
                    it.config.getOrNull(SemanticsActions.OnClick) != null
            }
            assertNotNull(opcion, "La sugerencia debe aparecer al escribir")
            val directorio = File("build/screenshots").apply { mkdirs() }
            escena.render(tiempo).use { imagen ->
                val bytes = imagen.encodeToData(EncodedImageFormat.PNG)?.use { it.bytes }
                assertNotNull(bytes)
                File(directorio, "buscador-productos.png").writeBytes(bytes)
            }
            opcion.config[SemanticsActions.OnClick].action!!.invoke()
            render()
            assertEquals("Café con leche", elegido)
            assertEquals("Café con leche", texto)
            val borrar = nodos().first {
                it.config.getOrNull(SemanticsProperties.ContentDescription)?.contains("Limpiar búsqueda") == true &&
                    it.config.getOrNull(SemanticsActions.OnClick) != null
            }
            borrar.config[SemanticsActions.OnClick].action!!.invoke()
            render()
            assertEquals("", texto)
        }
    }

    @Test
    @OptIn(androidx.compose.ui.InternalComposeUiApi::class)
    fun tecladoSinResultadosYDeshabilitado() {
        var texto by mutableStateOf("")
        var elegido: String? = null
        var habilitado by mutableStateOf(true)
        val datos = listOf("Agua mineral", "Agua con gas")
        ImageComposeScene(480, 340) {
            MaterialTheme {
                Surface {
                    Column(Modifier.fillMaxSize().padding(24.dp)) {
                        Text("BuscadorProductos", style = MaterialTheme.typography.headlineSmall)
                        BuscadorProductos(
                            texto = texto,
                            sugerencias = datos.filter { texto.isNotBlank() && it.contains(texto, ignoreCase = true) },
                            onTextoCambia = { texto = it },
                            onElegir = { elegido = it; texto = it },
                            habilitado = habilitado,
                        )
                    }
                }
            }
        }.use { escena ->
            var tiempo = 0L
            fun render() {
                repeat(5) { escena.render(tiempo).close(); tiempo += 100_000_000L }
            }
            fun nodos() = escena.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
            fun sugerencia(valor: String) = nodos().any {
                it.config.getOrNull(SemanticsProperties.Text)?.any { texto -> texto.text == valor } == true &&
                    it.config.getOrNull(SemanticsActions.OnClick) != null
            }
            fun foco() {
                escena.sendPointerEvent(PointerEventType.Press, Offset(120f, 85f))
                escena.sendPointerEvent(PointerEventType.Release, Offset(120f, 85f))
                render()
            }
            fun escribir(valor: String) {
                val campo = nodos().first { it.config.getOrNull(SemanticsActions.SetText) != null }
                assertTrue(campo.config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(valor)))
                render()
            }
            fun pulsar(tecla: Key) {
                escena.sendKeyEvent(KeyEvent(tecla, KeyEventType.KeyDown))
                escena.sendKeyEvent(KeyEvent(tecla, KeyEventType.KeyUp))
                render()
            }
            render()
            foco()
            escribir("Limonada")
            assertFalse(sugerencia("Agua mineral"))
            assertEquals(null, elegido)
            escribir("Agua")
            assertTrue(sugerencia("Agua mineral"))
            pulsar(Key.Escape)
            assertFalse(sugerencia("Agua mineral"))
            escribir("Ag")
            assertTrue(sugerencia("Agua mineral"))
            pulsar(Key.DirectionDown)
            pulsar(Key.DirectionDown)
            pulsar(Key.DirectionUp)
            pulsar(Key.Enter)
            assertEquals("Agua mineral", elegido)
            assertEquals("Agua mineral", texto)
            assertFalse(sugerencia("Agua mineral"))
            habilitado = false
            render()
            assertTrue(nodos().any { it.config.contains(SemanticsProperties.Disabled) })
            assertFalse(sugerencia("Agua mineral"))
        }
    }
}
