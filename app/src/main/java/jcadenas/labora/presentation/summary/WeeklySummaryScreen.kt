package jcadenas.labora.presentation.summary

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import jcadenas.labora.presentation.theme.LocalExtendedColors
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import kotlin.math.abs
import java.time.Instant
import java.time.ZoneId
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import jcadenas.labora.domain.model.WeeklySummary
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklySummaryScreen(viewModel: WeeklySummaryViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    val legalWeekly by viewModel.legalWeeklyHours.collectAsState()

@Composable
fun WeeklyCard(summary: WeeklySummary, legalWeekly: Double) {
    val formatter = DateTimeFormatter.ofPattern("dd/MM")
    val extended = LocalExtendedColors.current
    ElevatedCard {
        Column {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Semana ${summary.weekStart.format(formatter)} – ${summary.weekEnd.format(formatter)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Divider()
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val worked = summary.totalWorkedHours
            val workedColor = when {
                worked <= legalWeekly -> extended.success
                worked <= legalWeekly + 2.0 -> extended.warning
                else -> extended.alert
            }
            Text("Horas trabajadas: ${"%.2f".format(worked)} h", color = workedColor)
            Text("Horas extra generadas: ${"%.2f".format(summary.extraHoursGenerated)} h")
            Text("Horas compensadas: ${"%.2f".format(summary.compensacionTomada)} h")
        }
    }
}

@Composable
fun AggregatedRangeCard(total: WeeklySummary) {
    val formatter = DateTimeFormatter.ofPattern("dd/MM")
    ElevatedCard {
        Column {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Total del rango ${total.weekStart.format(formatter)} – ${total.weekEnd.format(formatter)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Divider()
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Total horas trabajadas: ${"%.2f".format(total.totalWorkedHours)} h")
            Text("Total horas extra generadas: ${"%.2f".format(total.extraHoursGenerated)} h")
            Text("Total horas compensadas: ${"%.2f".format(total.compensacionTomada)} h")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RangeSelector(
    initialStart: LocalDate,
    initialEnd: LocalDate,
    onLoad: (LocalDate, LocalDate) -> Unit,
    onClear: () -> Unit
) {
    var start by remember { mutableStateOf(initialStart) }
    var end by remember { mutableStateOf(initialEnd) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    val df = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    ElevatedCard {
        Column {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Rango de semanas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Divider()
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Inicio: ${start.format(df)}")
                FilledTonalButton(onClick = { showStartPicker = true }, modifier = Modifier.height(44.dp)) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Elegir inicio")
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Fin: ${end.format(df)}")
                FilledTonalButton(onClick = { showEndPicker = true }, modifier = Modifier.height(44.dp)) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Elegir fin")
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onLoad(start, end) }, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Filled.DateRange, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Ver rango")
                }
                OutlinedButton(onClick = onClear, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Limpiar")
                }
            }
        }
    }

    if (showStartPicker) {
        val initialMillis = start.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        start = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    showStartPicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showStartPicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }

    if (showEndPicker) {
        val initialMillis = end.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        end = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                    }
                    showEndPicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showEndPicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = state) }
    }
}

    val summary = viewModel.summary.collectAsState().value
    val selectedDate = viewModel.selectedDate.collectAsState().value
    val rangeWeekly = viewModel.rangeWeekly.collectAsState().value
    val rangeTotal = viewModel.rangeTotal.collectAsState().value

    if (summary == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Sin datos para esta semana")
        }
        return
    }

    val formatter = DateTimeFormatter.ofPattern("dd/MM")

    val saldo = viewModel.saldoCompensacion.collectAsState().value
    val totalExtraGenerada = viewModel.totalExtraGenerada.collectAsState().value

    val snackbarHostState = remember { SnackbarHostState() }
    val extended = LocalExtendedColors.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header de sección al estilo Home
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = jcadenas.labora.R.drawable.ic_launcher),
                        contentDescription = "Labora",
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Resumen semanal",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Controles de navegación de semana
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = { viewModel.previousWeek() },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Semana anterior")
                }
                Spacer(Modifier.weight(1f))
                val today = LocalDate.now()
                val currentWeekStart = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val selectedWeekStart = summary.weekStart
                val canGoNext = selectedWeekStart.isBefore(currentWeekStart)
                FilledTonalButton(
                    onClick = { viewModel.nextWeek() },
                    enabled = canGoNext,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Semana siguiente")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }

            // Banner tonal con rango de semana y degradado sutil
            val rangeText = "${summary.weekStart.format(formatter)} – ${summary.weekEnd.format(formatter)}"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        ),
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(vertical = 10.dp, horizontal = 14.dp)
            ) {
                Text(
                    text = "Semana $rangeText",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }

            // Badge de acumulado de horas extra generadas (histórico de semanas con registros)
            val totalMinutes = (totalExtraGenerada * 60.0).toInt()
            val sign = if (totalMinutes >= 0) "+" else "−"
            val absMin = abs(totalMinutes)
            val h = absMin / 60
            val m = absMin % 60
            val label = buildString {
                append("$sign")
                if (h > 0) {
                    append("${h}h")
                    if (m > 0) append(" ${m}m")
                } else {
                    append("${m}m")
                }
                append(" acumuladas")
            }
            val chipColor = extended.success.copy(alpha = 0.15f)
            AssistChip(
                onClick = {},
                label = { Text(label) },
                colors = AssistChipDefaults.assistChipColors(containerColor = chipColor)
            )

            ElevatedCard {
                // Header tonal con chip de saldo
                Column {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Resumen de horas",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Divider()
                }

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val worked = summary.totalWorkedHours
                    val workedColor = when {
                        worked <= legalWeekly -> extended.success
                        worked <= legalWeekly + 2.0 -> extended.warning
                        else -> extended.alert
                    }
                    // Horas laborales objetivo de la semana (configurable)
                    Text("Horas laborales: ${"%.0f".format(legalWeekly)} h", color = MaterialTheme.colorScheme.onSurface)
                    // Total de horas trabajadas
                    Text(
                        "Horas trabajadas: ${"%.2f".format(worked)} h",
                        color = workedColor
                    )
                    // Total de horas extra generadas
                    Text("Horas extra generadas: ${"%.2f".format(summary.extraHoursGenerated)} h", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            // Selector de rango de semanas
            RangeSelector(
                initialStart = summary.weekStart,
                initialEnd = summary.weekEnd,
                onLoad = { start, end -> viewModel.loadRange(start, end) },
                onClear = { viewModel.clearRange() }
            )

            // Lista de semanas del rango seleccionado (en Card)
            if (rangeWeekly.isNotEmpty()) {
                ElevatedCard {
                    Column {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Semanas del rango",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Divider()
                    }
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rangeWeekly.forEach { wk ->
                            WeeklyCard(wk, legalWeekly)
                        }
                    }
                }
            }

            // Card de total del rango
            rangeTotal?.let { total ->
                AggregatedRangeCard(total)
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Registrar compensación")
        }

        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }

    if (showDialog) {
        CompensacionDialog(
            onCancel = { showDialog = false },
            onSave = { horas, fecha, notas ->
                viewModel.registrarCompensacion(horas, fecha, notas)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompensacionDialog(onCancel: () -> Unit, onSave: (Double, LocalDate, String?) -> Unit) {
    var horasText by remember { mutableStateOf("") }
    var notasText by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Registrar compensación") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fecha: ${selectedDate.format(dateFormatter)}")
                    FilledTonalButton(onClick = { showDatePicker = true }) { Text("Elegir fecha") }
                }
                OutlinedTextField(
                    value = horasText,
                    onValueChange = { horasText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Horas a compensar") }
                )
                OutlinedTextField(
                    value = notasText,
                    onValueChange = { notasText = it },
                    label = { Text("Notas (opcional)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val horas = horasText.toDoubleOrNull() ?: 0.0
                onSave(horas, selectedDate, notasText.takeIf { it.isNotBlank() })
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancelar") }
        }
    )

    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val dateState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val millis = dateState.selectedDateMillis
                    if (millis != null) {
                        val ld = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        selectedDate = ld
                    }
                    showDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }
}
