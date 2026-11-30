package com.example.capebe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.capebe.ui.screen.InvitadoHomeScreen
import com.example.capebe.ui.screen.LoginScreen
import com.example.capebe.ui.screen.OperadorHomeScreen
import com.example.capebe.ui.screen.RegisterScreen
import com.example.capebe.ui.theme.CAPEBETheme
import com.example.capebe.ui.viewmodel.InvitadoViewModel
import com.example.capebe.ui.viewmodel.LoginViewModel
import com.example.capebe.ui.viewmodel.OperadorViewModel
import com.example.capebe.ui.viewmodel.RegisterViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val INVITADO_HOME = "invitado_home"
    const val OPERADOR_HOME = "operador_home"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()
    val registerViewModel: RegisterViewModel = viewModel()
    val invitadoViewModel: InvitadoViewModel = viewModel()
    val operadorViewModel: OperadorViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            CAPEBETheme(esOperador = false) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = { rol ->
                        val destino = if (rol.uppercase() == "OPERADOR") {
                            Routes.OPERADOR_HOME
                        } else {
                            Routes.INVITADO_HOME
                        }
                        navController.navigate(destino) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }
        }

        composable(Routes.REGISTER) {
            CAPEBETheme(esOperador = false) {
                RegisterScreen(
                    viewModel = registerViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable(Routes.INVITADO_HOME) {
            CAPEBETheme(esOperador = false) {
                InvitadoHomeScreen(
                    viewModel = invitadoViewModel,
                    nombreUsuario = loginViewModel.nombreUsuarioActual,
                    onLogout = {
                        loginViewModel.limpiarEstado()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.INVITADO_HOME) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(Routes.OPERADOR_HOME) {
            CAPEBETheme(esOperador = true) {
                OperadorHomeScreen(
                    viewModel = operadorViewModel,
                    nombreUsuario = loginViewModel.nombreUsuarioActual,
                    onLogout = {
                        loginViewModel.limpiarEstado()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.OPERADOR_HOME) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}