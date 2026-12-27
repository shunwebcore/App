package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArchiveCoverPrefs
import com.example.data.ArchiveCoverStyle
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.LocalPhotoStorage
import com.example.data.StudyTask
import com.example.ui.components.ArchiveBinderCard
import com.example.ui.components.ArchiveCoverEditorDialog
import com.example.ui.components.ArchiveYearDetailDialog
import com.example.ui.components.PastelStatsDashboard
import com.example.ui.components.StatsPeriod
import com.example.ui.components.effectiveTaskYear
import com.example.ui.components.rememberLocalPhotoRequest
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.StatsPastelColors
import java.util.Calendar

private data class YearArchiveEntry(
    val year: Int,
    val tasks: List<StudyTask>,
    val isCurrentYear: Boolean
)

@Composable
fun StatsScreen(
    courses: List<Course>,
    sessions: List<ClassSession>,
    tasks: List<StudyTask>,
    currentUserId: String = "",
    coverResetVersion: Int = 0,
    onNotifyFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val extra = LocalNubeColors.current
    val isDark = extra.isDark
    val windowBorder = extra.accentStrong
    val titleBg = extra.accentContainer
    val bodyBg = if (isDark) extra.panelSurface else MaterialTheme.colorScheme.surface
    val dot1 = extra.secondaryAccent
    val dot2 = extra.tertiaryAccent
    val dot3 = extra.accentStrong
    val titleInk = extra.accentInk
    val gridLineColor = extra.gridLine

    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    var sortDescending by remember { mutableStateOf(true) }
    var prefsVersion by remember { mutableIntStateOf(0) }
    val coverVersions = remember { mutableStateMapOf<Int, Int>() }

    var editingYearEntry by remember { mutableStateOf<YearArchiveEntry?>(null) }
    var viewingYearEntry by remember { mutableStateOf<YearArchiveEntry?>(null) }

    val archiveEntries = remember(tasks, currentYear, sortDescending) {
        val grouped = tasks.groupBy { effectiveTaskYear(it) }
        val years = (grouped.keys + currentYear).distinct().let { list ->
            if (sortDescending) list.sortedDescending() else list.sorted()
        }
        years.map { y ->
            YearArchiveEntry(
                year = y,
                tasks = grouped[y].orEmpty(),
                isCurrentYear = y == currentYear
            )
        }
    }

    val pastYearsCount = remember(archiveEntries) {
        archiveEntries.count { !it.isCurrentYear }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Main Stats Window (pastel blue primary with white background)
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = 0.82f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                    shape = RoundedCornerShape(20.dp),
                    color = bodyBg,
                    border = BorderStroke(1.25.dp, windowBorder),
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(titleBg)
                                .height(38.dp)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.align(Alignment.CenterStart),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(dot1))
                                Box(
                                    Modifier.size(10.dp).clip(CircleShape)
                                        .background(dot2)
                                        .border(0.8.dp, windowBorder.copy(alpha = 0.55f), CircleShape)
                                )
                                Box(
                                    Modifier.size(10.dp).clip(CircleShape)
                                        .background(dot3)
                                        .border(0.8.dp, windowBorder.copy(alpha = 0.55f), CircleShape)
                                )
                            }
                            Text(
                                text = "Mis Estadísticas",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = SpaceMonoFontFamily
                                ),
                                color = titleInk
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = windowBorder.copy(alpha = 0.72f))
                        PastelStatsDashboard(
                            courses = courses,
                            sessions = sessions,
                            tasks = tasks,
                            showHeaderTitle = true,
                            initialPeriod = StatsPeriod.DAILY,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // 2. Stitched Notebook Binder Archive Section (matching reference image!)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isDark) extra.panelSurface else Color(0xFFFDFBF8))
                        .border(1.1.dp, windowBorder.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .drawBehind {
                            val step = 22.dp.toPx()
                            val dash = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
                            var x = step
                            while (x < size.width) {
                                drawLine(
                                    color = gridLineColor,
                                    start = Offset(x, 0f),
                                    end = Offset(x, size.height),
                                    strokeWidth = 0.9.dp.toPx(),
                                    pathEffect = dash
                                )
                                x += step
                            }
                            var y = step
                            while (y < size.height) {
                                drawLine(
                                    color = gridLineColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 0.9.dp.toPx(),
                                    pathEffect = dash
                                )
                                y += step
                            }
                        }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row matching reference (title + sort circle + count pill)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Archivos por año",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = titleInk
                            )
                            Text(
                                text = if (pastYearsCount == 0) {
                                    "Personaliza tu libreta con color o foto"
                                } else {
                                    "$pastYearsCount año${if (pastYearsCount == 1) "" else "s"} guardado${if (pastYearsCount == 1) "" else "s"}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = titleInk.copy(alpha = 0.7f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = { sortDescending = !sortDescending },
                                shape = CircleShape,
                                color = if (isDark) extra.panelTrack else Color.White,
                                border = BorderStroke(1.dp, windowBorder.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("archive_sort_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = if (sortDescending) "Ordenar más antiguo primero" else "Ordenar más reciente primero",
                                        tint = titleInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = titleBg,
                                border = BorderStroke(1.dp, windowBorder.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = if (sortDescending) "Reciente" else "Antiguo",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SpaceMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = titleInk,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // 2-Column Notebook Binder Grid
                    val rows = archiveEntries.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { entry ->
                                    val version = (coverVersions[entry.year] ?: 0) + coverResetVersion
                                    val style = remember(currentUserId, entry.year, prefsVersion, coverResetVersion, extra.themeId) {
                                        ArchiveCoverPrefs.load(context, currentUserId, entry.year, extra.themeId)
                                    }
                                    val coverFile = remember(currentUserId, entry.year, version) {
                                        LocalPhotoStorage.existingArchiveCoverFile(context, currentUserId, entry.year)
                                    }
                                    val coverRequest = rememberLocalPhotoRequest(coverFile, version)

                                    ArchiveBinderCard(
                                        year = entry.year,
                                        tasksCount = entry.tasks.size,
                                        isCurrentYear = entry.isCurrentYear,
                                        style = style,
                                        coverModel = coverRequest,
                                        onOpen = { viewingYearEntry = entry },
                                        onEditCover = { editingYearEntry = entry },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                // Keep grid symmetry with a cute upcoming-year card placeholder if odd count
                                if (rowItems.size == 1) {
                                    UpcomingArchivePlaceholder(
                                        nextYear = currentYear,
                                        isDark = isDark,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Cover customization dialog (colors, patterns, title & custom Photo Picker image)
    val editing = editingYearEntry
    if (editing != null) {
        val version = (coverVersions[editing.year] ?: 0) + coverResetVersion
        val initialStyle = remember(currentUserId, editing.year, prefsVersion, coverResetVersion, extra.themeId) {
            ArchiveCoverPrefs.load(context, currentUserId, editing.year, extra.themeId)
        }
        val existingFile = remember(currentUserId, editing.year, version) {
            LocalPhotoStorage.existingArchiveCoverFile(context, currentUserId, editing.year)
        }
        ArchiveCoverEditorDialog(
            year = editing.year,
            userId = currentUserId,
            tasksCount = editing.tasks.size,
            isCurrentYear = editing.isCurrentYear,
            initialStyle = initialStyle,
            existingCoverFile = existingFile,
            coverVersion = version,
            onDismiss = { editingYearEntry = null },
            onSaved = { newStyle, photoChanged ->
                ArchiveCoverPrefs.save(context, currentUserId, newStyle)
                prefsVersion++
                if (photoChanged) {
                    coverVersions[editing.year] = (coverVersions[editing.year] ?: 0) + 1
                }
                editingYearEntry = null
                onNotifyFeedback("Portada de ${editing.year} actualizada")
            },
            onError = { msg -> onNotifyFeedback(msg) }
        )
    }

    // Detail dialog opened when tapping a binder card
    val viewing = viewingYearEntry
    if (viewing != null) {
        val style = remember(currentUserId, viewing.year, prefsVersion, coverResetVersion, extra.themeId) {
            ArchiveCoverPrefs.load(context, currentUserId, viewing.year, extra.themeId)
        }
        ArchiveYearDetailDialog(
            year = viewing.year,
            isCurrentYear = viewing.isCurrentYear,
            style = style,
            tasks = viewing.tasks,
            onDismiss = { viewingYearEntry = null },
            onEditCover = {
                val target = viewing
                viewingYearEntry = null
                editingYearEntry = target
            }
        )
    }
}

@Composable
private fun UpcomingArchivePlaceholder(
    nextYear: Int,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val extra = LocalNubeColors.current
    val border = extra.accentStrong.copy(alpha = if (isDark) 0.4f else 0.45f)
    val bg = if (isDark) extra.panelTrack.copy(alpha = 0.6f)
    else Color.White.copy(alpha = 0.72f)
    val ink = extra.accentInk.copy(alpha = 0.72f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.76f),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.2.dp, border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = extra.accentContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Próximo archivo",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ink,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Al terminar $nextYear, tu libreta anual se guardará aquí.",
                style = MaterialTheme.typography.labelSmall,
                color = ink.copy(alpha = 0.78f),
                textAlign = TextAlign.Center
            )
        }
    }
}
