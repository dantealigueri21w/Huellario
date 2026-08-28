package pe.appmobile.huellario.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import pe.appmobile.huellario.data.repository.HuellarioRepository
import pe.appmobile.huellario.ui.screens.HomeScreen
import pe.appmobile.huellario.ui.screens.HuellarioScreen
import pe.appmobile.huellario.ui.screens.OnboardingScreen
import pe.appmobile.huellario.ui.screens.ParentalGateScreen
import pe.appmobile.huellario.ui.screens.SenderoScreen
import pe.appmobile.huellario.ui.viewmodel.HomeViewModel
import pe.appmobile.huellario.ui.viewmodel.HuellarioViewModel
import pe.appmobile.huellario.ui.viewmodel.SenderoViewModel

object Rutas {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val SENDERO = "sendero/{senderoId}"
    const val PARENTAL_GATE = "parental_gate"
    const val HUELLARIO = "huellario"
    fun sendero(id: String) = "sendero/$id"
}

@Composable
fun NavGraph(repository: HuellarioRepository, esPrimerLanzamiento: Boolean) {
    val navController: NavHostController = rememberNavController()

    NavHost(navController = navController, startDestination = if (esPrimerLanzamiento) Rutas.ONBOARDING else Rutas.HOME) {
        composable(Rutas.ONBOARDING) {
            OnboardingScreen(onTerminar = {
                navController.navigate(Rutas.HOME) { popUpTo(Rutas.ONBOARDING) { inclusive = true } }
            })
        }
        composable(Rutas.HOME) {
            val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            // El Home vive en la base del back stack -- volver de un sendero o del Huellario no
            // crea un HomeViewModel nuevo, así que sin esto el progreso recién registrado se
            // quedaría con el dato viejo hasta reabrir la app entera.
            LifecycleResumeEffect(Unit) {
                viewModel.recargar()
                onPauseOrDispose {}
            }
            HomeScreen(
                uiState = uiState,
                onSenderoClick = { navController.navigate(Rutas.sendero(it)) },
                onHuellarioClick = { navController.navigate(Rutas.HUELLARIO) },
                onPerfilClick = { navController.navigate(Rutas.PARENTAL_GATE) },
            )
        }
        composable(
            Rutas.SENDERO,
            arguments = listOf(navArgument("senderoId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val senderoId = backStackEntry.arguments?.getString("senderoId") ?: return@composable
            val viewModel: SenderoViewModel = viewModel(factory = SenderoViewModel.Factory(repository, senderoId))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            SenderoScreen(
                uiState = uiState,
                onElegirTamano = viewModel::elegirTamano,
                onElegirColor = viewModel::elegirColor,
                onElegirDonde = viewModel::elegirDonde,
                onElegirConducta = viewModel::elegirConducta,
                onElegirCandidato = viewModel::elegirCandidato,
                onCerrarFallo = viewModel::cerrarFallo,
                onContinuar = viewModel::continuarSiguienteEspecie,
            )
        }
        composable(Rutas.HUELLARIO) {
            val viewModel: HuellarioViewModel = viewModel(factory = HuellarioViewModel.Factory(repository))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            HuellarioScreen(uiState = uiState, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PARENTAL_GATE) {
            ParentalGateScreen(repository = repository, onVolver = { navController.popBackStack() })
        }
    }
}
