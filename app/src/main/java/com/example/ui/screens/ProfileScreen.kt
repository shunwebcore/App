package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderDelete
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppFontId
import com.example.data.CustomFontStorage
import com.example.data.DarkModePref
import com.example.data.DateTimeUtils
import com.example.data.LocalPhotoStorage
import com.example.data.PastelColorId
import com.example.data.PastelThemeId
import com.example.data.UserProfile
import com.example.notifications.ReminderScheduler
import com.example.ui.components.CloudSyncPill
import com.example.ui.components.FormLabel
import com.example.ui.components.NubeCard
import com.example.ui.components.ProfileEditSheet
import com.example.ui.components.RetroWindowDialog
import com.example.ui.components.SelectablePill
import com.example.ui.components.avatarColorId
import com.example.ui.components.avatarIconVector
import com.example.ui.components.rememberLocalPhotoRequest
import com.example.ui.components.themePreviewColor
import com.example.ui.components.themeSecondaryPreviewColor
import com.example.ui.components.themeTertiaryPreviewColor
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.fontFamilyFor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    avatarVersion: Int,
    bannerVersion: Int,
    coursesCount: Int,
    tasksCount: Int,
    doneTasksCount: Int,
    pendingTasksCount: Int,
    classesTodayCount: Int,
    pastYearTasksCount: Int = 0,
    onDeletePastYearsData: () -> Unit = {},
    onPhotosChanged: (avatarChanged: Boolean, bannerChanged: Boolean) -> Unit,
    onSaveProfile: (
        name: String,
        career: String,
        semester: String,
        birthday: String,
        windowTitle: String,
        avatarIndex: Int
    ) -> Unit,
    onUpdateFont: (AppFontId) -> Unit,
    customFontName: String? = null,
    customFontFamily: FontFamily? = null,
    onCustomFontImported: () -> Unit = {},
    onUpdateAppearance: (PastelThemeId, DarkModePref) -> Unit,
    onUpdateReminders: (enabled: Boolean, hour: Int, minute: Int, classLeadMinutes: Int) -> Unit,
    onNotifyFeedback: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalNubeColors.current
    var showEditSheet by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteArchiveDialog by remember { mutableStateOf(false) }
    var pendingEnableReminder by remember { mutableStateOf(false) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CustomFontStorage.importFont(context, uri)
                    .onSuccess { name ->
                        onCustomFontImported()
                        onUpdateFont(AppFontId.CUSTOM)
                        onNotifyFeedback("Fuente importada: $name")
                    }
                    .onFailure { err ->
                        onNotifyFeedback(err.localizedMessage ?: "No se pudo importar la fuente")
                    }
            }
        }
    }

    val avatarFile = remember(avatarVersion) { LocalPhotoStorage.existingAvatarFile(context) }
    val bannerFile = remember(bannerVersion) { LocalPhotoStorage.existingBannerFile(context) }
    val avatarRequest = rememberLocalPhotoRequest(avatarFile, avatarVersion)
    val bannerRequest = rememberLocalPhotoRequest(bannerFile, bannerVersion)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingEnableReminder) {
                onUpdateReminders(
                    true,
                    profile.dailyReminderHour,
                    profile.dailyReminderMinute,
                    profile.classReminderMinutes
                )
            } else {
                val sent = ReminderScheduler.showReminderNotification(
                    context = context,
                    pendingTasks = pendingTasksCount,
                    classesToday = classesTodayCount
                )
                if (sent) onNotifyFeedback("Notificación de prueba enviada")
            }
        } else {
            onNotifyFeedback("Activa las notificaciones en ajustes para recibir recordatorios.")
        }
        pendingEnableReminder = false
    }

    val bannerPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_study_banner)
    } else null

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Crisp-bordered Retro Window Profile Card (photos & fields editable!)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.25.dp, extra.windowBorder),
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Retro title bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(extra.windowTitleBg)
                                .height(36.dp)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.align(Alignment.CenterStart),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(Modifier.size(10.dp).clip(CircleShape).background(extra.secondaryAccent))
                                Box(
                                    Modifier.size(10.dp).clip(CircleShape)
                                        .background(extra.tertiaryAccent)
                                        .border(0.8.dp, extra.windowBorder.copy(alpha = 0.45f), CircleShape)
                                )
                                Box(
                                    Modifier.size(10.dp).clip(CircleShape)
                                        .background(extra.accentStrong)
                                )
                            }
                            Text(
                                text = "Perfil",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = SpaceMonoFontFamily
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = extra.windowBorder.copy(alpha = 0.85f))

                        Box(modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = bannerRequest ?: R.drawable.img_study_banner,
                                contentDescription = stringResource(R.string.cd_study_banner),
                                placeholder = bannerPainter,
                                error = bannerPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 5.2f)
                            )
                            CloudSyncPill(
                                label = "Nube conectada",
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val chip = extra.chip(avatarColorId(profile.avatarIndex))
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(chip.container)
                                    .border(1.2.dp, extra.windowBorder, RoundedCornerShape(16.dp)),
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
                                    Icon(
                                        imageVector = avatarIconVector(profile.avatarIndex),
                                        contentDescription = "Avatar",
                                        tint = chip.content,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (profile.email.isNotBlank()) {
                                    Text(
                                        text = profile.email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val meta = listOf(profile.career, profile.semester, profile.birthday)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                if (meta.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = { showEditSheet = true },
                                shape = RoundedCornerShape(14.dp),
                                color = extra.fieldTint,
                                border = BorderStroke(1.dp, extra.windowBorder.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("edit_profile_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar perfil y fotos",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. SEPARATE STATS SECTION BELOW PROFILE CARD (3 secondary palette colors + white, lighter backing!)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = extra.statsBacking,
                    border = BorderStroke(1.dp, extra.statsBackingBorder),
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Tu progreso académico",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.accentInk.copy(alpha = 0.9f),
                            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SeparateStatCard(
                                icon = Icons.Rounded.AutoStories,
                                value = coursesCount.toString(),
                                label = "Materias",
                                containerColor = extra.secondaryBoxBg,
                                contentColor = extra.secondaryBoxInk,
                                borderColor = extra.secondaryBoxBorder,
                                modifier = Modifier.weight(1f)
                            )
                            SeparateStatCard(
                                icon = Icons.Rounded.CheckCircleOutline,
                                value = doneTasksCount.toString(),
                                label = "Completas",
                                containerColor = extra.whiteBoxBg,
                                contentColor = extra.whiteBoxInk,
                                borderColor = extra.whiteBoxBorder,
                                modifier = Modifier.weight(1f)
                            )
                            SeparateStatCard(
                                icon = Icons.Rounded.PendingActions,
                                value = (tasksCount - doneTasksCount).coerceAtLeast(0).toString(),
                                label = "Pendientes",
                                containerColor = extra.tertiaryBoxBg,
                                contentColor = extra.tertiaryBoxInk,
                                borderColor = extra.tertiaryBoxBorder,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Fonts Selector (live preview across the entire app!)
            item {
                NubeCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TextFields,
                            contentDescription = null,
                            tint = extra.secondaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Tipografía",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    val builtInFonts = remember {
                        listOf(
                            AppFontId.SYSTEM,
                            AppFontId.FREDOKA,
                            AppFontId.QUICKSAND,
                            AppFontId.BASKERVILLE
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        builtInFonts.chunked(2).forEach { rowFonts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowFonts.forEach { fontId ->
                                    val selected = profile.resolvedFont == fontId
                                    val family = fontFamilyFor(fontId, customFontFamily)
                                    Surface(
                                        onClick = { onUpdateFont(fontId) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) extra.secondaryBoxBg
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) extra.secondaryBoxBorder else extra.cardBorder.copy(alpha = 0.5f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(64.dp)
                                            .testTag("font_pick_${fontId.name.lowercase()}")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = fontId.label,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = family,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = fontId.subtitle,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = family
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 5th option: Import custom .ttf / .otf font from device files
                        val customSelected = profile.resolvedFont == AppFontId.CUSTOM
                        Surface(
                            onClick = {
                                fontPickerLauncher.launch(
                                    arrayOf(
                                        "font/ttf",
                                        "font/otf",
                                        "application/x-font-ttf",
                                        "application/x-font-truetype",
                                        "application/x-font-opentype",
                                        "application/font-sfnt",
                                        "application/octet-stream"
                                    )
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (customSelected) extra.tertiaryBoxBg
                            else extra.whiteBoxBg,
                            border = BorderStroke(
                                width = if (customSelected) 1.5.dp else 1.1.dp,
                                color = if (customSelected) extra.tertiaryBoxBorder else extra.windowBorder.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .testTag("font_pick_custom")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = extra.secondaryBoxBg,
                                    border = BorderStroke(0.9.dp, extra.secondaryBoxBorder.copy(alpha = 0.7f)),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.UploadFile,
                                            contentDescription = "Importar fuente",
                                            tint = extra.secondaryBoxInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (customFontName != null) customFontName else "Importar fuente",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = customFontFamily ?: FontFamily.Default,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (customFontName != null) "Toca para cambiar archivo (.ttf / .otf)"
                                        else "Elige un archivo .ttf o .otf de tu dispositivo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (customSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Fuente activa",
                                        tint = extra.tertiaryBoxInk,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Pastel Themes & Dark Mode Customization
            item {
                NubeCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Temas",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PastelThemeId.entries.chunked(4).forEach { rowThemes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowThemes.forEach { themeId ->
                                    val selected = profile.resolvedTheme == themeId
                                    val swatchColor = themePreviewColor(themeId)
                                    val secondarySwatch = themeSecondaryPreviewColor(themeId)
                                    val tertiarySwatch = themeTertiaryPreviewColor(themeId)
                                    val isMonoSwatch = themeId == PastelThemeId.MONO
                                    val selectedBorderColor = if (isMonoSwatch) Color(0xFF2B2B2B) else swatchColor
                                    val selectedBgColor = if (isMonoSwatch) Color(0xFFEAEAEA) else swatchColor.copy(alpha = 0.22f)
                                    val circleBorderColor = if (isMonoSwatch) Color(0xFF333333) else MaterialTheme.colorScheme.surface
                                    val checkTint = if (isMonoSwatch) Color(0xFF1F1F1F) else Color.White
                                    Surface(
                                        onClick = {
                                            onUpdateAppearance(themeId, profile.resolvedDarkMode)
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) selectedBgColor
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        border = BorderStroke(
                                            width = if (selected) 1.6.dp else 1.dp,
                                            color = if (selected) selectedBorderColor else extra.cardBorder.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(78.dp)
                                            .testTag("theme_swatch_${themeId.name.lowercase()}")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy((-6).dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(swatchColor)
                                                        .border(1.dp, circleBorderColor, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (selected) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Check,
                                                            contentDescription = "Tema activo",
                                                            tint = checkTint,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(secondarySwatch)
                                                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clip(CircleShape)
                                                        .background(tertiarySwatch)
                                                        .border(1.dp, MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = themeId.label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                repeat(4 - rowThemes.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DarkModePref.entries.forEach { mode ->
                            val selected = profile.resolvedDarkMode == mode
                            val icon = when (mode) {
                                DarkModePref.LIGHT -> Icons.Rounded.LightMode
                                DarkModePref.DARK -> Icons.Rounded.DarkMode
                                DarkModePref.SYSTEM -> Icons.Rounded.SettingsBrightness
                            }
                            Surface(
                                onClick = {
                                    onUpdateAppearance(profile.resolvedTheme, mode)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                border = if (selected) BorderStroke(1.2.dp, extra.windowBorder) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("appearance_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Daily Notifications & Reminders Card
            item {
                NubeCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Recordatorio diario",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Aviso suave para revisar tus tareas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = profile.dailyReminderEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && !ReminderScheduler.hasNotificationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    pendingEnableReminder = true
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateReminders(
                                        wantEnable,
                                        profile.dailyReminderHour,
                                        profile.dailyReminderMinute,
                                        profile.classReminderMinutes
                                    )
                                }
                            },
                            modifier = Modifier.testTag("daily_reminder_switch")
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    val formattedTime = DateTimeUtils.formatMinutes(
                        profile.dailyReminderHour * 60 + profile.dailyReminderMinute
                    )
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("reminder_time_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Hora del recordatorio: $formattedTime")
                    }

                    FormLabel("Anticipación antes de clase")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { mins ->
                            SelectablePill(
                                label = "$mins min",
                                selected = profile.classReminderMinutes == mins,
                                onClick = {
                                    onUpdateReminders(
                                        profile.dailyReminderEnabled,
                                        profile.dailyReminderHour,
                                        profile.dailyReminderMinute,
                                        mins
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    TextButton(
                        onClick = {
                            if (!ReminderScheduler.hasNotificationPermission(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                pendingEnableReminder = false
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                val sent = ReminderScheduler.showReminderNotification(
                                    context = context,
                                    pendingTasks = pendingTasksCount,
                                    classesToday = classesTodayCount
                                )
                                onNotifyFeedback(
                                    if (sent) "Notificación de prueba enviada"
                                    else "No se pudo mostrar la notificación"
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_notification_button")
                    ) {
                        Text("Probar notificación ahora")
                    }
                }
            }

            // 6. Yearly archive management (permanently delete past years' folders)
            item {
                NubeCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderDelete,
                            contentDescription = null,
                            tint = if (pastYearTasksCount > 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Archivo de años pasados",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (pastYearTasksCount > 0) {
                                    "Tienes $pastYearTasksCount registro${if (pastYearTasksCount == 1) "" else "s"} guardado${if (pastYearTasksCount == 1) "" else "s"} en carpetas de años anteriores."
                                } else {
                                    "No hay carpetas de años pasados con datos almacenados."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showDeleteArchiveDialog = true },
                        enabled = pastYearTasksCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.1.dp,
                            if (pastYearTasksCount > 0) MaterialTheme.colorScheme.error.copy(alpha = 0.65f)
                            else extra.cardBorder.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("delete_past_years_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = if (pastYearTasksCount > 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (pastYearTasksCount > 0) "Borrar datos de años pasados ($pastYearTasksCount)"
                            else "Borrar datos de años pasados",
                            color = if (pastYearTasksCount > 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 7. Cloud Sync & Sign Out
            item {
                NubeCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sincronización en la nube",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tus clases, horario y avance están respaldados con tu cuenta de Google.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Cerrar sesión",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (showDeleteArchiveDialog) {
        RetroWindowDialog(
            windowTitle = "archivo anual",
            heading = "¿Borrar años pasados?",
            message = "Se eliminarán permanentemente $pastYearTasksCount registro${if (pastYearTasksCount == 1) "" else "s"} de tus carpetas de años anteriores. Esta acción no se puede deshacer.",
            dismissLabel = "Cancelar",
            confirmLabel = "Borrar todo",
            isDestructive = true,
            icon = Icons.Rounded.FolderDelete,
            confirmTestTag = "confirm_delete_past_years_button",
            onDismiss = { showDeleteArchiveDialog = false },
            onConfirm = {
                showDeleteArchiveDialog = false
                onDeletePastYearsData()
            }
        )
    }

    if (showEditSheet) {
        ProfileEditSheet(
            profile = profile,
            avatarVersion = avatarVersion,
            bannerVersion = bannerVersion,
            onPhotosChanged = onPhotosChanged,
            onDismiss = { showEditSheet = false },
            onSave = { name, career, semester, birthday, windowTitle, avatarIdx ->
                onSaveProfile(name, career, semester, birthday, windowTitle, avatarIdx)
                showEditSheet = false
            }
        )
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = profile.dailyReminderHour,
            initialMinute = profile.dailyReminderMinute,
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
                    Text(
                        text = "Hora del recordatorio",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    TimePicker(state = timeState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("Cancelar")
                        }
                        TextButton(
                            onClick = {
                                onUpdateReminders(
                                    profile.dailyReminderEnabled,
                                    timeState.hour,
                                    timeState.minute,
                                    profile.classReminderMinutes
                                )
                                showTimePicker = false
                            }
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeparateStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}
