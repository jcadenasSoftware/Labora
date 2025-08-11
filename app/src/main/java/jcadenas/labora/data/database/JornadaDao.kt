package jcadenas.labora.data.database

import androidx.room.*
import java.time.LocalDate

@Dao
interface JornadaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(jornada: JornadaEntity)

    @Query("SELECT * FROM jornada WHERE fecha = :date LIMIT 1")
    suspend fun getByDate(date: LocalDate): JornadaEntity?

    @Query("SELECT * FROM jornada ORDER BY fecha DESC")
    suspend fun getAll(): List<JornadaEntity>

    @Delete
    suspend fun delete(jornada: JornadaEntity)
}
