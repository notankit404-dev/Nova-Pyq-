package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.PaperState
import com.example.data.PyqPaper
import com.example.ui.motion.CyberGridBackground
import com.example.ui.motion.HolographicGlassCard
import com.example.ui.motion.gsapStaggerEntrance
import com.example.ui.theme.CrimsonPulse
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun PaperDetailScreen(
    paper: PyqPaper,
    paperState: PaperState?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleSolved: () -> Unit,
    onSaveNote: (String) -> Unit,
    onDeleteCustom: () -> Unit
) {
    BackHandler(onBack = onBack)

    val solved = paperState?.solved == true
    val bookmarked = paperState?.bookmarked == true
    var noteDraft by remember(paper.id, paperState?.personalNote) {
        mutableStateOf(paperState?.personalNote.orEmpty())
    }
    val expandedHints = remember(paper.id) { mutableStateMapOf<Int, Boolean>() }

    // Interactive Mock Exam Countdown Timer
    var remainingSeconds by remember(paper.id) { mutableIntStateOf(paper.durationMinutes * 60) }
    var timerRunning by remember(paper.id) { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds--
        }
        if (remainingSeconds == 0) timerRunning = false
    }

    val hours = remainingSeconds / 3600
    val mins = (remainingSeconds % 3600) / 60
    val secs = remainingSeconds % 60
    val timeText = if (hours > 0) {
        "%02d:%02d:%02d".format(hours, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        CyberGridBackground(intensity = 0.7f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("paper_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = ElectricCyan
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${paper.subjectCode} • SEM 0${paper.semester} • ${paper.year}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                    Text(
                        text = paper.examType.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                if (paper.customUploaded) {
                    IconButton(
                        onClick = onDeleteCustom,
                        modifier = Modifier.testTag("delete_custom_paper_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete custom paper",
                            tint = CrimsonPulse
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("detail_bookmark_btn")
                ) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (bookmarked) "Remove bookmark" else "Bookmark",
                        tint = if (bookmarked) ElectricCyan else TextSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header Card
                item {
                    HolographicGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gsapStaggerEntrance(0),
                        accentColor = if (solved) NovaMint else ElectricCyan,
                        contentPadding = 18.dp
                    ) {
                        Column {
                            Text(
                                text = paper.subjectName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${paper.branch.fullName} • ${paper.questions.size} Questions • ${paper.totalMarks} Marks",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onToggleSolved,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (solved) NovaMint else ElectricCyan,
                                        contentColor = ObsidianVoid
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("mark_solved_btn")
                                ) {
                                    Icon(
                                        imageVector = if (solved) Icons.Rounded.CheckCircle else Icons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (solved) "Solved" else "Mark Solved",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Exam Countdown Timer Bar
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gsapStaggerEntrance(1),
                        shape = RoundedCornerShape(18.dp),
                        color = ObsidianCard,
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(QuantumViolet.copy(alpha = 0.5f), ElectricCyan.copy(alpha = 0.4f))
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (timerRunning) NovaMint else QuantumViolet,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (timerRunning) "EXAM TIMER ACTIVE" else "PRACTICE TIMER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (timerRunning) NovaMint else TextMuted
                                )
                                Text(
                                    text = timeText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = TextPrimary
                                )
                            }
                            IconButton(
                                onClick = { timerRunning = !timerRunning },
                                modifier = Modifier.testTag("timer_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (timerRunning) "Pause timer" else "Start timer",
                                    tint = ElectricCyan
                                )
                            }
                            IconButton(
                                onClick = {
                                    timerRunning = false
                                    remainingSeconds = paper.durationMinutes * 60
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = "Reset timer",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Questions Header
                item {
                    Text(
                        text = "EXAM QUESTIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Interactive Question Cards with Expandable Solution Hints
                itemsIndexed(paper.questions, key = { _, q -> q.number }) { idx, question ->
                    val showHint = expandedHints[question.number] == true
                    HolographicGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .gsapStaggerEntrance(index = idx + 2),
                        accentColor = if (showHint) SolarAmber else ElectricCyan,
                        contentPadding = 16.dp
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ElectricCyan.copy(alpha = 0.16f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Q${question.number}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = question.topic,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "${question.marks} MARKS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarAmber
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = question.prompt,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianElevated)
                                    .border(
                                        1.dp,
                                        if (showHint) SolarAmber.copy(alpha = 0.5f) else HairlineBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        expandedHints[question.number] = !showHint
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = SolarAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (showHint) "Hide Approach Hint" else "Reveal Approach Hint",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarAmber
                                )
                            }

                            AnimatedVisibility(
                                visible = showHint,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SolarAmber.copy(alpha = 0.1f))
                                        .border(1.dp, SolarAmber.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = question.hint,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Cloud-Synced Personal Revision Note Editor
                item {
                    HolographicGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = QuantumViolet,
                        contentPadding = 16.dp
                    ) {
                        Column {
                            Text(
                                text = "PERSONAL REVISION NOTE",
                                style = MaterialTheme.typography.labelMedium,
                                color = QuantumViolet
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Saved privately to your Google account in the cloud.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = noteDraft,
                                onValueChange = { if (it.length <= 1000) noteDraft = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("paper_note_input"),
                                minLines = 3,
                                maxLines = 6,
                                placeholder = {
                                    Text(
                                        "Write formulas, key steps, or tricky edge cases…",
                                        color = TextMuted
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ObsidianElevated,
                                    unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.6f),
                                    focusedBorderColor = QuantumViolet,
                                    unfocusedBorderColor = HairlineBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = QuantumViolet
                                )
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onSaveNote(noteDraft) },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, QuantumViolet),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumViolet),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("save_note_btn")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (isSaving) "Syncing…" else "Save Note to Cloud")
                            }
                        }
                    }
                }
            }
        }
    }
}
