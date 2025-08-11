package jcadenas.labora.presentation.daily

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import jcadenas.labora.data.database.LaboraDatabase
import jcadenas.labora.data.repository.LaboraRepositoryImpl
import jcadenas.labora.data.settings.SettingsRepositoryImpl
import jcadenas.labora.domain.repository.LaboraRepository
import jcadenas.labora.domain.usecase.RegistrarJornadaUseCase
import jcadenas.labora.data.database.JornadaEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime

class DailyEntryViewModel(private val repository: LaboraRepository) : ViewModel() {

    private val registrarJornada = RegistrarJornadaUseCase(repository)

    private val _fecha = MutableStateFlow(LocalDate.now())
    val fecha: StateFlow<LocalDate> = _fecha

    private val _horaEntrada = MutableStateFlow<LocalTime?>(null)
    val horaEntrada: StateFlow<LocalTime?> = _horaEntrada

    private val _horaSalida = MutableStateFlow<LocalTime?>(null)
    val horaSalida: StateFlow<LocalTime?> = _horaSalida

    private val _minutosPausa = MutableStateFlow(0)
    val minutosPausa: StateFlow<Int> = _minutosPausa

    private val _notas = MutableStateFlow("")
    val notas: StateFlow<String> = _notas

    private val _esFestivo = MutableStateFlow(false)
    val esFestivo: StateFlow<Boolean> = _esFestivo

    private val _saved = MutableSharedFlow<Unit>()
    val saved: SharedFlow<Unit> = _saved

    fun setHoraEntrada(time: LocalTime) { _horaEntrada.value = time }
    fun setHoraSalida(time: LocalTime) { _horaSalida.value = time }
    fun setMinutosPausa(minutes: Int) { _minutosPausa.value = minutes }
    fun setNotas(text: String) { _notas.value = text }
    fun setFecha(date: LocalDate) { _fecha.value = date }
    fun setFestivo(value: Boolean) { _esFestivo.value = value }

    init {
        // Cargar la jornada del día actual al iniciar
        cargarFecha(LocalDate.now())
    }

    fun cargarFecha(date: LocalDate) {
        viewModelScope.launch {
            _fecha.value = date
            val j = repository.getJornada(date)
            if (j != null) {
                _horaEntrada.value = j.horaEntrada
                _horaSalida.value = j.horaSalida
                _minutosPausa.value = j.minutosPausa
                _notas.value = j.notas ?: ""
                _esFestivo.value = j.esFestivo
            } else {
                _horaEntrada.value = null
                _horaSalida.value = null
                _minutosPausa.value = 0
                _notas.value = ""
                _esFestivo.value = false
            }
        }
    }

    fun guardar() {
        if (!_esFestivo.value) {
            val entrada = _horaEntrada.value ?: return
            val salida = _horaSalida.value ?: return
        }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                registrarJornada(
                    JornadaEntity(
                        fecha = _fecha.value,
                        horaEntrada = _horaEntrada.value,
                        horaSalida = _horaSalida.value,
                        minutosPausa = _minutosPausa.value,
                        notas = _notas.value.takeIf { it.isNotBlank() },
                        esFestivo = _esFestivo.value
                    )
                )
            }
            _saved.emit(Unit)
        }
    }

    companion object {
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
                return DailyEntryViewModel(repo) as T
            }
        }
    }
}
