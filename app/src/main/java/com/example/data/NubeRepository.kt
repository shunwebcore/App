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

class NubeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para sincronizar tus datos.")

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    // --- Profile ---
    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            userDoc(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(
        userId: String,
        defaultName: String,
        defaultEmail: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; no se puede crear el perfil." }
            val ref = userDoc(uid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = defaultName.trim().ifBlank { "Estudiante" }.take(60)
                val safeEmail = defaultEmail.trim().take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "career" to "",
                    "semester" to "",
                    "birthday" to "",
                    "windowTitle" to "Perfil",
                    "fontId" to AppFontId.QUICKSAND.name,
                    "avatarIndex" to 0,
                    "themeId" to PastelThemeId.PINK.name,
                    "darkMode" to DarkModePref.LIGHT.name,
                    "dailyReminderEnabled" to false,
                    "dailyReminderHour" to 8,
                    "dailyReminderMinute" to 0,
                    "classReminderMinutes" to 15,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileDetails(
        userId: String,
        displayName: String,
        career: String,
        semester: String,
        birthday: String,
        windowTitle: String,
        avatarIndex: Int
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeName = displayName.trim().take(60)
            require(safeName.isNotEmpty()) { "Escribe tu nombre." }
            val payload = mapOf(
                "displayName" to safeName,
                "career" to career.trim().take(80),
                "semester" to semester.trim().take(40),
                "birthday" to birthday.trim().take(40),
                "windowTitle" to windowTitle.trim().take(32),
                "avatarIndex" to avatarIndex.coerceIn(0, 3),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFont(
        userId: String,
        fontId: AppFontId
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf(
                    "fontId" to fontId.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAppearance(
        userId: String,
        themeId: PastelThemeId,
        darkMode: DarkModePref
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf(
                    "themeId" to themeId.name,
                    "darkMode" to darkMode.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReminders(
        userId: String,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        classReminderMinutes: Int
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            userDoc(uid).update(
                mapOf(
                    "dailyReminderEnabled" to enabled,
                    "dailyReminderHour" to hour.coerceIn(0, 23),
                    "dailyReminderMinute" to minute.coerceIn(0, 59),
                    "classReminderMinutes" to classReminderMinutes.coerceIn(0, 60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Courses ---
    fun observeCourses(userId: String): Flow<List<Course>> = flow {
        val path = "users/$userId/courses"
        emitAll(
            userDoc(userId).collection("courses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Course::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCourse(
        userId: String,
        courseId: String?,
        name: String,
        professor: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId,
        emoji: String = ""
    ): Result<String> {
        val isNew = courseId.isNullOrBlank()
        var docPath = "users/$userId/courses"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeName = name.trim().take(60)
            require(safeName.isNotEmpty()) { "Escribe el nombre de la materia." }
            val safeEmoji = emoji.trim().take(16)
            val collection = userDoc(uid).collection("courses")
            val ref = if (isNew) collection.document() else collection.document(courseId)
            docPath = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "name" to safeName,
                    "professor" to professor.trim().take(60),
                    "room" to room.trim().take(40),
                    "colorId" to colorId.name,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "name" to safeName,
                    "professor" to professor.trim().take(60),
                    "room" to room.trim().take(40),
                    "colorId" to colorId.name,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isNew) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun setCourseArchived(userId: String, courseId: String, archived: Boolean): Result<Unit> {
        val docPath = "users/$userId/courses/$courseId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(courseId.isNotBlank())
            userDoc(uid).collection("courses").document(courseId).update(
                mapOf(
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCourse(userId: String, courseId: String): Result<Unit> {
        val docPath = "users/$userId/courses/$courseId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(courseId.isNotBlank())
            userDoc(uid).collection("courses").document(courseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Schedule ---
    fun observeSchedule(userId: String): Flow<List<ClassSession>> = flow {
        val path = "users/$userId/schedule"
        emitAll(
            userDoc(userId).collection("schedule")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ClassSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<ClassSession> { it.dayOfWeek }.thenBy { it.startMinute })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSession(
        userId: String,
        sessionId: String?,
        courseId: String,
        courseName: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId = CourseIconId.BOOK,
        emoji: String = "",
        dayOfWeek: Int,
        startMinute: Int,
        endMinute: Int
    ): Result<Unit> {
        val isNew = sessionId.isNullOrBlank()
        var docPath = "users/$userId/schedule"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCourseName = courseName.trim().take(60)
            require(safeCourseName.isNotEmpty()) { "Selecciona o escribe una materia." }
            val safeCourseId = courseId.trim().ifBlank { "general" }.take(128)
            val safeEmoji = emoji.trim().take(16)
            require(dayOfWeek in 1..7) { "Día inválido." }
            require(startMinute in 0..1439 && endMinute in 1..1440 && endMinute > startMinute) {
                "La hora de término debe ser posterior a la de inicio."
            }
            val collection = userDoc(uid).collection("schedule")
            val ref = if (isNew) collection.document() else collection.document(sessionId)
            docPath = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "courseId" to safeCourseId,
                    "courseName" to safeCourseName,
                    "room" to room.trim().take(40),
                    "colorId" to colorId.name,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "dayOfWeek" to dayOfWeek,
                    "startMinute" to startMinute,
                    "endMinute" to endMinute,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "courseId" to safeCourseId,
                    "courseName" to safeCourseName,
                    "room" to room.trim().take(40),
                    "colorId" to colorId.name,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "dayOfWeek" to dayOfWeek,
                    "startMinute" to startMinute,
                    "endMinute" to endMinute,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isNew) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun saveSessionsForDays(
        userId: String,
        courseId: String,
        courseName: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId = CourseIconId.BOOK,
        emoji: String = "",
        daysOfWeek: List<Int>,
        startMinute: Int,
        endMinute: Int
    ): Result<Unit> {
        val docPath = "users/$userId/schedule"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCourseName = courseName.trim().take(60)
            require(safeCourseName.isNotEmpty()) { "Selecciona o escribe una materia." }
            val safeCourseId = courseId.trim().ifBlank { "general" }.take(128)
            val safeEmoji = emoji.trim().take(16)
            val validDays = daysOfWeek.filter { it in 1..7 }.distinct().take(5)
            require(validDays.isNotEmpty()) { "Selecciona al menos un día." }
            require(startMinute in 0..1439 && endMinute in 1..1440 && endMinute > startMinute) {
                "La hora de término debe ser posterior a la de inicio."
            }
            val collection = userDoc(uid).collection("schedule")
            val batch = db.batch()
            validDays.forEach { day ->
                val ref = collection.document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "courseId" to safeCourseId,
                        "courseName" to safeCourseName,
                        "room" to room.trim().take(40),
                        "colorId" to colorId.name,
                        "iconId" to iconId.name,
                        "emoji" to safeEmoji,
                        "dayOfWeek" to day,
                        "startMinute" to startMinute,
                        "endMinute" to endMinute,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncAppearanceAcrossCourseAndSessions(
        userId: String,
        courseId: String,
        courseName: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId,
        emoji: String,
        matchingSessionIds: List<String>
    ): Result<Unit> {
        val docPath = "users/$userId/schedule"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            if (matchingSessionIds.isEmpty()) return Result.success(Unit)
            val safeName = courseName.trim().take(60)
            val safeRoom = room.trim().take(40)
            val safeEmoji = emoji.trim().take(16)
            val collection = userDoc(uid).collection("schedule")
            matchingSessionIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { sessionId ->
                    batch.update(
                        collection.document(sessionId),
                        mapOf(
                            "courseId" to courseId.ifBlank { "general" }.take(128),
                            "courseName" to safeName,
                            "room" to safeRoom,
                            "colorId" to colorId.name,
                            "iconId" to iconId.name,
                            "emoji" to safeEmoji,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> {
        val docPath = "users/$userId/schedule/$sessionId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(sessionId.isNotBlank())
            userDoc(uid).collection("schedule").document(sessionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Tasks ---
    fun observeTasks(userId: String): Flow<List<StudyTask>> = flow {
        val path = "users/$userId/tasks"
        emitAll(
            userDoc(userId).collection("tasks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyTask::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<StudyTask> { it.done }
                            .thenBy { it.dueDateMillis }
                            .thenBy { it.resolvedPriority.sortOrder }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTask(
        userId: String,
        taskId: String?,
        title: String,
        notes: String,
        courseId: String,
        courseName: String,
        colorId: PastelColorId,
        dueDateMillis: Long,
        dueTimeMinutes: Int,
        estimatedMinutes: Int,
        subtasks: List<SubtaskItem>,
        iconId: TaskIconId,
        emoji: String,
        priority: TaskPriority,
        taskKind: TaskKind,
        done: Boolean
    ): Result<Unit> {
        val isNew = taskId.isNullOrBlank()
        var docPath = "users/$userId/tasks"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = title.trim().take(100)
            require(safeTitle.isNotEmpty()) { "Escribe un título para la tarea." }
            val safeDue = dueDateMillis.coerceAtLeast(0L)
            val safeDueTime = if (dueTimeMinutes in 0..1439) dueTimeMinutes else -1
            val safeEstimated = estimatedMinutes.coerceIn(0, 1440)
            val safeEmoji = emoji.trim().take(16)
            val safeSubtasks = subtasks
                .filter { it.title.trim().isNotEmpty() }
                .take(30)
                .map { s ->
                    mapOf(
                        "id" to s.id.ifBlank { java.util.UUID.randomUUID().toString().take(8) },
                        "title" to s.title.trim().take(80),
                        "done" to s.done
                    )
                }
            val collection = userDoc(uid).collection("tasks")
            val ref = if (isNew) collection.document() else collection.document(taskId)
            docPath = ref.path
            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "notes" to notes.trim().take(400),
                    "courseId" to courseId.trim().take(128),
                    "courseName" to courseName.trim().take(60),
                    "colorId" to colorId.name,
                    "dueDateMillis" to safeDue,
                    "dueTimeMinutes" to safeDueTime,
                    "estimatedMinutes" to safeEstimated,
                    "subtasks" to safeSubtasks,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "priority" to priority.name,
                    "taskKind" to taskKind.name,
                    "done" to done,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            } else {
                val payload = mapOf(
                    "title" to safeTitle,
                    "notes" to notes.trim().take(400),
                    "courseId" to courseId.trim().take(128),
                    "courseName" to courseName.trim().take(60),
                    "colorId" to colorId.name,
                    "dueDateMillis" to safeDue,
                    "dueTimeMinutes" to safeDueTime,
                    "estimatedMinutes" to safeEstimated,
                    "subtasks" to safeSubtasks,
                    "iconId" to iconId.name,
                    "emoji" to safeEmoji,
                    "priority" to priority.name,
                    "taskKind" to taskKind.name,
                    "done" to done,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isNew) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun toggleTaskDone(userId: String, taskId: String, done: Boolean): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(taskId.isNotBlank())
            userDoc(uid).collection("tasks").document(taskId).update(
                mapOf(
                    "done" to done,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTaskSubtasks(
        userId: String,
        taskId: String,
        subtasks: List<SubtaskItem>
    ): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(taskId.isNotBlank())
            val payload = subtasks.take(30).map { s ->
                mapOf(
                    "id" to s.id.ifBlank { java.util.UUID.randomUUID().toString().take(8) },
                    "title" to s.title.trim().take(80),
                    "done" to s.done
                )
            }
            userDoc(uid).collection("tasks").document(taskId).update(
                mapOf(
                    "subtasks" to payload,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val docPath = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(taskId.isNotBlank())
            userDoc(uid).collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTasksByIds(userId: String, taskIds: List<String>): Result<Int> {
        val docPath = "users/$userId/tasks"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val validIds = taskIds.filter { it.isNotBlank() }.distinct()
            if (validIds.isEmpty()) return Result.success(0)
            val collection = userDoc(uid).collection("tasks")
            validIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id -> batch.delete(collection.document(id)) }
                batch.commit().await()
            }
            Result.success(validIds.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Course Cloud Resources (Links & Uploaded Files) ---
    fun observeResources(userId: String): Flow<List<CourseResource>> = flow {
        val path = "users/$userId/resources"
        emitAll(
            userDoc(userId).collection("resources")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CourseResource::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveResource(
        userId: String,
        courseId: String,
        title: String,
        kind: ResourceKind,
        url: String = "",
        fileName: String = "",
        mimeType: String = "",
        sizeBytes: Long = 0L,
        localFileName: String = "",
        extractedText: String = ""
    ): Result<String> {
        var docPath = "users/$userId/resources"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCourseId = courseId.trim().take(128)
            require(safeCourseId.isNotEmpty()) { "Materia inválida." }
            val safeTitle = title.trim().take(100)
            require(safeTitle.isNotEmpty()) { "Escribe un título." }
            val ref = userDoc(uid).collection("resources").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "courseId" to safeCourseId,
                "title" to safeTitle,
                "kind" to kind.name,
                "url" to url.trim().take(500),
                "fileName" to fileName.trim().take(120),
                "mimeType" to mimeType.trim().take(80),
                "sizeBytes" to sizeBytes.coerceIn(0L, 500_000_000L),
                "localFileName" to localFileName.trim().take(160),
                "extractedText" to extractedText.take(8000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteResource(userId: String, resourceId: String): Result<Unit> {
        val docPath = "users/$userId/resources/$resourceId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(resourceId.isNotBlank())
            userDoc(uid).collection("resources").document(resourceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Course Study Flashcards ---
    fun observeFlashcards(userId: String): Flow<List<Flashcard>> = flow {
        val path = "users/$userId/flashcards"
        emitAll(
            userDoc(userId).collection("flashcards")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Flashcard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareBy<Flashcard> { it.mastered }
                            .thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveFlashcard(
        userId: String,
        cardId: String?,
        courseId: String,
        sourceResourceId: String = "",
        front: String,
        back: String,
        mastered: Boolean = false
    ): Result<Unit> {
        val isNew = cardId.isNullOrBlank()
        var docPath = "users/$userId/flashcards"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeFront = front.trim().take(240)
            val safeBack = back.trim().take(600)
            require(safeFront.isNotEmpty() && safeBack.isNotEmpty()) {
                "Escribe la pregunta y la respuesta."
            }
            val collection = userDoc(uid).collection("flashcards")
            val ref = if (isNew) collection.document() else collection.document(cardId)
            docPath = ref.path
            if (isNew) {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "courseId" to courseId.trim().take(128),
                        "sourceResourceId" to sourceResourceId.trim().take(128),
                        "front" to safeFront,
                        "back" to safeBack,
                        "mastered" to mastered,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.update(
                    mapOf(
                        "front" to safeFront,
                        "back" to safeBack,
                        "mastered" to mastered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveFlashcardsBatch(
        userId: String,
        courseId: String,
        sourceResourceId: String,
        drafts: List<DraftFlashcard>
    ): Result<Int> {
        val docPath = "users/$userId/flashcards"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val valid = drafts
                .map { DraftFlashcard(it.front.trim().take(240), it.back.trim().take(600)) }
                .filter { it.front.isNotEmpty() && it.back.isNotEmpty() }
                .take(40)
            if (valid.isEmpty()) return Result.success(0)
            val collection = userDoc(uid).collection("flashcards")
            val batch = db.batch()
            valid.forEach { d ->
                val ref = collection.document()
                batch.set(
                    ref,
                    mapOf(
                        "userId" to uid,
                        "courseId" to courseId.trim().take(128),
                        "sourceResourceId" to sourceResourceId.trim().take(128),
                        "front" to d.front,
                        "back" to d.back,
                        "mastered" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(valid.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFlashcardMastered(
        userId: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit> {
        val docPath = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cardId.isNotBlank())
            userDoc(uid).collection("flashcards").document(cardId).update(
                mapOf(
                    "mastered" to mastered,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(userId: String, cardId: String): Result<Unit> {
        val docPath = "users/$userId/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cardId.isNotBlank())
            userDoc(uid).collection("flashcards").document(cardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
