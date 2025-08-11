package jcadenas.labora.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "jornada")
data class JornadaEntity(
    @PrimaryKey val fecha: LocalDate,
    val horaEntrada: LocalTime? = null,
    val horaSalida: LocalTime? = null,
    /** Puede incluir varios descansos. Duración total en minutos. */
    val minutosPausa: Int = 0,
    val notas: String? = null,
    val esFestivo: Boolean = false
)
