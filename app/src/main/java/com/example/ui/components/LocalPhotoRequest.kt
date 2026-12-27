package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import coil.request.ImageRequest
import java.io.File

/**
 * Builds a Coil ImageRequest for a local file with version-keyed caching so
 * overwritten avatar/banner photos refresh immediately without breaking the file path.
 */
@Composable
fun rememberLocalPhotoRequest(file: File?, version: Int): ImageRequest? {
    val context = LocalContext.current
    val path = file?.absolutePath
    val stamp = file?.lastModified() ?: 0L
    return remember(path, version, stamp) {
        if (path == null) null
        else {
            val cacheKey = "${path}_${version}_${stamp}"
            ImageRequest.Builder(context)
                .data(File(path))
                .memoryCacheKey(cacheKey)
                .diskCacheKey(cacheKey)
                .crossfade(true)
                .build()
        }
    }
}
