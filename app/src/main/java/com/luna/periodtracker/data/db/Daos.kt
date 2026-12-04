package com.luna.periodtracker.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {
    @Query("SELECT * FROM cycles ORDER BY startDate DESC")
    fun getAllCycles(): Flow<List<CycleEntity>>

    @Query("SELECT * FROM cycles ORDER BY startDate DESC LIMIT 12")
    suspend fun getRecentCycles(): List<CycleEntity>

    @Query("SELECT * FROM cycles WHERE id = :id")
    suspend fun getCycleById(id: Long): CycleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cycle: CycleEntity): Long

    @Update
    suspend fun update(cycle: CycleEntity)

    @Delete
    suspend fun delete(cycle: CycleEntity)

    @Query("DELETE FROM cycles")
    suspend fun deleteAll()
}

@Dao
interface SymptomDao {
    @Query("SELECT * FROM symptoms ORDER BY date DESC")
    fun getAllSymptoms(): Flow<List<SymptomEntity>>

    @Query("SELECT * FROM symptoms WHERE date = :date")
    suspend fun getSymptomsByDate(date: String): List<SymptomEntity>

    @Query("SELECT * FROM symptoms WHERE date BETWEEN :start AND :end")
    suspend fun getSymptomsInRange(start: String, end: String): List<SymptomEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(symptom: SymptomEntity): Long

    @Update
    suspend fun update(symptom: SymptomEntity)

    @Delete
    suspend fun delete(symptom: SymptomEntity)

    @Query("DELETE FROM symptoms")
    suspend fun deleteAll()
}

@Dao
interface SexLogDao {
    @Query("SELECT * FROM sex_logs ORDER BY date DESC")
    fun getAll(): Flow<List<SexLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: SexLogEntity): Long

    @Delete
    suspend fun delete(log: SexLogEntity)

    @Query("DELETE FROM sex_logs")
    suspend fun deleteAll()
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 1")
    fun getSettings(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 1")
    suspend fun getSettingsOnce(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(settings: UserSettingsEntity)

    @Update
    suspend fun update(settings: UserSettingsEntity)
}

@Dao
interface BbtDao {
    @Query("SELECT * FROM bbt_logs ORDER BY date DESC")
    fun getAll(): Flow<List<BbtLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: BbtLogEntity): Long

    @Query("DELETE FROM bbt_logs")
    suspend fun deleteAll()
}

@Dao
interface LhTestDao {
    @Query("SELECT * FROM lh_tests ORDER BY date DESC")
    fun getAll(): Flow<List<LhTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(test: LhTestEntity): Long

    @Query("DELETE FROM lh_tests")
    suspend fun deleteAll()
}

@Dao
interface MucusDao {
    @Query("SELECT * FROM cervical_mucus ORDER BY date DESC")
    fun getAll(): Flow<List<CervicalMucusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: CervicalMucusEntity): Long

    @Query("DELETE FROM cervical_mucus")
    suspend fun deleteAll()
}
