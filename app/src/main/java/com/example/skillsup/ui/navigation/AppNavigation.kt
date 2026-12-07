package com.example.skillsup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.skillsup.data.repository.SkillsUpRepository
import com.example.skillsup.ui.admin.AdminHorasScreen
import com.example.skillsup.ui.asesorias.PublicarAsesoriaScreen
import com.example.skillsup.ui.auth.LoginScreen
import com.example.skillsup.ui.auth.RegistroScreen
import com.example.skillsup.ui.catalogo.CatalogoScreen
import com.example.skillsup.ui.cursos.CursosNoticiasScreen
import com.example.skillsup.ui.cursos.MisActividadesScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val destinoInicial = remember {
        if (SkillsUpRepository.usuarioActual.value != null) Routes.CATALOGO else Routes.LOGIN
    }

    NavHost(
        navController = navController,
        startDestination = destinoInicial
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginExitoso = {
                    navController.navigate(Routes.CATALOGO) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onIrARegistro = { navController.navigate(Routes.REGISTRO) }
            )
        }

        composable(Routes.REGISTRO) {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate(Routes.CATALOGO) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.CATALOGO) {
            CatalogoScreen(
                onIrAPublicar = { navController.navigate(Routes.PUBLICAR_ASESORIA) },
                onIrACursosNoticias = { navController.navigate(Routes.CURSOS_NOTICIAS) },
                onIrAMisActividades = { navController.navigate(Routes.MIS_ACTIVIDADES) },
                onIrAAdminHoras = { navController.navigate(Routes.ADMIN_HORAS) },
                onCerrarSesion = {
                    SkillsUpRepository.cerrarSesion()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PUBLICAR_ASESORIA) {
            PublicarAsesoriaScreen(
                onVolver = { navController.popBackStack() },
                onPublicado = { navController.popBackStack() }
            )
        }

        composable(Routes.CURSOS_NOTICIAS) {
            CursosNoticiasScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.MIS_ACTIVIDADES) {
            MisActividadesScreen(
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Routes.ADMIN_HORAS) {
            AdminHorasScreen(
                onVolver = { navController.popBackStack() }
            )
        }
    }
}