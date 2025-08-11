package jcadenas.labora.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "compensacion")
data class CompensacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: LocalDate,
    /** Horas tomadas como descanso (decimales) */
    val horasCompensadas: Double,
    val notas: String? = null
)
