package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DifficultyLevel
import com.example.data.EngineeringBranch
import com.example.data.ExamType
import com.example.data.PaperState
import com.example.data.PyqCatalog
import com.example.data.PyqPaper
import com.example.data.PyqRepository
import com.example.data.UiState
import com.example.data.UploadedPaper
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SemesterStats(
    val semester: Int,
    val totalPapers: Int,
    val solvedPapers: Int,
    val bookmarkedPapers: Int
) {
    val completionFraction: Float
        get() = if (totalPapers == 0) 0f else solvedPapers.toFloat() / totalPapers.toFloat()
}

data class VaultFilters(
    val searchQuery: String = "",
    val selectedSemester: Int? = null, // null = All semesters
    val selectedBranch: EngineeringBranch? = null, // null = All branches
    val selectedExamType: ExamType? = null
)

class PyqViewModel(
    private val repository: PyqRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    private val initialEmail: String?,
    private val initialPhotoUrl: String?
) : ViewModel() {

    private val _filters = MutableStateFlow(VaultFilters())
    val filters: StateFlow<VaultFilters> = _filters.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val paperStates: StateFlow<Map<String, PaperState>> =
        repository.observePaperStates(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing paper states", firestoreError ?: error)
                emit(emptyMap())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyMap()
            )

    val uploadedPapersState: StateFlow<UiState<List<UploadedPaper>>> =
        repository.observeUploadedPapers(currentUserId)
            .map<List<UploadedPaper>, UiState<List<UploadedPaper>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing uploaded papers", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load custom papers"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val allPapers: StateFlow<List<PyqPaper>> = uploadedPapersState
        .map { state ->
            val custom = (state as? UiState.Success)?.data?.map { it.toPyqPaper() }.orEmpty()
            custom + PyqCatalog.allPapers
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = PyqCatalog.allPapers
        )

    val filteredPapers: StateFlow<List<PyqPaper>> = combine(allPapers, _filters) { papers, f ->
        val q = f.searchQuery.trim().lowercase()
        papers.filter { p ->
            val semOk = f.selectedSemester == null || p.semester == f.selectedSemester
            val branchOk = f.selectedBranch == null || p.branch == f.selectedBranch
            val typeOk = f.selectedExamType == null || p.examType == f.selectedExamType
            val queryOk = q.isEmpty() ||
                p.subjectName.lowercase().contains(q) ||
                p.subjectCode.lowercase().contains(q) ||
                p.branch.code.lowercase().contains(q) ||
                p.tags.any { it.lowercase().contains(q) } ||
                p.year.toString().contains(q)
            semOk && branchOk && typeOk && queryOk
        }.sortedWith(compareBy<PyqPaper> { !it.customUploaded }.thenByDescending { it.year }.thenBy { it.semester })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = PyqCatalog.allPapers
    )

    val semesterStats: StateFlow<List<SemesterStats>> =
        combine(allPapers, paperStates) { papers, states ->
            (1..8).map { sem ->
                val semPapers = papers.filter { it.semester == sem }
                SemesterStats(
                    semester = sem,
                    totalPapers = semPapers.size,
                    solvedPapers = semPapers.count { states[it.id]?.solved == true },
                    bookmarkedPapers = semPapers.count { states[it.id]?.bookmarked == true }
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = (1..8).map { sem ->
                SemesterStats(sem, PyqCatalog.allPapers.count { it.semester == sem }, 0, 0)
            }
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = initialDisplayName,
                email = initialEmail,
                photoUrl = initialPhotoUrl
            )
        }
    }

    fun setSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun selectSemesterFilter(semester: Int?) {
        _filters.value = _filters.value.copy(selectedSemester = semester)
    }

    fun selectBranchFilter(branch: EngineeringBranch?) {
        _filters.value = _filters.value.copy(selectedBranch = branch)
    }

    fun selectExamTypeFilter(examType: ExamType?) {
        _filters.value = _filters.value.copy(selectedExamType = examType)
    }

    fun resetFilters() {
        _filters.value = VaultFilters()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleBookmark(paperId: String) {
        val current = paperStates.value[paperId]
        val nextBookmark = !(current?.bookmarked ?: false)
        viewModelScope.launch {
            val result = repository.upsertPaperState(
                paperId = paperId,
                bookmarked = nextBookmark,
                solved = current?.solved ?: false,
                personalNote = current?.personalNote.orEmpty()
            )
            result.onSuccess {
                _toastMessage.value = if (nextBookmark) "Saved to your revision deck" else "Removed from saved"
            }.onFailure {
                _toastMessage.value = "Could not sync bookmark. Check connection."
            }
        }
    }

    fun toggleSolved(paperId: String) {
        val current = paperStates.value[paperId]
        val nextSolved = !(current?.solved ?: false)
        viewModelScope.launch {
            val result = repository.upsertPaperState(
                paperId = paperId,
                bookmarked = current?.bookmarked ?: false,
                solved = nextSolved,
                personalNote = current?.personalNote.orEmpty()
            )
            result.onSuccess {
                _toastMessage.value = if (nextSolved) "Marked as solved" else "Marked as unsolved"
            }.onFailure {
                _toastMessage.value = "Could not sync progress. Check connection."
            }
        }
    }

    fun savePersonalNote(paperId: String, note: String) {
        val current = paperStates.value[paperId]
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.upsertPaperState(
                paperId = paperId,
                bookmarked = current?.bookmarked ?: false,
                solved = current?.solved ?: false,
                personalNote = note
            )
            _isSaving.value = false
            result.onSuccess {
                _toastMessage.value = "Revision note synced to cloud"
            }.onFailure {
                _toastMessage.value = "Failed to save note."
            }
        }
    }

    fun updatePreferences(branch: EngineeringBranch, semester: Int) {
        viewModelScope.launch {
            val result = repository.updateAcademicPreferences(branch, semester)
            result.onSuccess {
                _toastMessage.value = "Default updated: ${branch.code} • Sem $semester"
            }.onFailure {
                _toastMessage.value = "Could not update preferences."
            }
        }
    }

    fun addCustomPaper(
        subjectCode: String,
        subjectName: String,
        branch: EngineeringBranch,
        semester: Int,
        year: Int,
        examType: ExamType,
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        totalMarks: Int,
        questionsRaw: String,
        onComplete: () -> Unit
    ) {
        val lines = questionsRaw.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(20)
        if (subjectCode.trim().length < 2 || subjectName.trim().length < 2 || lines.isEmpty()) {
            _toastMessage.value = "Enter subject code, title, and at least one question."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.addUploadedPaper(
                subjectCode = subjectCode,
                subjectName = subjectName,
                branch = branch,
                semester = semester,
                year = year,
                examType = examType,
                difficulty = difficulty,
                durationMinutes = durationMinutes,
                totalMarks = totalMarks,
                questions = lines
            )
            _isSaving.value = false
            result.onSuccess {
                _toastMessage.value = "Paper added to your cloud vault"
                onComplete()
            }.onFailure { err ->
                _toastMessage.value = err.message ?: "Failed to add paper."
            }
        }
    }

    fun deleteCustomPaper(uploadId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteUploadedPaper(uploadId)
            result.onSuccess {
                _toastMessage.value = "Custom paper deleted"
                onComplete()
            }.onFailure {
                _toastMessage.value = "Failed to delete paper."
            }
        }
    }

    private companion object {
        const val TAG = "PyqVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
