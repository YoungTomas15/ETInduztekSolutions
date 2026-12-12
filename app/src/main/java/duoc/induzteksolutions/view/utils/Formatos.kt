package duoc.induzteksolutions.view.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Fecha legible: 31-10-2026 14:30
fun formatearFecha(milisegundos: Long): String =
    SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date(milisegundos))

// 1200.0 -> "1200" ; 4.85 -> "4,85"
fun formatearNumero(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toLong().toString()
    else String.format(Locale.getDefault(), "%.2f", valor).trimEnd('0').trimEnd(',', '.')

// +4,2 % / -10,0 %
fun formatearVariacion(variacion: Double): String =
    String.format(Locale.getDefault(), "%+.1f %%", variacion)

/**
 * true en tablet o con el celular girado (ancho >= 600 dp).
 * Se usa para mostrar los formularios en dos columnas.
 */
@Composable
fun esPantallaAncha(): Boolean = LocalConfiguration.current.screenWidthDp >= 600
