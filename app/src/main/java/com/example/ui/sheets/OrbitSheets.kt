package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.ChapterUiModel
import com.example.data.model.ChemistryBranch
import com.example.data.model.Subject
import com.example.data.model.formatHours
import com.example.ui.components.GlassDivider
import com.example.ui.components.subjectAccentColor
import com.example.ui.theme.ChemistryMint
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderStrong
import com.example.ui.theme.GlassFillRow
import com.example.ui.theme.ObsidianSheet
import com.example.ui.theme.OrbitPrimary
import com.example.ui.theme.OverdueCoral
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
private fun orbitTextFieldColors(accent: Color = OrbitPrimary) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedBorderColor = accent,
    unfocusedBorderColor = GlassBorderStrong,
    focusedLabelColor = accent,
    unfocusedLabelColor = TextSecondary,
    cursorColor = accent,
    focusedContainerColor = Color.White.copy(alpha = 0.04f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.03f)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogHoursBottomSheet(
    chapter: ChapterUiModel,
    title: String,
    subtitle: String,
    confirmLabel: String,
    quickOptions: List<Double>,
    allowSkipZero: Boolean,
    defaultValue: String,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accent = subjectAccentColor(chapter.subject)
    var inputText by remember(chapter.id) { mutableStateOf(defaultValue) }
    val parsedValue = inputText.toDoubleOrNull()
    val isInputValid = inputText.isBlank() || (parsedValue != null && parsedValue.isFinite() && parsedValue in 0.0..200.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSheet,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accent,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (allowSkipZero) {
                    val isZero = inputText.toDoubleOrNull() == 0.0 || inputText.isBlank()
                    QuickHourChip(
                        label = "Skip (0h)",
                        selected = isZero,
                        accent = TextSecondary,
                        onClick = { inputText = "0" }
                    )
                }
                quickOptions.forEach { hrs ->
                    val label = "${formatHours(hrs)}h"
                    val isSelected = inputText.toDoubleOrNull() == hrs
                    QuickHourChip(
                        label = label,
                        selected = isSelected,
                        accent = accent,
                        onClick = { inputText = formatHours(hrs) }
                    )
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { raw ->
                    val filtered = raw.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                        inputText = filtered
                    }
                },
                label = { Text("Hours (decimals allowed, e.g. 5.5)") },
                isError = !isInputValid,
                supportingText = if (!isInputValid) {
                    { Text("Enter a number between 0 and 200.", color = OverdueCoral) }
                } else null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = orbitTextFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hours_decimal_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, GlassBorderStrong),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Cancel", color = TextSecondary)
                }
                Button(
                    onClick = {
                        val parsed = (inputText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 200.0)
                        onConfirm(parsed)
                    },
                    enabled = isInputValid,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF07090F)
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("confirm_hours_button")
                ) {
                    Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun QuickHourChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(if (selected) accent.copy(alpha = 0.22f) else GlassFillRow)
            .border(
                BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.55f) else GlassBorder),
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accent else TextSecondary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCustomChapterSheet(
    initialSubject: Subject,
    onDismiss: () -> Unit,
    onAdd: (Subject, ChemistryBranch, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var subject by remember { mutableStateOf(initialSubject) }
    var branch by remember { mutableStateOf(ChemistryBranch.PHYSICAL) }
    var title by remember { mutableStateOf("") }
    var subtopics by remember { mutableStateOf("") }
    val accent = subjectAccentColor(subject)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSheet,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Add Custom Chapter",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )

            // Subject Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Subject.entries.forEach { subj ->
                    val active = subj == subject
                    val c = subjectAccentColor(subj)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) c.copy(alpha = 0.20f) else GlassFillRow)
                            .border(
                                BorderStroke(1.dp, if (active) c.copy(alpha = 0.45f) else GlassBorder),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { subject = subj },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = subj.shortLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) c else TextSecondary
                        )
                    }
                }
            }

            if (subject == Subject.CHEMISTRY) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ChemistryBranch.PHYSICAL to "Physical",
                        ChemistryBranch.INORGANIC to "Inorganic",
                        ChemistryBranch.ORGANIC to "Organic"
                    ).forEach { (b, label) ->
                        val active = b == branch
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(if (active) ChemistryMint.copy(alpha = 0.18f) else GlassFillRow)
                                .border(
                                    BorderStroke(1.dp, if (active) ChemistryMint.copy(alpha = 0.42f) else GlassBorder),
                                    CircleShape
                                )
                                .clickable { branch = b },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) ChemistryMint else TextSecondary
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Chapter Title") },
                singleLine = true,
                colors = orbitTextFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_chapter_title_input")
            )

            OutlinedTextField(
                value = subtopics,
                onValueChange = { subtopics = it },
                label = { Text("Subtopics (separated by ; or ,)") },
                minLines = 2,
                maxLines = 4,
                colors = orbitTextFieldColors(accent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onAdd(subject, branch, title, subtopics) },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color(0xFF07090F)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_custom_chapter_button")
            ) {
                Text("Add to Syllabus", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    displayName: String,
    revisionIntervalDays: Int,
    onDismiss: () -> Unit,
    onSaveDisplayName: (String) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onResetProgress: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember(displayName) { mutableStateOf(displayName) }
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianSheet,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "100% offline local storage · zero account required",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Display Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = orbitTextFieldColors(OrbitPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_name_input")
                )
                Button(
                    onClick = { onSaveDisplayName(nameInput) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrbitPrimary,
                        contentColor = Color(0xFF07090F)
                    ),
                    modifier = Modifier
                        .height(54.dp)
                        .padding(top = 4.dp)
                        .testTag("settings_save_name_button")
                ) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            }

            // Revision Interval
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Spaced Revision Interval",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7, 14, 21, 30).forEach { days ->
                        val active = days == revisionIntervalDays
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("interval_${days}d")
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) OrbitPrimary.copy(alpha = 0.20f) else GlassFillRow)
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (active) OrbitPrimary.copy(alpha = 0.48f) else GlassBorder
                                    ),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectInterval(days) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${days}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) OrbitPrimary else TextSecondary
                            )
                        }
                    }
                }
            }

            GlassDivider()

            // Local Backup
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Local Data Safety",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onExportJson,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GlassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_json_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = ChemistryMint,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Export JSON", color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, GlassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("import_json_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = null,
                            tint = OrbitPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text("Import JSON", color = TextPrimary)
                    }
                }
            }

            // Reset
            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OverdueCoral.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = OverdueCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text("Reset All Progress", color = OverdueCoral)
            }

            Text(
                text = "Orbit · Offline JEE Main & Advanced Pocket Tracker",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianSheet,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Reset all progress?") },
            text = {
                Text("This clears all completed ticks, logged hours, revision history, and custom chapters back to the fresh 54-unit syllabus.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OverdueCoral,
                        contentColor = Color(0xFF1A0706)
                    )
                ) {
                    Text("Reset Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
