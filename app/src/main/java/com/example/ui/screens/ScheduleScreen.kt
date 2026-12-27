package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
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
import androidx.compose.material.icons.rounded.CalendarViewDay
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.CourseIconId
import com.example.data.DateTimeUtils
import com.example.data.PastelColorId
import com.example.ui.components.EmptyStateIllustrationCard
import com.example.ui.components.FormLabel
import com.example.ui.components.NubeCard
import com.example.ui.components.PastelColorPickerRow
import com.example.ui.components.PastelCourseBadge
import com.example.ui.components.PillTag
import com.example.ui.components.RetroWindowDialog
import com.example.ui.components.SelectablePill
import com.example.ui.components.SubjectIconAndEmojiPicker
import com.example.ui.components.courseIconVector
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily

@Composable
fun ScheduleScreen(
    courses: List<Course>,
    sessions: List<ClassSession>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onEditSession: (ClassSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onAddSessionClick: () -> Unit
) {
    var showWeekOverview by remember { mutableStateOf(false) }
    val daySessions = remember(sessions, selectedDay) {
        sessions.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startMinute }
    }
    val today = remember { DateTimeUtils.todayDayOfWeek() }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Horario",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${sessions.size} ${if (sessions.size == 1) "bloque semanal" else "bloques semanales"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = { showWeekOverview = !showWeekOverview },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("schedule_view_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (showWeekOverview) Icons.Rounded.CalendarViewDay
                                else Icons.Rounded.CalendarViewWeek,
                                contentDescription = "Cambiar vista",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (showWeekOverview) "Día" else "Semana",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            if (!showWeekOverview) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items((1..7).toList()) { day ->
                            val isSelected = selectedDay == day
                            val hasClasses = sessions.any { it.dayOfWeek == day }
                            val isToday = day == today
                            Surface(
                                onClick = { onSelectDay(day) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface,
                                border = if (!isSelected) BorderStroke(
                                    1.dp,
                                    if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                    else LocalNubeColors.current.cardBorder
                                ) else null,
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(68.dp)
                                    .testTag("day_chip_$day")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = DateTimeUtils.dayShortLabel(day),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    hasClasses && isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    hasClasses -> MaterialTheme.colorScheme.secondary
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = DateTimeUtils.dayFullLabel(selectedDay),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (daySessions.isEmpty()) {
                    item {
                        EmptyStateIllustrationCard(
                            drawableRes = R.drawable.img_empty_schedule,
                            contentDescription = stringResource(R.string.cd_empty_schedule),
                            title = "Sin clases el ${DateTimeUtils.dayFullLabel(selectedDay).lowercase()}",
                            subtitle = if (courses.isEmpty())
                                "Agrega un bloque de clase para armar tu semana pastel."
                            else "Toca el botón para añadir una de tus materias a este día.",
                            actionLabel = "Agregar bloque",
                            onAction = onAddSessionClick
                        )
                    }
                } else {
                    // Group overlapping time slots with DIFFERENT course names so they display side-by-side!
                    val groups = groupOverlappingSessions(daySessions)
                    items(groups, key = { grp -> grp.joinToString("_") { it.id } }) { grp ->
                        if (grp.size == 1) {
                            val session = grp.first()
                            val linkedCourse = courses.firstOrNull {
                                it.id == session.courseId || it.name.equals(session.courseName, ignoreCase = true)
                            }
                            ScheduleBlockCard(
                                session = session,
                                resolvedColor = linkedCourse?.resolvedColor ?: session.resolvedColor,
                                resolvedIcon = linkedCourse?.resolvedIcon ?: session.resolvedIcon,
                                resolvedEmoji = linkedCourse?.emoji?.ifBlank { session.emoji } ?: session.emoji,
                                isOverlapping = false,
                                onEdit = { onEditSession(session) },
                                onDelete = { onDeleteSession(session.id) }
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                grp.forEach { session ->
                                    val linkedCourse = courses.firstOrNull {
                                        it.id == session.courseId || it.name.equals(session.courseName, ignoreCase = true)
                                    }
                                    ScheduleBlockCard(
                                        session = session,
                                        resolvedColor = linkedCourse?.resolvedColor ?: session.resolvedColor,
                                        resolvedIcon = linkedCourse?.resolvedIcon ?: session.resolvedIcon,
                                        resolvedEmoji = linkedCourse?.emoji?.ifBlank { session.emoji } ?: session.emoji,
                                        isOverlapping = true,
                                        onEdit = { onEditSession(session) },
                                        onDelete = { onDeleteSession(session.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Weekly pastel overview columns
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        (1..5).plus(listOf(6, 7).filter { d -> sessions.any { it.dayOfWeek == d } })
                            .forEach { day ->
                                val itemsForDay = sessions.filter { it.dayOfWeek == day }
                                    .sortedBy { it.startMinute }
                                Column(
                                    modifier = Modifier.width(126.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            onSelectDay(day)
                                            showWeekOverview = false
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (day == today) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = DateTimeUtils.dayShortLabel(day),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (day == today) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (itemsForDay.isEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(
                                                1.dp,
                                                LocalNubeColors.current.cardBorder
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(76.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "Libre",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    } else {
                                        itemsForDay.forEach { s ->
                                            val linkedCourse = courses.firstOrNull {
                                                it.id == s.courseId || it.name.equals(s.courseName, ignoreCase = true)
                                            }
                                            val chip = LocalNubeColors.current.chip(linkedCourse?.resolvedColor ?: s.resolvedColor)
                                            val badgeEmoji = linkedCourse?.emoji?.ifBlank { s.emoji } ?: s.emoji
                                            val badgeIcon = linkedCourse?.resolvedIcon ?: s.resolvedIcon
                                            Surface(
                                                onClick = { onEditSession(s) },
                                                shape = RoundedCornerShape(18.dp),
                                                color = chip.container,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        if (badgeEmoji.isNotBlank()) {
                                                            Text(text = badgeEmoji.take(2))
                                                        } else {
                                                            Icon(
                                                                imageVector = courseIconVector(badgeIcon),
                                                                contentDescription = null,
                                                                tint = chip.content,
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = DateTimeUtils.formatMinutes(s.startMinute),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = chip.content.copy(alpha = 0.8f)
                                                        )
                                                    }
                                                    Text(
                                                        text = s.courseName,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = chip.content,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (s.room.isNotBlank()) {
                                                        Spacer(Modifier.height(2.dp))
                                                        Text(
                                                            text = s.room,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = chip.content.copy(alpha = 0.75f),
                                                            maxLines = 1,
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
            }
        }
    }
}

private fun groupOverlappingSessions(sessions: List<ClassSession>): List<List<ClassSession>> {
    if (sessions.isEmpty()) return emptyList()
    val sorted = sessions.sortedWith(compareBy<ClassSession> { it.startMinute }.thenBy { it.endMinute })
    val groups = mutableListOf<MutableList<ClassSession>>()
    var currentMaxEnd = -1
    for (s in sorted) {
        if (groups.isEmpty() || s.startMinute >= currentMaxEnd) {
            groups.add(mutableListOf(s))
            currentMaxEnd = s.endMinute
        } else {
            groups.last().add(s)
            currentMaxEnd = maxOf(currentMaxEnd, s.endMinute)
        }
    }
    return groups
}

@Composable
private fun ScheduleBlockCard(
    session: ClassSession,
    resolvedColor: PastelColorId,
    resolvedIcon: CourseIconId,
    resolvedEmoji: String,
    isOverlapping: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chip = LocalNubeColors.current.chip(resolvedColor)
    NubeCard(
        modifier = modifier,
        onClick = onEdit,
        containerColor = chip.container.copy(alpha = 0.56f),
        contentPadding = PaddingValues(if (isOverlapping) 11.dp else 14.dp)
    ) {
        if (isOverlapping) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PastelCourseBadge(
                        icon = courseIconVector(resolvedIcon),
                        colorId = resolvedColor,
                        emoji = resolvedEmoji,
                        size = 34.dp,
                        iconSize = 18.dp,
                        contentDescription = session.courseName
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_session_${session.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar clase",
                            tint = chip.content.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = session.courseName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = chip.content,
                    maxLines = 1,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = "${DateTimeUtils.formatMinutes(session.startMinute)}–${DateTimeUtils.formatMinutes(session.endMinute)}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceMonoFontFamily),
                    color = chip.content.copy(alpha = 0.85f)
                )
                if (session.room.isNotBlank()) {
                    Text(
                        text = session.room,
                        style = MaterialTheme.typography.labelSmall,
                        color = chip.content.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PastelCourseBadge(
                    icon = courseIconVector(resolvedIcon),
                    colorId = resolvedColor,
                    emoji = resolvedEmoji,
                    size = 42.dp,
                    iconSize = 20.dp,
                    contentDescription = session.courseName
                )
                Spacer(Modifier.width(10.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(54.dp)
                ) {
                    Text(
                        text = DateTimeUtils.formatMinutes(session.startMinute),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = chip.content
                    )
                    Box(
                        modifier = Modifier
                            .padding(vertical = 3.dp)
                            .width(2.dp)
                            .height(10.dp)
                            .background(chip.content.copy(alpha = 0.35f))
                    )
                    Text(
                        text = DateTimeUtils.formatMinutes(session.endMinute),
                        style = MaterialTheme.typography.labelMedium,
                        color = chip.content.copy(alpha = 0.8f)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.courseName,
                        style = MaterialTheme.typography.titleMedium,
                        color = chip.content,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (session.room.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = chip.content.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = session.room,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = chip.content.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        PillTag(
                            text = DateTimeUtils.formatDuration(session.durationMinutes),
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            contentColor = chip.content
                        )
                    }
                }
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("edit_session_${session.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar clase",
                        tint = chip.content,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_session_${session.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar clase",
                        tint = chip.content.copy(alpha = 0.8f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionEditorSheet(
    editing: ClassSession?,
    defaultDay: Int,
    courses: List<Course>,
    existingSessions: List<ClassSession> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        sessionId: String?,
        courseId: String,
        courseName: String,
        room: String,
        colorId: PastelColorId,
        iconId: CourseIconId,
        emoji: String,
        daysOfWeek: List<Int>,
        startMinute: Int,
        endMinute: Int,
        syncCreateCourse: Boolean
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var courseId by remember { mutableStateOf(editing?.courseId ?: "") }
    var courseName by remember { mutableStateOf(editing?.courseName ?: "") }
    var room by remember { mutableStateOf(editing?.room ?: "") }
    val linkedCourseInit = remember(editing?.id, courses) {
        courses.firstOrNull {
            editing != null && (it.id == editing.courseId || it.name.equals(editing.courseName, ignoreCase = true))
        }
    }
    var colorId by remember {
        mutableStateOf(linkedCourseInit?.resolvedColor ?: editing?.resolvedColor ?: PastelColorId.BLUE)
    }
    var iconId by remember {
        mutableStateOf(linkedCourseInit?.resolvedIcon ?: editing?.resolvedIcon ?: CourseIconId.BOOK)
    }
    var emoji by remember {
        mutableStateOf(linkedCourseInit?.emoji?.ifBlank { editing?.emoji ?: "" } ?: editing?.emoji ?: "")
    }
    var useEmoji by remember { mutableStateOf(emoji.isNotBlank()) }
    val selectedDays = remember(editing?.id, defaultDay) {
        mutableStateListOf<Int>().apply {
            add(editing?.dayOfWeek ?: defaultDay)
        }
    }
    var startMinute by remember { mutableIntStateOf(editing?.startMinute ?: 480) }
    var endMinute by remember { mutableIntStateOf(editing?.endMinute ?: 570) }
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
                text = if (editing == null) "Nueva clase en horario" else "Editar bloque",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (courses.isNotEmpty()) {
                FormLabel("Elige una materia")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(courses, key = { it.id }) { course ->
                        val chip = LocalNubeColors.current.chip(course.resolvedColor)
                        SelectablePill(
                            label = course.name,
                            selected = courseId == course.id,
                            onClick = {
                                courseId = course.id
                                courseName = course.name
                                if (room.isBlank()) room = course.room
                                colorId = course.resolvedColor
                                iconId = course.resolvedIcon
                                emoji = course.emoji
                                useEmoji = course.emoji.isNotBlank()
                            },
                            containerColor = chip.container,
                            contentColor = chip.content
                        )
                    }
                }
            }

            FormLabel("Nombre de la clase")
            OutlinedTextField(
                value = courseName,
                onValueChange = {
                    courseName = it.take(60)
                    if (courses.none { c -> c.name == it }) courseId = ""
                },
                placeholder = { Text("Ej. Cálculo I") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("session_name_input")
            )

            FormLabel("Aula o enlace")
            OutlinedTextField(
                value = room,
                onValueChange = { room = it.take(40) },
                placeholder = { Text("Ej. Salón B-204") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            FormLabel("Días de la semana (${selectedDays.size}/5 máx.)")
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

            FormLabel("Horario")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { pickingStart = true },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Inicio ${DateTimeUtils.formatMinutes(startMinute)}")
                }
                OutlinedButton(
                    onClick = { pickingStart = false },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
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
                        val trimmed = courseName.trim()
                        val normalized = trimmed.lowercase()
                        val duplicateDay = selectedDays.firstOrNull { day ->
                            existingSessions.any { s ->
                                s.id != editing?.id &&
                                    s.courseName.trim().lowercase() == normalized &&
                                    s.dayOfWeek == day &&
                                    s.startMinute == startMinute &&
                                    s.endMinute == endMinute
                            }
                        }
                        when {
                            trimmed.isEmpty() -> errorText = "Escribe el nombre de la clase."
                            selectedDays.isEmpty() -> errorText = "Elige al menos un día."
                            endMinute <= startMinute -> errorText = "La hora de fin debe ser posterior al inicio."
                            duplicateDay != null -> duplicateMessage =
                                "No se puede crear \"$trimmed\" el ${DateTimeUtils.dayFullLabel(duplicateDay).lowercase()} de ${DateTimeUtils.formatMinutes(startMinute)} a ${DateTimeUtils.formatMinutes(endMinute)} porque ya hay otro horario exactamente igual. (Sí puedes superponer materias con nombres distintos.)"
                            else -> showSyncDialog = true
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_session_button")
                ) {
                    Text(if (editing == null) "Guardar horario" else "Actualizar")
                }
            }
        }
    }

    if (showSyncDialog) {
        val finalEmoji = if (useEmoji) emoji.trim() else ""
        RetroWindowDialog(
            windowTitle = "sincronizar.horario",
            heading = "¿Sincronizar y crear clase?",
            message = "¿Quieres sincronizar este horario y crear o actualizar \"${courseName.trim()}\" en la pestaña Clases con el mismo color e ícono?",
            icon = Icons.Rounded.Sync,
            confirmLabel = "Sí, sincronizar",
            dismissLabel = "Solo horario",
            onDismiss = { showSyncDialog = false },
            onDismissAction = {
                onSave(
                    editing?.id,
                    courseId.ifBlank { "general" },
                    courseName.trim(),
                    room.trim(),
                    colorId,
                    iconId,
                    finalEmoji,
                    selectedDays.sorted(),
                    startMinute,
                    endMinute,
                    false
                )
                showSyncDialog = false
                onDismiss()
            },
            onConfirm = {
                onSave(
                    editing?.id,
                    courseId.ifBlank { "general" },
                    courseName.trim(),
                    room.trim(),
                    colorId,
                    iconId,
                    finalEmoji,
                    selectedDays.sorted(),
                    startMinute,
                    endMinute,
                    true
                )
                showSyncDialog = false
                onDismiss()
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
                        TextButton(onClick = { pickingStart = null }) {
                            Text("Cancelar")
                        }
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
                        ) {
                            Text("Aceptar")
                        }
                    }
                }
            }
        }
    }
}
