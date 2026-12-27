package com.example.data

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Local storage helper for importing user-supplied .ttf / .otf font files
 * via the zero-permission Android document picker (ACTION_OPEN_DOCUMENT).
 */
object CustomFontStorage {
    private const val PREFS_NAME = "nube_custom_font_prefs"
    private const val KEY_FONT_NAME = "custom_font_display_name"
    private const val KEY_FONT_FILE = "custom_font_file_name"
    private const val MAX_FONT_BYTES = 12L * 1024L * 1024L // 12 MB safety cap

    private fun fontsDir(context: Context): File =
        File(context.filesDir, "custom_fonts").apply { mkdirs() }

    fun getSavedDisplayName(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val fileName = prefs.getString(KEY_FONT_FILE, null) ?: return null
        val file = File(fontsDir(context), fileName)
        if (!file.exists() || file.length() == 0L) return null
        return prefs.getString(KEY_FONT_NAME, null)?.takeIf { it.isNotBlank() } ?: "Fuente importada"
    }

    fun loadCustomFontFamily(context: Context): FontFamily? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val fileName = prefs.getString(KEY_FONT_FILE, null) ?: return null
        val file = File(fontsDir(context), fileName)
        if (!file.exists() || file.length() == 0L) return null
        return runCatching {
            val typeface = Typeface.createFromFile(file)
            if (typeface != null) FontFamily(typeface) else null
        }.getOrNull()
    }

    suspend fun importFont(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val rawName = queryDisplayName(context, uri) ?: "mi_fuente.ttf"
            val lower = rawName.lowercase()
            val extension = when {
                lower.endsWith(".otf") -> "otf"
                lower.endsWith(".ttf") -> "ttf"
                lower.endsWith(".ttc") -> "ttc"
                else -> "ttf"
            }

            val dir = fontsDir(context)
            val tempFile = File(dir, "pending_font.$extension")
            val input = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalStateException("No se pudo abrir el archivo"))

            var totalBytes = 0L
            input.use { src ->
                FileOutputStream(tempFile).use { dst ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = src.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_FONT_BYTES) {
                            tempFile.delete()
                            return@withContext Result.failure(
                                IllegalArgumentException("El archivo es muy grande (máx. 12 MB)")
                            )
                        }
                        dst.write(buffer, 0, read)
                    }
                }
            }

            if (totalBytes < 128L) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalArgumentException("El archivo no es una fuente válida")
                )
            }

            // Validate the typeface before replacing the previous font
            val validated = runCatching { Typeface.createFromFile(tempFile) }.getOrNull()
            if (validated == null || validated === Typeface.DEFAULT) {
                // On some devices createFromFile returns Typeface.DEFAULT silently for invalid files
                // Double-check OpenType/TrueType magic bytes
                val header = tempFile.inputStream().use { s ->
                    val b = ByteArray(4)
                    if (s.read(b) == 4) b else null
                }
                val isValidMagic = header != null && (
                    // TTF 0x00010000
                    (header[0] == 0x00.toByte() && header[1] == 0x01.toByte() && header[2] == 0x00.toByte() && header[3] == 0x00.toByte()) ||
                        // OTF "OTTO"
                        (header[0] == 'O'.code.toByte() && header[1] == 'T'.code.toByte() && header[2] == 'T'.code.toByte() && header[3] == 'O'.code.toByte()) ||
                        // TTC "ttcf"
                        (header[0] == 't'.code.toByte() && header[1] == 't'.code.toByte() && header[2] == 'c'.code.toByte() && header[3] == 'f'.code.toByte()) ||
                        // Apple TTF "true"
                        (header[0] == 't'.code.toByte() && header[1] == 'r'.code.toByte() && header[2] == 'u'.code.toByte() && header[3] == 'e'.code.toByte())
                    )
                if (!isValidMagic) {
                    tempFile.delete()
                    return@withContext Result.failure(
                        IllegalArgumentException("Selecciona un archivo de fuente .ttf o .otf válido")
                    )
                }
            }

            // Clean old files and rename into place
            val finalName = "user_font_${System.currentTimeMillis()}.$extension"
            val finalFile = File(dir, finalName)
            dir.listFiles()?.forEach { f ->
                if (f != tempFile && f.name.startsWith("user_font_")) {
                    f.delete()
                }
            }
            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }

            val cleanTitle = rawName
                .substringBeforeLast('.')
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
                .ifBlank { "Fuente personalizada" }
                .take(36)

            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_FONT_FILE, finalName)
                .putString(KEY_FONT_NAME, cleanTitle)
                .apply()

            Result.success(cleanTitle)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
    }
}
