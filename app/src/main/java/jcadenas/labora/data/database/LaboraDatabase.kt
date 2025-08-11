package jcadenas.labora.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [JornadaEntity::class, ExtraEntity::class, CompensacionEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class LaboraDatabase : RoomDatabase() {
    abstract fun jornadaDao(): JornadaDao
    abstract fun extraDao(): ExtraDao
    abstract fun compensacionDao(): CompensacionDao
}
