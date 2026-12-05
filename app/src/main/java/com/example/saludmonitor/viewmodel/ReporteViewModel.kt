package com.example.saludmonitor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saludmonitor.data.remote.RetrofitClient
import com.example.saludmonitor.model.ReporteDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ReporteUiState {
    data object Cargando : ReporteUiState
    data class Exito(val reportes: List<ReporteDto>, val mensaje: String? = null) : ReporteUiState
    data class Error(val mensaje: String) : ReporteUiState
}

class ReporteViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ReporteUiState>(ReporteUiState.Cargando)
    val uiState: StateFlow<ReporteUiState> = _uiState.asStateFlow()

    private var listaActual: List<ReporteDto> = emptyList()

    init {
        cargarReportes()
    }

    fun cargarReportes() {
        viewModelScope.launch {
            _uiState.value = ReporteUiState.Cargando
            try {
                val respuesta = RetrofitClient.apiService.obtenerReportes().take(20)
                listaActual = respuesta
                _uiState.value = ReporteUiState.Exito(reportes = listaActual)
            } catch (e: Exception) {
                _uiState.value = ReporteUiState.Error(
                    "Error al conectar con el servidor: ${e.localizedMessage ?: "Sin conexión"}"
                )
            }
        }
    }

    fun enviarReporte(titulo: String, contenido: String) {
        viewModelScope.launch {
            _uiState.value = ReporteUiState.Cargando
            try {
                val nuevo = ReporteDto(
                    userId = 1,
                    title = titulo.trim(),
                    body = contenido.trim()
                )
                val creado = RetrofitClient.apiService.publicarReporte(nuevo)
                listaActual = listOf(creado) + listaActual
                _uiState.value = ReporteUiState.Exito(
                    reportes = listaActual,
                    mensaje = "Reporte #${creado.id ?: "nuevo"} publicado correctamente"
                )
            } catch (e: Exception) {
                _uiState.value = ReporteUiState.Error(
                    "No se pudo enviar el reporte: ${e.localizedMessage ?: "Error de red"}"
                )
            }
        }
    }
}
