package com.example

import android.content.Context
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OrbitDatabase
import com.example.data.model.ChemistryBranch
import com.example.data.model.RevisionStatus
import com.example.data.model.Subject
import com.example.data.model.formatHours
import com.example.data.model.formatPercent
import com.example.data.model.prepVibeForPercent
import com.example.data.model.safeHours
import com.example.data.repository.OrbitRepository
import com.example.data.seed.JeeSyllabusSeed
import com.example.data.seed.OrbitQuotes
import com.example.ui.viewmodel.OrbitViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OrbitAuditTest {

    private lateinit var db: OrbitDatabase
    private lateinit var repository: OrbitRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, OrbitDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = OrbitRepository(db.orbitDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `all 54 JEE Main Paper 1 units seed cleanly with exact branch counts`() {
        val units = JeeSyllabusSeed.createAllUnits()
        assertEquals(54, units.size)
        assertEquals(54, units.map { it.id }.toSet().size)
        assertEquals(14, units.count { it.subject == Subject.MATHEMATICS.name })
        assertEquals(20, units.count { it.subject == Subject.PHYSICS.name })
        assertEquals(20, units.count { it.subject == Subject.CHEMISTRY.name })
        assertEquals(8, units.count { it.branch == ChemistryBranch.PHYSICAL.name })
        assertEquals(4, units.count { it.branch == ChemistryBranch.INORGANIC.name })
        assertEquals(8, units.count { it.branch == ChemistryBranch.ORGANIC.name })
        assertTrue(units.all { it.title.isNotBlank() && it.subtopics.isNotBlank() })
        assertTrue(units.all { !it.isCompleted && it.hoursStudied == 0.0 })
    }

    @Test
    fun `all 100 quotes are unique, non-empty, and tagged`() {
        val quotes = OrbitQuotes.all
        assertEquals(100, quotes.size)
        assertEquals(100, quotes.map { it.text.trim() }.toSet().size)
        assertTrue(quotes.all { it.text.isNotBlank() && it.tag.isNotBlank() })
    }

    @Test
    fun `numeric formatters and prep vibe never produce NaN or negative strings`() {
        assertEquals(0.0, safeHours(Double.NaN), 0.0)
        assertEquals(0.0, safeHours(Double.POSITIVE_INFINITY), 0.0)
        assertEquals(0.0, safeHours(-4.5), 0.0)
        assertEquals("0", formatHours(Double.NaN))
        assertEquals("0", formatHours(-3.2))
        assertEquals("4.5", formatHours(4.5))
        assertEquals("10", formatHours(10.0))
        assertEquals("0.0%", formatPercent(Float.NaN))
        assertEquals("100.0%", formatPercent(145f))
        assertEquals("Ignition Sequence", prepVibeForPercent(0f).first)
        assertEquals("Ignition Sequence", prepVibeForPercent(Float.NaN).first)
        assertEquals("Building Momentum", prepVibeForPercent(12f).first)
        assertEquals("Locked In", prepVibeForPercent(35f).first)
        assertEquals("Air-Tight Grind", prepVibeForPercent(60f).first)
        assertEquals("Final Lap", prepVibeForPercent(90f).first)
        assertEquals("JEE Boss Mode", prepVibeForPercent(100f).first)
    }

    @Test
    fun `hours logging, untick, re-complete, and revision timer stay strictly accurate`() = runTest {
        repository.ensureSeeded()
        val dayMillis = 86_400_000L
        val t0 = 1_700_000_000_000L

        // Complete Physics unit 1 with 4.5h at day 0
        repository.completeChapter("phy_01", 4.5, nowMillis = t0)
        var ch = db.orbitDao().getChapterById("phy_01")!!
        assertTrue(ch.isCompleted)
        assertEquals(4.5, ch.hoursStudied, 0.001)

        // Add extra 2h
        repository.addHours("phy_01", 2.0)
        repository.addHours("phy_01", Double.NaN)
        repository.addHours("phy_01", -10.0)
        ch = db.orbitDao().getChapterById("phy_01")!!
        assertEquals(6.5, ch.hoursStudied, 0.001)

        // Untick preserves hours, clears completion timestamps
        repository.uncompleteChapter("phy_01")
        ch = db.orbitDao().getChapterById("phy_01")!!
        assertFalse(ch.isCompleted)
        assertEquals(6.5, ch.hoursStudied, 0.001)
        assertEquals(null, ch.completedAtMillis)

        // Re-complete with 0h does not double-count
        repository.completeChapter("phy_01", 0.0, nowMillis = t0)
        ch = db.orbitDao().getChapterById("phy_01")!!
        assertTrue(ch.isCompleted)
        assertEquals(6.5, ch.hoursStudied, 0.001)

        // Mark revised 16 days later adds 1.5h, resets timestamp, increments revisionCount
        val t16 = t0 + 16L * dayMillis
        repository.markRevised("phy_01", 1.5, nowMillis = t16)
        ch = db.orbitDao().getChapterById("phy_01")!!
        assertEquals(8.0, ch.hoursStudied, 0.001)
        assertEquals(1, ch.revisionCount)
        assertEquals(t16, ch.lastRevisedAtMillis)
    }

    @Test
    fun `json backup round-trips data and sanitizes corrupted entries`() = runTest {
        repository.ensureSeeded()
        repository.updateDisplayName("Aarav")
        repository.updateRevisionInterval(21)
        repository.completeChapter("math_01", 5.5, nowMillis = 1_700_000_000_000L)
        repository.addCustomChapter(Subject.PHYSICS, ChemistryBranch.NONE, "Fluid Waves Extra", "Capillary; Doppler")

        val json = repository.exportBackupJson()
        repository.resetAllProgress()
        assertEquals(54, repository.chaptersFlow.first().size)
        assertEquals(0, repository.chaptersFlow.first().count { it.isCompleted })

        val result = repository.importBackupJson(json)
        assertTrue(result.isSuccess)
        assertEquals(55, result.getOrNull())
        val settings = repository.settingsFlow.first()
        assertEquals("Aarav", settings.displayName)
        assertEquals(21, settings.revisionIntervalDays)
        val restored = db.orbitDao().getChapterById("math_01")!!
        assertTrue(restored.isCompleted)
        assertEquals(5.5, restored.hoursStudied, 0.001)

        // Corrupted JSON with NaN, negative hours, duplicate ID, blank title
        val corrupted = """
            {
              "settings": { "displayName": "Test", "revisionIntervalDays": 14 },
              "chapters": [
                { "id": "phy_01", "subject": "PHYSICS", "branch": "NONE", "title": "Units", "subtopics": "SI", "isCompleted": true, "hoursStudied": -9 },
                { "id": "phy_01", "subject": "PHYSICS", "branch": "NONE", "title": "Duplicate", "subtopics": "Dup", "isCompleted": false, "hoursStudied": 10 },
                { "id": "bad_01", "subject": "PHYSICS", "branch": "NONE", "title": "   ", "subtopics": "Blank" },
                { "id": "chem_01", "subject": "CHEMISTRY", "branch": "NONE", "title": "Mole", "subtopics": "Concept", "isCompleted": false, "hoursStudied": null }
              ]
            }
        """.trimIndent()
        val sanitizeResult = repository.importBackupJson(corrupted)
        assertTrue(sanitizeResult.isSuccess)
        assertEquals(2, sanitizeResult.getOrNull())
        val phy = db.orbitDao().getChapterById("phy_01")!!
        assertEquals(0.0, phy.hoursStudied, 0.0)
        val chem = db.orbitDao().getChapterById("chem_01")!!
        assertEquals(ChemistryBranch.PHYSICAL.name, chem.branch)
        assertEquals(0.0, chem.hoursStudied, 0.0)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `viewmodel computes 14-day revision statuses accurately`() = runTest {
        val testDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        val store = ViewModelStore()
        try {
            repository.ensureSeeded()
            val dayMillis = 86_400_000L
            val now = 1_750_000_000_000L

            repository.completeChapter("phy_01", 3.0, nowMillis = now - 5L * dayMillis)   // Fresh
            repository.completeChapter("phy_02", 4.0, nowMillis = now - 12L * dayMillis)  // Coming soon
            repository.completeChapter("phy_03", 6.0, nowMillis = now - 16L * dayMillis)  // Overdue

            val factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return OrbitViewModel(repository, clock = { now }) as T
                }
            }
            val vm = ViewModelProvider(store, factory)[OrbitViewModel::class.java]
            val state = vm.uiState.first { !it.isLoading }

            assertEquals(3, state.overallCompleted)
            assertEquals(54, state.overallTotal)
            assertEquals(13.0, state.totalHoursStudied, 0.001)
            assertEquals(1, state.overdueChapters.size)
            assertEquals("phy_03", state.overdueChapters.first().id)
            assertEquals(16, state.overdueChapters.first().daysSinceLastStudied)
            assertEquals(RevisionStatus.OVERDUE, state.overdueChapters.first().revisionStatus)
            assertEquals(1, state.comingSoonChapters.size)
            assertEquals("phy_02", state.comingSoonChapters.first().id)
            assertEquals(2, state.comingSoonChapters.first().daysUntilDue)
            assertEquals(1, state.freshChapters.size)
            assertEquals("phy_01", state.freshChapters.first().id)
            assertEquals(1, state.dueCount)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
