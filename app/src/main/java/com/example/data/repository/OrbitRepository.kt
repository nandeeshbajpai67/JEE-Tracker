package com.example.data.repository

import com.example.data.local.OrbitDao
import com.example.data.model.ChapterEntity
import com.example.data.model.ChemistryBranch
import com.example.data.model.Subject
import com.example.data.model.UserSettingsEntity
import com.example.data.model.safeHours
import com.example.data.seed.JeeSyllabusSeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class OrbitRepository(private val dao: OrbitDao) {

    val chaptersFlow: Flow<List<ChapterEntity>> = dao.observeAllChapters()

    val settingsFlow: Flow<UserSettingsEntity> = dao.observeSettings()
        .map { it ?: UserSettingsEntity() }

    suspend fun ensureSeeded() {
        if (dao.getChapterCount() == 0) {
            dao.insertChapters(JeeSyllabusSeed.createAllUnits())
        }
        if (dao.getSettingsSnapshot() == null) {
            dao.upsertSettings(UserSettingsEntity())
        }
    }

    suspend fun completeChapter(chapterId: String, hours: Double, nowMillis: Long = System.currentTimeMillis()) {
        val existing = dao.getChapterById(chapterId) ?: return
        val total = safeHours(existing.hoursStudied) + safeHours(hours)
        dao.updateChapter(
            existing.copy(
                isCompleted = true,
                hoursStudied = total,
                completedAtMillis = nowMillis,
                lastRevisedAtMillis = nowMillis
            )
        )
    }

    suspend fun uncompleteChapter(chapterId: String) {
        val existing = dao.getChapterById(chapterId) ?: return
        dao.updateChapter(
            existing.copy(
                isCompleted = false,
                completedAtMillis = null,
                lastRevisedAtMillis = null
            )
        )
    }

    suspend fun addHours(chapterId: String, additionalHours: Double) {
        val validAdd = safeHours(additionalHours)
        if (validAdd <= 0.0) return
        val existing = dao.getChapterById(chapterId) ?: return
        dao.updateChapter(
            existing.copy(hoursStudied = safeHours(existing.hoursStudied) + validAdd)
        )
    }

    suspend fun markRevised(chapterId: String, additionalHours: Double, nowMillis: Long = System.currentTimeMillis()) {
        val existing = dao.getChapterById(chapterId) ?: return
        dao.updateChapter(
            existing.copy(
                isCompleted = true,
                hoursStudied = safeHours(existing.hoursStudied) + safeHours(additionalHours),
                completedAtMillis = existing.completedAtMillis ?: nowMillis,
                lastRevisedAtMillis = nowMillis,
                revisionCount = existing.revisionCount.coerceAtLeast(0) + 1
            )
        )
    }

    suspend fun addCustomChapter(
        subject: Subject,
        branch: ChemistryBranch,
        title: String,
        subtopicsRaw: String
    ) {
        val all = dao.getAllChaptersSnapshot()
        val maxOrder = all.maxOfOrNull { it.orderIndex } ?: 0
        val cleanSubtopics = subtopicsRaw
            .split(";", ",", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("; ")
            .ifBlank { "Custom JEE topic checklist" }

        val effectiveBranch = if (subject == Subject.CHEMISTRY) {
            if (branch == ChemistryBranch.NONE) ChemistryBranch.PHYSICAL else branch
        } else {
            ChemistryBranch.NONE
        }

        dao.insertChapter(
            ChapterEntity(
                id = "custom_${UUID.randomUUID()}",
                subject = subject.name,
                branch = effectiveBranch.name,
                orderIndex = maxOrder + 1,
                title = title.trim(),
                subtopics = cleanSubtopics,
                isCustom = true
            )
        )
    }

    suspend fun deleteCustomChapter(chapterId: String) {
        dao.deleteCustomChapter(chapterId)
    }

    suspend fun updateDisplayName(name: String) {
        val current = dao.getSettingsSnapshot() ?: UserSettingsEntity()
        val clean = name.trim().ifBlank { "Nandeesh" }
        dao.upsertSettings(current.copy(displayName = clean))
    }

    suspend fun updateRevisionInterval(days: Int) {
        val current = dao.getSettingsSnapshot() ?: UserSettingsEntity()
        dao.upsertSettings(current.copy(revisionIntervalDays = days.coerceIn(7, 30)))
    }

    suspend fun resetAllProgress() {
        val currentSettings = dao.getSettingsSnapshot() ?: UserSettingsEntity()
        dao.replaceAllData(JeeSyllabusSeed.createAllUnits(), currentSettings)
    }

    suspend fun exportBackupJson(): String {
        val chapters = dao.getAllChaptersSnapshot()
        val settings = dao.getSettingsSnapshot() ?: UserSettingsEntity()

        val root = JSONObject()
        root.put("app", "Orbit")
        root.put("version", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val settingsJson = JSONObject().apply {
            put("displayName", settings.displayName)
            put("revisionIntervalDays", settings.revisionIntervalDays)
        }
        root.put("settings", settingsJson)

        val chaptersArr = JSONArray()
        chapters.forEach { ch ->
            chaptersArr.put(
                JSONObject().apply {
                    put("id", ch.id)
                    put("subject", ch.subject)
                    put("branch", ch.branch)
                    put("orderIndex", ch.orderIndex)
                    put("title", ch.title)
                    put("subtopics", ch.subtopics)
                    put("isCompleted", ch.isCompleted)
                    put("hoursStudied", ch.hoursStudied)
                    if (ch.completedAtMillis != null) put("completedAtMillis", ch.completedAtMillis)
                    if (ch.lastRevisedAtMillis != null) put("lastRevisedAtMillis", ch.lastRevisedAtMillis)
                    put("revisionCount", ch.revisionCount)
                    put("isCustom", ch.isCustom)
                }
            )
        }
        root.put("chapters", chaptersArr)
        return root.toString(2)
    }

    suspend fun importBackupJson(jsonText: String): Result<Int> = runCatching {
        val root = JSONObject(jsonText)
        val settingsObj = root.optJSONObject("settings")
        val settings = if (settingsObj != null) {
            UserSettingsEntity(
                id = 1,
                displayName = settingsObj.optString("displayName", "Nandeesh").ifBlank { "Nandeesh" },
                revisionIntervalDays = settingsObj.optInt("revisionIntervalDays", 14).coerceIn(7, 30)
            )
        } else {
            dao.getSettingsSnapshot() ?: UserSettingsEntity()
        }

        val chaptersArr = root.getJSONArray("chapters")
        val parsed = mutableListOf<ChapterEntity>()
        val seenIds = mutableSetOf<String>()
        for (i in 0 until chaptersArr.length()) {
            val obj = chaptersArr.getJSONObject(i)
            val id = obj.getString("id").trim()
            if (id.isEmpty() || !seenIds.add(id)) continue

            val title = obj.getString("title").trim()
            if (title.isEmpty()) continue

            val subjectName = obj.getString("subject")
            // Validate enum values safely
            val subject = Subject.valueOf(subjectName)
            val branchName = obj.optString("branch", ChemistryBranch.NONE.name)
            val parsedBranch = ChemistryBranch.valueOf(branchName)
            val safeBranch = if (subject == Subject.CHEMISTRY && parsedBranch == ChemistryBranch.NONE) {
                ChemistryBranch.PHYSICAL
            } else if (subject != Subject.CHEMISTRY) {
                ChemistryBranch.NONE
            } else {
                parsedBranch
            }

            val completedAt = if (obj.has("completedAtMillis") && !obj.isNull("completedAtMillis")) {
                obj.getLong("completedAtMillis").takeIf { it > 0L }
            } else null
            val lastRevised = if (obj.has("lastRevisedAtMillis") && !obj.isNull("lastRevisedAtMillis")) {
                obj.getLong("lastRevisedAtMillis").takeIf { it > 0L }
            } else null

            val rawHours = if (obj.has("hoursStudied") && !obj.isNull("hoursStudied")) {
                obj.optDouble("hoursStudied", 0.0)
            } else {
                0.0
            }

            val isCompleted = obj.optBoolean("isCompleted", false)
            parsed.add(
                ChapterEntity(
                    id = id,
                    subject = subject.name,
                    branch = safeBranch.name,
                    orderIndex = obj.optInt("orderIndex", i).coerceAtLeast(0),
                    title = title,
                    subtopics = obj.optString("subtopics", ""),
                    isCompleted = isCompleted,
                    hoursStudied = safeHours(rawHours),
                    completedAtMillis = if (isCompleted) completedAt ?: lastRevised ?: System.currentTimeMillis() else null,
                    lastRevisedAtMillis = if (isCompleted) lastRevised ?: completedAt ?: System.currentTimeMillis() else null,
                    revisionCount = obj.optInt("revisionCount", 0).coerceAtLeast(0),
                    isCustom = obj.optBoolean("isCustom", false)
                )
            )
        }
        require(parsed.isNotEmpty()) { "Backup file contains no valid chapters." }
        dao.replaceAllData(parsed, settings)
        parsed.size
    }
}
