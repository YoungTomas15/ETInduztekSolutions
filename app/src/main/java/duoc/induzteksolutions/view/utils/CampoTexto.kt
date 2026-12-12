package duoc.induzteksolutions.view.utils

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType

/**
 * Campo de texto reutilizable: ícono del campo + ícono de error/ok + mensaje animado bajo el campo.
 * Es "tonto": no valida, solo muestra el error que le entrega el ViewModel.
 */
@Composable
fun CampoTexto(
    valor: String,
    onValorCambia: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    error: String?,
    modifier: Modifier = Modifier,
    sufijo: String? = null,
    ayuda: String? = null,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    unaLinea: Boolean = true
) {
    val esValido = error == null && valor.isNotBlank()

    OutlinedTextField(
        value = valor,
        onValueChange = onValorCambia,
        label = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = when {
            error != null -> {
                { Icon(Icons.Default.Error, contentDescription = "Campo con error", tint = MaterialTheme.colorScheme.error) }
            }
            esValido -> {
                { Icon(Icons.Default.CheckCircle, contentDescription = "Campo válido", tint = MaterialTheme.colorScheme.primary) }
            }
            else -> null
        },
        suffix = sufijo?.let { { Text(it) } },
        isError = error != null,
        supportingText = {
            // El mensaje entra/sale con fundido cuando cambia el error.
            AnimatedContent(
                targetState = error,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "mensajeCampo"
            ) { mensaje ->
                when {
                    mensaje != null -> Text(mensaje, color = MaterialTheme.colorScheme.error)
                    ayuda != null -> Text(ayuda)
                    else -> Unit
                }
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else 3,
        modifier = modifier.fillMaxWidth()
    )
}
