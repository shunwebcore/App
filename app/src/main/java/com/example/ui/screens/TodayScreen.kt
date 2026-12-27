package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.DateTimeUtils
import com.example.data.LocalPhotoStorage
import com.example.data.PastelColorId
import com.example.data.StudyTask
import com.example.data.TaskKind
import com.example.data.UserProfile
import com.example.ui.components.AnimatedTaskCheckbox
import com.example.ui.components.PastelStatsDashboard
import com.example.ui.components.PillTag
import com.example.ui.components.RoundedStarCheckbox
import com.example.ui.components.SparkleGlyphCanvas
import com.example.ui.components.StatsPeriod
import com.example.ui.components.TaskGlyphBadge
import com.example.ui.components.rememberLocalPhotoRequest
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.StatsPastelColors
import kotlinx.coroutines.launch

private enum class HomeFolderTab(val label: String) {
    TASKS("Tareas"),
    CLASSES("Clases"),
    WEEK("Tabla"),
    DASH("Resumen")
}

private enum class HomeTaskStatusFilter(val label: String) {
    ALL("Todas"),
    PENDING("Pendientes"),
    DONE("Hechas"),
    OVERDUE("Vencidas"),
    TODAY("Para hoy")
}

private enum class HomeTaskKindFilter(val label: String) {
    ALL("Todos"),
    HOMEWORK("Tarea"),
    EXAM("Examen"),
    ESSAY("Ensayo"),
    PROJECT("Proyecto"),
    READING("Lectura")
}

private enum class TaskSortMode(val label: String) {
    NEWEST("Recientes"),
    SOONEST("Próximas"),
    PRIORITY("Prioridad"),
    COURSE("Materia"),
    ALPHA("A–Z")
}

