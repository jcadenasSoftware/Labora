package jcadenas.labora.data.database

import androidx.room.*
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface ExtraDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(extra: ExtraEntity): Long

    @Query("SELECT * FROM extra WHERE fecha = :date")
    suspend fun getByDate(date: LocalDate): List<ExtraEntity>

    @Query("SELECT SUM(horasExtra) FROM extra WHERE fecha BETWEEN :start AND :end")
    suspend fun sumBetween(start: LocalDate, end: LocalDate): Double?

    @Query("SELECT SUM(horasExtra) FROM extra")
    suspend fun totalExtra(): Double?

    @Query("SELECT SUM(horasExtra) FROM extra")
    fun totalExtraFlow(): Flow<Double?>

    @Delete
    suspend fun delete(extra: ExtraEntity)
}
