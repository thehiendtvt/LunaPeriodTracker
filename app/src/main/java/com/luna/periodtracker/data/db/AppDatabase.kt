package com.luna.periodtracker.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CycleEntity::class,
        SymptomEntity::class,
        SexLogEntity::class,
        BbtLogEntity::class,
        LhTestEntity::class,
        CervicalMucusEntity::class,
        UserSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cycleDao(): CycleDao
    abstract fun symptomDao(): SymptomDao
    abstract fun sexLogDao(): SexLogDao
    abstract fun settingsDao(): SettingsDao
    abstract fun bbtDao(): BbtDao
    abstract fun lhTestDao(): LhTestDao
    abstract fun mucusDao(): MucusDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "luna_period_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
