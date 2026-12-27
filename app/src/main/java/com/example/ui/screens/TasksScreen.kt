package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Course
import com.example.data.DateTimeUtils
import com.example.data.PastelColorId
import com.example.data.StudyTask
import com.example.data.SubtaskItem
import com.example.data.TaskIconId
import com.example.data.TaskKind
import com.example.data.TaskPriority
import com.example.ui.components.FormLabel
import com.example.ui.components.PastelColorPickerRow
import com.example.ui.components.RoundedStarCheckbox
import com.example.ui.components.SelectablePill
import com.example.ui.components.TaskGlyphBadge
import com.example.ui.components.TaskIconPickerRow
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import java.util.UUID

private val quickEmojis = listOf("📚", "✏️", "💻", "🧪", "🎨", "⭐", "🎀", "🧁", "☕", "📌", "🌸", "🧠")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskEditorSheet(
    editing: StudyTask?,
    courses: List<Course>,
    preselectedCourse: Course? = null,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit,
    onDelete: ((String) -> Unit)? = null
) {
    val extra = LocalNubeColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var courseId by remember { mutableStateOf(editing?.courseId ?: preselectedCourse?.id ?: "") }
    var courseName by remember { mutableStateOf(editing?.courseName ?: preselectedCourse?.name ?: "") }
    var colorId by remember {
        mutableStateOf(editing?.resolvedColor ?: preselectedCourse?.resolvedColor ?: PastelColorId.PINK)
    }
    var dueDateMillis by remember {
        mutableLongStateOf(
            if (editing != null && editing.dueDateMillis > 0L) editing.dueDateMillis
            else DateTimeUtils.todayMidnightMillis() + 86_400_000L
        )
    }
    var dueTimeMinutes by remember { mutableIntStateOf(editing?.dueTimeMinutes ?: -1) }
    var estimatedMinutes by remember { mutableIntStateOf(editing?.estimatedMinutes ?: 60) }
    var iconId by remember { mutableStateOf(editing?.resolvedIcon ?: TaskIconId.SPARKLE) }
    var emoji by remember { mutableStateOf(editing?.emoji ?: "") }
    var useEmoji by remember { mutableStateOf((editing?.emoji ?: "").isNotBlank()) }
    var priority by remember { mutableStateOf(editing?.resolvedPriority ?: TaskPriority.MEDIUM) }
    var taskKind by remember { mutableStateOf(editing?.resolvedKind ?: TaskKind.HOMEWORK) }

    val subtasks = remember(editing?.id) {
        mutableStateListOf<SubtaskItem>().apply {
            editing?.subtasks?.let { addAll(it) }
        }
    }
    var newSubtaskText by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TaskGlyphBadge(
                    emoji = if (useEmoji) emoji else "",
                    iconId = iconId,
                    colorId = colorId,
                    size = 44.dp
                )
                Column {
                    Text(
                        text = if (editing == null) "Nueva tarea" else "Editar tarea",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Con subtareas, hora, tiempo e ícono o emoji",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            FormLabel("Título")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                placeholder = { Text("Ej. Ensayo de literatura") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            FormLabel("Notas (opcional)")
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(400) },
                placeholder = { Text("Detalles, páginas o instrucciones") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // SUBTASKS WITH ROUNDED STAR CHECKBOX
            FormLabel("Subtareas (${subtasks.size}/30)")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                subtasks.forEachIndexed { idx, item ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extra.fieldTint.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, extra.windowBorder.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            RoundedStarCheckbox(
                                checked = item.done,
                                onToggle = {
                                    subtasks[idx] = item.copy(done = !item.done)
                                },
                                starSize = 20.dp
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant
                                else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { subtasks.removeAt(idx) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Quitar subtarea",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newSubtaskText,
                        onValueChange = { newSubtaskText = it.take(80) },
                        placeholder = { Text("Agregar subtarea...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("subtask_input")
                    )
                    Surface(
                        onClick = {
                            val clean = newSubtaskText.trim()
                            if (clean.isNotEmpty() && subtasks.size < 30) {
                                subtasks.add(
                                    SubtaskItem(
                                        id = UUID.randomUUID().toString().take(8),
                                        title = clean,
                                        done = false
                                    )
                                )
                                newSubtaskText = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, extra.windowBorder.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("add_subtask_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Añadir subtarea",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // LINK TO COURSE
            FormLabel("Materia relacionada")
            if (courses.isEmpty()) {
                Text(
                    text = "Crea materias en la pestaña Clases para vincular tareas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        SelectablePill(
                            label = "General",
                            selected = courseId.isBlank(),
                            onClick = {
                                courseId = ""
                                courseName = ""
                            }
                        )
                    }
                    items(courses, key = { it.id }) { course ->
                        val chip = extra.chip(course.resolvedColor)
                        SelectablePill(
                            label = course.name,
                            selected = courseId == course.id,
                            onClick = {
                                courseId = course.id
                                courseName = course.name
                                colorId = course.resolvedColor
                            },
                            containerColor = chip.container,
                            contentColor = chip.content
                        )
                    }
                }
            }

            // DUE DATE & DUE TIME
            FormLabel("Fecha y hora de entrega")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = DateTimeUtils.formatDueDate(dueDateMillis),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("task_due_time_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (dueTimeMinutes >= 0) DateTimeUtils.formatMinutes(dueTimeMinutes)
                        else "Sin hora",
                        maxLines = 1
                    )
                }
            }
            if (dueTimeMinutes >= 0) {
                TextButton(onClick = { dueTimeMinutes = -1 }) {
                    Text("Quitar hora de entrega", style = MaterialTheme.typography.labelSmall)
                }
            }

            // TIME SPAN / DURATION TO FINISH
            FormLabel("Tiempo disponible para hacerla")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val presets = listOf(0 to "Sin límite", 30 to "30m", 60 to "1h", 90 to "1h 30m", 120 to "2h", 180 to "3h", 240 to "4h")
                items(presets) { (mins, label) ->
                    SelectablePill(
                        label = label,
                        selected = estimatedMinutes == mins,
                        onClick = { estimatedMinutes = mins }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { estimatedMinutes = (estimatedMinutes - 15).coerceAtLeast(0) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Restar 15 minutos")
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extra.fieldTint.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, extra.windowBorder.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (estimatedMinutes <= 0) "Sin tiempo definido"
                            else "Lapso: ${DateTimeUtils.formatDuration(estimatedMinutes)}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = SpaceMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { estimatedMinutes = (estimatedMinutes + 15).coerceAtMost(1440) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Sumar 15 minutos")
                    }
                }
            }

            // ICON OR CUSTOM EMOJI
            FormLabel("Ícono o emoji de la tarea")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectablePill(
                    label = "Íconos",
                    selected = !useEmoji,
                    onClick = { useEmoji = false },
                    modifier = Modifier.weight(1f)
                )
                SelectablePill(
                    label = "Usar emoji",
                    selected = useEmoji,
                    onClick = {
                        useEmoji = true
                        if (emoji.isBlank()) emoji = "📚"
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            if (!useEmoji) {
                TaskIconPickerRow(
                    selected = iconId,
                    useEmoji = useEmoji,
                    colorId = colorId,
                    onSelect = {
                        iconId = it
                        useEmoji = false
                    }
                )
            } else {
                OutlinedTextField(
                    value = emoji,
                    onValueChange = { emoji = it.take(12) },
                    placeholder = { Text("Escribe cualquier emoji ✨") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_emoji_input")
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickEmojis) { em ->
                        Surface(
                            onClick = { emoji = em },
                            shape = RoundedCornerShape(12.dp),
                            color = if (emoji == em) extra.fieldTint else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(
                                if (emoji == em) 1.4.dp else 0.8.dp,
                                if (emoji == em) extra.windowBorder else extra.cardBorder.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = em, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }

            FormLabel("Tipo")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TaskKind.entries) { kind ->
                    SelectablePill(
                        label = kind.label,
                        selected = taskKind == kind,
                        onClick = { taskKind = kind }
                    )
                }
            }

            FormLabel("Prioridad")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TaskPriority.entries.forEach { p ->
                    SelectablePill(
                        label = p.label,
                        selected = priority == p,
                        onClick = { priority = p },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FormLabel("Color pastel")
            PastelColorPickerRow(selected = colorId, onSelect = { colorId = it })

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
                        if (title.trim().isEmpty()) {
                            errorText = "Escribe un título para la tarea."
                        } else {
                            // Include any pending typed subtask automatically
                            val finalSubtasks = subtasks.toMutableList()
                            val pendingSub = newSubtaskText.trim()
                            if (pendingSub.isNotEmpty() && finalSubtasks.size < 30) {
                                finalSubtasks.add(
                                    SubtaskItem(
                                        id = UUID.randomUUID().toString().take(8),
                                        title = pendingSub,
                                        done = false
                                    )
                                )
                            }
                            onSave(
                                editing?.id,
                                title.trim(),
                                notes.trim(),
                                courseId,
                                courseName,
                                colorId,
                                dueDateMillis,
                                dueTimeMinutes,
                                estimatedMinutes,
                                finalSubtasks,
                                iconId,
                                if (useEmoji) emoji.trim() else "",
                                priority,
                                taskKind,
                                editing?.done ?: false
                            )
                            onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_task_button")
                ) {
                    Text(if (editing == null) "Guardar tarea" else "Actualizar")
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateTimeUtils.localToUtcPickerMillis(dueDateMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utc ->
                            dueDateMillis = DateTimeUtils.utcPickerToLocalMidnight(utc)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val initialMin = if (dueTimeMinutes >= 0) dueTimeMinutes else 1080 // 18:00 default
        val timeState = rememberTimePickerState(
            initialHour = initialMin / 60,
            initialMinute = initialMin % 60,
            is24Hour = true
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, extra.windowBorder)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Hora de entrega", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(14.dp))
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
                        TextButton(
                            onClick = {
                                dueTimeMinutes = timeState.hour * 60 + timeState.minute
                                showTimePicker = false
                            }
                        ) { Text("Aceptar") }
                    }
                }
            }
        }
    }
}
