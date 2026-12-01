package com.qmmc.ptcare.viewmodel

import androidx.lifecycle.ViewModel
import com.qmmc.ptcare.data.MockPtCareRepository
import com.qmmc.ptcare.data.PtCareRepository
import com.qmmc.ptcare.model.BodyArea
import com.qmmc.ptcare.model.InjuryReportEntry
import com.qmmc.ptcare.model.PtCareUiState
import com.qmmc.ptcare.model.SessionSummary
import com.qmmc.ptcare.model.SyncRecord
import com.qmmc.ptcare.model.TextSizeScale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PtCareViewModel(
    repository: PtCareRepository = MockPtCareRepository()
) : ViewModel() {

    private val initialPlans = repository.getInitialDayPlans()

    private val _uiState = MutableStateFlow(
        PtCareUiState(
            isLoggedIn = false,
            isOnline = true,
            patient = repository.getPatientProfile(),
            dayPlans = initialPlans,
            selectedDayId = initialPlans.first().id,
            selectedExerciseId = initialPlans.first().exercises.first().id,
            syncRecords = repository.getInitialSyncRecords()
        )
    )
    val uiState: StateFlow<PtCareUiState> = _uiState.asStateFlow()

    fun login() {
        _uiState.update { it.copy(isLoggedIn = true) }
    }

    fun logout() {
        _uiState.update { it.copy(isLoggedIn = false) }
    }

    fun toggleOnlineSimulation() {
        _uiState.update { it.copy(isOnline = !it.isOnline) }
    }

    fun selectDay(dayId: String) {
        _uiState.update { state ->
            val targetDay = state.dayPlans.firstOrNull { it.id == dayId } ?: return@update state
            state.copy(
                selectedDayId = targetDay.id,
                selectedExerciseId = targetDay.exercises.first().id
            )
        }
    }

    fun selectExercise(exerciseId: String) {
        _uiState.update { it.copy(selectedExerciseId = exerciseId, activeSetNumber = 1) }
    }

    fun completeActiveSet(repsCompletedInSet: Int, durationSeconds: Int) {
        _uiState.update { state ->
            val exercise = state.selectedExercise
            val completedSets = state.activeSetNumber.coerceAtMost(exercise.sets)
            val totalRepsDone = ((completedSets - 1) * exercise.repsPerSet) + repsCompletedInSet
            val totalPrescribedReps = exercise.sets * exercise.repsPerSet

            val summary = SessionSummary(
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                setsCompleted = completedSets,
                totalSets = exercise.sets,
                repsCompleted = totalRepsDone.coerceAtMost(totalPrescribedReps),
                totalReps = totalPrescribedReps,
                durationSeconds = durationSeconds.coerceAtLeast(1)
            )

            // Mark exercise complete if final set is done, and unlock next day if all exercises done
            val updatedDays = if (completedSets >= exercise.sets) {
                val mapped = state.dayPlans.map { day ->
                    if (day.id != state.selectedDayId) day
                    else {
                        val updatedExercises = day.exercises.map { ex ->
                            if (ex.id == exercise.id) ex.copy(isCompleted = true) else ex
                        }
                        val allDone = updatedExercises.all { it.isCompleted }
                        day.copy(exercises = updatedExercises, isCompleted = allDone)
                    }
                }
                // Unlock next day if current day completed
                val currentIdx = mapped.indexOfFirst { it.id == state.selectedDayId }
                if (currentIdx >= 0 && mapped[currentIdx].isCompleted && currentIdx + 1 < mapped.size) {
                    mapped.mapIndexed { idx, d ->
                        if (idx == currentIdx + 1) d.copy(isUnlocked = true) else d
                    }
                } else mapped
            } else {
                state.dayPlans
            }

            // Queue a local SyncRecord when all sets of the exercise finish
            val updatedSyncs = if (completedSets >= exercise.sets) {
                val newRecord = SyncRecord(
                    id = "sync_${System.currentTimeMillis()}",
                    exerciseName = exercise.name,
                    sets = exercise.sets,
                    reps = exercise.repsPerSet,
                    durationFormatted = summary.formattedDuration,
                    isSynced = false
                )
                listOf(newRecord) + state.syncRecords
            } else {
                state.syncRecords
            }

            state.copy(
                dayPlans = updatedDays,
                lastSessionSummary = summary,
                syncRecords = updatedSyncs
            )
        }
    }

    fun prepareNextSet() {
        _uiState.update { state ->
            val maxSets = state.selectedExercise.sets
            val nextSet = (state.activeSetNumber + 1).coerceAtMost(maxSets)
            state.copy(activeSetNumber = nextSet)
        }
    }

    fun syncSingleRecord(recordId: String) {
        val nowTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        val label = "Today, $nowTime"
        _uiState.update { state ->
            if (!state.isOnline) {
                return@update state.copy(
                    statusBannerMessage = "You are currently offline. Connect to Wi-Fi or mobile data to sync."
                )
            }
            val updated = state.syncRecords.map { rec ->
                if (rec.id == recordId) {
                    rec.copy(isSynced = true, progressPercent = null, syncedTimestamp = label)
                } else rec
            }
            state.copy(
                syncRecords = updated,
                lastSyncedLabel = label,
                statusBannerMessage = "Session synced successfully."
            )
        }
    }

    fun submitInjuryReport(bodyArea: BodyArea, description: String, painScore: Int? = null) {
        val nowTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
        _uiState.update { state ->
            val offline = !state.isOnline
            val entry = InjuryReportEntry(
                id = "inj_${System.currentTimeMillis()}",
                bodyArea = bodyArea,
                painScore = painScore,
                description = description.trim(),
                timestamp = "Today, $nowTime",
                isQueuedOffline = offline
            )
            state.copy(
                injuryReports = listOf(entry) + state.injuryReports,
                statusBannerMessage = if (offline) {
                    "Injury report saved offline and queued for syncing."
                } else {
                    "Injury report recorded for your physical therapist."
                }
            )
        }
    }

    fun setTextSizeScale(scale: TextSizeScale) {
        _uiState.update { it.copy(settings = it.settings.copy(textSizeScale = scale)) }
    }

    fun setHighContrast(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(highContrast = enabled)) }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(remindersEnabled = enabled)) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }
}
