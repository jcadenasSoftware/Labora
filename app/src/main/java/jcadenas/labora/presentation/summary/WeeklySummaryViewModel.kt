package jcadenas.labora.presentation.summary

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import jcadenas.labora.data.database.LaboraDatabase
import jcadenas.labora.data.database.CompensacionEntity
import jcadenas.labora.data.repository.LaboraRepositoryImpl
import jcadenas.labora.data.settings.SettingsRepositoryImpl
import jcadenas.labora.domain.model.WeeklySummary
import jcadenas.labora.domain.repository.LaboraRepository
import jcadenas.labora.domain.usecase.GenerarResumenSemanalUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

class WeeklySummaryViewModel(
    private val repository: LaboraRepository,
    private val settings: jcadenas.labora.data.settings.SettingsRepository
) : ViewModel() {

    private val generarResumen = GenerarResumenSemanalUseCase(repository)

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate

    private val _summary = MutableStateFlow<WeeklySummary?>(null)
    val summary: StateFlow<WeeklySummary?> = _summary

    val saldoCompensacion = repository.observeSaldoCompensacion()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Total histórico de horas extra generadas (todas las semanas con registros)
    private val _totalExtraGenerada = MutableStateFlow(0.0)
    val totalExtraGenerada: StateFlow<Double> = _totalExtraGenerada

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events

    // Resumen de rango (multi-semana)
    private val _rangeWeekly = MutableStateFlow<List<WeeklySummary>>(emptyList())
    val rangeWeekly: StateFlow<List<WeeklySummary>> = _rangeWeekly
    private val _rangeTotal = MutableStateFlow<WeeklySummary?>(null)
    val rangeTotal: StateFlow<WeeklySummary?> = _rangeTotal

    // Horas legales configurables (por defecto 44.0)
    val legalWeeklyHours: StateFlow<Double> = settings.legalWeeklyHoursFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 44.0)

    init {
        refresh()
    }

    fun refresh(date: LocalDate = _selectedDate.value) {
        viewModelScope.launch {
            _selectedDate.value = date
            _summary.value = generarResumen(date)
            // Recalcular total de extras generadas
            _totalExtraGenerada.value = repository.totalExtraGenerada()
        }
    }

    fun previousWeek() {
        val newDate = _selectedDate.value.minusDays(7)
        refresh(newDate)
    }

    fun nextWeek() {
        val newDate = _selectedDate.value.plusDays(7)
        refresh(newDate)
    }

    fun clearRange() {
        _rangeWeekly.value = emptyList()
        _rangeTotal.value = null
    }

    fun loadRange(start: LocalDate, end: LocalDate) {
        viewModelScope.launch {
            // Normalizar a lunes y domingo
            val startWeek = start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val endWeek = end.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
            var cursor = startWeek
            val weekly = mutableListOf<WeeklySummary>()
            while (!cursor.isAfter(endWeek)) {
                weekly += generarResumen(cursor)
                cursor = cursor.plusDays(7)
            }
            _rangeWeekly.value = weekly
            if (weekly.isEmpty()) {
                _rangeTotal.value = null
            } else {
                val totalWorked = weekly.sumOf { it.totalWorkedHours }
                val extraGen = weekly.sumOf { it.extraHoursGenerated }
                val compTomada = weekly.sumOf { it.compensacionTomada }
                // Saldo del rango: delta acumulado del rango (no el histórico)
                val saldo = weekly.sumOf { it.extraHoursGenerated - it.compensacionTomada }
                _rangeTotal.value = WeeklySummary(
                    weekStart = startWeek,
                    weekEnd = endWeek,
                    totalWorkedHours = totalWorked,
                    extraHoursGenerated = extraGen,
                    compensacionTomada = compTomada,
                    saldoCompensacion = saldo
                )
            }
        }
    }

    fun registrarCompensacion(horas: Double, fecha: LocalDate, notas: String?) = viewModelScope.launch {
        if (horas <= 0) {
            _events.emit("Horas inválidas")
            return@launch
        }
        repository.insertCompensacion(
            CompensacionEntity(
                fecha = fecha,
                horasCompensadas = horas,
                notas = notas
            )
        )
        _events.emit("Compensación registrada")
        refresh(fecha)
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = Room.databaseBuilder(
                context,
                LaboraDatabase::class.java,
                "labora.db"
            ).build()
            val repo = LaboraRepositoryImpl(
                db.jornadaDao(),
                db.extraDao(),
                db.compensacionDao(),
                SettingsRepositoryImpl(context)
            )
            @Suppress("UNCHECKED_CAST")
            val settingsRepo = SettingsRepositoryImpl(context)
            return WeeklySummaryViewModel(repo, settingsRepo) as T
        }
    }
}
