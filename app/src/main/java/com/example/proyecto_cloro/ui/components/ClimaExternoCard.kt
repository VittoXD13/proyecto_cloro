package com.example.proyecto_cloro.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyecto_cloro.data.model.CondicionesActuales
import com.example.proyecto_cloro.data.remote.ClimaExternoClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

@Composable
fun ClimaExternoCard() {
    val scope = rememberCoroutineScope()
    var ciudad by remember { mutableStateOf("Santiago") }
    var ubicacion by remember { mutableStateOf<String?>(null) }
    var condiciones by remember { mutableStateOf<CondicionesActuales?>(null) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Clima de referencia · Open-Meteo", style = MaterialTheme.typography.titleMedium)
            Text(
                "Dato ambiental externo; no reemplaza una medición de agua.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = ciudad,
                onValueChange = {
                    ciudad = it
                    mensajeError = null
                },
                label = { Text("Ciudad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                enabled = !cargando && ciudad.isNotBlank(),
                onClick = {
                    cargando = true
                    mensajeError = null
                    scope.launch {
                        try {
                            val lugar = ClimaExternoClient.geocodificacion
                                .buscarLugar(ciudad.trim())
                                .results
                                ?.firstOrNull()
                            if (lugar == null) {
                                condiciones = null
                                ubicacion = null
                                mensajeError = "No se encontró esa ciudad."
                            } else {
                                val clima = ClimaExternoClient.clima
                                    .climaActual(lugar.latitude, lugar.longitude)
                                    .current
                                if (clima == null) {
                                    condiciones = null
                                    mensajeError = "El servicio externo no devolvió el clima actual."
                                } else {
                                    condiciones = clima
                                    ubicacion = listOfNotNull(
                                        lugar.name,
                                        lugar.admin1,
                                        lugar.country
                                    ).distinct().joinToString(", ")
                                }
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: IOException) {
                            mensajeError = "No se pudo conectar con Open-Meteo."
                        } catch (error: retrofit2.HttpException) {
                            mensajeError = "Open-Meteo respondió con error ${error.code()}."
                        } finally {
                            cargando = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (cargando) "Consultando..." else "Consultar clima externo")
            }
            if (cargando) CircularProgressIndicator()
            mensajeError?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }
            condiciones?.let { actual ->
                Text(ubicacion.orEmpty(), style = MaterialTheme.typography.titleSmall)
                Text(
                    String.format(Locale.getDefault(), "Temperatura: %.1f °C", actual.temperature_2m)
                )
                Text("Humedad: ${actual.relative_humidity_2m}%")
                Text(
                    String.format(Locale.getDefault(), "Precipitación: %.1f mm", actual.precipitation)
                )
                Text(
                    String.format(Locale.getDefault(), "Viento: %.1f km/h", actual.wind_speed_10m)
                )
                Text("Actualizado: ${actual.time}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
