package jcadenas.labora.data.database

import androidx.room.*
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface CompensacionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comp: CompensacionEntity): Long

    @Query("SELECT * FROM compensacion WHERE fecha BETWEEN :start AND :end")
    suspend fun getBetween(start: LocalDate, end: LocalDate): List<CompensacionEntity>

    @Query("SELECT SUM(horasCompensadas) FROM compensacion")
    suspend fun totalCompensadas(): Double?

    @Query("SELECT SUM(horasCompensadas) FROM compensacion")
    fun totalCompensadasFlow(): Flow<Double?>

    @Delete
    suspend fun delete(comp: CompensacionEntity)
}
