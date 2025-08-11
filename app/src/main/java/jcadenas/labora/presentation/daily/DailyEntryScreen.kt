package jcadenas.labora.presentation.daily

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.TextButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.heightIn
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import java.time.LocalTime
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter
import androidx.compose.material3.FilterChip
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import jcadenas.labora.presentation.theme.LocalExtendedColors
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Save

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyEntryScreen(viewModel: DailyEntryViewModel) {
    val fecha by viewModel.fecha.collectAsState()
    val horaEntrada by viewModel.horaEntrada.collectAsState()
    val horaSalida by viewModel.horaSalida.collectAsState()
    val minutosPausa by viewModel.minutosPausa.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val esFestivo by viewModel.esFestivo.collectAsState()

    val context = LocalContext.current
    // Fecha visible se maneja vía selector semanal; no se requiere campo editable

    // Observe saved event
    LaunchedEffect(Unit) {
        viewModel.saved.collect {
            Toast.makeText(context, "Jornada guardada", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título con icono y día seleccionado
        val dayAbbrev = when (fecha.dayOfWeek) {
            DayOfWeek.MONDAY -> "Lun"
            DayOfWeek.TUESDAY -> "Mar"
            DayOfWeek.WEDNESDAY -> "Mié"
            DayOfWeek.THURSDAY -> "Jue"
            DayOfWeek.FRIDAY -> "Vie"
            DayOfWeek.SATURDAY -> "Sáb"
            DayOfWeek.SUNDAY -> "Dom"
        }
        val selectedDayText = fecha.format(DateTimeFormatter.ofPattern("dd/MM"))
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
                    text = "Registro diario · $dayAbbrev $selectedDayText",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        // Calendario semanal (navegación por semana y selección de día)
        ElevatedCard {
            Column(Modifier.padding(0.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Banner tonal con rango de semana y degradado sutil
                val startOfWeek = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val endOfWeek = fecha.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                val fmt = DateTimeFormatter.ofPattern("dd/MM")
                val rangeText = "${startOfWeek.format(fmt)} – ${endOfWeek.format(fmt)}"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.04f)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Semana · $rangeText",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                HorizontalDivider()
                SemanaSelector(
                    semanaBase = fecha,
                    selectedDate = fecha,
                    onChangeSemana = { nuevaSemanaStart ->
                        val nuevoDia = nuevaSemanaStart
                        viewModel.cargarFecha(nuevoDia)
                    },
                    onSelectDia = { dia -> viewModel.cargarFecha(dia) }
                )
                HorizontalDivider()
            }
        }

        // Sección: Festivo (compacta)
        ElevatedCard {
            Column(Modifier.padding(0.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Día y condiciones", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        FilterChip(
                            selected = esFestivo,
                            onClick = { viewModel.setFestivo(!esFestivo) },
                            label = { Text("Festivo") }
                        )
                    }
                }
                HorizontalDivider()
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Los días festivos suman 8h automáticamente a la semana. Si además trabajas, se suman como horas adicionales.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Sección: Horarios
        ElevatedCard {
            Column(Modifier.padding(0.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Header con badges
                val workedMinutes = remember(horaEntrada, horaSalida, minutosPausa) {
                    if (horaEntrada != null && horaSalida != null) {
                        val total = java.time.Duration.between(horaEntrada, horaSalida).toMinutes().toInt()
                        (total - (minutosPausa))
                    } else 0
                }
                val baseline = if (esFestivo) 0 else 480
                val extraMinutes = (workedMinutes - baseline).coerceAtLeast(0)
                val extraHours = extraMinutes / 60
                val extraMins = extraMinutes % 60
                val extraLabel = buildString {
                    append("+")
                    if (extraHours > 0) {
                        append("${extraHours}h")
                        if (extraMins > 0) append(" ${extraMins}m")
                    } else {
                        append("${extraMins}m")
                    }
                    append(" extra")
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Horarios", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (esFestivo && workedMinutes > 0) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text("Trabajo en festivo") },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    )
                                )
                            }
                            if (extraMinutes > 0) {
                                AssistChip(
                                    onClick = {},
                                    label = { Text(extraLabel) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = LocalExtendedColors.current.success.copy(alpha = 0.12f)
                                    )
                                )
                            }
                        }
                    }
                }
                HorizontalDivider()
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        value = horaEntrada?.toString() ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hora de entrada") },
                        placeholder = { Text("08:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        supportingText = { Text("Formato HH:MM", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = {
                            IconButton(onClick = {
                                val init = horaEntrada ?: LocalTime.now()
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        val t = LocalTime.of(h, m)
                                        viewModel.setHoraEntrada(t)
                                    },
                                    init.hour, init.minute, true
                                ).show()
                            }) {
                                Icon(Icons.Filled.Schedule, contentDescription = "Elegir hora de entrada")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val init = horaEntrada ?: LocalTime.now()
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        val t = LocalTime.of(h, m)
                                        viewModel.setHoraEntrada(t)
                                    },
                                    init.hour, init.minute, true
                                ).show()
                            }
                    )

                    TextField(
                        value = horaSalida?.toString() ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hora de salida") },
                        placeholder = { Text("17:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        supportingText = { Text("Formato HH:MM", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = {
                            IconButton(onClick = {
                                val init = horaSalida ?: LocalTime.now()
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        val t = LocalTime.of(h, m)
                                        viewModel.setHoraSalida(t)
                                    },
                                    init.hour, init.minute, true
                                ).show()
                            }) {
                                Icon(Icons.Filled.Schedule, contentDescription = "Elegir hora de salida")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val init = horaSalida ?: LocalTime.now()
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        val t = LocalTime.of(h, m)
                                        viewModel.setHoraSalida(t)
                                    },
                                    init.hour, init.minute, true
                                ).show()
                            }
                    )

                    OutlinedTextField(
                        value = minutosPausa.toString(),
                        onValueChange = { new ->
                            val onlyDigits = new.filter { ch -> ch.isDigit() }
                            viewModel.setMinutosPausa(onlyDigits.toIntOrNull() ?: 0)
                        },
                        label = { Text("Minutos de pausa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        }

        // Sección: Notas
        ElevatedCard {
            Column(Modifier.padding(0.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, tonalElevation = 0.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Actividades realizadas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    }
                }
                HorizontalDivider()
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = notas,
                        onValueChange = { viewModel.setNotas(it) },
                        label = { Text("Actividades realizadas (breve)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth()) {
            Button(
                onClick = { viewModel.guardar() },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Guardar", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SemanaSelector(
    semanaBase: LocalDate,
    selectedDate: LocalDate,
    onChangeSemana: (LocalDate) -> Unit,
    onSelectDia: (LocalDate) -> Unit
) {
    // Calcular inicio de semana (Lunes)
    val weekStart = remember(semanaBase) { semanaBase.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    val dias = remember(weekStart) { (0L..5L).map { offset -> weekStart.plusDays(offset) } } // Lun-Sáb
    val fmt = remember { DateTimeFormatter.ofPattern("dd/MM") }
    val currentWeekStart = remember { LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    val enableNext = remember(weekStart, currentWeekStart) { weekStart.isBefore(currentWeekStart) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(
                    onClick = { onChangeSemana(weekStart.minusDays(7)) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Semana anterior")
                }
                TextButton(
                    onClick = { onChangeSemana(weekStart.plusDays(7)) },
                    enabled = enableNext,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Semana siguiente")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(imageVector = Icons.Filled.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${weekStart.format(fmt)} – ${weekStart.plusDays(5).format(fmt)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                dias.forEach { d ->
                    val label = when (d.dayOfWeek) {
                        DayOfWeek.MONDAY -> "Lun"
                        DayOfWeek.TUESDAY -> "Mar"
                        DayOfWeek.WEDNESDAY -> "Mié"
                        DayOfWeek.THURSDAY -> "Jue"
                        DayOfWeek.FRIDAY -> "Vie"
                        DayOfWeek.SATURDAY -> "Sáb"
                        else -> d.dayOfWeek.name.take(3)
                    }
                    val isSelected = d == selectedDate
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            "$label ${d.format(fmt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val dayButtonModifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 36.dp)
                        if (isSelected) {
                            FilledTonalButton(
                                onClick = { onSelectDia(d) },
                                modifier = dayButtonModifier,
                                contentPadding = PaddingValues(vertical = 6.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Text(d.dayOfMonth.toString())
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectDia(d) },
                                modifier = dayButtonModifier,
                                contentPadding = PaddingValues(vertical = 6.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text(d.dayOfMonth.toString())
                            }
                        }
                    }
                }
            }
        }
    }
}
