package jcadenas.labora.domain.repository

import jcadenas.labora.data.database.*
import jcadenas.labora.domain.model.WeeklySummary
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface LaboraRepository {
    /** Guarda o actualiza la jornada de un día */
    suspend fun upsertJornada(jornada: JornadaEntity)

    suspend fun getJornada(date: LocalDate): JornadaEntity?

    /** Registra horas extra */
    suspend fun insertExtra(extra: ExtraEntity)

    /** Registra horas compensadas */
    suspend fun insertCompensacion(comp: CompensacionEntity)

    /** Obtiene el saldo total de horas compensatorias */
    suspend fun saldoCompensacion(): Double

    /** Resumen semanal para la semana que contiene la fecha indicada (lunes-domingo) */
    suspend fun weeklySummary(forDate: LocalDate): WeeklySummary

    /** Flujo en vivo del saldo de compensación */
    fun observeSaldoCompensacion(): Flow<Double>

    /** Total histórico de horas extra generadas (suma de extras por cada semana con registros) */
    suspend fun totalExtraGenerada(): Double
}
