package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Subject(val label: String, val shortLabel: String) {
    PHYSICS("Physics", "Physics"),
    CHEMISTRY("Chemistry", "Chemistry"),
    MATHEMATICS("Mathematics", "Maths")
}

enum class ChemistryBranch(val label: String) {
    NONE(""),
    PHYSICAL("Physical Chemistry"),
    INORGANIC("Inorganic Chemistry"),
    ORGANIC("Organic Chemistry")
}

enum class OrbitTab {
    HOME,
    SYLLABUS,
    REVISIONS
}

enum class SyllabusFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    DUE("Due for Revision")
}

enum class RevisionStatus {
    NOT_STARTED,
    FRESH,
    COMING_SOON,
    OVERDUE
}

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey val id: String,
    val subject: String,
    val branch: String,
    val orderIndex: Int,
    val title: String,
    val subtopics: String,
    val isCompleted: Boolean = false,
    val hoursStudied: Double = 0.0,
    val completedAtMillis: Long? = null,
    val lastRevisedAtMillis: Long? = null,
    val revisionCount: Int = 0,
    val isCustom: Boolean = false
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Nandeesh",
    val revisionIntervalDays: Int = 14
)

data class ChapterUiModel(
    val id: String,
    val subject: Subject,
    val branch: ChemistryBranch,
    val orderIndex: Int,
    val title: String,
    val subtopics: List<String>,
    val isCompleted: Boolean,
    val hoursStudied: Double,
    val lastStudiedMillis: Long?,
    val completedAtMillis: Long?,
    val revisionCount: Int,
    val isCustom: Boolean,
    val daysSinceLastStudied: Int,
    val daysUntilDue: Int,
    val revisionStatus: RevisionStatus
) {
    fun toEntity(): ChapterEntity = ChapterEntity(
        id = id,
        subject = subject.name,
        branch = branch.name,
        orderIndex = orderIndex,
        title = title,
        subtopics = subtopics.joinToString("; "),
        isCompleted = isCompleted,
        hoursStudied = hoursStudied,
        completedAtMillis = completedAtMillis,
        lastRevisedAtMillis = lastStudiedMillis,
        revisionCount = revisionCount,
        isCustom = isCustom
    )
}

data class SubjectSummary(
    val subject: Subject,
    val completedUnits: Int,
    val totalUnits: Int,
    val hoursStudied: Double,
    val overdueCount: Int
) {
    val progressFraction: Float
        get() = if (totalUnits == 0) 0f else completedUnits.toFloat() / totalUnits.toFloat()
    val progressPercent: Float
        get() = progressFraction * 100f
}

data class OrbitQuote(
    val text: String,
    val tag: String
)

fun safeHours(hours: Double): Double {
    return if (hours.isFinite() && hours >= 0.0) hours else 0.0
}

fun prepVibeForPercent(percent: Float): Pair<String, String> {
    val safe = if (percent.isFinite()) percent.coerceIn(0f, 100f) else 0f
    return when {
        safe <= 0.001f -> "Ignition Sequence" to "Ready for liftoff"
        safe < 25f -> "Building Momentum" to "Orbit forming"
        safe < 50f -> "Locked In" to "Cruising velocity"
        safe < 75f -> "Air-Tight Grind" to "High altitude"
        safe < 100f -> "Final Lap" to "Re-entry approach"
        else -> "JEE Boss Mode" to "Full orbit achieved"
    }
}

fun formatHours(hours: Double): String {
    val rounded = kotlin.math.round(safeHours(hours) * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(java.util.Locale.US, "%.1f", rounded)
    }
}

fun formatPercent(percent: Float): String {
    val safe = if (percent.isFinite()) percent.coerceIn(0f, 100f) else 0f
    return String.format(java.util.Locale.US, "%.1f%%", safe)
}
