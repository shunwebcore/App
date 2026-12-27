package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.CourseIconId
import com.example.data.CourseResource
import com.example.data.DateTimeUtils
import com.example.data.Flashcard
import com.example.data.PastelColorId
import com.example.data.StudyTask
import com.example.ui.components.CourseBannerArtwork
import com.example.ui.components.EmptyStateIllustrationCard
import com.example.ui.components.FormLabel
import com.example.ui.components.PastelColorPickerRow
import com.example.ui.components.RetroWindowDialog
import com.example.ui.components.SelectablePill
import com.example.ui.components.SubjectIconAndEmojiPicker
import com.example.ui.components.courseSessionsFor
import com.example.ui.components.courseTasksFor
import com.example.ui.components.formatCourseScheduleSummary
import com.example.ui.components.isTaskOverdueNow
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily

enum class CourseDetailTab {
    TASKS,
    RESOURCES,
    FLASHCARDS
}

@Composable
fun CoursesScreen(
    courses: List<Course>,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    resources: List<CourseResource>,
    flashcards: List<Flashcard>,
    currentUserId: String,
    courseCoverVersions: Map<String, Int>,
    onOpenCourse: (Course, CourseDetailTab) -> Unit,
    onEditCourse: (Course) -> Unit,
    onToggleArchiveCourse: (Course) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onAddCourseClick: () -> Unit
) {
    val extra = LocalNubeColors.current
    var showArchived by remember { mutableStateOf(false) }
    var coursePendingDelete by remember { mutableStateOf<Course?>(null) }

    val activeCourses = remember(courses) { courses.filter { !it.archived } }
    val archivedCourses = remember(courses) { courses.filter { it.archived } }
    val displayedCourses = if (showArchived) archivedCourses else activeCourses

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showArchived) "Archivadas" else "Clases",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (showArchived) {
                                "${archivedCourses.size} ${if (archivedCourses.size == 1) "materia archivada" else "materias archivadas"}"
                            } else {
                                "${activeCourses.size} ${if (activeCourses.size == 1) "materia activa" else "materias activas"}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Top-right button to view/toggle archived courses
                    Surface(
                        onClick = { showArchived = !showArchived },
                        shape = RoundedCornerShape(50),
                        color = if (showArchived) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (showArchived) MaterialTheme.colorScheme.primary
                            else extra.cardBorder.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_archived_courses_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (showArchived) Icons.Rounded.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (showArchived) "Ver clases activas" else "Ver clases archivadas",
                                tint = if (showArchived) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (showArchived) "Activas" else "Archivadas",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (showArchived) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (!showArchived && archivedCourses.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = archivedCourses.size.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                AnimatedContent(
                    targetState = showArchived to displayedCourses,
                    transitionSpec = {
                        fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                            .togetherWith(fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                    },
                    label = "coursesGridTransition"
                ) { (isArchiveView, list) ->
                    if (list.isEmpty()) {
                        EmptyStateIllustrationCard(
                            drawableRes = R.drawable.img_empty_schedule,
                            contentDescription = stringResource(R.string.cd_empty_schedule),
                            title = if (isArchiveView) "Sin clases archivadas" else "Registra tus materias",
                            subtitle = if (isArchiveView) {
                                "Desde los tres puntitos de cualquier clase puedes archivarla y recuperarla aquí."
                            } else {
                                "Asigna un color pastel, horario, links y flashcards a cada clase."
                            },
                            actionLabel = if (isArchiveView) "Volver a Clases" else "Agregar materia",
                            onAction = {
                                if (isArchiveView) showArchived = false else onAddCourseClick()
                            }
                        )
                    } else {
                        val rows = remember(list) { list.chunked(2) }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            rows.forEach { rowCourses ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowCourses.forEach { course ->
                                        val cSessions = courseSessionsFor(course, sessions)
                                        val cTasks = courseTasksFor(course, tasks)
                                        val overdueCount = cTasks.count { isTaskOverdueNow(it) }
                                        val doneCount = cTasks.count { it.done }
                                        val progressLabel = if (cTasks.isEmpty()) {
                                            "--%"
                                        } else {
                                            "${(doneCount * 100) / cTasks.size}%"
                                        }
                                        val resCount = resources.count { it.courseId == course.id }
                                        val cardCount = flashcards.count { it.courseId == course.id }

                                        CourseGridCard(
                                            course = course,
                                            scheduleSummary = formatCourseScheduleSummary(cSessions),
                                            progressLabel = progressLabel,
                                            overdueCount = overdueCount,
                                            resourcesCount = resCount,
                                            flashcardsCount = cardCount,
                                            currentUserId = currentUserId,
                                            coverVersion = courseCoverVersions[course.id] ?: 0,
                                            onOpen = { tab -> onOpenCourse(course, tab) },
                                            onEdit = { onEditCourse(course) },
                                            onToggleArchive = { onToggleArchiveCourse(course) },
                                            onDeleteClick = { coursePendingDelete = course },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowCourses.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    coursePendingDelete?.let { target ->
        RetroWindowDialog(
            windowTitle = "borrar.clase",
            heading = "¿Borrar \"${target.name}\"?",
            message = "Esta acción eliminará la materia de tu lista en la nube. Si solo terminaste el semestre, puedes archivarla en su lugar.",
            icon = Icons.Rounded.DeleteOutline,
            isDestructive = true,
            confirmLabel = "Borrar",
            dismissLabel = "Cancelar",
            onDismiss = { coursePendingDelete = null },
            onConfirm = {
                onDeleteCourse(target.id)
                coursePendingDelete = null
            }
        )
    }
}

@Composable
private fun CourseGridCard(
    course: Course,
    scheduleSummary: String,
    progressLabel: String,
    overdueCount: Int,
    resourcesCount: Int,
    flashcardsCount: Int,
    currentUserId: String,
    coverVersion: Int,
    onOpen: (CourseDetailTab) -> Unit,
    onEdit: () -> Unit,
    onToggleArchive: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(course.resolvedColor)
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = { onOpen(CourseDetailTab.TASKS) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.72f)),
        shadowElevation = if (extra.isDark) 0.dp else 2.dp,
        modifier = modifier.testTag("course_card_${course.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top banner image / pastel artwork with progress pill (left) and 3-dots menu (right)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(topStart = 17.dp, topEnd = 17.dp))
            ) {
                CourseBannerArtwork(
                    course = course,
                    currentUserId = currentUserId,
                    coverVersion = coverVersion,
                    modifier = Modifier.fillMaxSize(),
                    badgeSize = 42.dp
                )

                // Top-left progress pill (--% or 0%-100%)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (extra.isDark) Color(0xFF1D1D24).copy(alpha = 0.90f)
                    else Color.White.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, chip.dot.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 8.dp, top = 8.dp)
                        .testTag("course_progress_${course.id}")
                ) {
                    Text(
                        text = progressLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = chip.content,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }

                // Top-right 3-dots menu button (48.dp touch target)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 0.dp, end = 0.dp)
                ) {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.testTag("course_menu_${course.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(
                                    color = if (extra.isDark) Color(0xFF1D1D24).copy(alpha = 0.92f)
                                    else Color.White.copy(alpha = 0.95f),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = chip.dot.copy(alpha = 0.8f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Opciones de ${course.name}",
                                tint = chip.content,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Editar") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (course.archived) "Desarchivar" else "Archivar") },
                            leadingIcon = {
                                Icon(
                                    if (course.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleArchive()
                            }
                        )
                        HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.35f))
                        DropdownMenuItem(
                            text = { Text("Borrar", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }

            // Preview body: STRICTLY nombre, maestro/a y horario
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = course.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = chip.content,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = course.professor.ifBlank { "Sin profesor/a" },
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = scheduleSummary,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }
            }

            // Bottom quick-action icons row: overdue tasks, files/links, flashcards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickPreviewIconButton(
                    icon = Icons.Outlined.Campaign,
                    contentDescription = if (overdueCount > 0) {
                        "$overdueCount tareas retrasadas en ${course.name}"
                    } else {
                        "Tareas de ${course.name}"
                    },
                    tint = if (overdueCount > 0) MaterialTheme.colorScheme.error else chip.content.copy(alpha = 0.78f),
                    badgeCount = overdueCount,
                    badgeColor = MaterialTheme.colorScheme.error,
                    onClick = { onOpen(CourseDetailTab.TASKS) },
                    testTag = "course_overdue_btn_${course.id}"
                )
                QuickPreviewIconButton(
                    icon = Icons.Outlined.FolderOpen,
                    contentDescription = "Archivos y links de ${course.name}",
                    tint = chip.content.copy(alpha = 0.82f),
                    badgeCount = resourcesCount,
                    badgeColor = chip.dot,
                    onClick = { onOpen(CourseDetailTab.RESOURCES) },
                    testTag = "course_files_btn_${course.id}"
                )
                QuickPreviewIconButton(
                    icon = Icons.Outlined.Style,
                    contentDescription = "Flashcards de ${course.name}",
                    tint = chip.content.copy(alpha = 0.82f),
                    badgeCount = flashcardsCount,
                    badgeColor = MaterialTheme.colorScheme.primary,
                    onClick = { onOpen(CourseDetailTab.FLASHCARDS) },
                    testTag = "course_flashcards_btn_${course.id}"
                )
            }
        }
    }
}

@Composable
private fun QuickPreviewIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    badgeCount: Int,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 7.dp, y = (-6).dp)
                        .size(16.dp)
                        .background(badgeColor, CircleShape)
                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseEditorSheet(
    editing: Course?,
    existingCourses: List<Course> = emptyList(),
    existingSessions: List<ClassSession> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        courseId: String?,
        name: String,
        professor: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId,
        emoji: String,
        syncToSchedule: Boolean,
        scheduleDays: List<Int>,
        startMinute: Int,
        endMinute: Int
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var professor by remember { mutableStateOf(editing?.professor ?: "") }
    var room by remember { mutableStateOf(editing?.room ?: "") }
    var colorId by remember { mutableStateOf(editing?.resolvedColor ?: PastelColorId.LAVENDER) }
    var iconId by remember { mutableStateOf(editing?.resolvedIcon ?: CourseIconId.BOOK) }
    var emoji by remember { mutableStateOf(editing?.emoji ?: "") }
    var useEmoji by remember { mutableStateOf((editing?.emoji ?: "").isNotBlank()) }

    val selectedDays = remember(editing?.id) {
        mutableStateListOf<Int>(DateTimeUtils.todayDayOfWeek())
    }
    var startMinute by remember { mutableIntStateOf(480) } // 08:00
    var endMinute by remember { mutableIntStateOf(570) }   // 09:30
    var pickingStart by remember { mutableStateOf<Boolean?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var duplicateMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (editing == null) "Nueva materia" else "Editar materia",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            FormLabel("Nombre de la materia")
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                placeholder = { Text("Ej. Biología Celular") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_name_input")
            )

            FormLabel("Profesor/a (opcional)")
            OutlinedTextField(
                value = professor,
                onValueChange = { professor = it.take(60) },
                placeholder = { Text("Ej. Prof. Mendoza") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FormLabel("Salón o edificio (opcional)")
            OutlinedTextField(
                value = room,
                onValueChange = { room = it.take(40) },
                placeholder = { Text("Ej. Lab 3") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FormLabel("Días de clase (${selectedDays.size}/5 máx.)")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items((1..7).toList()) { day ->
                    val isSelected = selectedDays.contains(day)
                    SelectablePill(
                        label = DateTimeUtils.dayShortLabel(day),
                        selected = isSelected,
                        onClick = {
                            if (isSelected) {
                                if (selectedDays.size > 1) selectedDays.remove(day)
                            } else if (selectedDays.size < 5) {
                                selectedDays.add(day)
                                errorText = null
                            } else {
                                errorText = "Puedes elegir hasta 5 días máximo."
                            }
                        }
                    )
                }
            }

            FormLabel("Horario de la clase")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { pickingStart = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Inicio ${DateTimeUtils.formatMinutes(startMinute)}")
                }
                OutlinedButton(
                    onClick = { pickingStart = false },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Fin ${DateTimeUtils.formatMinutes(endMinute)}")
                }
            }

            FormLabel("Color pastel")
            PastelColorPickerRow(selected = colorId, onSelect = { colorId = it })

            FormLabel("Ícono o emoji de la materia")
            SubjectIconAndEmojiPicker(
                iconId = iconId,
                emoji = emoji,
                useEmoji = useEmoji,
                colorId = colorId,
                onSelectIcon = { iconId = it },
                onToggleUseEmoji = { useEmoji = it },
                onEmojiChange = { emoji = it }
            )

            if (errorText != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (editing != null && onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete(editing.id)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Button(
                    onClick = {
                        val trimmed = name.trim()
                        val normalized = trimmed.lowercase()
                        val exactCourseDup = editing == null && existingCourses.any {
                            it.name.trim().lowercase() == normalized
                        }
                        when {
                            trimmed.isEmpty() -> errorText = "Escribe el nombre de la materia."
                            endMinute <= startMinute -> errorText = "La hora de fin debe ser posterior al inicio."
                            exactCourseDup -> duplicateMessage =
                                "No se puede crear \"$trimmed\" porque ya existe una materia exactamente igual en tu lista de Clases."
                            else -> showSyncDialog = true
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_course_button")
                ) {
                    Text(if (editing == null) "Guardar materia" else "Actualizar")
                }
            }
        }
    }

    if (showSyncDialog) {
        val daysText = selectedDays.sorted().joinToString(", ") { DateTimeUtils.dayShortLabel(it) }
        val finalEmoji = if (useEmoji) emoji.trim() else ""
        RetroWindowDialog(
            windowTitle = "sincronizar.clase",
            heading = "¿Sincronizar con horario semanal?",
            message = "¿Quieres que \"${name.trim()}\" ($daysText · ${DateTimeUtils.formatMinutes(startMinute)}–${DateTimeUtils.formatMinutes(endMinute)}) también se muestre en tu horario semanal con el mismo color e ícono?",
            icon = Icons.Rounded.Sync,
            confirmLabel = "Sí, sincronizar",
            dismissLabel = "Solo clase",
            onDismiss = { showSyncDialog = false },
            onDismissAction = {
                onSave(
                    editing?.id,
                    name.trim(),
                    professor.trim(),
                    room.trim(),
                    colorId,
                    iconId,
                    finalEmoji,
                    false,
                    emptyList(),
                    startMinute,
                    endMinute
                )
                showSyncDialog = false
                onDismiss()
            },
            onConfirm = {
                val normalized = name.trim().lowercase()
                val duplicateDay = selectedDays.firstOrNull { day ->
                    existingSessions.any { s ->
                        s.courseName.trim().lowercase() == normalized &&
                            s.dayOfWeek == day &&
                            s.startMinute == startMinute &&
                            s.endMinute == endMinute
                    }
                }
                if (duplicateDay != null && editing == null) {
                    showSyncDialog = false
                    duplicateMessage =
                        "No se puede agendar \"${name.trim()}\" el ${DateTimeUtils.dayFullLabel(duplicateDay).lowercase()} de ${DateTimeUtils.formatMinutes(startMinute)} a ${DateTimeUtils.formatMinutes(endMinute)} porque ya hay otro bloque exactamente igual."
                } else {
                    onSave(
                        editing?.id,
                        name.trim(),
                        professor.trim(),
                        room.trim(),
                        colorId,
                        iconId,
                        finalEmoji,
                        true,
                        selectedDays.sorted(),
                        startMinute,
                        endMinute
                    )
                    showSyncDialog = false
                    onDismiss()
                }
            }
        )
    }

    duplicateMessage?.let { msg ->
        RetroWindowDialog(
            windowTitle = "aviso.duplicado",
            heading = "No se puede crear",
            message = msg,
            icon = Icons.Rounded.WarningAmber,
            isDestructive = true,
            confirmLabel = "Entendido",
            onDismiss = { duplicateMessage = null },
            onConfirm = { duplicateMessage = null }
        )
    }

    pickingStart?.let { isStart ->
        val initialMinutes = if (isStart) startMinute else endMinute
        val timeState = rememberTimePickerState(
            initialHour = initialMinutes / 60,
            initialMinute = initialMinutes % 60,
            is24Hour = true
        )
        Dialog(onDismissRequest = { pickingStart = null }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isStart) "Hora de inicio" else "Hora de fin",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { pickingStart = null }) { Text("Cancelar") }
                        TextButton(
                            onClick = {
                                val chosen = timeState.hour * 60 + timeState.minute
                                if (isStart) {
                                    startMinute = chosen
                                    if (endMinute <= startMinute) {
                                        endMinute = (startMinute + 60).coerceAtMost(1440)
                                    }
                                } else {
                                    endMinute = chosen
                                }
                                pickingStart = null
                            }
                        ) { Text("Aceptar") }
                    }
                }
            }
        }
    }
}
