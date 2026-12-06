package com.macave.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromWineType(value: WineType): String = value.name

    @TypeConverter
    fun toWineType(value: String): WineType =
        runCatching { WineType.valueOf(value) }.getOrDefault(WineType.AUTRE)
}

@Database(entities = [Bottle::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bottleDao(): BottleDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "macave.db"
                ).build().also { instance = it }
            }
    }
}
