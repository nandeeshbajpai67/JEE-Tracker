package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChapterEntity
import com.example.data.model.ChapterUiModel
import com.example.data.model.ChemistryBranch
import com.example.data.model.OrbitQuote
import com.example.data.model.OrbitTab
import com.example.data.model.RevisionStatus
import com.example.data.model.Subject
import com.example.data.model.SubjectSummary
import com.example.data.model.SyllabusFilter
import com.example.data.model.UserSettingsEntity
import com.example.data.model.formatHours
import com.example.data.model.safeHours
import com.example.data.repository.OrbitRepository
import com.example.data.seed.OrbitQuotes
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.floor
import kotlin.random.Random

private const val MILLIS_PER_DAY = 86_400_000L

data class OrbitUiState(
    val isLoading: Boolean = true,
    val displayName: String = "Nandeesh",
    val revisionIntervalDays: Int = 14,
    val currentTab: OrbitTab = OrbitTab.HOME,
    val selectedSubject: Subject = Subject.PHYSICS,
    val selectedFilter: SyllabusFilter = SyllabusFilter.ALL,
    val searchQuery: String = "",
    val chapters: List<ChapterUiModel> = emptyList(),
    val subjectSummaries: List<SubjectSummary> = emptyList(),
    val overallCompleted: Int = 0,
    val overallTotal: Int = 54,
    val totalHoursStudied: Double = 0.0,
    val overdueChapters: List<ChapterUiModel> = emptyList(),
    val comingSoonChapters: List<ChapterUiModel> = emptyList(),
    val freshChapters: List<ChapterUiModel> = emptyList(),
    val currentQuote: OrbitQuote = OrbitQuotes.all.first(),
    val quoteVersion: Int = 0
) {
    val overallProgressFraction: Float
        get() = if (overallTotal <= 0) 0f else (overallCompleted.toFloat() / overallTotal.toFloat()).coerceIn(0f, 1f)

    val overallProgressPercent: Float
        get() = overallProgressFraction * 100f

    val dueCount: Int
        get() = overdueChapters.size
}

private data class NavSelectionState(
    val currentTab: OrbitTab = OrbitTab.HOME,
    val selectedSubject: Subject = Subject.PHYSICS,
    val selectedFilter: SyllabusFilter = SyllabusFilter.ALL,
    val searchQuery: String = "",
    val quoteIndex: Int = Random.nextInt(OrbitQuotes.all.size),
    val quoteVersion: Int = 0
)

