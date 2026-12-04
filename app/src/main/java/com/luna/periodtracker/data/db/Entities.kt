package com.luna.periodtracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "cycles")
data class CycleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startDate: String, // ISO yyyy-MM-dd
    val endDate: String? = null,
    val periodLength: Int? = null, // days of bleeding
    val cycleLength: Int? = null, // from start to next start
    val flowLevel: String = "medium", // light, medium, heavy
    val notes: String = "",
    val isConfirmed: Boolean = true
)

@Entity(tableName = "symptoms")
data class SymptomEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val type: String, // pain_abdomen, backache, breast_pain, headache, dizziness, nausea, fatigue, discharge, itch, spotting, heavy_bleeding, other
    val severity: String = "mild", // mild, moderate, severe
    val durationHours: Int? = null,
    val description: String = "",
    val notes: String = ""
)

@Entity(tableName = "sex_logs")
data class SexLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val usedCondom: Boolean? = null,
    val otherContraception: String = "",
    val incident: String = "", // none, broken, slipped
    val notes: String = ""
)

@Entity(tableName = "bbt_logs")
data class BbtLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val temperature: Float, // Celsius
    val notes: String = ""
)

@Entity(tableName = "lh_tests")
data class LhTestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val result: String, // negative, positive, peak
    val notes: String = ""
)

@Entity(tableName = "cervical_mucus")
data class CervicalMucusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val type: String, // dry, sticky, creamy, watery, eggwhite
    val notes: String = ""
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val averageCycleLength: Int = 28,
    val averagePeriodLength: Int = 5,
    val lutealPhaseLength: Int = 14,
    val lastPeriodStart: String? = null,
    val onboardingDone: Boolean = false,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val notificationsEnabled: Boolean = true,
    val remindPeriod: Boolean = true,
    val remindOvulation: Boolean = true,
    val remindSymptoms: Boolean = false
)
