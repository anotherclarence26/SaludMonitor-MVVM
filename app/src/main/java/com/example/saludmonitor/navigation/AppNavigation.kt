package com.example.saludmonitor.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.saludmonitor.view.PacientesScreen
import com.example.saludmonitor.view.ReportesScreen
import com.example.saludmonitor.view.SensoresScreen
import com.example.saludmonitor.viewmodel.PacienteViewModel
import com.example.saludmonitor.viewmodel.ReporteViewModel

sealed class Destino(val ruta: String, val titulo: String, val icono: ImageVector) {
    data object Sensores : Destino("sensores", "Sensores", Icons.Default.Sensors)
    data object Pacientes : Destino("pacientes", "Pacientes", Icons.Default.People)
    data object Reportes : Destino("reportes", "Red", Icons.Default.Cloud)
}

@Composable
fun AppNavigation(
    pacienteViewModel: PacienteViewModel,
    reporteViewModel: ReporteViewModel
) {
    val navController = rememberNavController()
    val pestanas = listOf(Destino.Sensores, Destino.Pacientes, Destino.Reportes)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                pestanas.forEach { destino ->
                    NavigationBarItem(
                        selected = rutaActual == destino.ruta,
                        onClick = {
                            navController.navigate(destino.ruta) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destino.icono, contentDescription = destino.titulo) },
                        label = { Text(destino.titulo) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destino.Sensores.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destino.Sensores.ruta) {
                SensoresScreen()
            }
            composable(Destino.Pacientes.ruta) {
                PacientesScreen(viewModel = pacienteViewModel)
            }
            composable(Destino.Reportes.ruta) {
                ReportesScreen(viewModel = reporteViewModel)
            }
        }
    }
}
