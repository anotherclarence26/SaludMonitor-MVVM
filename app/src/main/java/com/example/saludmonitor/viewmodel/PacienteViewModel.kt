package com.example.saludmonitor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.saludmonitor.data.local.PacienteDao
import com.example.saludmonitor.data.local.PacienteEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PacienteViewModel(private val dao: PacienteDao) : ViewModel() {

    val pacientes: StateFlow<List<PacienteEntity>> = dao.obtenerTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun agregarPaciente(nombre: String, edad: Int, documento: String, diagnostico: String) {
        viewModelScope.launch {
            dao.insertar(
                PacienteEntity(
                    nombre = nombre.trim(),
                    edad = edad,
                    documento = documento.trim(),
                    diagnostico = diagnostico.trim()
                )
            )
        }
    }

    fun eliminarPaciente(paciente: PacienteEntity) {
        viewModelScope.launch {
            dao.eliminar(paciente)
        }
    }
}

class PacienteViewModelFactory(private val dao: PacienteDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PacienteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PacienteViewModel(dao) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}
