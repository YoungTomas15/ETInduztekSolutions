package duoc.induzteksolutions

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import duoc.induzteksolutions.navegations.AppNavigation
import duoc.induzteksolutions.view.theme.AppTheme
import duoc.induzteksolutions.viewmodels.AppViewModelProvider
import duoc.induzteksolutions.viewmodels.LoginViewModel

class MainActivity : ComponentActivity() {

    // La sesión se comparte entre todas las pantallas; los demás ViewModels los crea cada pantalla.
    private val loginViewModel: LoginViewModel by viewModels { AppViewModelProvider.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                AppNavigation(loginViewModel)
            }
        }
    }
}
