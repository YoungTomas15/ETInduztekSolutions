package duoc.induzteksolutions.navegations

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import duoc.induzteksolutions.repository.Sesion
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.view.ui.ClientesScreen
import duoc.induzteksolutions.view.ui.EquipoFormScreen
import duoc.induzteksolutions.view.ui.EquipoListScreen
import duoc.induzteksolutions.view.ui.HistorialEquipoScreen
import duoc.induzteksolutions.view.ui.InicioScreen
import duoc.induzteksolutions.view.ui.LoginScreen
import duoc.induzteksolutions.view.ui.ProtocolosServidorScreen
import duoc.induzteksolutions.view.ui.ResumenVisitaScreen
import duoc.induzteksolutions.view.ui.RevisionFormScreen
import duoc.induzteksolutions.view.ui.TecnicosScreen
import duoc.induzteksolutions.view.ui.VisitaFormScreen
import duoc.induzteksolutions.view.ui.VisitaListScreen
import duoc.induzteksolutions.view.utils.navEnterTransition
import duoc.induzteksolutions.view.utils.navExitTransition
import duoc.induzteksolutions.view.utils.navPopEnterTransition
import duoc.induzteksolutions.view.utils.navPopExitTransition
import duoc.induzteksolutions.viewmodels.AppViewModelProvider
import duoc.induzteksolutions.viewmodels.LoginViewModel
import kotlinx.coroutines.launch

data class OpcionMenu(val ruta: String, val texto: String, val icono: ImageVector)

val opcionesMenu = listOf(
    OpcionMenu(Rutas.INICIO, "Inicio", Icons.Default.Home),
    OpcionMenu(Rutas.VISITAS, "Visitas técnicas", Icons.AutoMirrored.Filled.Assignment),
    OpcionMenu(Rutas.EQUIPOS, "Equipos", Icons.Default.ElectricalServices),
    OpcionMenu(Rutas.CLIENTES, "Clientes e instalaciones", Icons.Default.Business),
    OpcionMenu(Rutas.TECNICOS, "Técnicos", Icons.Default.Engineering),
    OpcionMenu(Rutas.PROTOCOLOS_SERVIDOR, "Protocolos en el servidor", Icons.Default.Cloud)
)

