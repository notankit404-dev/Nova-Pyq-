package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class EngineeringBranch(val code: String, val fullName: String) {
    CSE("CSE", "Computer Science"),
    ECE("ECE", "Electronics & Comm."),
    ME("ME", "Mechanical Eng."),
    EE("EE", "Electrical Eng."),
    CE("CE", "Civil Engineering"),
    IT("IT", "Information Tech.");

    companion object {
        fun fromCode(raw: String?): EngineeringBranch =
            entries.firstOrNull { it.name == raw || it.code == raw } ?: CSE
    }
}

enum class ExamType(val label: String) {
    END_SEM("End Sem"),
    MID_SEM("Mid Sem"),
    QUIZ("Quiz"),
    PRACTICAL("Practical");

    companion object {
        fun fromRaw(raw: String?): ExamType =
            entries.firstOrNull { it.name == raw } ?: END_SEM
    }
}

enum class DifficultyLevel(val label: String) {
    CORE("Core"),
    MODERATE("Moderate"),
    TOUGH("Tough");

    companion object {
        fun fromRaw(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

data class ExamQuestion(
    val number: Int,
    val prompt: String,
    val marks: Int,
    val topic: String,
    val hint: String
)

/**
 * Unified UI model representing either a curated catalog PYQ paper or a user-uploaded custom paper.
 */
data class PyqPaper(
    val id: String,
    val subjectCode: String,
    val subjectName: String,
    val branch: EngineeringBranch,
    val semester: Int,
    val year: Int,
    val examType: ExamType,
    val difficulty: DifficultyLevel,
    val durationMinutes: Int,
    val totalMarks: Int,
    val tags: List<String>,
    val questions: List<ExamQuestion>,
    val customUploaded: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val branch: String = EngineeringBranch.CSE.name,
    val selectedSemester: Long = 1L,
    val targetYear: String = "2027",
    val streakDays: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaperState(
    @DocumentId val docId: String = "",
    val paperId: String = "",
    val bookmarked: Boolean = false,
    val solved: Boolean = false,
    val personalNote: String = "",
    @ServerTimestamp val lastReviewedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UploadedPaper(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val subjectCode: String = "",
    val subjectName: String = "",
    val branch: String = EngineeringBranch.CSE.name,
    val semester: Long = 1L,
    val year: Long = 2025L,
    val examType: String = ExamType.END_SEM.name,
    val difficulty: String = DifficultyLevel.MODERATE.name,
    val questions: List<String> = emptyList(),
    val durationMinutes: Long = 180L,
    val totalMarks: Long = 100L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toPyqPaper(): PyqPaper = PyqPaper(
        id = docId.ifBlank { "custom-${subjectCode.lowercase()}-$semester-$year" },
        subjectCode = subjectCode,
        subjectName = subjectName,
        branch = EngineeringBranch.fromCode(branch),
        semester = semester.toInt().coerceIn(1, 8),
        year = year.toInt(),
        examType = ExamType.fromRaw(examType),
        difficulty = DifficultyLevel.fromRaw(difficulty),
        durationMinutes = durationMinutes.toInt(),
        totalMarks = totalMarks.toInt(),
        tags = listOf("My Upload", branch),
        questions = questions.mapIndexed { idx, prompt ->
            ExamQuestion(
                number = idx + 1,
                prompt = prompt,
                marks = (totalMarks.toInt() / questions.size.coerceAtLeast(1)).coerceAtLeast(5),
                topic = "Custom Entry",
                hint = "Add your revision outline in the personal notes box below."
            )
        },
        customUploaded = true
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
