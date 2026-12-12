package duoc.induzteksolutions.view.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/** El técnico elige de una lista en vez de escribir: así no hay errores de digitación. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectorLista(
    etiqueta: String,
    icono: ImageVector,
    opciones: List<T>,
    seleccionada: T?,
    textoOpcion: (T) -> String,
    onSeleccion: (T) -> Unit,
    error: String?,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    ayuda: String? = null
) {
    var abierta by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            expanded = abierta && habilitado,
            onExpandedChange = { if (habilitado) abierta = it },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = seleccionada?.let(textoOpcion) ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = habilitado,
                label = { Text(etiqueta) },
                leadingIcon = { Icon(icono, contentDescription = null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = abierta) },
                isError = error != null,
                singleLine = true,
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, habilitado).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = abierta && habilitado,
                onDismissRequest = { abierta = false }
            ) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(textoOpcion(opcion)) },
                        onClick = {
                            onSeleccion(opcion)
                            abierta = false
                        }
                    )
                }
            }
        }
        AnimatedVisibility(visible = error != null || ayuda != null) {
            Text(
                text = error ?: ayuda ?: "",
                color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
