package jcadenas.labora.data.settings

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import java.io.IOException

private const val SETTINGS_NAME = "labora_settings"
private val Context.dataStore by preferencesDataStore(name = SETTINGS_NAME)

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private object Keys {
        val LEGAL_WEEKLY_HOURS = doublePreferencesKey("legal_weekly_hours")
    }

    override val legalWeeklyHoursFlow: Flow<Double> =
        context.dataStore.data
            .catch { e ->
                if (e is IOException) emit(emptyPreferences()) else throw e
            }
            .map { prefs -> prefs[Keys.LEGAL_WEEKLY_HOURS] ?: 44.0 }

    override suspend fun getLegalWeeklyHours(): Double {
        return context.dataStore.data.map { it[Keys.LEGAL_WEEKLY_HOURS] ?: 44.0 }.first()
    }

    override suspend fun setLegalWeeklyHours(value: Double) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LEGAL_WEEKLY_HOURS] = value
        }
    }
}