class OrbitViewModel(
    private val repository: OrbitRepository,
    private val clock: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val navState = MutableStateFlow(NavSelectionState())
    private val clockTick = MutableStateFlow(clock())

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<OrbitUiState> = combine(
        repository.chaptersFlow,
        repository.settingsFlow,
        navState,
        clockTick
    ) { entities, settings, nav, nowMillis ->
        buildUiState(entities, settings, nav, nowMillis)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrbitUiState(currentQuote = OrbitQuotes.all[navState.value.quoteIndex])
    )

    fun refreshClock() {
        clockTick.value = clock()
    }

    private fun buildUiState(
        entities: List<ChapterEntity>,
        settings: UserSettingsEntity,
        nav: NavSelectionState,
        now: Long
    ): OrbitUiState {
        val interval = settings.revisionIntervalDays.coerceIn(7, 30)
        val comingSoonThreshold = (interval - 3).coerceAtLeast(1)

        val models = entities.map { entity ->
            val subject = runCatching { Subject.valueOf(entity.subject) }.getOrDefault(Subject.PHYSICS)
            val branch = runCatching { ChemistryBranch.valueOf(entity.branch) }.getOrDefault(ChemistryBranch.NONE)
            val lastStudied = entity.lastRevisedAtMillis ?: entity.completedAtMillis

            val daysSince = if (entity.isCompleted && lastStudied != null) {
                floor((now - lastStudied).coerceAtLeast(0L).toDouble() / MILLIS_PER_DAY.toDouble()).toInt()
            } else {
                0
            }

            val daysUntilDue = if (entity.isCompleted) (interval - daysSince).coerceAtLeast(0) else interval

            val status = when {
                !entity.isCompleted -> RevisionStatus.NOT_STARTED
                daysSince >= interval -> RevisionStatus.OVERDUE
                daysSince >= comingSoonThreshold -> RevisionStatus.COMING_SOON
                else -> RevisionStatus.FRESH
            }

            ChapterUiModel(
                id = entity.id,
                subject = subject,
                branch = branch,
                orderIndex = entity.orderIndex,
                title = entity.title,
                subtopics = entity.subtopics
                    .split(";")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() },
                isCompleted = entity.isCompleted,
                hoursStudied = safeHours(entity.hoursStudied),
                lastStudiedMillis = lastStudied,
                completedAtMillis = entity.completedAtMillis,
                revisionCount = entity.revisionCount.coerceAtLeast(0),
                isCustom = entity.isCustom,
                daysSinceLastStudied = daysSince,
                daysUntilDue = daysUntilDue,
                revisionStatus = status
            )
        }

        val summaries = Subject.entries.map { subject ->
            val list = models.filter { it.subject == subject }
            SubjectSummary(
                subject = subject,
                completedUnits = list.count { it.isCompleted },
                totalUnits = list.size,
                hoursStudied = safeHours(list.sumOf { it.hoursStudied }),
                overdueCount = list.count { it.revisionStatus == RevisionStatus.OVERDUE }
            )
        }

        val overdue = models
            .filter { it.revisionStatus == RevisionStatus.OVERDUE }
            .sortedByDescending { it.daysSinceLastStudied }

        val comingSoon = models
            .filter { it.revisionStatus == RevisionStatus.COMING_SOON }
            .sortedBy { it.daysUntilDue }

        val fresh = models
            .filter { it.revisionStatus == RevisionStatus.FRESH }
            .sortedBy { it.daysUntilDue }

        return OrbitUiState(
            isLoading = entities.isEmpty(),
            displayName = settings.displayName.ifBlank { "Nandeesh" },
            revisionIntervalDays = interval,
            currentTab = nav.currentTab,
            selectedSubject = nav.selectedSubject,
            selectedFilter = nav.selectedFilter,
            searchQuery = nav.searchQuery,
            chapters = models,
            subjectSummaries = summaries,
            overallCompleted = models.count { it.isCompleted },
            overallTotal = models.size,
            totalHoursStudied = safeHours(models.sumOf { it.hoursStudied }),
            overdueChapters = overdue,
            comingSoonChapters = comingSoon,
            freshChapters = fresh,
            currentQuote = OrbitQuotes.all[nav.quoteIndex % OrbitQuotes.all.size],
            quoteVersion = nav.quoteVersion
        )
    }

    fun selectTab(tab: OrbitTab) {
        if (navState.value.currentTab == tab) return
        navState.value = navState.value.copy(currentTab = tab)
    }

    fun openSubject(subject: Subject) {
        navState.value = navState.value.copy(
            currentTab = OrbitTab.SYLLABUS,
            selectedSubject = subject,
            selectedFilter = SyllabusFilter.ALL
        )
    }

    fun selectSubject(subject: Subject) {
        if (navState.value.selectedSubject == subject) return
        navState.value = navState.value.copy(selectedSubject = subject)
    }

    fun selectFilter(filter: SyllabusFilter) {
        if (navState.value.selectedFilter == filter) return
        navState.value = navState.value.copy(selectedFilter = filter)
    }

    fun updateSearchQuery(query: String) {
        navState.value = navState.value.copy(searchQuery = query)
    }

    fun rollNewQuote() {
        val current = navState.value.quoteIndex
        val total = OrbitQuotes.all.size
        var next = Random.nextInt(total)
        if (total > 1 && next == current) {
            next = (current + 1) % total
        }
        navState.value = navState.value.copy(
            quoteIndex = next,
            quoteVersion = navState.value.quoteVersion + 1
        )
    }

    fun completeChapter(chapterId: String, hours: Double) {
        val safe = safeHours(hours)
        viewModelScope.launch {
            repository.completeChapter(chapterId, safe, clock())
            clockTick.value = clock()
            _toastMessage.emit("Unit completed! Revision timer started.")
        }
    }

    fun uncompleteChapter(chapterId: String) {
        viewModelScope.launch {
            repository.uncompleteChapter(chapterId)
            clockTick.value = clock()
        }
    }

    fun addHours(chapterId: String, hours: Double) {
        val safe = safeHours(hours)
        if (safe <= 0.0) return
        viewModelScope.launch {
            repository.addHours(chapterId, safe)
            _toastMessage.emit("Logged ${formatHours(safe)}h.")
        }
    }

    fun markRevised(chapterId: String, extraHours: Double) {
        val safe = safeHours(extraHours)
        viewModelScope.launch {
            repository.markRevised(chapterId, safe, clock())
            clockTick.value = clock()
            _toastMessage.emit("Marked revised. Timer reset to Day 0.")
        }
    }

    fun addCustomChapter(
        subject: Subject,
        branch: ChemistryBranch,
        title: String,
        subtopics: String
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addCustomChapter(subject, branch, title, subtopics)
            _toastMessage.emit("Added custom chapter.")
        }
    }

    fun deleteCustomChapter(chapterId: String) {
        viewModelScope.launch {
            repository.deleteCustomChapter(chapterId)
            _toastMessage.emit("Removed custom chapter.")
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
            _toastMessage.emit("Name updated.")
        }
    }

    fun updateRevisionInterval(days: Int) {
        viewModelScope.launch {
            repository.updateRevisionInterval(days)
            clockTick.value = clock()
            _toastMessage.emit("Revision interval set to $days days.")
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            clockTick.value = clock()
            _toastMessage.emit("All progress reset to 0%.")
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(jsonText: String) {
        viewModelScope.launch {
            repository.importBackupJson(jsonText)
                .onSuccess { count ->
                    clockTick.value = clock()
                    _toastMessage.emit("Restored $count chapters from backup.")
                }
                .onFailure { _toastMessage.emit("Invalid backup file.") }
        }
    }

    class Factory(private val repository: OrbitRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OrbitViewModel(repository) as T
        }
    }
}