private fun tituloPara(entrada: NavBackStackEntry?): String {
    val esEdicion = { argumento: String -> (entrada?.arguments?.getLong(argumento) ?: ID_NUEVO) != ID_NUEVO }
    return when (entrada?.destination?.route) {
        Rutas.VISITA_FORM -> if (esEdicion(Rutas.ARG_VISITA_ID)) "Editar visita" else "Nueva visita"
        Rutas.RESUMEN -> "Protocolo de visita"
        Rutas.REVISION_FORM -> if (esEdicion(Rutas.ARG_REVISION_ID)) "Editar revisión" else "Revisar equipo"
        Rutas.EQUIPO_FORM -> if (esEdicion(Rutas.ARG_EQUIPO_ID)) "Editar equipo" else "Nuevo equipo"
        Rutas.HISTORIAL -> "Historial del equipo"
        else -> opcionesMenu.find { it.ruta == entrada?.destination?.route }?.texto.orEmpty()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(loginViewModel: LoginViewModel) {
    val navController = rememberNavController()
    val menuLateral = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val sesion by loginViewModel.sesion.collectAsStateWithLifecycle()

    val estaEnLogin = rutaActual == null || rutaActual == Rutas.LOGIN
    val estaEnPantallaPrincipal = opcionesMenu.any { it.ruta == rutaActual }

    fun irALogin() = navController.navigate(Rutas.LOGIN) {
        popUpTo(navController.graph.id) { inclusive = true }
    }

    // Si Android cerró la app en segundo plano, la sesión se pierde: se vuelve al login.
    LaunchedEffect(estaEnLogin, sesion) {
        if (!estaEnLogin && sesion == null) irALogin()
    }

    ModalNavigationDrawer(
        drawerState = menuLateral,
        gesturesEnabled = !estaEnLogin,
        drawerContent = {
            MenuLateral(
                sesion = sesion,
                rutaActual = rutaActual,
                onElegirOpcion = { ruta ->
                    alcance.launch { menuLateral.close() }
                    navController.irAPantallaPrincipal(ruta)
                },
                onCerrarSesion = {
                    alcance.launch { menuLateral.close() }
                    loginViewModel.cerrarSesion()
                    irALogin()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (!estaEnLogin) {
                    BarraSuperior(
                        titulo = tituloPara(entradaActual),
                        mostrarMenu = estaEnPantallaPrincipal,
                        menuLateral = menuLateral,
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
        ) { espacioInterior ->
            AppNavHost(
                navController = navController,
                loginViewModel = loginViewModel,
                sesion = sesion,
                modifier = Modifier.padding(espacioInterior)
            )
        }
    }
}

private fun NavHostController.irAPantallaPrincipal(ruta: String) = navigate(ruta) {
    popUpTo(Rutas.INICIO)
    launchSingleTop = true
}

@Composable
private fun MenuLateral(
    sesion: Sesion?,
    rutaActual: String?,
    onElegirOpcion: (String) -> Unit,
    onCerrarSesion: () -> Unit
) {
    ModalDrawerSheet {
        Spacer(Modifier.height(16.dp))
        Text(
            sesion?.tecnico?.nombre.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Text(
            sesion?.tecnico?.email.orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        opcionesMenu.forEach { opcion ->
            NavigationDrawerItem(
                label = { Text(opcion.texto) },
                icon = { Icon(opcion.icono, contentDescription = null) },
                selected = rutaActual == opcion.ruta,
                onClick = { onElegirOpcion(opcion.ruta) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        NavigationDrawerItem(
            label = { Text("Cerrar sesión") },
            icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            selected = false,
            onClick = onCerrarSesion,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperior(titulo: String, mostrarMenu: Boolean, menuLateral: DrawerState, onVolver: () -> Unit) {
    val alcance = rememberCoroutineScope()
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            if (mostrarMenu) {
                IconButton(onClick = { alcance.launch { menuLateral.open() } }) {
                    Icon(Icons.Default.Menu, contentDescription = "Menú")
                }
            } else {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    )
}

private fun argumentoId(nombre: String, opcional: Boolean = false) = navArgument(nombre) {
    type = NavType.LongType
    if (opcional) defaultValue = ID_NUEVO
}

/** Cada pantalla crea su propio ViewModel; los ids de la ruta le llegan por SavedStateHandle. */
@Composable
private fun AppNavHost(
    navController: NavHostController,
    loginViewModel: LoginViewModel,
    sesion: Sesion?,
    modifier: Modifier
) {
    val fabrica = AppViewModelProvider.Factory

    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        modifier = modifier,
        enterTransition = navEnterTransition,
        exitTransition = navExitTransition,
        popEnterTransition = navPopEnterTransition,
        popExitTransition = navPopExitTransition
    ) {
        composable(Rutas.LOGIN) {
            LoginScreen(loginViewModel) {
                navController.navigate(Rutas.INICIO) { popUpTo(Rutas.LOGIN) { inclusive = true } }
            }
        }
        composable(Rutas.INICIO) {
            InicioScreen(
                nombreTecnico = sesion?.tecnico?.nombre.orEmpty(),
                conectadoAlServidor = sesion?.conectadoAlServidor == true,
                onNuevaVisita = { navController.navigate(Rutas.nuevaVisita()) },
                onNavegar = { ruta -> navController.irAPantallaPrincipal(ruta) }
            )
        }
        composable(Rutas.VISITAS) {
            VisitaListScreen(
                viewModel = viewModel(factory = fabrica),
                onNuevaVisita = { navController.navigate(Rutas.nuevaVisita()) },
                onAbrirVisita = { visitaId -> navController.navigate(Rutas.resumen(visitaId)) }
            )
        }
        composable(Rutas.VISITA_FORM, arguments = listOf(argumentoId(Rutas.ARG_VISITA_ID, opcional = true))) { entrada ->
            val esVisitaNueva = entrada.arguments?.getLong(Rutas.ARG_VISITA_ID) == ID_NUEVO
            VisitaFormScreen(
                viewModel = viewModel(factory = fabrica),
                onGuardada = { visitaId ->
                    if (esVisitaNueva) {
                        // Al volver desde el resumen no se reabre el formulario ya guardado.
                        navController.navigate(Rutas.resumen(visitaId)) { popUpTo(Rutas.VISITA_FORM) { inclusive = true } }
                    } else {
                        navController.popBackStack()
                    }
                },
                onCancelar = { navController.popBackStack() }
            )
        }
        composable(Rutas.RESUMEN, arguments = listOf(argumentoId(Rutas.ARG_VISITA_ID))) {
            ResumenVisitaScreen(
                viewModel = viewModel(factory = fabrica),
                onEditarVisita = { visitaId -> navController.navigate(Rutas.editarVisita(visitaId)) },
                onAgregarEquipo = { visitaId -> navController.navigate(Rutas.nuevaRevision(visitaId)) },
                onEditarRevision = { visitaId, revisionId -> navController.navigate(Rutas.editarRevision(visitaId, revisionId)) },
                onVerHistorial = { equipoId -> navController.navigate(Rutas.historial(equipoId)) },
                onVisitaEliminada = { navController.popBackStack() }
            )
        }
        composable(
            Rutas.REVISION_FORM,
            arguments = listOf(argumentoId(Rutas.ARG_VISITA_ID), argumentoId(Rutas.ARG_REVISION_ID, opcional = true))
        ) {
            RevisionFormScreen(viewModel = viewModel(factory = fabrica), onListo = { navController.popBackStack() })
        }
        composable(Rutas.EQUIPOS) {
            EquipoListScreen(
                viewModel = viewModel(factory = fabrica),
                onNuevoEquipo = { navController.navigate(Rutas.nuevoEquipo()) },
                onVerHistorial = { equipoId -> navController.navigate(Rutas.historial(equipoId)) }
            )
        }
        composable(Rutas.EQUIPO_FORM, arguments = listOf(argumentoId(Rutas.ARG_EQUIPO_ID, opcional = true))) {
            EquipoFormScreen(viewModel = viewModel(factory = fabrica), onListo = { navController.popBackStack() })
        }
        composable(Rutas.HISTORIAL, arguments = listOf(argumentoId(Rutas.ARG_EQUIPO_ID))) {
            HistorialEquipoScreen(
                viewModel = viewModel(factory = fabrica),
                onEditarEquipo = { equipoId -> navController.navigate(Rutas.editarEquipo(equipoId)) },
                onEquipoEliminado = { navController.popBackStack() }
            )
        }
        composable(Rutas.CLIENTES) { ClientesScreen(viewModel = viewModel(factory = fabrica)) }
        composable(Rutas.TECNICOS) { TecnicosScreen(viewModel = viewModel(factory = fabrica)) }
        composable(Rutas.PROTOCOLOS_SERVIDOR) { ProtocolosServidorScreen(viewModel = viewModel(factory = fabrica)) }
    }
}
