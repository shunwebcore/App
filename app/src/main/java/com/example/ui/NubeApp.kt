package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOut
import com.example.data.ArchiveCoverPrefs
import com.example.data.ClassSession
import com.example.data.Course
import com.example.data.CustomFontStorage
import com.example.data.DateTimeUtils
import com.example.data.LocalPhotoStorage
import com.example.data.NubeRepository
import com.example.data.ResourceKind
import com.example.data.StudyTask
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.notifications.ReminderScheduler
import com.example.ui.components.IosBannerData
import com.example.ui.components.IosNotificationBanner
import com.example.ui.components.ProfileEditSheet
import com.example.ui.components.effectiveTaskYear
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CourseDetailTab
import com.example.ui.screens.CourseEditorSheet
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SessionEditorSheet
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TaskEditorSheet
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.NubeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

enum class NubeTab(
    val route: String,
    val labelRes: Int,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    TODAY("today", R.string.nav_today, Icons.Rounded.Home, Icons.Outlined.Home),
    SCHEDULE("schedule", R.string.nav_schedule, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    COURSES("courses", R.string.nav_courses, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    STATS("stats", R.string.nav_stats, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    PROFILE("profile", R.string.nav_profile, Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun NubeApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        NubeTheme {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedNubeHost(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun AuthenticatedNubeHost(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: NubeViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                NubeViewModel(
                    repository = NubeRepository(db),
                    currentUserId = currentUserId,
                    defaultDisplayName = userDisplayName,
                    defaultEmail = userEmail
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val coursesState by viewModel.coursesState.collectAsStateWithLifecycle()
    val scheduleState by viewModel.scheduleState.collectAsStateWithLifecycle()
    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val resourcesState by viewModel.resourcesState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile(
        userId = currentUserId,
        displayName = userDisplayName.ifBlank { "Estudiante" },
        email = userEmail
    )
    val courses = (coursesState as? UiState.Success)?.data ?: emptyList()
    val sessions = (scheduleState as? UiState.Success)?.data ?: emptyList()
    val tasks = (tasksState as? UiState.Success)?.data ?: emptyList()
    val resources = (resourcesState as? UiState.Success)?.data ?: emptyList()
    val flashcards = (flashcardsState as? UiState.Success)?.data ?: emptyList()

    var activeBanner by remember { mutableStateOf<IosBannerData?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            val isWarn = msg.contains("duplicad", ignoreCase = true) ||
                msg.contains("error", ignoreCase = true) ||
                msg.contains("no se pudo", ignoreCase = true) ||
                msg.contains("no se pudieron", ignoreCase = true) ||
                msg.contains("ya existe", ignoreCase = true)
            activeBanner = IosBannerData(
                title = if (msg.contains("Recordatorio", ignoreCase = true)) "Recordatorio" else "Nube",
                message = msg,
                isWarning = isWarn
            )
        }
    }

    // Track local photo & custom font updates so UI refreshes immediately
    var avatarVersion by remember { mutableIntStateOf(0) }
    var bannerVersion by remember { mutableIntStateOf(0) }
    var coverResetVersion by remember { mutableIntStateOf(0) }
    var customFontVersion by remember { mutableIntStateOf(0) }
    val customFontFamily = remember(customFontVersion) {
        CustomFontStorage.loadCustomFontFamily(context)
    }
    val customFontName = remember(customFontVersion) {
        CustomFontStorage.getSavedDisplayName(context)
    }

    val todayDay = remember { DateTimeUtils.todayDayOfWeek() }
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val pastYearTasks = remember(tasks, currentYear) {
        tasks.filter { effectiveTaskYear(it) < currentYear }
    }
    val pendingTasksCount = remember(tasks) { tasks.count { !it.done } }
    val classesTodayCount = remember(sessions, todayDay) {
        sessions.count { it.dayOfWeek == todayDay }
    }
    LaunchedEffect(
        profile.dailyReminderEnabled,
        profile.dailyReminderHour,
        profile.dailyReminderMinute,
        pendingTasksCount,
        classesTodayCount
    ) {
        if (profile.dailyReminderEnabled && ReminderScheduler.hasNotificationPermission(context)) {
            ReminderScheduler.scheduleDailyReminder(
                context = context,
                enabled = true,
                hour = profile.dailyReminderHour,
                minute = profile.dailyReminderMinute,
                pendingTasks = pendingTasksCount,
                classesToday = classesTodayCount
            )
        } else if (!profile.dailyReminderEnabled) {
            ReminderScheduler.scheduleDailyReminder(
                context = context,
                enabled = false,
                hour = profile.dailyReminderHour,
                minute = profile.dailyReminderMinute
            )
        }
    }

    var currentTab by remember { mutableStateOf(NubeTab.TODAY) }
    var selectedScheduleDay by remember { mutableIntStateOf(DateTimeUtils.todayDayOfWeek()) }
    var openedCourseId by remember { mutableStateOf<String?>(null) }
    var openedCourseInitialTab by remember { mutableStateOf(CourseDetailTab.TASKS) }
    var courseCoverVersions by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    val openedCourse = remember(openedCourseId, courses) {
        openedCourseId?.let { id -> courses.firstOrNull { it.id == id } }
    }

    // Modal editor states
    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<StudyTask?>(null) }
    var taskPreselectedCourse by remember { mutableStateOf<Course?>(null) }
    var showSessionSheet by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<ClassSession?>(null) }
    var showCourseSheet by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<Course?>(null) }
    var showProfileEditSheet by remember { mutableStateOf(false) }

    BackHandler(enabled = openedCourse != null || currentTab != NubeTab.TODAY) {
        if (openedCourse != null) {
            openedCourseId = null
        } else {
            currentTab = NubeTab.TODAY
        }
    }

    NubeTheme(
        themeId = profile.resolvedTheme,
        darkModePref = profile.resolvedDarkMode,
        fontId = profile.resolvedFont,
        customFontFamily = customFontFamily
    ) {
        val extra = LocalNubeColors.current
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                floatingActionButton = {
                    when (currentTab) {
                        NubeTab.SCHEDULE -> {
                            FloatingActionButton(
                                onClick = {
                                    editingSession = null
                                    showSessionSheet = true
                                },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.testTag("fab_add_session")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Agregar clase al horario")
                            }
                        }

                        NubeTab.COURSES -> {
                            if (openedCourse == null) {
                                FloatingActionButton(
                                    onClick = {
                                        editingCourse = null
                                        showCourseSheet = true
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.testTag("fab_add_course")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Agregar materia")
                                }
                            }
                        }

                        NubeTab.TODAY, NubeTab.STATS, NubeTab.PROFILE -> Unit
                    }
                },
                bottomBar = {
                    if (!useRail && openedCourse == null) {
                        MinimalPastelBottomBar(
                            currentTab = currentTab,
                            borderColor = extra.cardBorder,
                            onSelectTab = {
                                openedCourseId = null
                                currentTab = it
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NubeTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val label = stringResource(tab.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)) +
                                    scaleIn(
                                        initialScale = 0.985f,
                                        animationSpec = spring(
                                            dampingRatio = 0.85f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ))
                                    .togetherWith(
                                        fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMedium))
                                    )
                            },
                            label = "tabFluidTransition"
                        ) { tab ->
                            when (tab) {
                                NubeTab.TODAY -> TodayScreen(
                                    profile = profile,
                                    avatarVersion = avatarVersion,
                                    courses = courses,
                                    sessions = sessions,
                                    tasks = tasks,
                                    onPhotosChanged = { avatarChanged, bannerChanged ->
                                        if (avatarChanged) avatarVersion++
                                        if (bannerChanged) bannerVersion++
                                    },
                                    onEditProfileClick = { showProfileEditSheet = true },
                                    onToggleTask = { viewModel.toggleTaskDone(it) },
                                    onToggleSubtask = { task, subId ->
                                        viewModel.toggleSubtaskDone(task, subId)
                                    },
                                    onEditTask = { t ->
                                        editingTask = t
                                        showTaskSheet = true
                                    },
                                    onDeleteTask = { viewModel.deleteTask(it) },
                                    onEditSession = { s ->
                                        editingSession = s
                                        showSessionSheet = true
                                    },
                                    onOpenScheduleTab = { currentTab = NubeTab.SCHEDULE },
                                    onOpenCoursesTab = { currentTab = NubeTab.COURSES },
                                    onOpenStatsTab = { currentTab = NubeTab.STATS },
                                    onQuickAddTask = {
                                        editingTask = null
                                        showTaskSheet = true
                                    },
                                    onQuickAddSession = {
                                        editingSession = null
                                        showSessionSheet = true
                                    }
                                )

                                NubeTab.SCHEDULE -> ScheduleScreen(
                                    courses = courses,
                                    sessions = sessions,
                                    selectedDay = selectedScheduleDay,
                                    onSelectDay = { selectedScheduleDay = it },
                                    onEditSession = { s ->
                                        editingSession = s
                                        showSessionSheet = true
                                    },
                                    onDeleteSession = { viewModel.deleteSession(it) },
                                    onAddSessionClick = {
                                        editingSession = null
                                        showSessionSheet = true
                                    }
                                )

                                NubeTab.COURSES -> {
                                    if (openedCourse != null) {
                                        CourseDetailScreen(
                                            course = openedCourse,
                                            sessions = sessions,
                                            tasks = tasks,
                                            resources = resources,
                                            flashcards = flashcards,
                                            currentUserId = currentUserId,
                                            coverVersion = courseCoverVersions[openedCourse.id] ?: 0,
                                            initialTab = openedCourseInitialTab,
                                            onBack = { openedCourseId = null },
                                            onCoverChanged = {
                                                val prev = courseCoverVersions[openedCourse.id] ?: 0
                                                courseCoverVersions = courseCoverVersions + (openedCourse.id to (prev + 1))
                                            },
                                            onEditCourse = {
                                                editingCourse = openedCourse
                                                showCourseSheet = true
                                            },
                                            onToggleArchive = {
                                                viewModel.toggleCourseArchived(openedCourse)
                                            },
                                            onDeleteCourse = {
                                                viewModel.deleteCourse(openedCourse.id)
                                                openedCourseId = null
                                            },
                                            onAddTaskForCourse = {
                                                editingTask = null
                                                taskPreselectedCourse = openedCourse
                                                showTaskSheet = true
                                            },
                                            onToggleTask = { viewModel.toggleTaskDone(it) },
                                            onEditTask = { t ->
                                                editingTask = t
                                                taskPreselectedCourse = null
                                                showTaskSheet = true
                                            },
                                            onAddLink = { title, url ->
                                                viewModel.addCourseResource(
                                                    courseId = openedCourse.id,
                                                    title = title,
                                                    kind = ResourceKind.LINK,
                                                    url = url
                                                )
                                            },
                                            onAddFileResource = { title, fileName, mimeType, sizeBytes, localFileName, extractedText ->
                                                viewModel.addCourseResource(
                                                    courseId = openedCourse.id,
                                                    title = title,
                                                    kind = ResourceKind.FILE,
                                                    fileName = fileName,
                                                    mimeType = mimeType,
                                                    sizeBytes = sizeBytes,
                                                    localFileName = localFileName,
                                                    extractedText = extractedText
                                                )
                                            },
                                            onDeleteResource = { res ->
                                                viewModel.deleteCourseResource(res)
                                            },
                                            onSaveFlashcard = { cardId, front, back, mastered ->
                                                viewModel.saveFlashcard(cardId, openedCourse.id, front, back, mastered)
                                            },
                                            onSaveGeneratedFlashcards = { sourceResourceId, drafts ->
                                                viewModel.saveGeneratedFlashcards(openedCourse.id, sourceResourceId, drafts)
                                            },
                                            onToggleFlashcardMastered = { card ->
                                                viewModel.toggleFlashcardMastered(card)
                                            },
                                            onDeleteFlashcard = { cardId ->
                                                viewModel.deleteFlashcard(cardId)
                                            },
                                            onNotify = { msg, isWarn ->
                                                activeBanner = IosBannerData(
                                                    title = "Clases",
                                                    message = msg,
                                                    isWarning = isWarn
                                                )
                                            }
                                        )
                                    } else {
                                        CoursesScreen(
                                            courses = courses,
                                            sessions = sessions,
                                            tasks = tasks,
                                            resources = resources,
                                            flashcards = flashcards,
                                            currentUserId = currentUserId,
                                            courseCoverVersions = courseCoverVersions,
                                            onOpenCourse = { c, tab ->
                                                openedCourseInitialTab = tab
                                                openedCourseId = c.id
                                            },
                                            onEditCourse = { c ->
                                                editingCourse = c
                                                showCourseSheet = true
                                            },
                                            onToggleArchiveCourse = { c ->
                                                viewModel.toggleCourseArchived(c)
                                            },
                                            onDeleteCourse = { viewModel.deleteCourse(it) },
                                            onAddCourseClick = {
                                                editingCourse = null
                                                showCourseSheet = true
                                            }
                                        )
                                    }
                                }

                                NubeTab.STATS -> StatsScreen(
                                    courses = courses,
                                    sessions = sessions,
                                    tasks = tasks,
                                    currentUserId = currentUserId,
                                    coverResetVersion = coverResetVersion,
                                    onNotifyFeedback = { msg ->
                                        val isWarn = msg.contains("no se pudo", ignoreCase = true) ||
                                            msg.contains("error", ignoreCase = true)
                                        activeBanner = IosBannerData(
                                            title = "Archivo",
                                            message = msg,
                                            isWarning = isWarn
                                        )
                                    }
                                )

                                NubeTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    avatarVersion = avatarVersion,
                                    bannerVersion = bannerVersion,
                                    coursesCount = courses.size,
                                    tasksCount = tasks.size,
                                    doneTasksCount = tasks.count { it.done },
                                    pendingTasksCount = pendingTasksCount,
                                    classesTodayCount = classesTodayCount,
                                    pastYearTasksCount = pastYearTasks.size,
                                    onDeletePastYearsData = {
                                        LocalPhotoStorage.clearAllPastArchiveCovers(context, currentUserId, currentYear)
                                        ArchiveCoverPrefs.clearPastYears(context, currentUserId, currentYear)
                                        coverResetVersion++
                                        viewModel.deletePastYearsTasks(pastYearTasks.map { it.id })
                                    },
                                    onPhotosChanged = { avatarChanged, bannerChanged ->
                                        if (avatarChanged) avatarVersion++
                                        if (bannerChanged) bannerVersion++
                                    },
                                    onSaveProfile = { name, career, semester, birthday, windowTitle, avatarIdx ->
                                        viewModel.saveProfileDetails(
                                            name, career, semester, birthday, windowTitle, avatarIdx
                                        )
                                    },
                                    onUpdateFont = { viewModel.updateFont(it) },
                                    customFontName = customFontName,
                                    customFontFamily = customFontFamily,
                                    onCustomFontImported = {
                                        customFontVersion++
                                    },
                                    onUpdateAppearance = { theme, mode ->
                                        viewModel.updateAppearance(theme, mode)
                                    },
                                    onUpdateReminders = { enabled, hour, minute, classMins ->
                                        viewModel.updateReminders(enabled, hour, minute, classMins)
                                    },
                                    onNotifyFeedback = { msg ->
                                        val isWarn = msg.contains("no se pudo", ignoreCase = true) ||
                                            msg.contains("activa las", ignoreCase = true)
                                        activeBanner = IosBannerData(
                                            title = if (msg.contains("prueba", ignoreCase = true) ||
                                                msg.contains("notificación", ignoreCase = true)
                                            ) "Recordatorio" else "Nube",
                                            message = msg,
                                            isWarning = isWarn
                                        )
                                    },
                                    onSignOut = {
                                        signOut(
                                            credentialManager = credentialManager,
                                            scope = scope
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showProfileEditSheet) {
                ProfileEditSheet(
                    profile = profile,
                    avatarVersion = avatarVersion,
                    bannerVersion = bannerVersion,
                    onPhotosChanged = { avatarChanged, bannerChanged ->
                        if (avatarChanged) avatarVersion++
                        if (bannerChanged) bannerVersion++
                    },
                    onDismiss = { showProfileEditSheet = false },
                    onSave = { name, career, semester, birthday, windowTitle, avatarIdx ->
                        viewModel.saveProfileDetails(
                            name, career, semester, birthday, windowTitle, avatarIdx
                        )
                        showProfileEditSheet = false
                    }
                )
            }

            if (showTaskSheet) {
                TaskEditorSheet(
                    editing = editingTask,
                    courses = courses,
                    preselectedCourse = taskPreselectedCourse,
                    onDismiss = {
                        showTaskSheet = false
                        taskPreselectedCourse = null
                    },
                    onSave = { id, title, notes, courseId, courseName, color, due, dueTime, estMins, subtasks, iconId, emoji, prio, kind, done ->
                        viewModel.saveTask(
                            id, title, notes, courseId, courseName, color,
                            due, dueTime, estMins, subtasks, iconId, emoji, prio, kind, done
                        )
                    },
                    onDelete = { viewModel.deleteTask(it) }
                )
            }

            if (showSessionSheet) {
                SessionEditorSheet(
                    editing = editingSession,
                    defaultDay = selectedScheduleDay,
                    courses = courses,
                    existingSessions = sessions,
                    onDismiss = { showSessionSheet = false },
                    onSave = { id, courseId, courseName, room, color, iconId, emoji, days, start, end, syncCourse ->
                        viewModel.saveSession(
                            id, courseId, courseName, room, color, iconId, emoji, days, start, end, syncCourse
                        )
                    },
                    onDelete = { viewModel.deleteSession(it) }
                )
            }

            if (showCourseSheet) {
                CourseEditorSheet(
                    editing = editingCourse,
                    existingCourses = courses,
                    existingSessions = sessions,
                    onDismiss = { showCourseSheet = false },
                    onSave = { id, name, prof, room, color, icon, emoji, syncSched, days, start, end ->
                        viewModel.saveCourse(
                            id, name, prof, room, color, icon, emoji, syncSched, days, start, end
                        )
                    },
                    onDelete = { viewModel.deleteCourse(it) }
                )
            }

            // Fluid iOS-style top drop-down notification banner overlay
            IosNotificationBanner(
                banner = activeBanner,
                onDismiss = { activeBanner = null },
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun MinimalPastelBottomBar(
    currentTab: NubeTab,
    borderColor: androidx.compose.ui.graphics.Color,
    onSelectTab: (NubeTab) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(thickness = 1.dp, color = borderColor.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NubeTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    val label = stringResource(tab.labelRes)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = { onSelectTab(tab) }
                            )
                            .testTag("nav_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                contentDescription = label,
                                tint = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(23.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 16.dp else 4.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) LocalNubeColors.current.secondaryAccent
                                        else androidx.compose.ui.graphics.Color.Transparent
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
