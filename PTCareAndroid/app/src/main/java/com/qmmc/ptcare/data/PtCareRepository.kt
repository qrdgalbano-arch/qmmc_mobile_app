package com.qmmc.ptcare.data

import com.qmmc.ptcare.R
import com.qmmc.ptcare.model.DayPlan
import com.qmmc.ptcare.model.ExerciseItem
import com.qmmc.ptcare.model.ExerciseStep
import com.qmmc.ptcare.model.PatientProfile
import com.qmmc.ptcare.model.SyncRecord

/**
 * Frontend/Backend contract.
 * When the backend is ready, implement this interface with Retrofit + Room
 * and inject it into PtCareViewModel without changing any UI screen.
 */
interface PtCareRepository {
    fun getPatientProfile(): PatientProfile
    fun getInitialDayPlans(): List<DayPlan>
    fun getInitialSyncRecords(): List<SyncRecord>
}

class MockPtCareRepository : PtCareRepository {

    override fun getPatientProfile(): PatientProfile = PatientProfile(
        fullName = "Mr. First Name Last Name",
        displayGreetingName = "Demo Patient",
        patientId = "#PT-260001",
        attendingTherapist = "Dr. FN LN",
        diagnosisTitle = "Knee Osteoarthritis (Grade II — Right Knee)",
        diagnosisNotes = "Cleared for supervised home-exercise program using PT-CARE's programmed routines. Focus on quadriceps strengthening, knee flexion range of motion, and ankle circulation. Stop immediately if sharp or worsening joint pain occurs.",
        hospitalDepartment = "QMMC Department of Physical Medicine and Rehabilitation",
        contactPhone = "(02) 8913-9601 loc. 245",
        contactHours = "Monday – Friday, 8:00 AM – 4:00 PM"
    )

    override fun getInitialDayPlans(): List<DayPlan> {
        val schedule = "Monday, Wednesday, Friday"

        val slrSteps = listOf(
            ExerciseStep(
                stepNumber = 1,
                title = "Set up",
                instruction = "Lie down flat on your back with one knee bent and the other leg kept completely straight.",
                imageRes = R.drawable.img_slr_step1_setup
            ),
            ExerciseStep(
                stepNumber = 2,
                title = "Tighten and lift",
                instruction = "Tighten your thigh muscle and slowly lift the straight leg about 12 inches off the mat while keeping your knee straight.",
                imageRes = R.drawable.img_slr_step2_lift
            ),
            ExerciseStep(
                stepNumber = 3,
                title = "Hold and lower",
                instruction = "Hold the lifted position for 3 seconds, then slowly lower your leg back down to the mat.",
                imageRes = R.drawable.img_slr_step3_lower
            )
        )

        val proneSteps = listOf(
            ExerciseStep(
                stepNumber = 1,
                title = "Set up",
                instruction = "Lie flat on your stomach on a comfortable mat with both legs extended straight behind you.",
                imageRes = R.drawable.img_prone_leg_flexion
            ),
            ExerciseStep(
                stepNumber = 2,
                title = "Bend knee slowly",
                instruction = "Slowly bend your affected knee to bring your heel toward your buttocks within a pain-free range.",
                imageRes = R.drawable.img_prone_leg_flexion
            ),
            ExerciseStep(
                stepNumber = 3,
                title = "Hold and lower",
                instruction = "Hold for 3 seconds, then lower your foot gently back to the starting position.",
                imageRes = R.drawable.img_prone_leg_flexion
            )
        )

        val ankleSteps = listOf(
            ExerciseStep(
                stepNumber = 1,
                title = "Set up",
                instruction = "Lie flat on your back with legs resting comfortably straight on the mat.",
                imageRes = R.drawable.img_slr_step1_setup
            ),
            ExerciseStep(
                stepNumber = 2,
                title = "Flex and point",
                instruction = "Slowly pull your toes upward toward your shin, hold 2 seconds, then point them gently away.",
                imageRes = R.drawable.img_slr_step1_setup
            )
        )

        fun buildExercises(dayPrefix: String): List<ExerciseItem> = listOf(
            ExerciseItem(
                id = "${dayPrefix}_ex1",
                orderNumber = 1,
                name = "Straight Leg Raise",
                sets = 3,
                repsPerSet = 10,
                timeLimitMinutes = 3,
                scheduleText = schedule,
                thumbnailRes = R.drawable.img_slr_step2_lift,
                steps = slrSteps,
                postureCue = "Keep knee straight."
            ),
            ExerciseItem(
                id = "${dayPrefix}_ex2",
                orderNumber = 2,
                name = "Prone Leg Flexion",
                sets = 3,
                repsPerSet = 10,
                timeLimitMinutes = 3,
                scheduleText = schedule,
                thumbnailRes = R.drawable.img_prone_leg_flexion,
                steps = proneSteps,
                postureCue = "Keep hips flat on the mat."
            ),
            ExerciseItem(
                id = "${dayPrefix}_ex3",
                orderNumber = 3,
                name = "Ankle Pump Training",
                sets = 3,
                repsPerSet = 10,
                timeLimitMinutes = 3,
                scheduleText = schedule,
                thumbnailRes = R.drawable.img_slr_step1_setup,
                steps = ankleSteps,
                postureCue = "Move ankles smoothly and steadily."
            )
        )

        // Consistent Mon / Wed / Fri schedule (resolves PDF's inconsistent consecutive dates)
        return listOf(
            DayPlan(
                id = "day_1",
                dayLabel = "Today",
                dateLabel = "Mon, 11.23.2026",
                exercises = buildExercises("d1"),
                isUnlocked = true
            ),
            DayPlan(
                id = "day_2",
                dayLabel = "Wednesday",
                dateLabel = "11.25.2026",
                exercises = buildExercises("d2"),
                isUnlocked = false
            ),
            DayPlan(
                id = "day_3",
                dayLabel = "Friday",
                dateLabel = "11.27.2026",
                exercises = buildExercises("d3"),
                isUnlocked = false
            )
        )
    }

    override fun getInitialSyncRecords(): List<SyncRecord> = listOf(
        SyncRecord(
            id = "sync_p1",
            exerciseName = "Straight Leg Raise",
            sets = 3,
            reps = 10,
            durationFormatted = "12:34",
            isSynced = false,
            progressPercent = 80
        ),
        SyncRecord(
            id = "sync_p2",
            exerciseName = "Prone Leg Flexion",
            sets = 3,
            reps = 10,
            durationFormatted = "11:20",
            isSynced = false
        ),
        SyncRecord(
            id = "sync_p3",
            exerciseName = "Ankle Pump Training",
            sets = 3,
            reps = 10,
            durationFormatted = "08:45",
            isSynced = false
        ),
        SyncRecord(
            id = "sync_s1",
            exerciseName = "Straight Leg Raise",
            sets = 3,
            reps = 10,
            durationFormatted = "12:34",
            isSynced = true,
            syncedTimestamp = "Today, 4:00 PM"
        ),
        SyncRecord(
            id = "sync_s2",
            exerciseName = "Prone Leg Flexion",
            sets = 3,
            reps = 10,
            durationFormatted = "11:15",
            isSynced = true,
            syncedTimestamp = "Today, 3:50 PM"
        ),
        SyncRecord(
            id = "sync_s3",
            exerciseName = "Ankle Pump Training",
            sets = 3,
            reps = 10,
            durationFormatted = "08:30",
            isSynced = true,
            syncedTimestamp = "Today, 3:45 PM"
        )
    )
}
