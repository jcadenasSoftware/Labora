package jcadenas.labora.data.database

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalTime

/**
 * Converters to allow Room to persist Java 8+ Date/Time API classes.
 */
class Converters {
    /* LocalDate stored as epochDay (Long) */
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    /* LocalTime stored as seconds of day (Int) */
    @TypeConverter
    fun fromSecondsOfDay(value: Int?): LocalTime? = value?.let { LocalTime.ofSecondOfDay(it.toLong()) }

    @TypeConverter
    fun localTimeToSecondsOfDay(time: LocalTime?): Int? = time?.toSecondOfDay()
}