@Composable
fun TodayScreen(
    profile: UserProfile,
    avatarVersion: Int,
    courses: List<Course>,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    onPhotosChanged: (avatarChanged: Boolean, bannerChanged: Boolean) -> Unit,
    onEditProfileClick: () -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onToggleSubtask: (StudyTask, String) -> Unit,
    onEditTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onEditSession: (ClassSession) -> Unit,
    onOpenScheduleTab: () -> Unit,
    onOpenCoursesTab: () -> Unit,
    onOpenStatsTab: () -> Unit,
    onQuickAddTask: () -> Unit,
    onQuickAddSession: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val todayDay = remember { DateTimeUtils.todayDayOfWeek() }
    val nowMin = remember { DateTimeUtils.currentMinuteOfDay() }

    val avatarFile = remember(avatarVersion) { LocalPhotoStorage.existingAvatarFile(context) }
    val avatarRequest = rememberLocalPhotoRequest(avatarFile, avatarVersion)

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                if (LocalPhotoStorage.saveAvatar(context, uri)) {
                    onPhotosChanged(true, false)
                }
            }
        }
    }

    var activeFolderTab by remember { mutableStateOf(HomeFolderTab.TASKS) }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(HomeTaskStatusFilter.ALL) }
    var kindFilter by remember { mutableStateOf(HomeTaskKindFilter.ALL) }
    var sortMode by remember { mutableStateOf(TaskSortMode.NEWEST) }

    val doneCount = remember(tasks) { tasks.count { it.done } }
    val pendingCount = remember(tasks) { tasks.count { !it.done } }
    val todaySessions = remember(sessions, todayDay) {
        sessions.filter { it.dayOfWeek == todayDay }.sortedBy { it.startMinute }
    }
    val nextSession = remember(todaySessions, nowMin) {
        todaySessions.firstOrNull { it.endMinute > nowMin }
    }
    val filteredSortedTasks = remember(tasks, searchQuery, statusFilter, kindFilter, sortMode) {
        val q = searchQuery.trim().lowercase()
        val filtered = tasks.filter { task ->
            val matchesQuery = q.isEmpty() ||
                task.title.lowercase().contains(q) ||
                task.notes.lowercase().contains(q) ||
                task.courseName.lowercase().contains(q)
            val matchesStatus = when (statusFilter) {
                HomeTaskStatusFilter.ALL -> true
                HomeTaskStatusFilter.PENDING -> !task.done
                HomeTaskStatusFilter.DONE -> task.done
                HomeTaskStatusFilter.OVERDUE -> DateTimeUtils.isOverdue(task.dueDateMillis, task.done)
                HomeTaskStatusFilter.TODAY -> DateTimeUtils.isDueToday(task.dueDateMillis)
            }
            val matchesKind = when (kindFilter) {
                HomeTaskKindFilter.ALL -> true
                HomeTaskKindFilter.HOMEWORK -> task.resolvedKind == TaskKind.HOMEWORK
                HomeTaskKindFilter.EXAM -> task.resolvedKind == TaskKind.EXAM
                HomeTaskKindFilter.ESSAY -> task.resolvedKind == TaskKind.ESSAY
                HomeTaskKindFilter.PROJECT -> task.resolvedKind == TaskKind.PROJECT
                HomeTaskKindFilter.READING -> task.resolvedKind == TaskKind.READING
            }
            matchesQuery && matchesStatus && matchesKind
        }
        when (sortMode) {
            TaskSortMode.NEWEST -> filtered.sortedWith(
                compareBy<StudyTask> { it.done }
                    .thenByDescending { it.createdAt?.toDate()?.time ?: it.dueDateMillis }
            )
            TaskSortMode.SOONEST -> filtered.sortedWith(
                compareBy<StudyTask> { it.done }
                    .thenBy { if (it.dueDateMillis <= 0L) Long.MAX_VALUE else it.dueDateMillis }
            )
            TaskSortMode.PRIORITY -> filtered.sortedWith(
                compareBy<StudyTask> { it.done }
                    .thenBy { it.resolvedPriority.sortOrder }
                    .thenBy { if (it.dueDateMillis <= 0L) Long.MAX_VALUE else it.dueDateMillis }
            )
            TaskSortMode.COURSE -> filtered.sortedWith(
                compareBy<StudyTask> { it.done }
                    .thenBy { it.courseName.ifBlank { "zzz" }.lowercase() }
            )
            TaskSortMode.ALPHA -> filtered.sortedWith(
                compareBy<StudyTask> { it.done }
                    .thenBy { it.title.lowercase() }
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. RETRO-PASTEL PROFILE WINDOW CARD (title permanently "Perfil", no banner on Hoy!)
            item {
                RetroProfileWindowCard(
                    profile = profile,
                    avatarRequest = avatarRequest,
                    onPickAvatar = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onEditClick = onEditProfileClick
                )
            }

            // 2. DISTINCT STATS STRIP BELOW PROFILE CARD (yellow, white, brown with darker BLUE backing!)
            item {
                AcademicStatsStrip(
                    coursesCount = courses.size,
                    doneCount = doneCount,
                    pendingCount = pendingCount,
                    onCoursesClick = onOpenCoursesTab,
                    onTasksClick = {
                        activeFolderTab = HomeFolderTab.TASKS
                        statusFilter = HomeTaskStatusFilter.PENDING
                    },
                    onDoneClick = {
                        activeFolderTab = HomeFolderTab.TASKS
                        statusFilter = HomeTaskStatusFilter.DONE
                    }
                )
            }

            // 3. ATTACHED FOLDER-TAB WINDOW (Tareas / Clases / Tabla / Resumen)
            item {
                FolderWindowSection(
                    activeTab = activeFolderTab,
                    showExpandButton = activeFolderTab != HomeFolderTab.TASKS,
                    onSelectTab = { activeFolderTab = it },
                    onExpandClick = {
                        when (activeFolderTab) {
                            HomeFolderTab.TASKS -> Unit
                            HomeFolderTab.CLASSES, HomeFolderTab.WEEK -> onOpenScheduleTab()
                            HomeFolderTab.DASH -> onOpenStatsTab()
                        }
                    },
                    onAddClick = {
                        when (activeFolderTab) {
                            HomeFolderTab.CLASSES, HomeFolderTab.WEEK -> onQuickAddSession()
                            HomeFolderTab.TASKS, HomeFolderTab.DASH -> onQuickAddTask()
                        }
                    },
                    addContentDescription = when (activeFolderTab) {
                        HomeFolderTab.CLASSES, HomeFolderTab.WEEK -> "Agregar clase"
                        else -> "Nueva tarea"
                    }
                ) {
                    AnimatedContent(
                        targetState = activeFolderTab,
                        transitionSpec = {
                            (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                                expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)))
                                .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                        },
                        label = "folderTabAnimated"
                    ) { tab ->
                        when (tab) {
                            HomeFolderTab.TASKS -> FolderTasksContent(
                                tasks = filteredSortedTasks,
                                totalCount = tasks.size,
                                searchQuery = searchQuery,
                                onSearchChange = { searchQuery = it },
                                statusFilter = statusFilter,
                                onSelectStatusFilter = { statusFilter = it },
                                kindFilter = kindFilter,
                                onSelectKindFilter = { kindFilter = it },
                                sortMode = sortMode,
                                onSelectSort = { sortMode = it },
                                onToggleTask = onToggleTask,
                                onToggleSubtask = onToggleSubtask,
                                onEditTask = onEditTask,
                                onDeleteTask = onDeleteTask,
                                onQuickAddTask = onQuickAddTask
                            )

                            HomeFolderTab.CLASSES -> FolderClassesContent(
                                todayDay = todayDay,
                                courses = courses,
                                sessions = todaySessions,
                                onEditSession = onEditSession,
                                onQuickAddSession = onQuickAddSession
                            )

                            HomeFolderTab.WEEK -> FolderWeekTableContent(
                                todayDay = todayDay,
                                courses = courses,
                                sessions = sessions,
                                onEditSession = onEditSession,
                                onOpenFullSchedule = onOpenScheduleTab
                            )

                            HomeFolderTab.DASH -> FolderDashContent(
                                courses = courses,
                                sessions = sessions,
                                tasks = tasks,
                                nextSession = nextSession,
                                nowMin = nowMin,
                                onOpenSchedule = onOpenScheduleTab
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RetroProfileWindowCard(
    profile: UserProfile,
    avatarRequest: ImageRequest?,
    onPickAvatar: () -> Unit,
    onEditClick: () -> Unit
) {
    val extra = LocalNubeColors.current
    val windowShape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = windowShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.25.dp, extra.windowBorder),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Retro Title Bar with 3 tiny dots + centered clean title + edit icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extra.windowTitleBg)
                    .height(38.dp)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.align(Alignment.CenterStart),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(extra.secondaryAccent)
                    )
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(extra.tertiaryAccent)
                            .border(0.8.dp, extra.windowBorder.copy(alpha = 0.45f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(extra.accentStrong)
                    )
                }

                Text(
                    text = "Perfil",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SpaceMonoFontFamily,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .offset(x = 10.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onEditClick)
                        .testTag("home_edit_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar tarjeta de perfil",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = extra.windowBorder.copy(alpha = 0.85f))

            // 2-column Profile Content (no banner on Hoy!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Tappable portrait photo from gallery
                val avatarShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .width(108.dp)
                        .height(132.dp)
                        .clip(avatarShape)
                        .background(extra.fieldTint)
                        .border(1.15.dp, extra.windowBorder, avatarShape)
                        .clickable(onClick = onPickAvatar)
                        .testTag("home_avatar_photo"),
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarRequest != null) {
                        AsyncImage(
                            model = avatarRequest,
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Toca para elegir foto",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Subir foto",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    if (avatarRequest != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            border = BorderStroke(0.9.dp, extra.windowBorder.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Cambiar foto",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Right: Soft pastel-filled labeled fields (no banner)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RetroDisplayField(
                        label = "Nombre",
                        value = profile.displayName.ifBlank { "Tu nombre" },
                        onClick = onEditClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RetroDisplayField(
                            label = "Grado",
                            value = profile.semester.ifBlank { "Agregar" },
                            onClick = onEditClick,
                            modifier = Modifier.weight(1f)
                        )
                        RetroDisplayField(
                            label = "Cumple",
                            value = profile.birthday.ifBlank { "Agregar" },
                            onClick = onEditClick,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (profile.career.isNotBlank()) {
                        RetroDisplayField(
                            label = "Carrera",
                            value = profile.career,
                            onClick = onEditClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RetroDisplayField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalNubeColors.current
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(extra.fieldTint)
                .border(0.95.dp, extra.windowBorder.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 6.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AcademicStatsStrip(
    coursesCount: Int,
    doneCount: Int,
    pendingCount: Int,
    onCoursesClick: () -> Unit,
    onTasksClick: () -> Unit,
    onDoneClick: () -> Unit
) {
    val extra = LocalNubeColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = extra.statsBacking,
        border = BorderStroke(1.dp, extra.statsBackingBorder),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SoftStatPill(
                    icon = Icons.Rounded.AutoStories,
                    value = coursesCount.toString(),
                    label = "Materias",
                    container = extra.secondaryBoxBg,
                    content = extra.secondaryBoxInk,
                    borderColor = extra.secondaryBoxBorder,
                    onClick = onCoursesClick,
                    modifier = Modifier.weight(1f)
                )
                SoftStatPill(
                    icon = Icons.Rounded.CheckCircleOutline,
                    value = doneCount.toString(),
                    label = "Completas",
                    container = extra.whiteBoxBg,
                    content = extra.whiteBoxInk,
                    borderColor = extra.whiteBoxBorder,
                    onClick = onDoneClick,
                    modifier = Modifier.weight(1f)
                )
                SoftStatPill(
                    icon = Icons.Rounded.PendingActions,
                    value = pendingCount.toString(),
                    label = "Pendientes",
                    container = extra.tertiaryBoxBg,
                    content = extra.tertiaryBoxInk,
                    borderColor = extra.tertiaryBoxBorder,
                    onClick = onTasksClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SoftStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    container: Color,
    content: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(58.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(7.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = content,
                    maxLines = 1
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = content.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FolderWindowSection(
    activeTab: HomeFolderTab,
    showExpandButton: Boolean,
    onSelectTab: (HomeFolderTab) -> Unit,
    onExpandClick: () -> Unit,
    onAddClick: () -> Unit,
    addContentDescription: String,
    content: @Composable () -> Unit
) {
    val extra = LocalNubeColors.current
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = extra.windowBorder

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = surfaceColor,
        border = BorderStroke(1.25.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Folder Tabs Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(extra.windowTitleBg)
                    .padding(start = 10.dp, end = 6.dp, top = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HomeFolderTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val tabShape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .zIndex(if (selected) 2f else 0f)
                                .height(38.dp)
                                .clip(tabShape)
                                .background(if (selected) surfaceColor else Color.Transparent)
                                .then(
                                    if (selected) Modifier.border(
                                        BorderStroke(1.1.dp, borderColor),
                                        tabShape
                                    ) else Modifier
                                )
                                .clickable { onSelectTab(tab) }
                                .padding(horizontal = 11.dp)
                                .testTag("folder_tab_${tab.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (showExpandButton) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onExpandClick)
                            .testTag("folder_expand_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = "Abrir vista completa",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = borderColor.copy(alpha = 0.85f))

            // Folder Window Interior Body + bottom-right '+' square button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                content()
                Spacer(Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = onAddClick,
                        shape = RoundedCornerShape(10.dp),
                        color = extra.fieldTint,
                        border = BorderStroke(1.1.dp, borderColor),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("folder_add_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = addContentDescription,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderTasksContent(
    tasks: List<StudyTask>,
    totalCount: Int,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    statusFilter: HomeTaskStatusFilter,
    onSelectStatusFilter: (HomeTaskStatusFilter) -> Unit,
    kindFilter: HomeTaskKindFilter,
    onSelectKindFilter: (HomeTaskKindFilter) -> Unit,
    sortMode: TaskSortMode,
    onSelectSort: (TaskSortMode) -> Unit,
    onToggleTask: (StudyTask) -> Unit,
    onToggleSubtask: (StudyTask, String) -> Unit,
    onEditTask: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onQuickAddTask: () -> Unit
) {
    val extra = LocalNubeColors.current
    var showStatusMenu by remember { mutableStateOf(false) }
    var showKindMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.animateContentSize(
            animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tareas",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${tasks.size} de $totalCount",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SpaceMonoFontFamily
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar tarea o materia...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Buscar",
                    modifier = Modifier.size(19.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpiar búsqueda",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_tasks_search")
        )

        // 3 smooth dropdown menus: Estado, Tipo (Tarea/Examen/Ensayo/Proyecto/Lectura), and Orden
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Dropdown 1: Estado (secondary color)
            AnimatedFilterDropdown(
                label = statusFilter.label,
                caption = "Estado",
                expanded = showStatusMenu,
                onExpandedChange = { showStatusMenu = it },
                containerColor = extra.secondaryBoxBg,
                contentColor = extra.secondaryBoxInk,
                borderColor = extra.secondaryBoxBorder,
                options = HomeTaskStatusFilter.entries.map { it to it.label },
                selected = statusFilter,
                onSelect = onSelectStatusFilter,
                testTag = "tasks_status_dropdown",
                modifier = Modifier.weight(1f)
            )

            // Dropdown 2: Tipo (white second main color)
            AnimatedFilterDropdown(
                label = kindFilter.label,
                caption = "Tipo",
                expanded = showKindMenu,
                onExpandedChange = { showKindMenu = it },
                containerColor = extra.whiteBoxBg,
                contentColor = extra.whiteBoxInk,
                borderColor = extra.whiteBoxBorder,
                options = HomeTaskKindFilter.entries.map { it to it.label },
                selected = kindFilter,
                onSelect = onSelectKindFilter,
                testTag = "tasks_kind_dropdown",
                modifier = Modifier.weight(1f)
            )

            // Dropdown 3: Orden (tertiary color)
            AnimatedFilterDropdown(
                label = sortMode.label,
                caption = "Orden",
                expanded = showSortMenu,
                onExpandedChange = { showSortMenu = it },
                containerColor = extra.tertiaryBoxBg,
                contentColor = extra.tertiaryBoxInk,
                borderColor = extra.tertiaryBoxBorder,
                options = TaskSortMode.entries.map { it to it.label },
                selected = sortMode,
                onSelect = onSelectSort,
                testTag = "tasks_sort_dropdown",
                modifier = Modifier.weight(1f)
            )
        }

        if (tasks.isEmpty()) {
            Surface(
                onClick = onQuickAddTask,
                shape = RoundedCornerShape(14.dp),
                color = extra.fieldTint.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, extra.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SparkleGlyphCanvas(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = if (totalCount == 0) "Sin tareas registradas"
                        else "No hay tareas con este filtro",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (totalCount == 0) "Toca el botón + para registrar tu próxima entrega o examen."
                        else "Prueba cambiando el texto de búsqueda o los filtros.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            // Show ALL matching tasks (no cap!)
            tasks.forEach { task ->
                RetroTaskRowCard(
                    task = task,
                    onToggle = { onToggleTask(task) },
                    onToggleSubtask = { subId -> onToggleSubtask(task, subId) },
                    onClick = { onEditTask(task) },
                    onDelete = { onDeleteTask(task.id) }
                )
            }
        }
    }
}

@Composable
private fun RetroTaskRowCard(
    task: StudyTask,
    onToggle: () -> Unit,
    onToggleSubtask: (String) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(task.resolvedColor)
    val overdue = DateTimeUtils.isOverdue(task.dueDateMillis, task.done)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.1.dp, extra.windowBorder.copy(alpha = 0.85f)),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TaskGlyphBadge(
                    emoji = task.emoji,
                    iconId = task.resolvedIcon,
                    colorId = task.resolvedColor,
                    size = 40.dp
                )

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (task.done) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    if (task.notes.isNotBlank()) {
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val timeLabel = buildString {
                        append(DateTimeUtils.formatDueDate(task.dueDateMillis))
                        if (task.dueTimeMinutes >= 0) {
                            append(" · ")
                            append(DateTimeUtils.formatMinutes(task.dueTimeMinutes))
                        }
                        if (task.estimatedMinutes > 0) {
                            append(" · ⏱ ")
                            append(DateTimeUtils.formatDuration(task.estimatedMinutes))
                        }
                    }
                    Text(
                        text = timeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = if (overdue) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                }

                AnimatedTaskCheckbox(
                    checked = task.done,
                    colorId = task.resolvedColor,
                    onToggle = onToggle,
                    boxSize = 30.dp,
                    testTag = "today_task_check_${task.id}"
                )
            }

            // Subtasks with cute rounded star markers!
            if (task.subtasks.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(extra.fieldTint.copy(alpha = 0.35f))
                        .padding(vertical = 2.dp)
                ) {
                    task.subtasks.forEach { sub ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RoundedStarCheckbox(
                                checked = sub.done,
                                onToggle = { onToggleSubtask(sub.id) },
                                starSize = 17.dp,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    textDecoration = if (sub.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (sub.done) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp)
                                    .basicMarquee()
                            )
                        }
                    }
                }
            }

            // Bottom row: linked course name (with marquee!) + kind + delete icon
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (task.courseName.isNotBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = chip.container,
                        border = BorderStroke(0.8.dp, extra.windowBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Text(
                            text = task.courseName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = chip.content,
                            maxLines = 1,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                                .basicMarquee()
                        )
                    }
                }
                PillTag(
                    text = task.resolvedKind.label,
                    containerColor = extra.secondaryBoxBg,
                    contentColor = extra.secondaryBoxInk
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDelete)
                        .testTag("delete_task_${task.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar tarea",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> AnimatedFilterDropdown(
    label: String,
    caption: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "dropdownArrow"
    )
    Box(modifier = modifier) {
        Surface(
            onClick = { onExpandedChange(true) },
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontFamily = SpaceMonoFontFamily
                        ),
                        color = contentColor.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = "Abrir $caption",
                    tint = contentColor,
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(rotation)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = text,
                            fontWeight = if (value == selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (value == selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        onSelect(value)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun FolderClassesContent(
    todayDay: Int,
    courses: List<Course>,
    sessions: List<ClassSession>,
    onEditSession: (ClassSession) -> Unit,
    onQuickAddSession: () -> Unit
) {
    val extra = LocalNubeColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Clases · ${DateTimeUtils.dayFullLabel(todayDay)}",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (sessions.isEmpty()) {
            Surface(
                onClick = onQuickAddSession,
                shape = RoundedCornerShape(14.dp),
                color = extra.fieldTint.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, extra.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Hoy tienes el día libre",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Toca + para añadir una clase a tu horario de hoy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            sessions.forEach { s ->
                val linkedCourse = courses.firstOrNull {
                    it.id == s.courseId || it.name.equals(s.courseName, ignoreCase = true)
                }
                val resolvedColor = linkedCourse?.resolvedColor ?: s.resolvedColor
                val chip = extra.chip(resolvedColor)
                Surface(
                    onClick = { onEditSession(s) },
                    shape = RoundedCornerShape(14.dp),
                    color = chip.container.copy(alpha = 0.55f),
                    border = BorderStroke(1.1.dp, extra.windowBorder.copy(alpha = 0.8f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, extra.windowBorder.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DateTimeUtils.formatMinutes(s.startMinute),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SpaceMonoFontFamily,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = chip.content
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.courseName,
                                style = MaterialTheme.typography.titleSmall,
                                color = chip.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${DateTimeUtils.formatMinutes(s.startMinute)}–${DateTimeUtils.formatMinutes(s.endMinute)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceMonoFontFamily),
                                    color = chip.content.copy(alpha = 0.8f)
                                )
                                if (s.room.isNotBlank()) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = chip.content.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = s.room,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = chip.content.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        PillTag(
                            text = DateTimeUtils.formatDuration(s.durationMinutes),
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = chip.content
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderWeekTableContent(
    todayDay: Int,
    courses: List<Course>,
    sessions: List<ClassSession>,
    onEditSession: (ClassSession) -> Unit,
    onOpenFullSchedule: () -> Unit
) {
    val extra = LocalNubeColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tabla semanal",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Ver todo",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenFullSchedule)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { day ->
                val list = sessions.filter { it.dayOfWeek == day }.sortedBy { it.startMinute }
                Column(
                    modifier = Modifier.width(96.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (day == todayDay) MaterialTheme.colorScheme.primary
                        else extra.windowTitleBg,
                        border = BorderStroke(0.9.dp, extra.windowBorder.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = DateTimeUtils.dayShortLabel(day),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SpaceMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (day == todayDay) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    if (list.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.9.dp, extra.cardBorder.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        list.forEach { s ->
                            val linkedCourse = courses.firstOrNull {
                                it.id == s.courseId || it.name.equals(s.courseName, ignoreCase = true)
                            }
                            val chip = extra.chip(linkedCourse?.resolvedColor ?: s.resolvedColor)
                            Surface(
                                onClick = { onEditSession(s) },
                                shape = RoundedCornerShape(10.dp),
                                color = chip.container,
                                border = BorderStroke(0.9.dp, extra.windowBorder.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(7.dp)) {
                                    Text(
                                        text = DateTimeUtils.formatMinutes(s.startMinute),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = SpaceMonoFontFamily,
                                            fontSize = 9.sp
                                        ),
                                        color = chip.content.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = s.courseName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = chip.content,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderDashContent(
    courses: List<Course>,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    nextSession: ClassSession?,
    nowMin: Int,
    onOpenSchedule: () -> Unit
) {
    val extra = LocalNubeColors.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PastelStatsDashboard(
            courses = courses,
            sessions = sessions,
            tasks = tasks,
            showHeaderTitle = true,
            initialPeriod = StatsPeriod.DAILY
        )

        if (nextSession != null) {
            val chip = extra.chip(nextSession.resolvedColor)
            val isNow = nowMin in nextSession.startMinute until nextSession.endMinute
            Surface(
                onClick = onOpenSchedule,
                shape = RoundedCornerShape(14.dp),
                color = chip.container,
                border = BorderStroke(1.dp, extra.windowBorder.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isNow) "EN CURSO" else "PRÓXIMA CLASE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = chip.content.copy(alpha = 0.8f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = nextSession.courseName,
                        style = MaterialTheme.typography.titleLarge,
                        color = chip.content
                    )
                    Text(
                        text = "${DateTimeUtils.formatMinutes(nextSession.startMinute)}–${DateTimeUtils.formatMinutes(nextSession.endMinute)}" +
                            if (nextSession.room.isNotBlank()) " · ${nextSession.room}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = chip.content.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
