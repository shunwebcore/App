package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.DateTimeUtils
import com.example.data.LocalPhotoStorage
import com.example.data.PastelColorId
import com.example.data.StudyTask
import com.example.ui.theme.LocalNubeColors
import java.util.Calendar

fun isTaskOverdueNow(task: StudyTask, nowMillis: Long = System.currentTimeMillis()): Boolean {
    if (task.done || task.dueDateMillis <= 0L) return false
    val cal = Calendar.getInstance().apply {
        timeInMillis = task.dueDateMillis
        if (task.dueTimeMinutes in 0..1439) {
            set(Calendar.HOUR_OF_DAY, task.dueTimeMinutes / 60)
            set(Calendar.MINUTE, task.dueTimeMinutes % 60)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        } else {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
    }
    return cal.timeInMillis < nowMillis
}

fun formatCourseScheduleSummary(sessions: List<ClassSession>): String {
    if (sessions.isEmpty()) return "Sin horario asignado"
    val grouped = sessions
        .sortedWith(compareBy({ it.startMinute }, { it.endMinute }, { it.dayOfWeek }))
        .groupBy { it.startMinute to it.endMinute }
    val parts = grouped.entries.take(2).map { (timeRange, group) ->
        val days = group.map { it.dayOfWeek }.distinct().sorted()
            .joinToString("/") { DateTimeUtils.dayShortLabel(it) }
        "$days ${DateTimeUtils.formatMinutes(timeRange.first)}–${DateTimeUtils.formatMinutes(timeRange.second)}"
    }
    val extraSuffix = if (grouped.size > 2) " +${grouped.size - 2}" else ""
    return parts.joinToString(" · ") + extraSuffix
}

fun courseTasksFor(course: Course, tasks: List<StudyTask>): List<StudyTask> =
    tasks.filter {
        it.courseId == course.id ||
            (it.courseId.isBlank() && it.courseName.equals(course.name, ignoreCase = true))
    }

fun courseSessionsFor(course: Course, sessions: List<ClassSession>): List<ClassSession> =
    sessions.filter {
        it.courseId == course.id ||
            (it.courseId == "general" && it.courseName.equals(course.name, ignoreCase = true))
    }

@Composable
fun CourseBannerArtwork(
    course: Course,
    currentUserId: String,
    coverVersion: Int,
    modifier: Modifier = Modifier,
    badgeSize: Dp = 44.dp
) {
    val context = LocalContext.current
    val extra = LocalNubeColors.current
    val chip = extra.chip(course.resolvedColor)
    val coverFile = LocalPhotoStorage.existingCourseCoverFile(context, currentUserId, course.id)
    val coverRequest = rememberLocalPhotoRequest(coverFile, coverVersion)

    val secondaryTint = when (course.resolvedColor) {
        PastelColorId.BLUE -> if (extra.isDark) Color(0xFF2F435E) else Color(0xFFDCEEFF)
        PastelColorId.PINK -> if (extra.isDark) Color(0xFF4B3042) else Color(0xFFFFDCE8)
        PastelColorId.LAVENDER -> if (extra.isDark) Color(0xFF3E3557) else Color(0xFFECE1FF)
        PastelColorId.MINT -> if (extra.isDark) Color(0xFF29463E) else Color(0xFFD7F5EA)
        PastelColorId.PEACH -> if (extra.isDark) Color(0xFF4F382C) else Color(0xFFFFE5D3)
        PastelColorId.LEMON -> if (extra.isDark) Color(0xFF4A4329) else Color(0xFFFFF4C8)
    }

    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    colors = listOf(chip.container, secondaryTint, chip.container.copy(alpha = 0.85f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (coverRequest != null) {
            AsyncImage(
                model = coverRequest,
                contentDescription = course.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft pastel veil for crisp pill contrast over custom photos
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.16f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.10f)
                            )
                        )
                    )
            )
        } else {
            val dotColor = if (extra.isDark) {
                Color.White.copy(alpha = 0.12f)
            } else {
                chip.content.copy(alpha = 0.14f)
            }
            val gridColor = if (extra.isDark) {
                Color.White.copy(alpha = 0.06f)
            } else {
                Color.White.copy(alpha = 0.55f)
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 18.dp.toPx()
                var x = step / 2f
                while (x < size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += step
                }
                var y = step / 2f
                while (y < size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += step
                }
                var dx = step
                while (dx < size.width) {
                    var dy = step
                    while (dy < size.height) {
                        drawCircle(
                            color = dotColor,
                            radius = 1.8.dp.toPx(),
                            center = Offset(dx, dy)
                        )
                        dy += step * 1.5f
                    }
                    dx += step * 1.5f
                }
            }
            Box(
                modifier = Modifier
                    .size(badgeSize)
                    .background(
                        color = if (extra.isDark) Color(0xFF202028).copy(alpha = 0.72f)
                        else Color.White.copy(alpha = 0.86f),
                        shape = CircleShape
                    )
                    .border(
                        width = 1.2.dp,
                        color = chip.dot.copy(alpha = 0.65f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (course.emoji.isNotBlank()) {
                    Text(
                        text = course.emoji,
                        fontSize = (badgeSize.value * 0.48f).sp
                    )
                } else {
                    Icon(
                        imageVector = courseIconVector(course.resolvedIcon),
                        contentDescription = course.name,
                        tint = chip.content,
                        modifier = Modifier.size(badgeSize * 0.50f)
                    )
                }
            }
        }
    }
}
