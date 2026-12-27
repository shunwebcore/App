package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object LocalPhotoStorage {
    private const val AVATAR_FILE = "nube_profile_avatar.jpg"
    private const val BANNER_FILE = "nube_profile_banner.jpg"
    private const val ARCHIVE_COVER_PREFIX = "nube_archive_cover_"
    private const val COURSE_COVER_PREFIX = "nube_course_cover_"
    private const val MAX_AVATAR_DIM = 840
    private const val MAX_BANNER_DIM = 1280
    private const val MAX_COVER_DIM = 960

    fun avatarFile(context: Context): File = File(context.filesDir, AVATAR_FILE)
    fun bannerFile(context: Context): File = File(context.filesDir, BANNER_FILE)

    private fun safeUserSegment(userId: String): String =
        userId.replace(Regex("[^A-Za-z0-9_-]"), "").ifBlank { "local" }

    fun archiveCoverFile(context: Context, userId: String, year: Int): File =
        File(context.filesDir, "${ARCHIVE_COVER_PREFIX}${safeUserSegment(userId)}_$year.jpg")

    fun courseCoverFile(context: Context, userId: String, courseId: String): File =
        File(context.filesDir, "${COURSE_COVER_PREFIX}${safeUserSegment(userId)}_${safeUserSegment(courseId)}.jpg")

    fun existingAvatarFile(context: Context): File? =
        avatarFile(context).takeIf { it.exists() && it.length() > 0L }

    fun existingBannerFile(context: Context): File? =
        bannerFile(context).takeIf { it.exists() && it.length() > 0L }

    fun existingArchiveCoverFile(context: Context, userId: String, year: Int): File? =
        archiveCoverFile(context, userId, year).takeIf { it.exists() && it.length() > 0L }

    fun existingCourseCoverFile(context: Context, userId: String, courseId: String): File? =
        courseCoverFile(context, userId, courseId).takeIf { it.exists() && it.length() > 0L }

    suspend fun saveAvatar(context: Context, uri: Uri): Boolean =
        saveResizedImage(context, uri, avatarFile(context), MAX_AVATAR_DIM)

    suspend fun saveBanner(context: Context, uri: Uri): Boolean =
        saveResizedImage(context, uri, bannerFile(context), MAX_BANNER_DIM)

    suspend fun saveArchiveCover(context: Context, userId: String, year: Int, uri: Uri): Boolean =
        saveResizedImage(context, uri, archiveCoverFile(context, userId, year), MAX_COVER_DIM)

    suspend fun saveCourseCover(context: Context, userId: String, courseId: String, uri: Uri): Boolean =
        saveResizedImage(context, uri, courseCoverFile(context, userId, courseId), MAX_COVER_DIM)

    fun clearAvatar(context: Context) {
        avatarFile(context).delete()
    }

    fun clearBanner(context: Context) {
        bannerFile(context).delete()
    }

    fun clearArchiveCover(context: Context, userId: String, year: Int) {
        archiveCoverFile(context, userId, year).delete()
    }

    fun clearCourseCover(context: Context, userId: String, courseId: String) {
        courseCoverFile(context, userId, courseId).delete()
    }

    fun clearAllPastArchiveCovers(context: Context, userId: String, currentYear: Int) {
        val prefix = "${ARCHIVE_COVER_PREFIX}${safeUserSegment(userId)}_"
        context.filesDir.listFiles()?.forEach { file ->
            if (file.name.startsWith(prefix) && file.name.endsWith(".jpg")) {
                val yearStr = file.name.removePrefix(prefix).removeSuffix(".jpg")
                val y = yearStr.toIntOrNull()
                if (y != null && y < currentYear) {
                    file.delete()
                }
            }
        }
    }

    private suspend fun saveResizedImage(
        context: Context,
        uri: Uri,
        dest: File,
        maxDimension: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val tempFile = File(context.filesDir, "${dest.name}.tmp")
        try {
            val bitmap = decodeBitmapWithOrientation(context, uri, maxDimension)
                ?: return@withContext false

            val longest = maxOf(bitmap.width, bitmap.height)
            val scaled = if (longest > maxDimension) {
                val scale = maxDimension.toFloat() / longest.toFloat()
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                bitmap
            }

            val saved = FileOutputStream(tempFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (scaled !== bitmap) scaled.recycle()
            bitmap.recycle()

            if (!saved || !tempFile.exists() || tempFile.length() == 0L) {
                tempFile.delete()
                return@withContext false
            }

            if (dest.exists()) dest.delete()
            if (!tempFile.renameTo(dest)) {
                tempFile.copyTo(dest, overwrite = true)
                tempFile.delete()
            }
            true
        } catch (_: Exception) {
            tempFile.delete()
            false
        }
    }

    private fun decodeBitmapWithOrientation(
        context: Context,
        uri: Uri,
        maxDimension: Int
    ): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val longest = maxOf(w, h)
                if (longest > maxDimension) {
                    val scale = maxDimension.toFloat() / longest.toFloat()
                    decoder.setTargetSize(
                        (w * scale).toInt().coerceAtLeast(1),
                        (h * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        }

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        val longest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        while (longest / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }
}
