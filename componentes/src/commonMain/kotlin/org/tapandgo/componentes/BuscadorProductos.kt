package org.tapandgo.componentes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.tooling.preview.Preview

/**
 * Campo de búsqueda con lista de sugerencias y acción para borrar.
 * Adopta exclusivamente los colores, la tipografía y las formas del tema anfitrión.
 * El llamante controla el texto, filtra sus datos y decide qué hacer al elegir.
 *
 * @param texto texto actual de búsqueda.
 * @param sugerencias resultados ya filtrados por el llamante.
 * @param onTextoCambia recibe el nuevo texto, también al pulsar borrar.
 * @param onElegir recibe la sugerencia seleccionada; el llamante actualiza el texto.
 * @param modifier modificador del contenedor.
 * @param etiqueta etiqueta visible y accesible del campo.
 * @param contentDescription descripción accesible del botón de borrar.
 * @param habilitado false desactiva el campo y sus acciones.
 */
@Composable
public fun BuscadorProductos(
    texto: String,
    sugerencias: List<String>,
    onTextoCambia: (String) -> Unit,
    onElegir: (String) -> Unit,
    modifier: Modifier = Modifier,
    etiqueta: String = "Buscar producto",
    contentDescription: String = "Limpiar búsqueda",
    habilitado: Boolean = true,
): Unit {
    val focusManager = LocalFocusManager.current
    var enfocado by remember { mutableStateOf(false) }
    var descartado by remember(texto) { mutableStateOf(false) }
    var indice by remember(texto, sugerencias) { mutableIntStateOf(-1) }
    var ancho by remember { mutableIntStateOf(0) }
    val anchoDp = with(LocalDensity.current) { ancho.toDp() }
    val abierto = habilitado && enfocado && !descartado && texto.isNotBlank() && sugerencias.isNotEmpty()
    val ocultar = {
        descartado = true
        indice = -1
    }
    val elegir: (String) -> Unit = {
        ocultar()
        onElegir(it)
        focusManager.clearFocus()
    }

    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = texto,
            onValueChange = { onTextoCambia(it) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .onSizeChanged { ancho = it.width }
                .onFocusChanged {
                    enfocado = it.isFocused
                    if (it.isFocused) descartado = false
                }
                .onPreviewKeyEvent { evento ->
                    if (evento.type != KeyEventType.KeyDown || !abierto) false
                    else when (evento.key) {
                        Key.DirectionDown -> {
                            indice = (indice + 1).coerceAtMost(sugerencias.lastIndex)
                            true
                        }
                        Key.DirectionUp -> {
                            indice = (indice - 1).coerceAtLeast(0)
                            true
                        }
                        Key.Enter -> {
                            sugerencias.getOrNull(indice)?.let(elegir)
                                ?: run { ocultar(); focusManager.clearFocus() }
                            true
                        }
                        Key.Escape -> { ocultar(); true }
                        else -> false
                    }
                },
            enabled = habilitado,
            singleLine = true,
            label = { Text(etiqueta) },
            textStyle = MaterialTheme.typography.bodyLarge,
            leadingIcon = { IconoBusqueda() },
            trailingIcon = if (texto.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onTextoCambia("") },
                        enabled = habilitado,
                        modifier = Modifier.size(48.dp).semantics {
                            this.contentDescription = contentDescription
                        },
                    ) { IconoBorrar() }
                }
            } else null,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                sugerencias.getOrNull(indice)?.takeIf { abierto }?.let(elegir)
                    ?: run { ocultar(); focusManager.clearFocus() }
            }),
        )
        DropdownMenu(
            expanded = abierto,
            onDismissRequest = ocultar,
            modifier = Modifier.then(
                if (ancho > 0) Modifier.width(anchoDp) else Modifier
            ).heightIn(max = 288.dp),
            properties = PopupProperties(focusable = false),
        ) {
            sugerencias.forEachIndexed { posicion, sugerencia ->
                DropdownMenuItem(
                    text = { Text(sugerencia, style = MaterialTheme.typography.bodyLarge) },
                    onClick = { elegir(sugerencia) },
                    modifier = Modifier.heightIn(min = 48.dp).then(
                        if (posicion == indice) Modifier.background(MaterialTheme.colorScheme.secondaryContainer)
                        else Modifier
                    ),
                )
            }
        }
    }
}

@Composable
private fun IconoBusqueda() {
    val tinta = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(24.dp)) {
        val grosor = 2.dp.toPx()
        drawCircle(tinta, size.minDimension * .27f, Offset(size.width * .42f, size.height * .42f), style = Stroke(grosor))
        drawLine(tinta, Offset(size.width * .63f, size.height * .63f), Offset(size.width * .86f, size.height * .86f), grosor, StrokeCap.Round)
    }
}

@Composable
private fun IconoBorrar() {
    val tinta = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(24.dp)) {
        val grosor = 2.dp.toPx()
        drawLine(tinta, Offset(size.width * .25f, size.height * .25f), Offset(size.width * .75f, size.height * .75f), grosor, StrokeCap.Round)
        drawLine(tinta, Offset(size.width * .75f, size.height * .25f), Offset(size.width * .25f, size.height * .75f), grosor, StrokeCap.Round)
    }
}

@Preview
@Composable
private fun BuscadorProductosPreview() {
    MaterialTheme {
        Column(Modifier.padding(16.dp)) {
            BuscadorProductos("", emptyList(), {}, {})
            BuscadorProductos("Café", listOf("Café solo", "Café con leche"), {}, {})
            BuscadorProductos("Agua", emptyList(), {}, {}, habilitado = false)
        }
    }
}
