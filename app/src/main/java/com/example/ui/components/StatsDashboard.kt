package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.DateTimeUtils
import com.example.data.PastelThemeId
import com.example.data.StudyTask
import com.example.data.TaskKind
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.StatsPastelColors
import java.util.Calendar

enum class StatsPeriod(val label: String) {
    DAILY("Diario"),
    MONTHLY("Mensual"),
    ANNUAL("Anual")
}

@Immutable
private data class ResolvedStatsPalette(
    val yellowFill: Color,
    val yellowStrong: Color,
    val yellowContainer: Color,
    val yellowInk: Color,
    val blueFill: Color,
    val blueStrong: Color,
    val blueContainer: Color,
    val blueInk: Color,
    val brownFill: Color,
    val brownStrong: Color,
    val brownContainer: Color,
    val brownInk: Color,
    val detailSurface: Color,
    val detailBorder: Color,
    val whiteTrack: Color,
    val gridLine: Color
)

@Composable
private fun rememberStatsPalette(): ResolvedStatsPalette {
    val extra = LocalNubeColors.current
    return remember(extra) {
        val isMonoLight = extra.themeId == PastelThemeId.MONO && !extra.isDark
        ResolvedStatsPalette(
            yellowFill = extra.secondaryBoxBg,
            yellowStrong = extra.secondaryBoxBorder,
            yellowContainer = extra.secondaryBoxBg,
            yellowInk = extra.secondaryBoxInk,
            blueFill = extra.accentFill,
            blueStrong = extra.accentStrong,
            blueContainer = extra.accentContainer,
            blueInk = extra.accentInk,
            brownFill = extra.tertiaryBoxBg,
            brownStrong = extra.tertiaryBoxBorder,
            brownContainer = extra.tertiaryBoxBg,
            brownInk = extra.tertiaryBoxInk,
            detailSurface = extra.whiteBoxBg,
            detailBorder = extra.whiteBoxBorder,
            whiteTrack = when {
                extra.isDark -> extra.panelTrack
                isMonoLight -> Color(0xFFEDEDED)
                else -> Color.White.copy(alpha = 0.94f)
            },
            gridLine = if (isMonoLight) Color(0xFFD6D6D6) else extra.whiteBoxBg.copy(alpha = 0.85f)
        )
    }
}

private data class DayBucket(
    val label: String,
    val dayOfMonth: Int,
    val isToday: Boolean,
    val done: Int,
    val pending: Int
)

private data class PeriodBucket(
    val label: String,
    val done: Int,
    val pending: Int,
    val isCurrent: Boolean = false
)

private data class DonutSlice(
    val label: String,
    val count: Int,
    val color: Color,
    val inkColor: Color
)

fun effectiveTaskMillis(task: StudyTask): Long {
    if (task.dueDateMillis > 0L) return task.dueDateMillis
    task.updatedAt?.toDate()?.time?.let { return it }
    task.createdAt?.toDate()?.time?.let { return it }
    return DateTimeUtils.todayMidnightMillis()
}

fun effectiveTaskYear(task: StudyTask): Int =
    Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(task) }
        .get(Calendar.YEAR)

private fun sameLocalDay(a: Calendar, b: Calendar): Boolean =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

private val monthShortLabels = listOf(
    "Ene", "Feb", "Mar", "Abr", "May", "Jun",
    "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
)

private val monthFullLabels = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
)

