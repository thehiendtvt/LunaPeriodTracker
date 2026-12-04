package com.luna.periodtracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.luna.periodtracker.data.db.*
import com.luna.periodtracker.util.CyclePredictor
import com.luna.periodtracker.util.PredictionResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainViewModel(private val db: AppDatabase) : ViewModel() {

    private val cycleDao = db.cycleDao()
    private val symptomDao = db.symptomDao()
    private val sexLogDao = db.sexLogDao()
    private val settingsDao = db.settingsDao()

    val cycles: StateFlow<List<CycleEntity>> = cycleDao.getAllCycles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val symptoms: StateFlow<List<SymptomEntity>> = symptomDao.getAllSymptoms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<UserSettingsEntity?> = settingsDao.getSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val prediction: StateFlow<PredictionResult> = combine(cycles, settings) { cyc, sett ->
        val luteal = sett?.lutealPhaseLength ?: 14
        CyclePredictor.predict(cyc, LocalDate.now(), luteal)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CyclePredictor.predict(emptyList()))

    init {
        viewModelScope.launch {
            val s = settingsDao.getSettingsOnce()
            if (s == null) {
                settingsDao.insert(UserSettingsEntity())
            }
        }
    }

    fun completeOnboarding(avgCycle: Int, avgPeriod: Int, lastStart: String) {
        viewModelScope.launch {
            val current = settingsDao.getSettingsOnce() ?: UserSettingsEntity()
            settingsDao.update(
                current.copy(
                    averageCycleLength = avgCycle,
                    averagePeriodLength = avgPeriod,
                    lastPeriodStart = lastStart,
                    onboardingDone = true
                )
            )
            // Insert first cycle
            cycleDao.insert(
                CycleEntity(
                    startDate = lastStart,
                    periodLength = avgPeriod,
                    flowLevel = "medium"
                )
            )
        }
    }

    fun addCycle(start: String, end: String?, flow: String, notes: String = "") {
        viewModelScope.launch {
            val periodLen = if (end != null) {
                java.time.temporal.ChronoUnit.DAYS.between(
                    LocalDate.parse(start), LocalDate.parse(end)
                ).toInt() + 1
            } else null
            cycleDao.insert(
                CycleEntity(
                    startDate = start,
                    endDate = end,
                    periodLength = periodLen,
                    flowLevel = flow,
                    notes = notes
                )
            )
        }
    }

    fun updateCycle(cycle: CycleEntity) {
        viewModelScope.launch { cycleDao.update(cycle) }
    }

    fun deleteCycle(cycle: CycleEntity) {
        viewModelScope.launch { cycleDao.delete(cycle) }
    }

    fun addSymptom(
        date: String,
        type: String,
        severity: String,
        description: String = "",
        notes: String = ""
    ) {
        viewModelScope.launch {
            symptomDao.insert(
                SymptomEntity(
                    date = date,
                    type = type,
                    severity = severity,
                    description = description,
                    notes = notes
                )
            )
        }
    }

    fun deleteSymptom(symptom: SymptomEntity) {
        viewModelScope.launch { symptomDao.delete(symptom) }
    }

    fun addSexLog(
        date: String,
        usedCondom: Boolean?,
        other: String,
        incident: String,
        notes: String
    ) {
        viewModelScope.launch {
            sexLogDao.insert(
                SexLogEntity(
                    date = date,
                    usedCondom = usedCondom,
                    otherContraception = other,
                    incident = incident,
                    notes = notes
                )
            )
        }
    }

    fun updateSettings(updater: (UserSettingsEntity) -> UserSettingsEntity) {
        viewModelScope.launch {
            val current = settingsDao.getSettingsOnce() ?: UserSettingsEntity()
            settingsDao.update(updater(current))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            cycleDao.deleteAll()
            symptomDao.deleteAll()
            sexLogDao.deleteAll()
            settingsDao.insert(UserSettingsEntity(onboardingDone = false))
        }
    }
}

class MainViewModelFactory(private val db: AppDatabase) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(db) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}
