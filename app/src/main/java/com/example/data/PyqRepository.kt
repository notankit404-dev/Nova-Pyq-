package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PyqRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud storage.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePaperStates(userId: String): Flow<Map<String, PaperState>> = flow {
        val path = "users/$userId/paperStates"
        emitAll(
            db.collection("users").document(userId).collection("paperStates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PaperState::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { it.paperId.ifBlank { it.docId } }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUploadedPapers(userId: String): Flow<List<UploadedPaper>> = flow {
        val path = "users/$userId/uploadedPapers"
        emitAll(
            db.collection("users").document(userId).collection("uploadedPapers")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UploadedPaper::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Student" }.take(100)
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email?.take(160),
                    "photoUrl" to photoUrl?.take(500),
                    "branch" to EngineeringBranch.CSE.name,
                    "selectedSemester" to 1L,
                    "targetYear" to "2027",
                    "streakDays" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateAcademicPreferences(
        branch: EngineeringBranch,
        selectedSemester: Int
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val safeSem = selectedSemester.coerceIn(1, 8).toLong()
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "branch" to branch.name,
                        "selectedSemester" to safeSem,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val user = auth.currentUser
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to (user?.displayName?.ifBlank { "Student" } ?: "Student").take(100),
                    "email" to user?.email?.take(160),
                    "photoUrl" to user?.photoUrl?.toString()?.take(500),
                    "branch" to branch.name,
                    "selectedSemester" to safeSem,
                    "targetYear" to "2027",
                    "streakDays" to 1L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertPaperState(
        paperId: String,
        bookmarked: Boolean,
        solved: Boolean,
        personalNote: String
    ): Result<Unit> {
        val safeId = sanitizeDocId(paperId)
        var docPath = "users/unauthenticated/paperStates/$safeId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("paperStates").document(safeId)
            docPath = ref.path
            val trimmedNote = personalNote.trim().take(1000)
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "bookmarked" to bookmarked,
                        "solved" to solved,
                        "personalNote" to trimmedNote,
                        "lastReviewedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "paperId" to safeId,
                    "bookmarked" to bookmarked,
                    "solved" to solved,
                    "personalNote" to trimmedNote,
                    "lastReviewedAt" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addUploadedPaper(
        subjectCode: String,
        subjectName: String,
        branch: EngineeringBranch,
        semester: Int,
        year: Int,
        examType: ExamType,
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        totalMarks: Int,
        questions: List<String>
    ): Result<Unit> {
        var docPath = "users/unauthenticated/uploadedPapers"
        return try {
            val uid = requireUserId()
            val cleanCode = subjectCode.trim().uppercase().take(20)
            val cleanName = subjectName.trim().take(120)
            require(cleanCode.length >= 2) { "Subject code must be at least 2 characters." }
            require(cleanName.length >= 2) { "Subject name must be at least 2 characters." }
            val cleanQuestions = questions.map { it.trim().take(500) }.filter { it.isNotEmpty() }.take(20)
            require(cleanQuestions.isNotEmpty()) { "Add at least one exam question." }

            val docRef = db.collection("users").document(uid).collection("uploadedPapers").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subjectCode" to cleanCode,
                "subjectName" to cleanName,
                "branch" to branch.name,
                "semester" to semester.coerceIn(1, 8).toLong(),
                "year" to year.coerceIn(2015, 2030).toLong(),
                "examType" to examType.name,
                "difficulty" to difficulty.name,
                "questions" to cleanQuestions,
                "durationMinutes" to durationMinutes.coerceIn(15, 300).toLong(),
                "totalMarks" to totalMarks.coerceIn(10, 200).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUploadedPaper(uploadId: String): Result<Unit> {
        var docPath = "users/unauthenticated/uploadedPapers/$uploadId"
        return try {
            val uid = requireUserId()
            require(uploadId.isNotBlank()) { "Upload ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("uploadedPapers").document(uploadId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "-").take(128).ifBlank { "paper-default" }
}
