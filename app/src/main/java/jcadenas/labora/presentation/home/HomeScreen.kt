package jcadenas.labora.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import jcadenas.labora.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import jcadenas.labora.presentation.settings.SettingsViewModel
import androidx.compose.runtime.collectAsState

@Composable
fun HomeScreen(navController: NavController, settingsViewModel: SettingsViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header con color de la app y el icono
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp, start = 24.dp, end = 24.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher),
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                    contentScale = ContentScale.Fit
                )
                Text(
                    text = "¡Bienvenido a Labora!",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Tu asistente para gestionar la jornada laboral.",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val legalHours by settingsViewModel.legalWeeklyHours.collectAsState()
            var showDialog by remember { mutableStateOf(false) }

            // Card con viñetas descriptivas (más llamativa)
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Lo que puedes hacer:",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Registrar entradas, salidas, pausas y festivos.", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Calcular automáticamente horas trabajadas y horas extra (> ${"%.0f".format(legalHours)}h/semana).", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Summarize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Llevar control de compensaciones y consultar resúmenes semanales.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Ajuste de horas legales
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Horas legales semanales: ${"%.0f".format(legalHours)} h", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = { showDialog = true }) {
                        Text("Configurar horas legales")
                    }
                }
            }

            if (showDialog) {
                var input by remember(legalHours) { mutableStateOf("${"%.0f".format(legalHours)}") }
                AlertDialog(
                    onDismissRequest = { showDialog = false },
                    confirmButton = {
                        TextButton(onClick = {
                            input.toDoubleOrNull()?.let { value ->
                                if (value in 20.0..72.0) { // rango razonable
                                    settingsViewModel.setLegalWeeklyHours(value)
                                    showDialog = false
                                }
                            }
                        }) { Text("Guardar") }
                    },
                    dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancelar") } },
                    title = { Text("Horas legales semanales") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Ingresa las horas legales de tu país")
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                singleLine = true,
                                label = { Text("Horas") }
                            )
                            Text("Rango recomendado: 20 a 72 h")
                        }
                    }
                )
            }

            // Botones grandes con iconos
            Button(
                onClick = { navController.navigate("daily") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Filled.Schedule, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Registro diario", style = MaterialTheme.typography.titleMedium)
            }
            Button(
                onClick = { navController.navigate("weekly") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Filled.DateRange, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Resumen semanal", style = MaterialTheme.typography.titleMedium)
            }

            // Placeholder para futuros accesos directos
            /* Button(onClick={ navController.navigate("bank") }){ Text("Banco de Horas") } */
        }
    }
}
