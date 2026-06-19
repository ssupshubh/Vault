package com.example.mycredman

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PasskeyEntity::class], version = 1, exportSchema = false)
abstract class PasskeyDatabase : RoomDatabase() {
    abstract fun passkeyDao(): PasskeyDao

    companion object {
        @Volatile
        private var INSTANCE: PasskeyDatabase? = null

        fun getDatabase(context: Context): PasskeyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PasskeyDatabase::class.java,
                    "passkey_database"
                ).allowMainThreadQueries().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
