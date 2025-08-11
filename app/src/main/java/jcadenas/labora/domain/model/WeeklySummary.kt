package jcadenas.labora.domain.model

import java.time.LocalDate

/**
 * Resumen de la semana laboral
 */
data class WeeklySummary(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val totalWorkedHours: Double,
    val extraHoursGenerated: Double,
    val compensacionTomada: Double,
    val saldoCompensacion: Double
)
