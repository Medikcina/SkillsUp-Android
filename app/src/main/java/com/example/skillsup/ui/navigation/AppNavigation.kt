package com.example.skillsup.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            PantallaTemporal(
                titulo = "Login - Skills Up",
                textoBoton = "Ir al Catálogo",
                onClick = { navController.navigate(Routes.CATALOGO) }
            )
        }
        composable(Routes.REGISTRO) {
            PantallaTemporal(
                titulo = "Registro y Selección de Rol",
                textoBoton = "Volver a Login",
                onClick = { navController.popBackStack() }
            )
        }
        composable(Routes.CATALOGO) {
            PantallaTemporal(
                titulo = "Catálogo de Asesorías",
                textoBoton = "Publicar Asesoría",
                onClick = { navController.navigate(Routes.PUBLICAR_ASESORIA) }
            )
        }
        composable(Routes.PUBLICAR_ASESORIA) {
            PantallaTemporal(
                titulo = "Publicar Asesoría",
                textoBoton = "Ver Cursos y Noticias",
                onClick = { navController.navigate(Routes.CURSOS_NOTICIAS) }
            )
        }
        composable(Routes.CURSOS_NOTICIAS) {
            PantallaTemporal(
                titulo = "Cursos y Noticias",
                textoBoton = "Panel Admin y Horas",
                onClick = { navController.navigate(Routes.ADMIN_HORAS) }
            )
        }
        composable(Routes.ADMIN_HORAS) {
            PantallaTemporal(
                titulo = "Moderación y Verificación de Horas",
                textoBoton = "Volver al Inicio",
                onClick = { navController.navigate(Routes.LOGIN) }
            )
        }
    }
}

@Composable
private fun PantallaTemporal(
    titulo: String,
    textoBoton: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = titulo, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onClick) {
            Text(text = textoBoton)
        }
    }
}