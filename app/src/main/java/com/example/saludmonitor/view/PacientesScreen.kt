package com.example.saludmonitor.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.saludmonitor.data.local.PacienteEntity
import com.example.saludmonitor.viewmodel.PacienteViewModel

@Composable
fun PacientesScreen(viewModel: PacienteViewModel) {
    val listaPacientes by viewModel.pacientes.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var edadTexto by remember { mutableStateOf("") }
    var documento by remember { mutableStateOf("") }
    var diagnostico by remember { mutableStateOf("") }
    var errorFormulario by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Gestión Local de Pacientes",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; errorFormulario = null },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = edadTexto,
                        onValueChange = { edadTexto = it.filter { c -> c.isDigit() }; errorFormulario = null },
                        label = { Text("Edad") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = documento,
                        onValueChange = { documento = it; errorFormulario = null },
                        label = { Text("Documento") },
                        singleLine = true,
                        modifier = Modifier.weight(1.5f)
                    )
                }
                OutlinedTextField(
                    value = diagnostico,
                    onValueChange = { diagnostico = it },
                    label = { Text("Observación / Motivo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                errorFormulario?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        val edad = edadTexto.toIntOrNull()
                        when {
                            nombre.isBlank() || documento.isBlank() ->
                                errorFormulario = "Nombre y documento son obligatorios."
                            edad == null || edad <= 0 || edad > 130 ->
                                errorFormulario = "Ingresa una edad válida."
                            else -> {
                                viewModel.agregarPaciente(
                                    nombre = nombre,
                                    edad = edad,
                                    documento = documento,
                                    diagnostico = diagnostico.ifBlank { "Control general" }
                                )
                                nombre = ""
                                edadTexto = ""
                                documento = ""
                                diagnostico = ""
                                errorFormulario = null
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Guardar en SQLite")
                }
            }
        }

        Text(
            text = "Pacientes registrados (${listaPacientes.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        if (listaPacientes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No hay pacientes guardados aún.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items = listaPacientes, key = { it.id }) { paciente ->
                    ItemPaciente(
                        paciente = paciente,
                        onEliminar = { viewModel.eliminarPaciente(paciente) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemPaciente(paciente: PacienteEntity, onEliminar: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${paciente.nombre} (${paciente.edad} años)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Doc: ${paciente.documento}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Nota: ${paciente.diagnostico}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar paciente",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
