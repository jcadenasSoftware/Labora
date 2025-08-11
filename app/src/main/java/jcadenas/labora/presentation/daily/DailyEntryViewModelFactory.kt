package jcadenas.labora.presentation.daily

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import jcadenas.labora.data.database.LaboraDatabase
import jcadenas.labora.data.repository.LaboraRepositoryImpl
import jcadenas.labora.data.settings.SettingsRepositoryImpl

class DailyEntryViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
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
        return DailyEntryViewModel(repo) as T
    }
}
