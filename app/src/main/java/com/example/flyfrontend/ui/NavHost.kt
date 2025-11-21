package com.example.flyfrontend.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.flyfrontend.ui.auth.AuthViewModel
import com.example.flyfrontend.ui.auth.LoginScreen
import com.example.flyfrontend.ui.auth.RegisterScreen
import com.example.flyfrontend.ui.flight.FlightListScreen
import com.example.flyfrontend.ui.flight.FlightViewModel
import com.example.flyfrontend.ui.flight.SeatsScreen
import com.example.flyfrontend.ui.profile.ProfileScreen

object TicketsDestinations {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "tickets_list"
    const val SEATS = "tickets_seats"
    const val PROFILE = "profile"
}

@Composable
fun TicketsNavHost() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = hiltViewModel()
    val flightViewModel: FlightViewModel = hiltViewModel()

    val hasToken by authViewModel.hasToken.collectAsStateWithLifecycle()
    var startDestination: String? by remember { mutableStateOf(null) }

    LaunchedEffect(hasToken) {
        // Wait for first emission from tokenFlow
        hasToken?.let {
            if (hasToken == true) {
                flightViewModel.loadAllFlights()
                startDestination = TicketsDestinations.LIST
            } else {
                startDestination = TicketsDestinations.LOGIN
            }
        }
    }

    startDestination?.let {
        NavHost(
            navController = navController,
            startDestination = it
        ) {
            composable(TicketsDestinations.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onAccountAbsence = {
                        navController.navigate(TicketsDestinations.REGISTER)
                    },
                    onLoginSuccess = {
                        navController.navigate(TicketsDestinations.LIST) {
                            popUpTo(TicketsDestinations.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(TicketsDestinations.REGISTER) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(TicketsDestinations.LOGIN) {
                            popUpTo(TicketsDestinations.REGISTER) { inclusive = true }
                        }
                    }
                )
            }

            composable(TicketsDestinations.LIST) {
                FlightListScreen(
                    viewModel = flightViewModel,
                    onFlightClick = { flightId ->
                        flightViewModel.clearSeats()
                        flightViewModel.loadSeats(flightId)
                        navController.navigate("${TicketsDestinations.SEATS}/$flightId")
                    },
                    onProfile = {
                        navController.navigate(TicketsDestinations.PROFILE)
                    }
                )
            }

            composable(
                route = "${TicketsDestinations.SEATS}/{flightId}",
                arguments = listOf(navArgument("flightId") { type = NavType.LongType })
            ) { backStackEntry ->
                val flightId = backStackEntry.arguments?.getLong("flightId") ?: 0L
                SeatsScreen(
                    flightViewModel = flightViewModel,
                    flightId = flightId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(TicketsDestinations.PROFILE) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate(TicketsDestinations.LOGIN) {
                            popUpTo(TicketsDestinations.LIST) { inclusive = true }
                        }
                    },
                    onBack = {
                        navController.navigate(TicketsDestinations.LIST) {
                            popUpTo(TicketsDestinations.PROFILE) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}