package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddLink
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.CourseFileStorage
import com.example.data.CourseResource
import com.example.data.DateTimeUtils
import com.example.data.DraftFlashcard
import com.example.data.Flashcard
import com.example.data.LocalPhotoStorage
import com.example.data.ResourceKind
import com.example.data.StudyTask
import com.example.ui.components.AnimatedTaskCheckbox
import com.example.ui.components.CourseBannerArtwork
import com.example.ui.components.PillTag
import com.example.ui.components.RetroWindowDialog
import com.example.ui.components.courseSessionsFor
import com.example.ui.components.courseTasksFor
import com.example.ui.components.isTaskOverdueNow
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun CourseDetailScreen(
    course: Course,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    resources: List<CourseResource>,
    flashcards: List<Flashcard>,
    currentUserId: String,
    coverVersion: Int,
    initialTab: CourseDetailTab,
    onBack: () -> Unit,
    onCoverChanged: () -> Unit,
    onEditCourse: () -> Unit,
    onToggleArchive: () -> Unit,
    onDeleteCourse: () -> Unit,
    onAddTaskForCourse: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onEditTask: (StudyTask) -> Unit,
    onAddLink: (title: String, url: String) -> Unit,
    onAddFileResource: (
        title: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        localFileName: String,
        extractedText: String
    ) -> Unit,
    onDeleteResource: (CourseResource) -> Unit,
    onSaveFlashcard: (cardId: String?, front: String, back: String, mastered: Boolean) -> Unit,
    onSaveGeneratedFlashcards: (sourceResourceId: String, drafts: List<DraftFlashcard>) -> Unit,
    onToggleFlashcardMastered: (Flashcard) -> Unit,
    onDeleteFlashcard: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalNubeColors.current
    val chip = extra.chip(course.resolvedColor)

    BackHandler(onBack = onBack)

    var activeTab by remember(course.id, initialTab) { mutableStateOf(initialTab) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showDeleteCourseDialog by remember { mutableStateOf(false) }
    var resourcePendingDelete by remember { mutableStateOf<CourseResource?>(null) }
    var pendingFlashcardSource by remember { mutableStateOf<CourseResource?>(null) }

    val hasCustomCover = remember(course.id, coverVersion) {
        LocalPhotoStorage.existingCourseCoverFile(context, currentUserId, course.id) != null
    }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val ok = LocalPhotoStorage.saveCourseCover(context, currentUserId, course.id, uri)
                if (ok) {
                    onCoverChanged()
                    onNotify("Portada de la clase actualizada", false)
                } else {
                    onNotify("No se pudo guardar la imagen de portada", true)
                }
            }
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                CourseFileStorage.importDocument(context, currentUserId, course.id, uri)
                    .onSuccess { imported ->
                        onAddFileResource(
                            imported.displayName,
                            imported.displayName,
                            imported.mimeType,
                            imported.sizeBytes,
                            imported.localFileName,
                            imported.extractedText
                        )
                    }
                    .onFailure { err ->
                        onNotify(err.localizedMessage ?: "No se pudo subir el archivo", true)
                    }
            }
        }
    }

    val courseSessions = remember(course, sessions) {
        courseSessionsFor(course, sessions)
            .sortedWith(compareBy({ it.dayOfWeek }, { it.startMinute }))
    }
    val courseTasks = remember(course, tasks) {
        courseTasksFor(course, tasks).sortedWith(
            compareBy<StudyTask>({ it.done }, { !isTaskOverdueNow(it) }, { it.dueDateMillis })
        )
    }
    val overdueCount = remember(courseTasks) { courseTasks.count { isTaskOverdueNow(it) } }
    val doneCount = remember(courseTasks) { courseTasks.count { it.done } }
    val progress = if (courseTasks.isEmpty()) 0f else doneCount.toFloat() / courseTasks.size.toFloat()
    val progressLabel = if (courseTasks.isEmpty()) "--%" else "${(doneCount * 100) / courseTasks.size}%"

    val courseResources = remember(course.id, resources) {
        resources.filter { it.courseId == course.id }
    }
    val courseFilesOnly = remember(courseResources) {
        courseResources.filter { it.resolvedKind == ResourceKind.FILE }
    }
    val courseFlashcards = remember(course.id, flashcards) {
        flashcards.filter { it.courseId == course.id }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("course_detail_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Volver a Clases")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onEditCourse, modifier = Modifier.testTag("course_detail_edit_btn")) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Editar materia")
                        }
                        IconButton(onClick = onToggleArchive, modifier = Modifier.testTag("course_detail_archive_btn")) {
                            Icon(
                                if (course.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (course.archived) "Desarchivar" else "Archivar"
                            )
                        }
                        IconButton(
                            onClick = { showDeleteCourseDialog = true },
                            modifier = Modifier.testTag("course_detail_delete_btn")
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Borrar materia",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Hero header card with customizable banner photo & FULL course details
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.72f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(RoundedCornerShape(topStart = 21.dp, topEnd = 21.dp))
                        ) {
                            CourseBannerArtwork(
                                course = course,
                                currentUserId = currentUserId,
                                coverVersion = coverVersion,
                                modifier = Modifier.fillMaxSize(),
                                badgeSize = 58.dp
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (extra.isDark) Color(0xFF1D1D24).copy(alpha = 0.9f)
                                else Color.White.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, chip.dot.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "$progressLabel completado",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SpaceMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = chip.content,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hasCustomCover) {
                                    Surface(
                                        onClick = {
                                            LocalPhotoStorage.clearCourseCover(context, currentUserId, course.id)
                                            onCoverChanged()
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Quitar portada",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    onClick = {
                                        coverPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("change_course_cover_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.PhotoCamera,
                                            contentDescription = "Cambiar portada",
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = "Portada",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = course.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                    color = chip.content,
                                    modifier = Modifier.weight(1f)
                                )
                                if (course.archived) {
                                    PillTag(
                                        text = "Archivada",
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (course.professor.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.PersonOutline, null, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(course.professor, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (course.room.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.LocationOn, null, Modifier.size(16.dp), MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(course.room, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            // Complete weekly schedule shown ONLY inside detail
                            if (courseSessions.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    courseSessions.forEach { s ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.Schedule, null, Modifier.size(14.dp), chip.content)
                                            Text(
                                                text = "${DateTimeUtils.dayFullLabel(s.dayOfWeek)} · ${DateTimeUtils.formatMinutes(s.startMinute)}–${DateTimeUtils.formatMinutes(s.endMinute)}" +
                                                    if (s.room.isNotBlank()) " · ${s.room}" else "",
                                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = SpaceMonoFontFamily),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            LinearProgressIndicator(
                                progress = { progress },
                                color = chip.dot,
                                trackColor = chip.container.copy(alpha = 0.6f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PillTag(
                                    text = "$doneCount/${courseTasks.size} tareas",
                                    containerColor = chip.container,
                                    contentColor = chip.content
                                )
                                if (overdueCount > 0) {
                                    PillTag(
                                        text = "$overdueCount retrasada${if (overdueCount == 1) "" else "s"}",
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Segmented tabs: Tareas | Archivos/Links | Flashcards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailTabChip(
                        label = "Tareas (${courseTasks.size})",
                        selected = activeTab == CourseDetailTab.TASKS,
                        accent = chip.container,
                        accentContent = chip.content,
                        onClick = { activeTab = CourseDetailTab.TASKS },
                        modifier = Modifier.weight(1f).testTag("detail_tab_tasks")
                    )
                    DetailTabChip(
                        label = "Archivos (${courseResources.size})",
                        selected = activeTab == CourseDetailTab.RESOURCES,
                        accent = chip.container,
                        accentContent = chip.content,
                        onClick = { activeTab = CourseDetailTab.RESOURCES },
                        modifier = Modifier.weight(1f).testTag("detail_tab_resources")
                    )
                    DetailTabChip(
                        label = "Cards (${courseFlashcards.size})",
                        selected = activeTab == CourseDetailTab.FLASHCARDS,
                        accent = chip.container,
                        accentContent = chip.content,
                        onClick = { activeTab = CourseDetailTab.FLASHCARDS },
                        modifier = Modifier.weight(1f).testTag("detail_tab_flashcards")
                    )
                }
            }

            item {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                            .togetherWith(fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                    },
                    label = "courseDetailTabTransition"
                ) { tab ->
                    when (tab) {
                        CourseDetailTab.TASKS -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onAddTaskForCourse,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("course_detail_add_task_btn")
                            ) {
                                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Nueva tarea para esta clase")
                            }

                            if (courseTasks.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Aún no tienes tareas asociadas a ${course.name}.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                courseTasks.forEach { task ->
                                    val isLate = isTaskOverdueNow(task)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isLate) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isLate) MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                            else extra.cardBorder.copy(alpha = 0.6f)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onEditTask(task) }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 6.dp)
                                        ) {
                                            AnimatedTaskCheckbox(
                                                checked = task.done,
                                                colorId = task.resolvedColor,
                                                onToggle = { onToggleTask(task) },
                                                testTag = "detail_task_toggle_${task.id}",
                                                boxSize = 24.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = task.title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontWeight = FontWeight.SemiBold,
                                                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                                    ),
                                                    color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant
                                                    else MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    modifier = Modifier.basicMarquee()
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (isLate) {
                                                        Icon(
                                                            Icons.Rounded.WarningAmber,
                                                            contentDescription = "Retrasada",
                                                            tint = MaterialTheme.colorScheme.error,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = DateTimeUtils.formatDueDate(task.dueDateMillis) +
                                                            (if (task.dueTimeMinutes >= 0) " · ${DateTimeUtils.formatMinutes(task.dueTimeMinutes)}" else "") +
                                                            (if (isLate) " · Retrasada" else ""),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceMonoFontFamily),
                                                        color = if (isLate) MaterialTheme.colorScheme.error
                                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CourseDetailTab.RESOURCES -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showLinkDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("add_course_link_btn")
                                ) {
                                    Icon(Icons.Outlined.AddLink, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Agregar link")
                                }
                                OutlinedButton(
                                    onClick = { filePicker.launch(arrayOf("*/*")) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, extra.cardBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("upload_course_file_btn")
                                ) {
                                    Icon(Icons.Rounded.UploadFile, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Subir archivo")
                                }
                            }

                            if (courseResources.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.FolderOpen, null, Modifier.size(36.dp), chip.content)
                                        Text("Guarda tus archivos y enlaces", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = "Tus links y registros de archivos se sincronizan con tu cuenta de Google en la nube.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                courseResources.forEach { res ->
                                    val isLink = res.resolvedKind == ResourceKind.LINK
                                    Surface(
                                        onClick = {
                                            val ok = if (isLink) {
                                                CourseFileStorage.openExternalUrl(context, res.url)
                                            } else {
                                                CourseFileStorage.openLocalFile(context, res)
                                            }
                                            if (!ok) {
                                                onNotify(
                                                    if (isLink) "No se pudo abrir el enlace."
                                                    else "El archivo está registrado en tu cuenta, pero la copia local no está en este dispositivo.",
                                                    true
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.65f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(chip.container, RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (isLink) Icons.Outlined.Link else Icons.Outlined.Description,
                                                    contentDescription = null,
                                                    tint = chip.content,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = res.title,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isLink) res.url
                                                    else "${res.fileName.ifBlank { "Archivo" }} · ${CourseFileStorage.formatSize(res.sizeBytes)}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceMonoFontFamily),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (!isLink) {
                                                IconButton(
                                                    onClick = {
                                                        pendingFlashcardSource = res
                                                        activeTab = CourseDetailTab.FLASHCARDS
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.AutoFixHigh,
                                                        contentDescription = "Crear flashcards desde ${res.title}",
                                                        tint = chip.content,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.OpenInNew,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp).padding(end = 4.dp)
                                                )
                                            }
                                            IconButton(onClick = { resourcePendingDelete = res }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Eliminar ${res.title}",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        CourseDetailTab.FLASHCARDS -> CourseFlashcardsTab(
                            course = course,
                            flashcards = courseFlashcards,
                            courseFiles = courseFilesOnly,
                            initialGenerateFromResource = pendingFlashcardSource,
                            onConsumeInitialGenerate = { pendingFlashcardSource = null },
                            onSaveFlashcard = onSaveFlashcard,
                            onSaveGeneratedFlashcards = onSaveGeneratedFlashcards,
                            onToggleMastered = onToggleFlashcardMastered,
                            onDeleteFlashcard = onDeleteFlashcard,
                            onNotify = onNotify
                        )
                    }
                }
            }
        }
    }

    if (showLinkDialog) {
        AddLinkDialog(
            onDismiss = { showLinkDialog = false },
            onSave = { title, url ->
                onAddLink(title, url)
                showLinkDialog = false
            }
        )
    }

    if (showDeleteCourseDialog) {
        RetroWindowDialog(
            windowTitle = "borrar.clase",
            heading = "¿Borrar \"${course.name}\"?",
            message = "Esta materia se eliminará de tu cuenta. Puedes archivarla en su lugar si solo quieres ocultarla.",
            icon = Icons.Rounded.DeleteOutline,
            isDestructive = true,
            confirmLabel = "Borrar",
            dismissLabel = "Cancelar",
            onDismiss = { showDeleteCourseDialog = false },
            onConfirm = {
                showDeleteCourseDialog = false
                onDeleteCourse()
                onBack()
            }
        )
    }

    resourcePendingDelete?.let { res ->
        RetroWindowDialog(
            windowTitle = "borrar.recurso",
            heading = "¿Eliminar \"${res.title}\"?",
            message = "Se quitará de los recursos sincronizados de esta clase.",
            icon = Icons.Rounded.DeleteOutline,
            isDestructive = true,
            confirmLabel = "Eliminar",
            dismissLabel = "Cancelar",
            onDismiss = { resourcePendingDelete = null },
            onConfirm = {
                if (res.resolvedKind == ResourceKind.FILE && res.localFileName.isNotBlank()) {
                    CourseFileStorage.deleteLocalFile(context, res.localFileName)
                }
                onDeleteResource(res)
                resourcePendingDelete = null
            }
        )
    }
}

@Composable
private fun DetailTabChip(
    label: String,
    selected: Boolean,
    accent: Color,
    accentContent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) accentContent.copy(alpha = 0.55f) else LocalNubeColors.current.cardBorder.copy(alpha = 0.55f)
        ),
        modifier = modifier.height(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.5.sp
                ),
                color = if (selected) accentContent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AddLinkDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, url: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, LocalNubeColors.current.windowBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Guardar enlace en la nube", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it.take(100)
                        error = null
                    },
                    label = { Text("Título (ej. Syllabus, Video, Drive)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = {
                        url = it.take(500)
                        error = null
                    },
                    label = { Text("Enlace (https://...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val normalized = CourseFileStorage.normalizeSafeUrl(url)
                            when {
                                normalized == null -> error = "Ingresa un enlace válido (ej. docs.google.com/...)."
                                else -> onSave(title.trim().ifBlank { normalized }, normalized)
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
