package com.universidad.motorlog.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.universidad.motorlog.data.AppContainer
import com.universidad.motorlog.presentation.acceso.*
import com.universidad.motorlog.presentation.bitacora.*
import com.universidad.motorlog.presentation.components.MotorLogBottomBar
import com.universidad.motorlog.presentation.cuenta.*
import com.universidad.motorlog.presentation.garage.*
import com.universidad.motorlog.presentation.historial.*
import com.universidad.motorlog.presentation.intervencion.*
import com.universidad.motorlog.presentation.transferencia.*
import com.universidad.motorlog.splash.SplashScreen
import com.universidad.motorlog.presentation.garage.EditVehicleScreen
import com.universidad.motorlog.presentation.acceso.ForgotPasswordScreen

sealed class Screen(val route: String) {
    // Splash
    object Splash : Screen("00_splash")

    // Acceso (01 - 08)
    object Welcome : Screen("01_welcome")
    object Login : Screen("02_login")
    object Register : Screen("03_register")
    object VerifyEmail : Screen("04_verify_email")
    object ForgotPassword : Screen("05_forgot_password")
    object VerifyReset : Screen("06_verify_reset")
    object NewPassword : Screen("07_new_password")
    object Biometrics : Screen("08_biometrics")

    // Garage (09 - 13)
    object FirstVehicle : Screen("09_first_vehicle")
    object Garage : Screen("10_garage")
    object AddVehicle : Screen("11_add_vehicle")
    object VehicleDetail : Screen("12_vehicle_detail")
    object EditVehicle : Screen("13_edit_vehicle")

    // Bitácora (14)
    object Bitacora : Screen("14_bitacora")

    // Intervención (15 - 21)
    object IntervencionDatos : Screen("15_intervencion_datos")
    object IntervencionDetalles : Screen("16_intervencion_detalles")
    object IntervencionEvidencias : Screen("17_intervencion_evidencias")
    object IntervencionRevision : Screen("18_intervencion_revision")
    object IntervencionDetalle : Screen("19_intervencion_detalle")
    object IntervencionVisor : Screen("20_intervencion_visor")
    object IntervencionEditar : Screen("21_intervencion_editar")

    // Historial (22)
    object HistorialSearch : Screen("22_historial_search")

    // Cuenta (23 - 25)
    object PerfilAjustes : Screen("23_perfil_ajustes")
    object SeguridadAcceso : Screen("24_seguridad_acceso")
    object SesionesActivas : Screen("25_sesiones_activas")

    // Transferencia (26 - 28)
    object TransferenciaConfirmar : Screen("26_transferencia_confirmar")
    object TransferenciaAutorizar : Screen("27_transferencia_autorizar")
    object TransferenciaPendiente : Screen("28_transferencia_pendiente")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val context = LocalContext.current
    val appContainer = remember { AppContainer(context) }

    val bottomBarRoutes = setOf(
        Screen.FirstVehicle.route,
        Screen.Garage.route,
        Screen.HistorialSearch.route,
        Screen.PerfilAjustes.route
    )

    val garageViewModel: GarageViewModel = viewModel {
        GarageViewModel(appContainer.vehicleRepository)
    }

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                MotorLogBottomBar(
                    navController = navController,
                    currentRoute = currentRoute
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Splash
            composable(Screen.Splash.route) { SplashScreen(navController) }

            // Acceso
            composable(Screen.Welcome.route) { WelcomeScreen(navController) }
            composable(Screen.Login.route) {
                val authViewModel: AuthViewModel = viewModel {
                    AuthViewModel(appContainer.authRepository)
                }
                LoginScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    sessionManager = appContainer.sessionManager
                )
            }
            composable(Screen.Register.route) {
                val authViewModel: AuthViewModel = viewModel {
                    AuthViewModel(appContainer.authRepository)
                }
                RegisterScreen(navController = navController, authViewModel = authViewModel)
            }
            composable(Screen.VerifyEmail.route) { VerifyEmailScreen(navController) }
            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    navController = navController,
                    apiService = appContainer.apiService
                )
            }
            composable(Screen.VerifyReset.route) { VerifyResetScreen(navController) }
            composable(Screen.NewPassword.route) { NewPasswordScreen(navController) }
            composable(Screen.Biometrics.route) {
                BiometricsScreen(
                    navController = navController,
                    sessionManager = appContainer.sessionManager
                )
            }

            // Garage
            composable(Screen.FirstVehicle.route) { FirstVehicleScreen(navController) }
            composable(Screen.Garage.route) {
                GarageScreen(navController = navController, garageViewModel = garageViewModel)
            }
            composable(Screen.AddVehicle.route) {
                AddVehicleScreen(navController = navController, garageViewModel = garageViewModel)
            }
            composable(Screen.VehicleDetail.route) { VehicleDetailScreen(navController) }
            composable(Screen.EditVehicle.route) {
                EditVehicleScreen(navController = navController, garageViewModel = garageViewModel)
            }

            // Bitácora
            composable(Screen.Bitacora.route) { BitacoraScreen(navController) }

            // Intervención
            composable(Screen.IntervencionDatos.route) { IntervencionDatosScreen(navController) }
            composable(Screen.IntervencionDetalles.route) { IntervencionDetallesScreen(navController) }
            composable(Screen.IntervencionEvidencias.route) { IntervencionEvidenciasScreen(navController) }
            composable(Screen.IntervencionRevision.route) { IntervencionRevisionScreen(navController) }
            composable(Screen.IntervencionDetalle.route) { IntervencionDetalleScreen(navController) }
            composable(Screen.IntervencionVisor.route) { IntervencionVisorScreen(navController) }
            composable(Screen.IntervencionEditar.route) { InterventionEditorScreen(navController) }

            // Historial
            composable(Screen.HistorialSearch.route) { HistorialSearchScreen(navController) }

            // Cuenta
            composable(Screen.PerfilAjustes.route) {
                PerfilAjustesScreen(
                    navController = navController,
                    sessionManager = appContainer.sessionManager
                )
            }
            composable(Screen.SeguridadAcceso.route) { SeguridadAccesoScreen(navController) }
            composable(Screen.SesionesActivas.route) { SesionesActivasScreen(navController) }

            // Transferencia
            composable(Screen.TransferenciaConfirmar.route) { TransferenciaConfirmarScreen(navController) }
            composable(Screen.TransferenciaAutorizar.route) { TransferenciaAutorizarScreen(navController) }
            composable(Screen.TransferenciaPendiente.route) { TransferenciaPendienteScreen(navController) }
        }
    }
}