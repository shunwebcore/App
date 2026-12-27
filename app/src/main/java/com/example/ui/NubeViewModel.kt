package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppFontId
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.CourseIconId
import com.example.data.CourseResource
import com.example.data.DarkModePref
import com.example.data.DraftFlashcard
import com.example.data.Flashcard
import com.example.data.NubeRepository
import com.example.data.PastelColorId
import com.example.data.PastelThemeId
import com.example.data.ResourceKind
import com.example.data.StudyTask
import com.example.data.SubtaskItem
import com.example.data.TaskIconId
import com.example.data.TaskKind
import com.example.data.TaskPriority
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NubeViewModel(
    private val repository: NubeRepository,
    val currentUserId: String,
    private val defaultDisplayName: String,
    private val defaultEmail: String
) : ViewModel() {

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(
                userId = currentUserId,
                defaultName = defaultDisplayName,
                defaultEmail = defaultEmail
            ).onFailure { error ->
                _events.tryEmit(error.localizedMessage ?: "No se pudo inicializar tu perfil.")
            }
        }
    }

    val profileState: StateFlow<UiState<UserProfile>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile>> { profile ->
            UiState.Success(
                profile ?: UserProfile(
                    userId = currentUserId,
                    displayName = defaultDisplayName.ifBlank { "Estudiante" },
                    email = defaultEmail
                )
            )
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "No se pudo cargar tu perfil"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val coursesState: StateFlow<UiState<List<Course>>> = repository.observeCourses(currentUserId)
        .map<List<Course>, UiState<List<Course>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing courses", rootError)
            emit(UiState.Error(rootError.message ?: "No se pudieron cargar las materias"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val scheduleState: StateFlow<UiState<List<ClassSession>>> =
        repository.observeSchedule(currentUserId)
            .map<List<ClassSession>, UiState<List<ClassSession>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing schedule", rootError)
                emit(UiState.Error(rootError.message ?: "No se pudo cargar el horario"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val resourcesState: StateFlow<UiState<List<CourseResource>>> =
        repository.observeResources(currentUserId)
            .map<List<CourseResource>, UiState<List<CourseResource>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing resources", rootError)
                emit(UiState.Error(rootError.message ?: "No se pudieron cargar los archivos"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val flashcardsState: StateFlow<UiState<List<Flashcard>>> =
        repository.observeFlashcards(currentUserId)
            .map<List<Flashcard>, UiState<List<Flashcard>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing flashcards", rootError)
                emit(UiState.Error(rootError.message ?: "No se pudieron cargar las flashcards"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val tasksState: StateFlow<UiState<List<StudyTask>>> = repository.observeTasks(currentUserId)
        .map<List<StudyTask>, UiState<List<StudyTask>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing tasks", rootError)
            emit(UiState.Error(rootError.message ?: "No se pudieron cargar las tareas"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun saveProfileDetails(
        displayName: String,
        career: String,
        semester: String,
        birthday: String,
        windowTitle: String,
        avatarIndex: Int
    ) {
        viewModelScope.launch {
            repository.updateProfileDetails(
                userId = currentUserId,
                displayName = displayName,
                career = career,
                semester = semester,
                birthday = birthday,
                windowTitle = windowTitle,
                avatarIndex = avatarIndex
            )
                .onSuccess { _events.tryEmit("Perfil guardado en la nube") }
                .onFailure { _events.tryEmit(it.localizedMessage ?: "No se pudo guardar el perfil") }
        }
    }

    fun updateFont(fontId: AppFontId) {
        viewModelScope.launch {
            repository.updateFont(currentUserId, fontId)
                .onSuccess { _events.tryEmit("Fuente cambiada a ${fontId.label}") }
                .onFailure { _events.tryEmit("No se pudo cambiar la fuente") }
        }
    }

    fun updateAppearance(themeId: PastelThemeId, darkMode: DarkModePref) {
        viewModelScope.launch {
            repository.updateAppearance(currentUserId, themeId, darkMode)
                .onFailure { _events.tryEmit("No se pudo actualizar el tema") }
        }
    }

    fun updateReminders(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        classReminderMinutes: Int
    ) {
        viewModelScope.launch {
            repository.updateReminders(
                currentUserId,
                enabled,
                hour,
                minute,
                classReminderMinutes
            ).onSuccess {
                _events.tryEmit(if (enabled) "Recordatorio diario activado" else "Recordatorio diario pausado")
            }.onFailure {
                _events.tryEmit("No se pudo guardar el recordatorio")
            }
        }
    }

    fun saveCourse(
        courseId: String?,
        name: String,
        professor: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId,
        emoji: String = "",
        syncToSchedule: Boolean = false,
        scheduleDays: List<Int> = emptyList(),
        startMinute: Int = 480,
        endMinute: Int = 570
    ) {
        viewModelScope.launch {
            val currentCourses = (coursesState.value as? UiState.Success)?.data ?: emptyList()
            val currentSessions = (scheduleState.value as? UiState.Success)?.data ?: emptyList()
            val normalizedName = name.trim().lowercase()

            repository.saveCourse(currentUserId, courseId, name, professor, room, colorId, iconId, emoji)
                .onSuccess { savedId ->
                    // Always keep existing linked schedule sessions visually synced (color, icon, emoji, name, room)
                    val linkedSessions = currentSessions.filter { s ->
                        (courseId != null && s.courseId == courseId) ||
                            s.courseId == savedId ||
                            s.courseName.trim().lowercase() == normalizedName
                    }
                    if (linkedSessions.isNotEmpty()) {
                        repository.syncAppearanceAcrossCourseAndSessions(
                            userId = currentUserId,
                            courseId = savedId,
                            courseName = name,
                            room = room,
                            colorId = colorId,
                            iconId = iconId,
                            emoji = emoji,
                            matchingSessionIds = linkedSessions.map { it.id }
                        )
                    }

                    if (syncToSchedule && scheduleDays.isNotEmpty() && endMinute > startMinute) {
                        val daysToCreate = scheduleDays.filter { day ->
                            currentSessions.none { s ->
                                s.courseName.trim().lowercase() == normalizedName &&
                                    s.dayOfWeek == day &&
                                    s.startMinute == startMinute &&
                                    s.endMinute == endMinute
                            }
                        }
                        if (daysToCreate.isNotEmpty()) {
                            repository.saveSessionsForDays(
                                userId = currentUserId,
                                courseId = savedId,
                                courseName = name,
                                room = room,
                                colorId = colorId,
                                iconId = iconId,
                                emoji = emoji,
                                daysOfWeek = daysToCreate,
                                startMinute = startMinute,
                                endMinute = endMinute
                            ).onSuccess {
                                _events.tryEmit("Materia y horario sincronizados")
                            }.onFailure {
                                _events.tryEmit("Materia guardada, pero no se pudo sincronizar el horario")
                            }
                        } else {
                            _events.tryEmit("Materia guardada (ese horario ya estaba registrado)")
                        }
                    } else {
                        _events.tryEmit(
                            if (courseId.isNullOrBlank()) "Materia agregada"
                            else "Materia actualizada y sincronizada"
                        )
                    }
                }
                .onFailure {
                    _events.tryEmit(it.localizedMessage ?: "No se pudo guardar la materia")
                }
        }
    }

    fun toggleCourseArchived(course: Course) {
        viewModelScope.launch {
            val target = !course.archived
            repository.setCourseArchived(currentUserId, course.id, target)
                .onSuccess {
                    _events.tryEmit(
                        if (target) "\"${course.name}\" movida a Archivadas"
                        else "\"${course.name}\" restaurada a Clases"
                    )
                }
                .onFailure { _events.tryEmit("No se pudo actualizar la materia") }
        }
    }

    fun deleteCourse(courseId: String) {
        viewModelScope.launch {
            repository.deleteCourse(currentUserId, courseId)
                .onSuccess { _events.tryEmit("Materia eliminada") }
                .onFailure { _events.tryEmit("No se pudo eliminar la materia") }
        }
    }

    fun saveSession(
        sessionId: String?,
        courseId: String,
        courseName: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId = CourseIconId.BOOK,
        emoji: String = "",
        daysOfWeek: List<Int>,
        startMinute: Int,
        endMinute: Int,
        syncCreateCourse: Boolean = false
    ) {
        viewModelScope.launch {
            val currentCourses = (coursesState.value as? UiState.Success)?.data ?: emptyList()
            val currentSessions = (scheduleState.value as? UiState.Success)?.data ?: emptyList()
            val normalizedName = courseName.trim().lowercase()
            val existingCourse = currentCourses.firstOrNull {
                (courseId.isNotBlank() && courseId != "general" && it.id == courseId) ||
                    it.name.trim().lowercase() == normalizedName
            }

            var resolvedCourseId = existingCourse?.id ?: courseId
            if (existingCourse != null) {
                // Keep course color/icon/emoji synced with schedule edit!
                repository.saveCourse(
                    userId = currentUserId,
                    courseId = existingCourse.id,
                    name = existingCourse.name,
                    professor = existingCourse.professor,
                    room = if (room.isNotBlank()) room else existingCourse.room,
                    colorId = colorId,
                    iconId = iconId,
                    emoji = emoji
                )
                // Also sync other sessions of the same course so colors always match
                val siblingIds = currentSessions
                    .filter {
                        it.id != sessionId && (
                            it.courseId == existingCourse.id ||
                                it.courseName.trim().lowercase() == normalizedName
                            )
                    }
                    .map { it.id }
                if (siblingIds.isNotEmpty()) {
                    repository.syncAppearanceAcrossCourseAndSessions(
                        userId = currentUserId,
                        courseId = existingCourse.id,
                        courseName = courseName,
                        room = if (room.isNotBlank()) room else existingCourse.room,
                        colorId = colorId,
                        iconId = iconId,
                        emoji = emoji,
                        matchingSessionIds = siblingIds
                    )
                }
            } else if (syncCreateCourse && courseName.isNotBlank()) {
                val created = repository.saveCourse(
                    userId = currentUserId,
                    courseId = null,
                    name = courseName,
                    professor = "",
                    room = room,
                    colorId = colorId,
                    iconId = iconId,
                    emoji = emoji
                )
                created.onSuccess { resolvedCourseId = it }
            }

            if (sessionId.isNullOrBlank()) {
                val daysToCreate = daysOfWeek.filter { day ->
                    currentSessions.none { s ->
                        s.courseName.trim().lowercase() == normalizedName &&
                            s.dayOfWeek == day &&
                            s.startMinute == startMinute &&
                            s.endMinute == endMinute
                    }
                }
                if (daysToCreate.isEmpty()) {
                    _events.tryEmit("Ya existe un horario exactamente igual para esta materia")
                    return@launch
                }
                repository.saveSessionsForDays(
                    userId = currentUserId,
                    courseId = resolvedCourseId,
                    courseName = courseName,
                    room = room,
                    colorId = colorId,
                    iconId = iconId,
                    emoji = emoji,
                    daysOfWeek = daysToCreate,
                    startMinute = startMinute,
                    endMinute = endMinute
                ).onSuccess {
                    _events.tryEmit(
                        if (syncCreateCourse) "Horario y clase sincronizados"
                        else if (daysToCreate.size > 1) "${daysToCreate.size} días agregados al horario"
                        else "Clase agregada al horario"
                    )
                }.onFailure {
                    _events.tryEmit(it.localizedMessage ?: "No se pudo guardar el horario")
                }
            } else {
                val primaryDay = daysOfWeek.firstOrNull() ?: 1
                repository.saveSession(
                    userId = currentUserId,
                    sessionId = sessionId,
                    courseId = resolvedCourseId,
                    courseName = courseName,
                    room = room,
                    colorId = colorId,
                    iconId = iconId,
                    emoji = emoji,
                    dayOfWeek = primaryDay,
                    startMinute = startMinute,
                    endMinute = endMinute
                ).onSuccess {
                    val extraDays = daysOfWeek.drop(1).filter { day ->
                        currentSessions.none { s ->
                            s.id != sessionId &&
                                s.courseName.trim().lowercase() == normalizedName &&
                                s.dayOfWeek == day &&
                                s.startMinute == startMinute &&
                                s.endMinute == endMinute
                        }
                    }
                    if (extraDays.isNotEmpty()) {
                        repository.saveSessionsForDays(
                            userId = currentUserId,
                            courseId = resolvedCourseId,
                            courseName = courseName,
                            room = room,
                            colorId = colorId,
                            iconId = iconId,
                            emoji = emoji,
                            daysOfWeek = extraDays,
                            startMinute = startMinute,
                            endMinute = endMinute
                        )
                    }
                    _events.tryEmit(
                        if (syncCreateCourse) "Horario actualizado y clase sincronizada"
                        else "Horario actualizado"
                    )
                }.onFailure {
                    _events.tryEmit(it.localizedMessage ?: "No se pudo guardar la clase")
                }
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(currentUserId, sessionId)
                .onSuccess { _events.tryEmit("Bloque eliminado del horario") }
                .onFailure { _events.tryEmit("No se pudo eliminar el bloque") }
        }
    }

    fun saveTask(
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
    ) {
        viewModelScope.launch {
            repository.saveTask(
                userId = currentUserId,
                taskId = taskId,
                title = title,
                notes = notes,
                courseId = courseId,
                courseName = courseName,
                colorId = colorId,
                dueDateMillis = dueDateMillis,
                dueTimeMinutes = dueTimeMinutes,
                estimatedMinutes = estimatedMinutes,
                subtasks = subtasks,
                iconId = iconId,
                emoji = emoji,
                priority = priority,
                taskKind = taskKind,
                done = done
            ).onSuccess {
                _events.tryEmit(if (taskId.isNullOrBlank()) "Tarea creada" else "Tarea actualizada")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "No se pudo guardar la tarea")
            }
        }
    }

    fun toggleTaskDone(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskDone(currentUserId, task.id, !task.done)
                .onFailure { _events.tryEmit("No se pudo actualizar la tarea") }
        }
    }

    fun toggleSubtaskDone(task: StudyTask, subtaskId: String) {
        val updated = task.subtasks.map { s ->
            if (s.id == subtaskId) s.copy(done = !s.done) else s
        }
        viewModelScope.launch {
            repository.updateTaskSubtasks(currentUserId, task.id, updated)
                .onFailure { _events.tryEmit("No se pudo actualizar la subtarea") }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(currentUserId, taskId)
                .onSuccess { _events.tryEmit("Tarea eliminada") }
                .onFailure { _events.tryEmit("No se pudo eliminar la tarea") }
        }
    }

    fun deletePastYearsTasks(taskIds: List<String>) {
        viewModelScope.launch {
            repository.deleteTasksByIds(currentUserId, taskIds)
                .onSuccess { count ->
                    _events.tryEmit(
                        if (count > 0) "$count registros de años pasados eliminados"
                        else "No hay datos de años pasados por borrar"
                    )
                }
                .onFailure { _events.tryEmit("No se pudieron borrar los datos antiguos") }
        }
    }

    fun addCourseResource(
        courseId: String,
        title: String,
        kind: ResourceKind,
        url: String = "",
        fileName: String = "",
        mimeType: String = "",
        sizeBytes: Long = 0L,
        localFileName: String = "",
        extractedText: String = ""
    ) {
        viewModelScope.launch {
            repository.saveResource(
                userId = currentUserId,
                courseId = courseId,
                title = title,
                kind = kind,
                url = url,
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                localFileName = localFileName,
                extractedText = extractedText
            ).onSuccess {
                _events.tryEmit(
                    if (kind == ResourceKind.LINK) "Enlace guardado en la nube"
                    else "Archivo guardado en tu cuenta"
                )
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "No se pudo guardar el recurso")
            }
        }
    }

    fun deleteCourseResource(resource: CourseResource) {
        viewModelScope.launch {
            repository.deleteResource(currentUserId, resource.id)
                .onSuccess { _events.tryEmit("Recurso eliminado") }
                .onFailure { _events.tryEmit("No se pudo eliminar el recurso") }
        }
    }

    fun saveFlashcard(
        cardId: String?,
        courseId: String,
        front: String,
        back: String,
        mastered: Boolean = false
    ) {
        viewModelScope.launch {
            repository.saveFlashcard(
                userId = currentUserId,
                cardId = cardId,
                courseId = courseId,
                front = front,
                back = back,
                mastered = mastered
            ).onSuccess {
                _events.tryEmit(if (cardId.isNullOrBlank()) "Flashcard creada" else "Flashcard actualizada")
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "No se pudo guardar la flashcard")
            }
        }
    }

    fun saveGeneratedFlashcards(
        courseId: String,
        sourceResourceId: String,
        drafts: List<DraftFlashcard>
    ) {
        viewModelScope.launch {
            repository.saveFlashcardsBatch(
                userId = currentUserId,
                courseId = courseId,
                sourceResourceId = sourceResourceId,
                drafts = drafts
            ).onSuccess { count ->
                _events.tryEmit(
                    if (count > 0) "$count flashcards guardadas en la nube"
                    else "No se encontraron conceptos para crear tarjetas"
                )
            }.onFailure {
                _events.tryEmit(it.localizedMessage ?: "No se pudieron guardar las flashcards")
            }
        }
    }

    fun toggleFlashcardMastered(card: Flashcard) {
        viewModelScope.launch {
            repository.toggleFlashcardMastered(currentUserId, card.id, !card.mastered)
                .onFailure { _events.tryEmit("No se pudo actualizar la tarjeta") }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repository.deleteFlashcard(currentUserId, cardId)
                .onSuccess { _events.tryEmit("Flashcard eliminada") }
                .onFailure { _events.tryEmit("No se pudo eliminar la flashcard") }
        }
    }

    companion object {
        private const val TAG = "NubeViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
