package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class ImportedCourseFile(
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val localFileName: String,
    val extractedText: String
)

object CourseFileStorage {
    private const val DIR_NAME = "nube_course_files"
    private const val MAX_FILE_BYTES = 25L * 1024L * 1024L // 25 MB safety limit
    private const val MAX_TEXT_PREVIEW_CHARS = 7500

    private fun safeSegment(raw: String): String =
        raw.replace(Regex("[^A-Za-z0-9_.-]"), "_").ifBlank { "file" }

    private fun baseDir(context: Context): File =
        File(context.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    fun fileFor(context: Context, localFileName: String): File? {
        if (localFileName.isBlank()) return null
        val sanitized = File(localFileName).name
        if (sanitized.isBlank() || sanitized == "." || sanitized == "..") return null
        return File(baseDir(context), sanitized).takeIf { it.exists() && it.length() > 0L }
    }

    fun deleteLocalFile(context: Context, localFileName: String) {
        fileFor(context, localFileName)?.delete()
    }

    suspend fun importDocument(
        context: Context,
        userId: String,
        courseId: String,
        uri: Uri
    ): Result<ImportedCourseFile> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        try {
            val resolver = context.contentResolver
            var displayName = "archivo"
            var reportedSize = 0L
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (nameIdx >= 0) {
                            cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                        }
                        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                            reportedSize = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                        }
                    }
                }

            val mimeType = resolver.getType(uri)
                ?: MimeTypeMap.getSingleton()
                    .getMimeTypeFromExtension(displayName.substringAfterLast('.', "").lowercase())
                ?: "application/octet-stream"

            if (reportedSize > MAX_FILE_BYTES) {
                return@withContext Result.failure(IllegalArgumentException("El archivo supera el límite de 25 MB."))
            }

            val ext = displayName.substringAfterLast('.', "").take(10)
            val suffix = if (ext.isNotBlank() && ext.all { it.isLetterOrDigit() }) ".$ext" else ""
            val localFileName = "${safeSegment(userId).take(12)}_${safeSegment(courseId).take(12)}_${UUID.randomUUID().toString().take(8)}$suffix"
            val destFile = File(baseDir(context), localFileName)
            tempFile = File(baseDir(context), "$localFileName.tmp")

            var totalCopied = 0L
            val opened = resolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalStateException("No se pudo abrir el archivo seleccionado."))

            opened.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalCopied += read
                        if (totalCopied > MAX_FILE_BYTES) {
                            throw IllegalArgumentException("El archivo supera el límite de 25 MB.")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }

            val finalized = tempFile
            if (finalized == null || !finalized.exists() || finalized.length() == 0L) {
                finalized?.delete()
                return@withContext Result.failure(IllegalStateException("El archivo está vacío."))
            }
            if (destFile.exists()) destFile.delete()
            if (!finalized.renameTo(destFile)) {
                finalized.copyTo(destFile, overwrite = true)
                finalized.delete()
            }

            val extracted = extractReadableText(destFile, displayName, mimeType)

            Result.success(
                ImportedCourseFile(
                    displayName = displayName.take(120),
                    mimeType = mimeType.take(80),
                    sizeBytes = totalCopied,
                    localFileName = localFileName.take(160),
                    extractedText = extracted.take(MAX_TEXT_PREVIEW_CHARS)
                )
            )
        } catch (e: Exception) {
            tempFile?.delete()
            Result.failure(e)
        }
    }

    suspend fun readTextFromUri(context: Context, uri: Uri): Result<Pair<String, String>> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                var displayName = "notas.txt"
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) c.getString(idx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    }
                }
                val mime = resolver.getType(uri).orEmpty()
                val isTextLike = isTextFile(displayName, mime)
                if (!isTextLike) {
                    return@withContext Result.success(displayName to "")
                }
                val text = resolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                    val chars = CharArray(MAX_TEXT_PREVIEW_CHARS)
                    val read = reader.read(chars)
                    if (read > 0) String(chars, 0, read) else ""
                } ?: ""
                Result.success(displayName to text.trim())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun isTextFile(fileName: String, mimeType: String): Boolean {
        val lowerName = fileName.lowercase()
        val lowerMime = mimeType.lowercase()
        return lowerMime.startsWith("text/") ||
            lowerMime.contains("csv") ||
            lowerMime.contains("json") ||
            lowerMime.contains("xml") ||
            listOf(".txt", ".md", ".csv", ".tsv", ".notes", ".rtf").any { lowerName.endsWith(it) }
    }

    private fun extractReadableText(file: File, fileName: String, mimeType: String): String {
        if (!isTextFile(fileName, mimeType)) return ""
        return try {
            file.bufferedReader(Charsets.UTF_8).use { reader ->
                val chars = CharArray(MAX_TEXT_PREVIEW_CHARS)
                val read = reader.read(chars)
                if (read > 0) String(chars, 0, read).trim() else ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${(bytes / 1024.0).toInt()} KB"
            else -> String.format(java.util.Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }

    fun normalizeSafeUrl(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val candidate = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
        val parsed = Uri.parse(candidate)
        val scheme = parsed.scheme?.lowercase()
        val host = parsed.host
        return if ((scheme == "http" || scheme == "https") && !host.isNullOrBlank() && host.contains('.')) {
            candidate.take(500)
        } else {
            null
        }
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        val safe = normalizeSafeUrl(url) ?: return false
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safe)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openLocalFile(context: Context, resource: CourseResource): Boolean {
        val file = fileFor(context, resource.localFileName) ?: return false
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, resource.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
