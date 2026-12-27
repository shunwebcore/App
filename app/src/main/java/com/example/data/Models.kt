package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class PastelThemeId(val label: String) {
    MINT("Verde"),
    LAVENDER("Morado"),
    YELLOW("Amarillo"),
    BLUE("Azul"),
    RED("Rojo"),
    PINK("Rosa"),
    ORANGE("Naranja"),
    MONO("B & N");

    companion object {
        fun fromRaw(raw: String?): PastelThemeId =
            entries.firstOrNull { it.name == raw } ?: MINT
    }
}

enum class DarkModePref(val label: String) {
    LIGHT("Claro"),
    DARK("Oscuro"),
    SYSTEM("Sistema");

    companion object {
        fun fromRaw(raw: String?): DarkModePref =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class AppFontId(val label: String, val subtitle: String) {
    SYSTEM("Predeterminada", "Del sistema"),
    FREDOKA("Fredoka", "Tierna y pop"),
    QUICKSAND("Quicksand", "Suave y pastel"),
    BASKERVILLE("Baskerville", "Clásica editorial"),
    CUSTOM("Importar", "Desde tus archivos");

    companion object {
        fun fromRaw(raw: String?): AppFontId =
            entries.firstOrNull { it.name == raw } ?: QUICKSAND
    }
}

enum class PastelColorId(val label: String) {
    BLUE("Azul"),
    PINK("Rosa"),
    LAVENDER("Lavanda"),
    MINT("Menta"),
    PEACH("Durazno"),
    LEMON("Crema");

    companion object {
        fun fromRaw(raw: String?): PastelColorId =
            entries.firstOrNull { it.name == raw } ?: BLUE
    }
}

enum class CourseIconId(val label: String) {
    BOOK("Lectura"),
    MATH("Números"),
    SCIENCE("Ciencia"),
    CODE("Código"),
    ART("Arte"),
    LANG("Idioma"),
    MUSIC("Música"),
    HISTORY("Historia"),
    GLOBE("Geografía"),
    PSYCH("Mente"),
    LAW("Derecho"),
    SPORTS("Deporte"),
    BIO("Biología"),
    CAMERA("Cine"),
    DESIGN("Diseño"),
    ECONOMY("Economía");

    companion object {
        fun fromRaw(raw: String?): CourseIconId =
            entries.firstOrNull { it.name == raw } ?: BOOK
    }
}

enum class TaskPriority(val label: String, val sortOrder: Int) {
    HIGH("Alta", 0),
    MEDIUM("Media", 1),
    LOW("Baja", 2);

    companion object {
        fun fromRaw(raw: String?): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MEDIUM
    }
}

enum class TaskKind(val label: String) {
    HOMEWORK("Tarea"),
    EXAM("Examen"),
    ESSAY("Ensayo"),
    PROJECT("Proyecto"),
    READING("Lectura");

    companion object {
        fun fromRaw(raw: String?): TaskKind =
            entries.firstOrNull { it.name == raw } ?: HOMEWORK
    }
}

enum class TaskIconId(val label: String) {
    SPARKLE("Brillo"),
    BOOK("Libro"),
    PENCIL("Lápiz"),
    LAPTOP("Laptop"),
    SCIENCE("Ciencia"),
    ART("Arte"),
    MUSIC("Música"),
    FLAG("Bandera"),
    STAR("Estrella"),
    BULB("Idea"),
    MATH("Mates"),
    GLOBE("Mundo"),
    CAMERA("Foto"),
    CLOCK("Reloj"),
    HEART("Corazón"),
    COFFEE("Café");

    companion object {
        fun fromRaw(raw: String?): TaskIconId =
            entries.firstOrNull { it.name == raw } ?: SPARKLE
    }
}

@Keep
@IgnoreExtraProperties
data class SubtaskItem(
    val id: String = "",
    val title: String = "",
    val done: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Estudiante",
    val email: String = "",
    val career: String = "",
    val semester: String = "",
    val birthday: String = "",
    val windowTitle: String = "",
    val fontId: String = AppFontId.QUICKSAND.name,
    val avatarIndex: Int = 0,
    val themeId: String = PastelThemeId.PINK.name,
    val darkMode: String = DarkModePref.LIGHT.name,
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderHour: Int = 8,
    val dailyReminderMinute: Int = 0,
    val classReminderMinutes: Int = 15,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedTheme: PastelThemeId get() = PastelThemeId.fromRaw(themeId)
    val resolvedDarkMode: DarkModePref get() = DarkModePref.fromRaw(darkMode)
    val resolvedFont: AppFontId get() = AppFontId.fromRaw(fontId)
    val resolvedWindowTitle: String get() = "Perfil"
}

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val professor: String = "",
    val room: String = "",
    val colorId: String = PastelColorId.BLUE.name,
    val iconId: String = CourseIconId.BOOK.name,
    val emoji: String = "",
    val archived: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedColor: PastelColorId get() = PastelColorId.fromRaw(colorId)
    val resolvedIcon: CourseIconId get() = CourseIconId.fromRaw(iconId)
}

enum class ResourceKind(val label: String) {
    LINK("Enlace"),
    FILE("Archivo");

    companion object {
        fun fromRaw(raw: String?): ResourceKind =
            entries.firstOrNull { it.name == raw } ?: LINK
    }
}

@Keep
@IgnoreExtraProperties
data class CourseResource(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val title: String = "",
    val kind: String = ResourceKind.LINK.name,
    val url: String = "",
    val fileName: String = "",
    val mimeType: String = "",
    val sizeBytes: Long = 0L,
    val localFileName: String = "",
    val extractedText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedKind: ResourceKind get() = ResourceKind.fromRaw(kind)
}

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val sourceResourceId: String = "",
    val front: String = "",
    val back: String = "",
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val room: String = "",
    val colorId: String = PastelColorId.BLUE.name,
    val iconId: String = CourseIconId.BOOK.name,
    val emoji: String = "",
    val dayOfWeek: Int = 1, // 1 = Lunes .. 7 = Domingo
    val startMinute: Int = 480, // 08:00
    val endMinute: Int = 540,   // 09:00
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedColor: PastelColorId get() = PastelColorId.fromRaw(colorId)
    val resolvedIcon: CourseIconId get() = CourseIconId.fromRaw(iconId)
    val durationMinutes: Int get() = (endMinute - startMinute).coerceAtLeast(0)
}

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val notes: String = "",
    val courseId: String = "",
    val courseName: String = "",
    val colorId: String = PastelColorId.PINK.name,
    val dueDateMillis: Long = 0L,
    val dueTimeMinutes: Int = -1, // -1 = sin hora específica, 0..1439 = min desde medianoche
    val estimatedMinutes: Int = 0, // lapso disponible para hacerla (0 = sin definir)
    val subtasks: List<SubtaskItem> = emptyList(),
    val iconId: String = TaskIconId.SPARKLE.name,
    val emoji: String = "",
    val priority: String = TaskPriority.MEDIUM.name,
    val taskKind: String = TaskKind.HOMEWORK.name,
    val done: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedColor: PastelColorId get() = PastelColorId.fromRaw(colorId)
    val resolvedPriority: TaskPriority get() = TaskPriority.fromRaw(priority)
    val resolvedKind: TaskKind get() = TaskKind.fromRaw(taskKind)
    val resolvedIcon: TaskIconId get() = TaskIconId.fromRaw(iconId)
}
