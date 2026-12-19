package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.OrbitDatabase
import com.example.data.model.ChapterUiModel
import com.example.data.model.OrbitTab
import com.example.data.repository.OrbitRepository
import com.example.ui.components.AmbientOrbBackground
import com.example.ui.components.OrbitPillDock
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RevisionsScreen
import com.example.ui.screens.SyllabusScreen
import com.example.ui.sheets.AddCustomChapterSheet
import com.example.ui.sheets.LogHoursBottomSheet
import com.example.ui.sheets.SettingsBottomSheet
import com.example.data.model.formatHours
import com.example.ui.theme.GlassBorderStrong
import com.example.ui.theme.ObsidianSheet
import com.example.ui.theme.OrbitTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.OrbitViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        val database = OrbitDatabase.getInstance(applicationContext)
        val repository = OrbitRepository(database.orbitDao())

        setContent {
            OrbitTheme {
                val vm: OrbitViewModel = viewModel(
                    factory = OrbitViewModel.Factory(repository)
                )
                OrbitApp(viewModel = vm)
            }
        }
    }
}

@Composable
private fun OrbitApp(viewModel: OrbitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Sheet states
    var completingChapter by remember { mutableStateOf<ChapterUiModel?>(null) }
    var addingHoursChapter by remember { mutableStateOf<ChapterUiModel?>(null) }
    var revisingChapter by remember { mutableStateOf<ChapterUiModel?>(null) }
    var showAddCustomSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    // Refresh 14-day revision clock whenever app returns to foreground
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshClock()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Back from secondary tabs returns to Home
    BackHandler(enabled = uiState.currentTab != OrbitTab.HOME) {
        viewModel.selectTab(OrbitTab.HOME)
    }

    // Toast / Snackbar messages from ViewModel
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission SAF JSON Export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot open stream")
                    }.isSuccess
                }
                snackbarHostState.showSnackbar(
                    if (ok) "Backup saved successfully." else "Could not save backup."
                )
            }
        }
    }

    // Zero-permission SAF JSON Import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            stream.bufferedReader(Charsets.UTF_8).readText()
                        }
                    }.getOrNull()
                }
                if (content != null) {
                    viewModel.importBackupJson(content)
                } else {
                    snackbarHostState.showSnackbar("Could not read backup file.")
                }
            }
        }
    }

    AmbientOrbBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = uiState.currentTab,
                animationSpec = tween(durationMillis = 200),
                label = "orbit_tab_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                when (tab) {
                    OrbitTab.HOME -> HomeScreen(
                        uiState = uiState,
                        onOpenRevisions = { viewModel.selectTab(OrbitTab.REVISIONS) },
                        onOpenSettings = { showSettingsSheet = true },
                        onRollQuote = viewModel::rollNewQuote,
                        onOpenSubject = viewModel::openSubject
                    )
                    OrbitTab.SYLLABUS -> SyllabusScreen(
                        uiState = uiState,
                        onSelectSubject = viewModel::selectSubject,
                        onSelectFilter = viewModel::selectFilter,
                        onSearchChange = viewModel::updateSearchQuery,
                        onRequestComplete = { completingChapter = it },
                        onUncomplete = { viewModel.uncompleteChapter(it.id) },
                        onRequestAddHours = { addingHoursChapter = it },
                        onRequestAddCustom = { showAddCustomSheet = true },
                        onDeleteCustom = { viewModel.deleteCustomChapter(it.id) }
                    )
                    OrbitTab.REVISIONS -> RevisionsScreen(
                        uiState = uiState,
                        onRequestMarkRevised = { revisingChapter = it }
                    )
                }
            }

            // Snackbar floating cleanly above pill dock
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
            ) { data ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSheet,
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianSheet,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            // Floating bottom glass pill dock
            OrbitPillDock(
                currentTab = uiState.currentTab,
                dueCount = uiState.dueCount,
                onSelectTab = viewModel::selectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    // Complete Chapter + Log Hours Sheet (smart default avoids double-counting re-completed chapters)
    completingChapter?.let { ch ->
        val alreadyLogged = ch.hoursStudied > 0.0
        LogHoursBottomSheet(
            chapter = ch,
            title = if (alreadyLogged) "Mark chapter complete again?" else "How many hours did this chapter take?",
            subtitle = if (alreadyLogged) {
                "Already logged ${formatHours(ch.hoursStudied)}h — add extra hours or keep 0h. Starts your ${uiState.revisionIntervalDays}-day timer."
            } else {
                "Starts your ${uiState.revisionIntervalDays}-day spaced revision timer."
            },
            confirmLabel = "Mark Complete",
            quickOptions = if (alreadyLogged) listOf(1.0, 2.0, 4.0, 6.0) else listOf(2.0, 4.0, 6.0, 8.0, 10.0, 15.0),
            allowSkipZero = alreadyLogged,
            defaultValue = if (alreadyLogged) "0" else "6",
            onDismiss = { completingChapter = null },
            onConfirm = { hrs ->
                viewModel.completeChapter(ch.id, hrs)
                completingChapter = null
            }
        )
    }

    // Add Extra Hours Sheet
    addingHoursChapter?.let { ch ->
        LogHoursBottomSheet(
            chapter = ch,
            title = "Log extra study hours",
            subtitle = "Adds directly to this unit and your total hours studied.",
            confirmLabel = "Add Hours",
            quickOptions = listOf(0.5, 1.0, 1.5, 2.0, 3.0, 4.0),
            allowSkipZero = false,
            defaultValue = "1",
            onDismiss = { addingHoursChapter = null },
            onConfirm = { hrs ->
                viewModel.addHours(ch.id, hrs)
                addingHoursChapter = null
            }
        )
    }

    // Mark Revised Sheet
    revisingChapter?.let { ch ->
        LogHoursBottomSheet(
            chapter = ch,
            title = "Mark chapter revised?",
            subtitle = "Optionally log revision hours and reset the timer to Day 0.",
            confirmLabel = "Confirm Revised",
            quickOptions = listOf(0.5, 1.0, 2.0, 3.0),
            allowSkipZero = true,
            defaultValue = "1",
            onDismiss = { revisingChapter = null },
            onConfirm = { hrs ->
                viewModel.markRevised(ch.id, hrs)
                revisingChapter = null
            }
        )
    }

    // Add Custom Chapter Sheet
    if (showAddCustomSheet) {
        AddCustomChapterSheet(
            initialSubject = uiState.selectedSubject,
            onDismiss = { showAddCustomSheet = false },
            onAdd = { subj, branch, title, subtopics ->
                viewModel.addCustomChapter(subj, branch, title, subtopics)
                showAddCustomSheet = false
            }
        )
    }

    // Settings Sheet
    if (showSettingsSheet) {
        SettingsBottomSheet(
            displayName = uiState.displayName,
            revisionIntervalDays = uiState.revisionIntervalDays,
            onDismiss = { showSettingsSheet = false },
            onSaveDisplayName = viewModel::updateDisplayName,
            onSelectInterval = viewModel::updateRevisionInterval,
            onExportJson = { exportLauncher.launch("orbit-jee-backup.json") },
            onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            onResetProgress = viewModel::resetAllProgress
        )
    }
}
