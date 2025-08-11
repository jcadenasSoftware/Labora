package jcadenas.labora.data.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val legalWeeklyHoursFlow: Flow<Double>
    suspend fun getLegalWeeklyHours(): Double
    suspend fun setLegalWeeklyHours(value: Double)
}
