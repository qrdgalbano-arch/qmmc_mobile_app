package com.qmmc.ptcare.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.qmmc.ptcare.R

enum class TextSizeScale(val label: String, val multiplier: Float) {
    STANDARD("Standard", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.30f)
}

enum class BodyArea(val label: String) {
    KNEE("Knee"),
    HIP("Hip"),
    ANKLE("Ankle"),
    OTHER("Other")
}

@Immutable
data class PatientProfile(
    val fullName: String,
    val displayGreetingName: String,
    val patientId: String,
    val attendingTherapist: String,
    val diagnosisTitle: String,
    val diagnosisNotes: String,
    val ptRecommendation: String = "Perform your prescribed lower-limb exercises daily at a slow, controlled pace. Apply ice for 15 minutes after sessions if mild swelling occurs, avoid high-impact movements, and report any sharp or worsening pain to your attending physical therapist.",
    val hospitalDepartment: String,
    val contactPhone: String,
    val contactHours: String
)

@Immutable
data class ExerciseStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    @DrawableRes val imageRes: Int
)

@Immutable
data class ExerciseItem(
    val id: String,
    val orderNumber: Int,
    val name: String,
    val sets: Int,
    val repsPerSet: Int,
    val timeLimitMinutes: Int,
    val scheduleText: String,
    @DrawableRes val thumbnailRes: Int,
    val steps: List<ExerciseStep>,
    val postureCue: String,
    val isCompleted: Boolean = false
)

@Immutable
data class DayPlan(
    val id: String,
    val dayLabel: String,
    val dateLabel: String,
    val exercises: List<ExerciseItem>,
    val isUnlocked: Boolean,
    val isCompleted: Boolean = false
)

@Immutable
data class SessionSummary(
    val exerciseId: String,
    val exerciseName: String,
    val setsCompleted: Int,
    val totalSets: Int,
    val repsCompleted: Int,
    val totalReps: Int,
    val durationSeconds: Int
) {
    val formattedDuration: String
        get() {
            val mins = durationSeconds / 60
            val secs = durationSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}

@Immutable
data class SyncRecord(
    val id: String,
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val durationFormatted: String,
    val isSynced: Boolean,
    val progressPercent: Int? = null, // Non-null when actively uploading (e.g., 80%)
    val syncedTimestamp: String? = null
)

@Immutable
data class InjuryReportEntry(
    val id: String,
    val bodyArea: BodyArea,
    val painScore: Int?,
    val description: String,
    val timestamp: String,
    val isQueuedOffline: Boolean
)

@Immutable
data class AccessibilitySettings(
    val textSizeScale: TextSizeScale = TextSizeScale.STANDARD,
    val highContrast: Boolean = false,
    val remindersEnabled: Boolean = true
)

@Immutable
data class PtCareUiState(
    val isLoggedIn: Boolean = false,
    val isOnline: Boolean = true,
    val patient: PatientProfile,
    val dayPlans: List<DayPlan>,
    val selectedDayId: String,
    val selectedExerciseId: String,
    val activeSetNumber: Int = 1,
    val lastSessionSummary: SessionSummary? = null,
    val syncRecords: List<SyncRecord>,
    val lastSyncedLabel: String = "Today, 4:00 PM",
    val injuryReports: List<InjuryReportEntry> = emptyList(),
    val settings: AccessibilitySettings = AccessibilitySettings(),
    val statusBannerMessage: String? = null
) {
    val selectedDay: DayPlan
        get() = dayPlans.firstOrNull { it.id == selectedDayId } ?: dayPlans.first()

    val selectedExercise: ExerciseItem
        get() = selectedDay.exercises.firstOrNull { it.id == selectedExerciseId }
            ?: selectedDay.exercises.first()
}

