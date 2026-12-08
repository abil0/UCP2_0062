package com.example.ucp2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.ui.screen.DetailScreen
import com.example.ucp2.ui.screen.EditScreen
import com.example.ucp2.ui.screen.KatalogScreen
import com.example.ucp2.ui.screen.LoginScreen
import com.example.ucp2.ui.screen.TambahScreen
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.HewanViewModel

@Composable
fun AppNavGraph(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    isLoggedInAtStart: Boolean
) {
    val navController = rememberNavController()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    // Guard token: layar awal ditentukan sekali, saat app dibuka
    val startDestination = remember {
        if (isLoggedInAtStart) Routes.KATALOG else Routes.LOGIN
    }

    // Login berhasil -> masuk Katalog. Sesi berakhir -> kembali ke Login dan kosongkan back stack.
    LaunchedEffect(isLoggedIn) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        when (isLoggedIn) {
            true -> if (currentRoute == Routes.LOGIN) {
                navController.navigate(Routes.KATALOG) {
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
            false -> if (currentRoute != Routes.LOGIN) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(navController.graph.id) { inclusive = true }
                }
            }
            null -> Unit
        }
    }

    val onSessionExpired = {
        hewanViewModel.resetAll()
        authViewModel.onSessionExpired()
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(authViewModel)
        }

        composable(Routes.KATALOG) {
            KatalogScreen(
                viewModel = hewanViewModel,
                onSessionExpired = onSessionExpired,
                onAddClick = { navController.navigate(Routes.TAMBAH) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) }
            )
        }

        composable(Routes.TAMBAH) {
            TambahScreen(
                viewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onSessionExpired = onSessionExpired
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            DetailScreen(
                viewModel = hewanViewModel,
                id = id,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(it)) },
                onDeleted = { navController.popBackStack() },
                onSessionExpired = onSessionExpired
            )
        }

        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: return@composable
            EditScreen(
                viewModel = hewanViewModel,
                id = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onSessionExpired = onSessionExpired
            )
        }
    }
}