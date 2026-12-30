package com.example.raportmandiri.navigation

import com.example.raportmandiri.ui.persetujuan.PersetujuanScreen
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.raportmandiri.data.local.Session
import com.example.raportmandiri.data.local.TokenStore
import com.example.raportmandiri.data.repository.SessionManager
import com.example.raportmandiri.ui.auth.LoginScreen
import com.example.raportmandiri.ui.auth.RegisterScreen
import com.example.raportmandiri.ui.dashboard.DashboardScreen
import com.example.raportmandiri.ui.master.MasterScreen
import com.example.raportmandiri.ui.nilai.NilaiScreen
import com.example.raportmandiri.ui.raport.RaportScreen
import com.example.raportmandiri.ui.siswa.SiswaScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Loaded(val session: Session?)

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
    val state by produceState<Loaded?>(null) {
        SessionManager.logoutIfIdle()
        TokenStore.session.collect { value = Loaded(it) }
    }
    val loaded = state ?: return
    val session = loaded.session
    val scope = rememberCoroutineScope()
    val start = remember { if (session == null) Routes.LOGIN else Routes.DASHBOARD }

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.DASHBOARD) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegistered = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.DASHBOARD) {
            session?.let { DashboardScreen(
                    name = it.name,
                    role = it.role,
                    onKelolaSiswa = { navController.navigate(Routes.SISWA) },
                    onLihatNilai = { navController.navigate(Routes.RAPORT) },
                    onInputNilai = { navController.navigate(Routes.NILAI) },
                    onPersetujuan = { navController.navigate(Routes.PERSETUJUAN) },
                    onDataMaster = { navController.navigate(Routes.MASTER) },
                    onLogout = { scope.launch { SessionManager.logout() } }
                ) }
        }
        composable(Routes.RAPORT) {
            if (session?.role == "siswa") RaportScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.NILAI) {
            if (session?.role == "guru") NilaiScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.MASTER) {
            if (session?.role == "guru") MasterScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.PERSETUJUAN) {
            if (session?.role == "guru") PersetujuanScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SISWA) {
            if (session?.role == "guru") SiswaScreen(onBack = { navController.popBackStack() })
        }
    }

    // Satu tempat untuk semua sebab sesi berakhir: logout, idle, refresh ditolak
    LaunchedEffect(session == null) {
        val route = navController.currentDestination?.route
        if (session == null && (route == Routes.DASHBOARD || route == Routes.SISWA || route == Routes.MASTER || route == Routes.NILAI || route == Routes.RAPORT || route == Routes.PERSETUJUAN)) {
            navController.navigate(Routes.LOGIN) { popUpTo(Routes.DASHBOARD) { inclusive = true } }
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            SessionManager.logoutIfIdle()
        }
    }
}
