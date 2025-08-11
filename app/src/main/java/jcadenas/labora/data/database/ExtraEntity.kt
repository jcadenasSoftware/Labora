package jcadenas.labora.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "extra")
data class ExtraEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: LocalDate,
    /** Horas extra generadas en decimales (p.ej. 1.5 = 1h 30m) */
    val horasExtra: Double,
    /** Tipo de hora extra: p.ej. diurna, nocturna, festiva */
    val tipo: String = "diurna",
    val notas: String? = null
)
