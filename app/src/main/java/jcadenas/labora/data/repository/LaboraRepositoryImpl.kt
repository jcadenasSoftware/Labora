package jcadenas.labora.data.repository

import jcadenas.labora.data.database.*
import jcadenas.labora.domain.model.WeeklySummary
import jcadenas.labora.domain.repository.LaboraRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import jcadenas.labora.data.settings.SettingsRepository

class LaboraRepositoryImpl(
    private val jornadaDao: JornadaDao,
    private val extraDao: ExtraDao,
    private val compensacionDao: CompensacionDao,
    private val settings: SettingsRepository
) : LaboraRepository {

    override suspend fun upsertJornada(jornada: JornadaEntity) {
        jornadaDao.upsert(jornada)
    }

    override suspend fun getJornada(date: LocalDate): JornadaEntity? = jornadaDao.getByDate(date)

    override suspend fun insertExtra(extra: ExtraEntity) {
        extraDao.insert(extra)
    }

    override suspend fun insertCompensacion(comp: CompensacionEntity) {
        compensacionDao.insert(comp)
    }

    override suspend fun saldoCompensacion(): Double {
        val totalExtra = extraDao.totalExtra() ?: 0.0
        val totalComp = compensacionDao.totalCompensadas() ?: 0.0
        return totalExtra - totalComp
    }

    override fun observeSaldoCompensacion(): Flow<Double> = combine(
        extraDao.totalExtraFlow(),
        compensacionDao.totalCompensadasFlow()
    ) { extra, comp -> (extra ?: 0.0) - (comp ?: 0.0) }

    override suspend fun weeklySummary(forDate: LocalDate): WeeklySummary {
        val weekStart = forDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        // Fin de semana debe ser domingo para incluir la semana completa (Lun-Dom)
        val weekEnd = forDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))

        // Total horas trabajadas (manejo de festivos y horas nulas)
        val jornadas = jornadaDao.getAll().filter { it.fecha in weekStart..weekEnd }
        val totalWorkedHours = jornadas.sumOf { jornada ->
            var dayHours = 0.0
            if (jornada.esFestivo) {
                dayHours += 8.0 // 8h automáticas por festivo
            }
            val entrada = jornada.horaEntrada
            val salida = jornada.horaSalida
            if (entrada != null && salida != null) {
                val workedMinutes = (java.time.Duration.between(entrada, salida).toMinutes() - jornada.minutosPausa).coerceAtLeast(0)
                dayHours += workedMinutes / 60.0
            }
            dayHours
        }

        // Horas extra de la semana según la regla configurable (por defecto 44h/semana)
        val legalWeekly = settings.getLegalWeeklyHours()
        val extraHoursGenerated = kotlin.math.max(0.0, totalWorkedHours - legalWeekly)
        val compensacionTomadaList = compensacionDao.getBetween(weekStart, weekEnd)
        val compensacionTomada = compensacionTomadaList.sumOf { it.horasCompensadas }
        // Saldo semanal (delta de la semana): extras generadas menos compensaciones tomadas en la semana
        val saldo = extraHoursGenerated - compensacionTomada

        return WeeklySummary(
            weekStart = weekStart,
            weekEnd = weekEnd,
            totalWorkedHours = totalWorkedHours,
            extraHoursGenerated = extraHoursGenerated,
            compensacionTomada = compensacionTomada,
            saldoCompensacion = saldo
        )
    }

    override suspend fun totalExtraGenerada(): Double {
        // Obtiene todas las jornadas y agrupa por semana (Lun-Dom)
        val todas = jornadaDao.getAll()
        if (todas.isEmpty()) return 0.0

        val porSemana = todas.groupBy { jornada ->
            jornada.fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        }

        var total = 0.0
        for ((weekStart, jornadas) in porSemana) {
            val totalWorkedHours = jornadas.sumOf { jornada ->
                var dayHours = 0.0
                if (jornada.esFestivo) dayHours += 8.0
                val entrada = jornada.horaEntrada
                val salida = jornada.horaSalida
                if (entrada != null && salida != null) {
                    val workedMinutes = (java.time.Duration.between(entrada, salida).toMinutes() - jornada.minutosPausa).coerceAtLeast(0)
                    dayHours += workedMinutes / 60.0
                }
                dayHours
            }
            val legalWeekly = settings.getLegalWeeklyHours()
            val extra = kotlin.math.max(0.0, totalWorkedHours - legalWeekly)
            total += extra
        }
        return total
    }
}