@Composable
fun PastelStatsDashboard(
    courses: List<Course>,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    modifier: Modifier = Modifier,
    showHeaderTitle: Boolean = true,
    initialPeriod: StatsPeriod = StatsPeriod.DAILY
) {
    val palette = rememberStatsPalette()
    var selectedPeriod by remember { mutableStateOf(initialPeriod) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showHeaderTitle) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estadísticas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.blueInk
                )
                val year = remember { Calendar.getInstance().get(Calendar.YEAR) }
                Surface(
                    shape = CircleShape,
                    color = palette.blueContainer,
                    border = BorderStroke(1.dp, palette.blueStrong.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = year.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.blueInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Primary pastel blue period switcher with white, yellow, and brown details
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.blueContainer.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, palette.blueStrong.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StatsPeriod.entries.forEach { period ->
                    val selected = selectedPeriod == period
                    val activeBg = when (period) {
                        StatsPeriod.DAILY -> palette.blueFill
                        StatsPeriod.MONTHLY -> palette.yellowFill
                        StatsPeriod.ANNUAL -> palette.brownFill
                    }
                    val activeInk = when (period) {
                        StatsPeriod.DAILY -> palette.blueInk
                        StatsPeriod.MONTHLY -> palette.yellowInk
                        StatsPeriod.ANNUAL -> palette.brownInk
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) activeBg else Color.Transparent)
                            .then(
                                if (selected) Modifier.border(
                                    1.dp,
                                    palette.blueStrong.copy(alpha = 0.6f),
                                    RoundedCornerShape(10.dp)
                                ) else Modifier
                            )
                            .clickable { selectedPeriod = period }
                            .testTag("stats_period_${period.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) activeInk else palette.blueInk.copy(alpha = 0.72f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (tasks.isEmpty() && sessions.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.blueContainer,
                border = BorderStroke(1.dp, palette.blueStrong.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SparkleGlyphCanvas(
                        color = palette.yellowStrong,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Agrega tus clases o tareas para ver tus gráficos llenarse.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.blueInk
                    )
                }
            }
        }

        AnimatedContent(
            targetState = selectedPeriod,
            transitionSpec = {
                val direction = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                (slideInHorizontally(
                    initialOffsetX = { width -> (width * 0.16f * direction).toInt() },
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)))
                    .togetherWith(
                        slideOutHorizontally(
                            targetOffsetX = { width -> (-width * 0.12f * direction).toInt() },
                            animationSpec = spring(
                                dampingRatio = 0.9f,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                    )
                    .using(SizeTransform(clip = false))
            },
            label = "statsPeriodSlide"
        ) { period ->
            when (period) {
                StatsPeriod.DAILY -> DailyStatsSection(
                    sessions = sessions,
                    tasks = tasks,
                    palette = palette
                )

                StatsPeriod.MONTHLY -> MonthlyStatsSection(
                    sessions = sessions,
                    tasks = tasks,
                    palette = palette
                )

                StatsPeriod.ANNUAL -> AnnualStatsSection(
                    courses = courses,
                    tasks = tasks,
                    palette = palette
                )
            }
        }
    }
}

