package com.example.saludmonitor.view

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.sqrt

@Composable
fun SensoresScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var ejeX by remember { mutableFloatStateOf(0f) }
    var ejeY by remember { mutableFloatStateOf(0f) }
    var ejeZ by remember { mutableFloatStateOf(0f) }
    var sensorDisponible by remember { mutableStateOf(true) }
    var sensorActivo by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (acelerometro == null) {
            sensorDisponible = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event?.let {
                        ejeX = it.values[0]
                        ejeY = it.values[1]
                        ejeZ = it.values[2]
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            fun registrar() {
                sensorManager.registerListener(listener, acelerometro, SensorManager.SENSOR_DELAY_UI)
                sensorActivo = true
            }

            fun liberar() {
                sensorManager.unregisterListener(listener)
                sensorActivo = false
            }

            val lifecycleObserver = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> registrar()
                    Lifecycle.Event.ON_PAUSE -> liberar()
                    else -> Unit
                }
            }

            lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
            registrar()

            onDispose {
                liberar()
                lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            }
        }
    }

    val magnitud = sqrt(ejeX * ejeX + ejeY * ejeY + ejeZ * ejeZ)
    val estadoMovimiento = when {
        abs(magnitud - 9.81f) < 1.5f -> "En reposo"
        abs(magnitud - 9.81f) < 5.0f -> "Movimiento moderado"
        else -> "Movimiento brusco detectado"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Monitoreo Físico (Acelerómetro)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (!sensorDisponible) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Text(
                    text = "Este dispositivo no cuenta con sensor de acelerómetro.",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp)
                    )
                    Column {
                        Text(
                            text = if (sensorActivo) "Sensor Activo (Tiempo real)" else "Sensor Pausado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Estado: $estadoMovimiento (|a| = ${"%.2f".format(magnitud)} m/s²)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            TarjetaEje(etiqueta = "Eje X (Lateral)", valor = ejeX)
            TarjetaEje(etiqueta = "Eje Y (Vertical)", valor = ejeY)
            TarjetaEje(etiqueta = "Eje Z (Profundidad)", valor = ejeZ)

            Text(
                text = "Nota: El recurso del sensor se libera automáticamente mediante DisposableEffect al cambiar de pestaña o minimizar la aplicación.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TarjetaEje(etiqueta: String, valor: Float) {
    val progreso = (abs(valor) / 20f).coerceIn(0f, 1f)
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = etiqueta, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${"%.2f".format(valor)} m/s²",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            LinearProgressIndicator(
                progress = { progreso },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
