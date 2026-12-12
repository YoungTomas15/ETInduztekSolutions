package duoc.induzteksolutions.view.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores de Induztek: azul industrial + naranjo de seguridad eléctrica.
private val ColoresClaros = lightColorScheme(
    primary = Color(0xFF1F5FA8),
    secondary = Color(0xFF545F71),
    tertiary = Color(0xFF9A4A12)
)

private val ColoresOscuros = darkColorScheme(
    primary = Color(0xFFA9C7FF),
    secondary = Color(0xFFBDC7DC),
    tertiary = Color(0xFFFFB68B)
)

// Colores del estado del equipo (chips Bueno / Malo).
val VerdeBueno = Color(0xFF2E7D32)
val VerdeBuenoClaro = Color(0xFFD7EFD8)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) ColoresOscuros else ColoresClaros,
        content = content
    )
}