@Composable
private fun DailyStatsSection(
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    palette: ResolvedStatsPalette
) {
    val todayDay = remember { DateTimeUtils.todayDayOfWeek() }
    val todaySessions = remember(sessions, todayDay) {
        sessions.filter { it.dayOfWeek == todayDay }.sortedBy { it.startMinute }
    }
    val todayClassMinutes = remember(todaySessions) {
        todaySessions.sumOf { it.durationMinutes }
    }

    val last7Buckets = remember(tasks) {
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        (6 downTo 0).map { offset ->
            val dayCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -offset)
            }
            val dayTasks = tasks.filter { task ->
                val cal = Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(task) }
                sameLocalDay(cal, dayCal)
            }
            val dow = when (dayCal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                else -> 7
            }
            DayBucket(
                label = DateTimeUtils.dayShortLabel(dow).take(2),
                dayOfMonth = dayCal.get(Calendar.DAY_OF_MONTH),
                isToday = offset == 0,
                done = dayTasks.count { it.done },
                pending = dayTasks.count { !it.done }
            )
        }
    }

    val todayDone = last7Buckets.lastOrNull()?.done ?: 0
    val todayPending = last7Buckets.lastOrNull()?.pending ?: 0
    val totalDoneAll = remember(tasks) { tasks.count { it.done } }
    val totalPendingAll = remember(tasks) { tasks.count { !it.done } }

    val ringDone = if (todayDone + todayPending > 0) todayDone else totalDoneAll
    val ringPending = if (todayDone + todayPending > 0) todayPending else totalPendingAll
    val ringTitle = if (todayDone + todayPending > 0) "Progreso de hoy" else "Progreso general"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // KPI Trio (secondary + white + tertiary accents from active theme palette)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatsKpiCard(
                value = todayDone.toString(),
                label = "Hechas hoy",
                container = palette.yellowContainer,
                ink = palette.yellowInk,
                border = palette.yellowStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = todayPending.toString(),
                label = "Pendientes",
                container = palette.detailSurface,
                ink = palette.blueInk,
                border = palette.detailBorder,
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = if (todayClassMinutes > 0) DateTimeUtils.formatDuration(todayClassMinutes) else "0 min",
                label = "${todaySessions.size} clase${if (todaySessions.size == 1) "" else "s"}",
                container = palette.brownContainer,
                ink = palette.brownInk,
                border = palette.brownStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
        }

        // 7-day rounded stacked bar chart inside pastel blue box
        StatsWindowCard(
            title = "Actividad de los últimos 7 días",
            badge = "Diario",
            palette = palette
        ) {
            StackedBarChartCanvas(
                buckets = last7Buckets.map {
                    PeriodBucket(
                        label = "${it.label}\n${it.dayOfMonth}",
                        done = it.done,
                        pending = it.pending,
                        isCurrent = it.isToday
                    )
                },
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            )
            Spacer(Modifier.height(8.dp))
            LegendRow(
                items = listOf(
                    "Completadas" to palette.yellowStrong,
                    "Pendientes" to palette.brownStrong,
                    "Hoy" to palette.blueStrong
                ),
                ink = palette.blueInk
            )
        }

        // Donut ring chart for today inside pastel blue box
        StatsWindowCard(
            title = ringTitle,
            badge = "${ringDone + ringPending} tareas",
            palette = palette
        ) {
            val slices = listOf(
                DonutSlice("Completadas", ringDone, palette.yellowStrong, palette.yellowInk),
                DonutSlice("Pendientes", ringPending, palette.brownStrong, palette.brownInk)
            )
            val pct = if (ringDone + ringPending == 0) 0
            else ((ringDone.toFloat() / (ringDone + ringPending)) * 100).toInt()
            DonutSummaryRow(
                slices = slices,
                centerValue = "$pct%",
                centerLabel = "listo",
                trackColor = palette.whiteTrack,
                borderColor = palette.blueStrong.copy(alpha = 0.55f),
                ink = palette.blueInk
            )
        }

        // Today's classes proportional bars
        if (todaySessions.isNotEmpty()) {
            val maxDur = (todaySessions.maxOfOrNull { it.durationMinutes } ?: 60).coerceAtLeast(1)
            StatsWindowCard(
                title = "Tiempo por clase hoy",
                badge = DateTimeUtils.dayShortLabel(todayDay),
                palette = palette
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todaySessions.forEachIndexed { idx, s ->
                        val barColor = when (idx % 3) {
                            0 -> palette.yellowStrong
                            1 -> palette.brownStrong
                            else -> palette.detailSurface
                        }
                        val inkColor = when (idx % 3) {
                            0 -> palette.yellowInk
                            1 -> palette.brownInk
                            else -> palette.blueInk
                        }
                        HorizontalPastelBar(
                            label = s.courseName,
                            valueLabel = DateTimeUtils.formatDuration(s.durationMinutes),
                            fraction = s.durationMinutes.toFloat() / maxDur.toFloat(),
                            fillColor = barColor,
                            trackColor = palette.whiteTrack,
                            borderColor = palette.blueStrong.copy(alpha = 0.4f),
                            inkColor = inkColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyStatsSection(
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    palette: ResolvedStatsPalette
) {
    val nowCal = remember { Calendar.getInstance() }
    val year = nowCal.get(Calendar.YEAR)
    val month = nowCal.get(Calendar.MONTH)
    val todayDom = nowCal.get(Calendar.DAY_OF_MONTH)
    val daysInMonth = remember(year, month) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val firstDayOffset = remember(year, month) {
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        when (c.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    val monthTasks = remember(tasks, year, month) {
        tasks.filter { task ->
            val c = Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(task) }
            c.get(Calendar.YEAR) == year && c.get(Calendar.MONTH) == month
        }
    }
    val monthDone = remember(monthTasks) { monthTasks.count { it.done } }
    val monthPct = if (monthTasks.isEmpty()) 0
    else ((monthDone.toFloat() / monthTasks.size) * 100).toInt()

    val weeklyBuckets = remember(monthTasks, daysInMonth) {
        val totalWeeks = ((daysInMonth + 6) / 7).coerceIn(4, 5)
        (0 until totalWeeks).map { wIdx ->
            val startDay = wIdx * 7 + 1
            val endDay = minOf(startDay + 6, daysInMonth)
            val weekTasks = monthTasks.filter { t ->
                val d = Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(t) }
                    .get(Calendar.DAY_OF_MONTH)
                d in startDay..endDay
            }
            PeriodBucket(
                label = "S${wIdx + 1}",
                done = weekTasks.count { it.done },
                pending = weekTasks.count { !it.done },
                isCurrent = todayDom in startDay..endDay
            )
        }
    }

    val dayCounts = remember(monthTasks, sessions, year, month, daysInMonth) {
        (1..daysInMonth).associateWith { dom ->
            val taskCount = monthTasks.count { t ->
                Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(t) }
                    .get(Calendar.DAY_OF_MONTH) == dom
            }
            val dow = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, dom)
            }.let {
                when (it.get(Calendar.DAY_OF_WEEK)) {
                    Calendar.MONDAY -> 1
                    Calendar.TUESDAY -> 2
                    Calendar.WEDNESDAY -> 3
                    Calendar.THURSDAY -> 4
                    Calendar.FRIDAY -> 5
                    Calendar.SATURDAY -> 6
                    else -> 7
                }
            }
            val hasClass = sessions.any { it.dayOfWeek == dow }
            taskCount + if (hasClass) 1 else 0
        }
    }

    val kindSlices = remember(monthTasks, tasks, palette) {
        val source = monthTasks.ifEmpty { tasks }
        listOf(
            DonutSlice("Tarea", source.count { it.resolvedKind == TaskKind.HOMEWORK }, palette.blueStrong, palette.blueInk),
            DonutSlice("Examen", source.count { it.resolvedKind == TaskKind.EXAM }, palette.yellowStrong, palette.yellowInk),
            DonutSlice("Ensayo", source.count { it.resolvedKind == TaskKind.ESSAY }, palette.detailSurface, palette.blueInk),
            DonutSlice("Proyecto", source.count { it.resolvedKind == TaskKind.PROJECT }, palette.brownStrong, palette.brownInk),
            DonutSlice("Lectura", source.count { it.resolvedKind == TaskKind.READING }, lerp(palette.brownStrong, palette.blueStrong, 0.35f), palette.brownInk)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatsKpiCard(
                value = monthTasks.size.toString(),
                label = "En el mes",
                container = palette.yellowContainer,
                ink = palette.yellowInk,
                border = palette.yellowStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = monthDone.toString(),
                label = "Completadas",
                container = palette.detailSurface,
                ink = palette.blueInk,
                border = palette.detailBorder,
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = "$monthPct%",
                label = "Avance",
                container = palette.brownContainer,
                ink = palette.brownInk,
                border = palette.brownStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
        }

        StatsWindowCard(
            title = "Ritmo semanal · ${monthFullLabels[month]}",
            badge = "Mensual",
            palette = palette
        ) {
            SmoothAreaLineChart(
                buckets = weeklyBuckets,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
            )
            Spacer(Modifier.height(8.dp))
            LegendRow(
                items = listOf(
                    "Total tareas" to palette.brownStrong,
                    "Completadas" to palette.yellowStrong
                ),
                ink = palette.blueInk
            )
        }

        StatsWindowCard(
            title = "Calendario de constancia",
            badge = monthShortLabels[month],
            palette = palette
        ) {
            val dayHeaders = listOf("L", "M", "X", "J", "V", "S", "D")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                dayHeaders.forEach { h ->
                    Text(
                        text = h,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.blueInk.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))

            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(rows) { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        repeat(7) { col ->
                            val idx = row * 7 + col
                            val dom = idx - firstDayOffset + 1
                            if (dom in 1..daysInMonth) {
                                val count = dayCounts[dom] ?: 0
                                val isToday = dom == todayDom
                                val fill = when {
                                    count == 0 -> palette.whiteTrack
                                    count == 1 -> palette.yellowFill
                                    count == 2 -> palette.brownFill
                                    else -> palette.brownStrong
                                }
                                val txtInk = when {
                                    count == 0 -> palette.blueInk.copy(alpha = 0.55f)
                                    count == 1 -> palette.yellowInk
                                    count == 2 -> palette.brownInk
                                    fill.luminance() > 0.58f -> palette.brownInk
                                    else -> Color.White
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(fill)
                                        .then(
                                            if (isToday) Modifier.border(
                                                1.7.dp,
                                                palette.blueStrong,
                                                RoundedCornerShape(7.dp)
                                            ) else Modifier.border(
                                                0.6.dp,
                                                palette.blueStrong.copy(alpha = 0.25f),
                                                RoundedCornerShape(7.dp)
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dom.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = SpaceMonoFontFamily,
                                            fontSize = 9.5.sp,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = txtInk
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LegendRow(
                items = listOf(
                    "Libre" to palette.whiteTrack,
                    "Suave" to palette.yellowFill,
                    "Media" to palette.brownFill,
                    "Intensa" to palette.brownStrong
                ),
                ink = palette.blueInk
            )
        }

        StatsWindowCard(
            title = "Distribución por tipo",
            badge = "${monthTasks.ifEmpty { tasks }.size}",
            palette = palette
        ) {
            DonutSummaryRow(
                slices = kindSlices,
                centerValue = kindSlices.sumOf { it.count }.toString(),
                centerLabel = "total",
                trackColor = palette.whiteTrack,
                borderColor = palette.blueStrong.copy(alpha = 0.55f),
                ink = palette.blueInk
            )
        }
    }
}

@Composable
private fun AnnualStatsSection(
    courses: List<Course>,
    tasks: List<StudyTask>,
    palette: ResolvedStatsPalette
) {
    val nowCal = remember { Calendar.getInstance() }
    val year = nowCal.get(Calendar.YEAR)
    val currentMonth = nowCal.get(Calendar.MONTH)

    val yearTasks = remember(tasks, year) {
        tasks.filter { effectiveTaskYear(it) == year }
    }
    val yearDone = remember(yearTasks) { yearTasks.count { it.done } }

    val monthlyBuckets = remember(yearTasks, currentMonth) {
        (0..11).map { m ->
            val mTasks = yearTasks.filter { t ->
                Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(t) }
                    .get(Calendar.MONTH) == m
            }
            PeriodBucket(
                label = monthShortLabels[m].take(1),
                done = mTasks.count { it.done },
                pending = mTasks.count { !it.done },
                isCurrent = m == currentMonth
            )
        }
    }

    val peakMonthLabel = remember(yearTasks) {
        val counts = (0..11).map { m ->
            m to yearTasks.count { t ->
                Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(t) }
                    .get(Calendar.MONTH) == m
            }
        }
        val best = counts.maxByOrNull { it.second }
        if (best == null || best.second == 0) "—" else monthShortLabels[best.first]
    }

    val quarters = remember(yearTasks) {
        (0..3).map { q ->
            val range = (q * 3)..(q * 3 + 2)
            val qt = yearTasks.filter { t ->
                Calendar.getInstance().apply { timeInMillis = effectiveTaskMillis(t) }
                    .get(Calendar.MONTH) in range
            }
            Triple("T${q + 1}", qt.count { it.done }, qt.size)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatsKpiCard(
                value = yearTasks.size.toString(),
                label = "Total $year",
                container = palette.yellowContainer,
                ink = palette.yellowInk,
                border = palette.yellowStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = yearDone.toString(),
                label = "Completadas",
                container = palette.detailSurface,
                ink = palette.blueInk,
                border = palette.detailBorder,
                modifier = Modifier.weight(1f)
            )
            StatsKpiCard(
                value = peakMonthLabel,
                label = "Mes pico",
                container = palette.brownContainer,
                ink = palette.brownInk,
                border = palette.brownStrong.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
        }

        StatsWindowCard(
            title = "Resumen anual · Ene–Dic",
            badge = "Anual",
            palette = palette
        ) {
            StackedBarChartCanvas(
                buckets = monthlyBuckets,
                palette = palette,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(156.dp),
                compactLabels = true
            )
            Spacer(Modifier.height(8.dp))
            LegendRow(
                items = listOf(
                    "Completadas" to palette.yellowStrong,
                    "Pendientes" to palette.brownStrong,
                    "Mes actual" to palette.blueStrong
                ),
                ink = palette.blueInk
            )
        }

        StatsWindowCard(
            title = "Avance por trimestre",
            badge = "$year",
            palette = palette
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quarters.chunked(2).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, (label, done, total) ->
                            val idx = rowIdx * 2 + colIdx
                            val fill = when (idx) {
                                0 -> palette.detailSurface
                                1 -> palette.yellowContainer
                                2 -> palette.brownContainer
                                else -> palette.detailSurface
                            }
                            val accent = when (idx) {
                                0 -> palette.blueStrong
                                1 -> palette.yellowStrong
                                2 -> palette.brownStrong
                                else -> palette.yellowStrong
                            }
                            val ink = when (idx) {
                                0 -> palette.blueInk
                                1 -> palette.yellowInk
                                2 -> palette.brownInk
                                else -> palette.brownInk
                            }
                            val fraction = if (total == 0) 0f else done.toFloat() / total.toFloat()
                            val animFraction by animateFloatAsState(
                                targetValue = fraction.coerceIn(0f, 1f),
                                animationSpec = spring(
                                    dampingRatio = 0.78f,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "quarterProgress_$idx"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = fill,
                                border = BorderStroke(0.9.dp, accent.copy(alpha = 0.68f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = SpaceMonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ink
                                        )
                                        Text(
                                            text = "${(fraction * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = SpaceMonoFontFamily
                                            ),
                                            color = ink.copy(alpha = 0.85f)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(CircleShape)
                                            .background(palette.blueContainer.copy(alpha = 0.7f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animFraction)
                                                .height(8.dp)
                                                .clip(CircleShape)
                                                .background(accent)
                                        )
                                    }
                                    Text(
                                        text = "$done de $total tareas",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ink.copy(alpha = 0.78f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (courses.isNotEmpty()) {
            StatsWindowCard(
                title = "Progreso por materia",
                badge = "${courses.size}",
                palette = palette
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    courses.forEachIndexed { idx, course ->
                        val cTasks = tasks.filter {
                            it.courseId == course.id ||
                                (it.courseId.isBlank() && it.courseName.equals(course.name, ignoreCase = true))
                        }
                        val done = cTasks.count { it.done }
                        val total = cTasks.size
                        val frac = if (total == 0) 0f else done.toFloat() / total.toFloat()
                        val fill = when (idx % 3) {
                            0 -> palette.yellowStrong
                            1 -> palette.brownStrong
                            else -> palette.detailSurface
                        }
                        val ink = when (idx % 3) {
                            0 -> palette.yellowInk
                            1 -> palette.brownInk
                            else -> palette.blueInk
                        }
                        HorizontalPastelBar(
                            label = course.name,
                            valueLabel = "$done/$total",
                            fraction = frac,
                            fillColor = fill,
                            trackColor = palette.whiteTrack,
                            borderColor = palette.blueStrong.copy(alpha = 0.4f),
                            inkColor = ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsKpiCard(
    value: String,
    label: String,
    container: Color,
    ink: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = ink.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Pastel BLUE chart container box with white, yellow, and brown details inside.
 */
@Composable
private fun StatsWindowCard(
    title: String,
    badge: String,
    palette: ResolvedStatsPalette,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.blueContainer,
        border = BorderStroke(1.1.dp, palette.blueStrong.copy(alpha = 0.72f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.blueInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = palette.detailSurface,
                    border = BorderStroke(0.9.dp, palette.brownStrong.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 9.5.sp
                        ),
                        color = palette.brownInk,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun StackedBarChartCanvas(
    buckets: List<PeriodBucket>,
    palette: ResolvedStatsPalette,
    modifier: Modifier = Modifier,
    compactLabels: Boolean = false
) {
    val maxTotal = (buckets.maxOfOrNull { it.done + it.pending } ?: 0).coerceAtLeast(3)
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val count = buckets.size.coerceAtLeast(1)
            val gap = if (compactLabels) 5.dp.toPx() else 10.dp.toPx()
            val totalGap = gap * (count - 1)
            val barWidth = ((size.width - totalGap) / count).coerceAtLeast(6f)
            val topPad = 8.dp.toPx()
            val usableH = (size.height - topPad).coerceAtLeast(10f)
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

            listOf(0.33f, 0.66f, 1f).forEach { frac ->
                val y = topPad + usableH * (1f - frac)
                drawLine(
                    color = palette.gridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            buckets.forEachIndexed { idx, bucket ->
                val x = idx * (barWidth + gap)
                val corner = CornerRadius(barWidth * 0.35f, barWidth * 0.35f)

                drawRoundRect(
                    color = palette.whiteTrack,
                    topLeft = Offset(x, topPad),
                    size = Size(barWidth, usableH),
                    cornerRadius = corner
                )
                if (bucket.isCurrent) {
                    drawRoundRect(
                        color = palette.blueStrong,
                        topLeft = Offset(x, topPad),
                        size = Size(barWidth, usableH),
                        cornerRadius = corner,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                val doneH = (bucket.done.toFloat() / maxTotal.toFloat()) * usableH
                val pendingH = (bucket.pending.toFloat() / maxTotal.toFloat()) * usableH

                if (doneH > 0f) {
                    drawRoundRect(
                        color = palette.yellowStrong,
                        topLeft = Offset(x, topPad + usableH - doneH),
                        size = Size(barWidth, doneH.coerceAtLeast(4f)),
                        cornerRadius = corner
                    )
                }
                if (pendingH > 0f) {
                    val stackBottom = topPad + usableH - doneH
                    val pendingTop = (stackBottom - pendingH).coerceAtLeast(topPad)
                    val h = (stackBottom - pendingTop).coerceAtLeast(4f)
                    drawRoundRect(
                        color = palette.brownStrong,
                        topLeft = Offset(x, pendingTop),
                        size = Size(barWidth, h),
                        cornerRadius = corner
                    )
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compactLabels) 2.dp else 4.dp)
        ) {
            buckets.forEach { b ->
                Text(
                    text = b.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = if (compactLabels) 9.sp else 9.5.sp,
                        fontWeight = if (b.isCurrent) FontWeight.Bold else FontWeight.Normal,
                        lineHeight = 11.sp
                    ),
                    color = if (b.isCurrent) palette.blueInk else palette.blueInk.copy(alpha = 0.68f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SmoothAreaLineChart(
    buckets: List<PeriodBucket>,
    palette: ResolvedStatsPalette,
    modifier: Modifier = Modifier
) {
    val maxVal = (buckets.maxOfOrNull { it.done + it.pending } ?: 0).coerceAtLeast(3)
    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (buckets.isEmpty()) return@Canvas
            val padX = 14.dp.toPx()
            val padTop = 12.dp.toPx()
            val padBottom = 6.dp.toPx()
            val usableW = (size.width - padX * 2).coerceAtLeast(10f)
            val usableH = (size.height - padTop - padBottom).coerceAtLeast(10f)
            val stepX = if (buckets.size > 1) usableW / (buckets.size - 1) else 0f

            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            listOf(0f, 0.5f, 1f).forEach { frac ->
                val y = padTop + usableH * (1f - frac)
                drawLine(
                    color = palette.gridLine,
                    start = Offset(padX, y),
                    end = Offset(size.width - padX, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = dashEffect
                )
            }

            fun pointsFor(values: List<Int>): List<Offset> = values.mapIndexed { i, v ->
                val x = if (buckets.size == 1) size.width / 2f else padX + stepX * i
                val y = padTop + usableH * (1f - (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f))
                Offset(x, y)
            }

            fun smoothPath(pts: List<Offset>): Path {
                val p = Path()
                if (pts.isEmpty()) return p
                p.moveTo(pts.first().x, pts.first().y)
                for (i in 0 until pts.size - 1) {
                    val p0 = pts[i]
                    val p1 = pts[i + 1]
                    val cx = (p0.x + p1.x) / 2f
                    p.cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                }
                return p
            }

            val totalPts = pointsFor(buckets.map { it.done + it.pending })
            val donePts = pointsFor(buckets.map { it.done })
            val baseY = padTop + usableH

            val totalLine = smoothPath(totalPts)
            val totalFill = Path().apply {
                addPath(totalLine)
                lineTo(totalPts.last().x, baseY)
                lineTo(totalPts.first().x, baseY)
                close()
            }
            drawPath(
                path = totalFill,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.brownFill.copy(alpha = 0.55f), Color.Transparent),
                    startY = padTop,
                    endY = baseY
                )
            )
            drawPath(
                path = totalLine,
                color = palette.brownStrong,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val doneLine = smoothPath(donePts)
            val doneFill = Path().apply {
                addPath(doneLine)
                lineTo(donePts.last().x, baseY)
                lineTo(donePts.first().x, baseY)
                close()
            }
            drawPath(
                path = doneFill,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.yellowFill.copy(alpha = 0.7f), Color.Transparent),
                    startY = padTop,
                    endY = baseY
                )
            )
            drawPath(
                path = doneLine,
                color = palette.yellowStrong,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            totalPts.forEach { pt ->
                drawCircle(color = palette.brownStrong, radius = 4.5.dp.toPx(), center = pt)
                drawCircle(color = palette.detailSurface, radius = 2.2.dp.toPx(), center = pt)
            }
            donePts.forEach { pt ->
                drawCircle(color = palette.yellowStrong, radius = 4.dp.toPx(), center = pt)
                drawCircle(color = palette.detailSurface, radius = 1.9.dp.toPx(), center = pt)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            buckets.forEach { b ->
                Text(
                    text = b.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = if (b.isCurrent) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (b.isCurrent) palette.blueInk else palette.blueInk.copy(alpha = 0.68f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DonutSummaryRow(
    slices: List<DonutSlice>,
    centerValue: String,
    centerLabel: String,
    trackColor: Color,
    borderColor: Color,
    ink: Color
) {
    val total = slices.sumOf { it.count }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(96.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(92.dp)) {
                val strokeW = 14.dp.toPx()
                val inset = strokeW / 2f
                val arcSize = Size(size.width - strokeW, size.height - strokeW)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeW)
                )
                if (total > 0) {
                    var start = -90f
                    slices.forEach { s ->
                        if (s.count > 0) {
                            val sweep = (s.count.toFloat() / total.toFloat()) * 360f
                            val clampedSweep = (sweep - 2.5f).coerceAtLeast(1.5f)
                            if (s.color.luminance() > 0.85f) {
                                drawArc(
                                    color = borderColor.copy(alpha = 0.55f),
                                    startAngle = start,
                                    sweepAngle = clampedSweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokeW + 1.4.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            drawArc(
                                color = s.color,
                                startAngle = start,
                                sweepAngle = clampedSweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            start += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = ink
                )
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = ink.copy(alpha = 0.72f)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            slices.forEach { s ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(s.color)
                                .border(0.8.dp, borderColor, RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = s.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = ink
                        )
                    }
                    Text(
                        text = s.count.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = s.inkColor
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalPastelBar(
    label: String,
    valueLabel: String,
    fraction: Float,
    fillColor: Color,
    trackColor: Color,
    borderColor: Color,
    inkColor: Color
) {
    val animFrac by animateFloatAsState(
        targetValue = if (fraction > 0f) fraction.coerceIn(0.06f, 1f) else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "horizBar_$label"
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = inkColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = SpaceMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = inkColor.copy(alpha = 0.85f)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(0.8.dp, borderColor, CircleShape)
        ) {
            if (animFrac > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animFrac)
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(fillColor)
                        .border(0.5.dp, borderColor.copy(alpha = 0.45f), CircleShape)
                )
            }
        }
    }
}

@Composable
private fun LegendRow(
    items: List<Pair<String, Color>>,
    ink: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (label, color) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color)
                        .border(0.6.dp, ink.copy(alpha = 0.25f), RoundedCornerShape(3.dp))
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = ink.copy(alpha = 0.82f),
                    maxLines = 1
                )
            }
        }
    }
}
