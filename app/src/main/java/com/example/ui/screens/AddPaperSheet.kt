package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DifficultyLevel
import com.example.data.EngineeringBranch
import com.example.data.ExamType
import com.example.ui.components.FuturisticFilterChip
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.NovaMint
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.QuantumViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaperSheet(
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        subjectCode: String,
        subjectName: String,
        branch: EngineeringBranch,
        semester: Int,
        year: Int,
        examType: ExamType,
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        totalMarks: Int,
        questionsRaw: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var subjectCode by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var selectedBranch by remember { mutableStateOf(EngineeringBranch.CSE) }
    var selectedSemester by remember { mutableIntStateOf(4) }
    var yearText by remember { mutableStateOf("2025") }
    var selectedExamType by remember { mutableStateOf(ExamType.END_SEM) }
    var selectedDifficulty by remember { mutableStateOf(DifficultyLevel.MODERATE) }
    var questionsRaw by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CONTRIBUTE TO YOUR VAULT",
                style = MaterialTheme.typography.labelMedium,
                color = ElectricCyan
            )
            Text(
                text = "Add Custom PYQ Paper",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = subjectCode,
                    onValueChange = { if (it.length <= 20) subjectCode = it.uppercase() },
                    label = { Text("Code") },
                    placeholder = { Text("CS405", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.4f)
                        .testTag("add_subject_code_input"),
                    colors = sheetFieldColors()
                )
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) yearText = it },
                    label = { Text("Year") },
                    placeholder = { Text("2025", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.32f),
                    colors = sheetFieldColors()
                )
            }

            OutlinedTextField(
                value = subjectName,
                onValueChange = { if (it.length <= 120) subjectName = it },
                label = { Text("Subject Name") },
                placeholder = { Text("Artificial Intelligence & Search", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_subject_name_input"),
                colors = sheetFieldColors()
            )

            Text("Semester", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items((1..8).toList()) { sem ->
                    FuturisticFilterChip(
                        label = "SEM 0$sem",
                        selected = selectedSemester == sem,
                        accentColor = ElectricCyan,
                        onClick = { selectedSemester = sem }
                    )
                }
            }

            Text("Branch", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EngineeringBranch.entries) { branch ->
                    FuturisticFilterChip(
                        label = branch.code,
                        selected = selectedBranch == branch,
                        accentColor = QuantumViolet,
                        onClick = { selectedBranch = branch }
                    )
                }
            }

            Text("Exam Type", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExamType.entries) { type ->
                    FuturisticFilterChip(
                        label = type.label,
                        selected = selectedExamType == type,
                        accentColor = NovaMint,
                        onClick = { selectedExamType = type }
                    )
                }
            }

            OutlinedTextField(
                value = questionsRaw,
                onValueChange = { questionsRaw = it },
                label = { Text("Questions (one per line)") },
                placeholder = {
                    Text(
                        "Explain A* admissibility proof.\nCompare BFS and DFS memory usage.",
                        color = TextMuted
                    )
                },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_questions_input"),
                colors = sheetFieldColors()
            )

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = {
                    val year = yearText.toIntOrNull()?.coerceIn(2015, 2030) ?: 2025
                    val duration = when (selectedExamType) {
                        ExamType.END_SEM -> 180
                        ExamType.MID_SEM -> 90
                        ExamType.QUIZ -> 45
                        ExamType.PRACTICAL -> 120
                    }
                    onSubmit(
                        subjectCode,
                        subjectName,
                        selectedBranch,
                        selectedSemester,
                        year,
                        selectedExamType,
                        selectedDifficulty,
                        duration,
                        if (selectedExamType == ExamType.END_SEM) 100 else 50,
                        questionsRaw
                    )
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = ObsidianVoid
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_custom_paper_btn")
            ) {
                Text(
                    text = if (isSaving) "Saving to Cloud…" else "Save PYQ to Vault",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun sheetFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ObsidianElevated,
    unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
    focusedBorderColor = ElectricCyan,
    unfocusedBorderColor = HairlineBorder,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = ElectricCyan
)
