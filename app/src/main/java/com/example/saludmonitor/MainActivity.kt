package com.example.saludmonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.ViewModelProvider
import com.example.saludmonitor.data.local.AppDatabase
import com.example.saludmonitor.navigation.AppNavigation
import com.example.saludmonitor.viewmodel.PacienteViewModel
import com.example.saludmonitor.viewmodel.PacienteViewModelFactory
import com.example.saludmonitor.viewmodel.ReporteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(applicationContext)
        val pacienteViewModel = ViewModelProvider(
            this,
            PacienteViewModelFactory(database.pacienteDao())
        )[PacienteViewModel::class.java]

        val reporteViewModel = ViewModelProvider(this)[ReporteViewModel::class.java]

        setContent {
            MaterialTheme {
                AppNavigation(
                    pacienteViewModel = pacienteViewModel,
                    reporteViewModel = reporteViewModel
                )
            }
        }
    }
}
