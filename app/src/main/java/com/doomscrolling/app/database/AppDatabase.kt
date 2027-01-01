package com.doomscrolling.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.doomscrolling.app.models.NfcTag

@Database(entities = [NfcTag::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun nfcTagDao(): NfcTagDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "doomscrolling_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @androidx.room.TypeConverter
    fun fromMode(value: com.doomscrolling.app.models.AppMode): String = value.name
    
    @androidx.room.TypeConverter
    fun toMode(value: String): com.doomscrolling.app.models.AppMode = 
        com.doomscrolling.app.models.AppMode.valueOf(value)
}
