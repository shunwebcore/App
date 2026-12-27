package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.ArchiveCoverColor
import com.example.data.ArchiveCoverPattern
import com.example.data.ArchiveCoverStyle
import com.example.data.DateTimeUtils
import com.example.data.LocalPhotoStorage
import com.example.data.StudyTask
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.StatsPastelColors
import kotlinx.coroutines.launch
import java.io.File

/**
 * Cute stitched notebook / binder card matching the reference aesthetic:
 * - Pastel patterned cover OR user-uploaded custom image
 * - Right-edge stitched clasp strap with snap button
 * - Floating white dashed-stitch label band with title, count, and edit button
 */
@Composable
fun ArchiveBinderCard(
    year: Int,
    tasksCount: Int,
    isCurrentYear: Boolean,
    style: ArchiveCoverStyle,
    coverModel: Any?,
    onOpen: () -> Unit,
    onEditCover: () -> Unit,
    modifier: Modifier = Modifier,
    compactPreview: Boolean = false
) {
    val extra = LocalNubeColors.current
    val isDark = extra.isDark
    val borderColor = if (isDark) style.color.borderDark else style.color.borderLight
    val baseColor = if (isDark) style.color.baseDark else style.color.baseLight
    val patternColor = if (isDark) style.color.patternDark else style.color.patternLight
    val labelBandBg = extra.binderLabelBg
    val stitchColor = extra.binderStitch
    val titleInk = extra.binderTitleInk
    val subtitleInk = extra.binderSubtitleInk
    val claspBg = extra.binderClaspBg
    val snapColor = extra.binderSnap

    val cardShape = RoundedCornerShape(if (compactPreview) 14.dp else 18.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.76f)
            .clip(cardShape)
            .then(
                if (!compactPreview) {
                    Modifier
                        .clickable(onClick = onOpen)
                        .testTag("archive_binder_card_$year")
                } else {
                    Modifier
                }
            ),
        shape = cardShape,
        color = baseColor,
        border = BorderStroke(if (compactPreview) 1.2.dp else 1.4.dp, borderColor),
        shadowElevation = if (compactPreview) 1.dp else 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Cover Background: Custom Image OR Pastel Pattern Canvas
            if (coverModel != null) {
                AsyncImage(
                    model = coverModel,
                    contentDescription = "Portada del año $year",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                ArchivePatternCanvas(
                    baseColor = baseColor,
                    patternColor = patternColor,
                    pattern = style.pattern,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 2. Subtle top-left status tag (Actual / Archivo)
            if (!compactPreview) {
                Surface(
                    shape = CircleShape,
                    color = labelBandBg.copy(alpha = 0.9f),
                    border = BorderStroke(0.8.dp, stitchColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = if (isCurrentYear) "Actual" else "Archivo",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isCurrentYear) {
                            extra.accentInk
                        } else {
                            subtitleInk
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }

            // 3. Signature Right-Edge Stitched Clasp Strap with Snap Button
            BinderClaspStrap(
                claspBg = claspBg,
                snapColor = snapColor,
                borderColor = borderColor,
                stitchColor = stitchColor,
                compact = compactPreview,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(bottom = if (compactPreview) 24.dp else 30.dp)
            )

            // 4. Floating Bottom White Stitched Label Band
            val bandBottomPad = if (compactPreview) 10.dp else 14.dp
            val bandHeight = if (compactPreview) 48.dp else 64.dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = bandBottomPad)
                    .fillMaxWidth()
                    .height(bandHeight)
                    .background(labelBandBg)
                    .drawWithContent {
                        drawContent()
                        val dash = PathEffect.dashPathEffect(floatArrayOf(11f, 7f), 0f)
                        val strokeW = 1.15.dp.toPx()
                        // Top dashed stitch
                        drawLine(
                            color = stitchColor,
                            start = Offset(0f, strokeW / 2f + 3.dp.toPx()),
                            end = Offset(size.width, strokeW / 2f + 3.dp.toPx()),
                            strokeWidth = strokeW,
                            pathEffect = dash
                        )
                        // Bottom dashed stitch
                        val by = size.height - strokeW / 2f - 3.dp.toPx()
                        drawLine(
                            color = stitchColor,
                            start = Offset(0f, by),
                            end = Offset(size.width, by),
                            strokeWidth = strokeW,
                            pathEffect = dash
                        )
                        // Subtle crisp outer top & bottom edges
                        drawLine(
                            color = borderColor.copy(alpha = 0.65f),
                            start = Offset(0f, 0.5f),
                            end = Offset(size.width, 0.5f),
                            strokeWidth = 0.9.dp.toPx()
                        )
                        drawLine(
                            color = borderColor.copy(alpha = 0.65f),
                            start = Offset(0f, size.height - 0.5f),
                            end = Offset(size.width, size.height - 0.5f),
                            strokeWidth = 0.9.dp.toPx()
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (compactPreview) 9.dp else 12.dp,
                            end = if (compactPreview) 4.dp else 2.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = style.displayTitle(),
                            style = if (compactPreview) {
                                MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            },
                            color = titleInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Registros: $tasksCount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = if (compactPreview) 8.5.sp else 10.sp
                            ),
                            color = subtitleInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!compactPreview) {
                        IconButton(
                            onClick = onEditCover,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("edit_archive_cover_$year")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.2.dp, stitchColor.copy(alpha = 0.85f)),
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Personalizar portada de $year",
                                        tint = subtitleInk,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BinderClaspStrap(
    claspBg: Color,
    snapColor: Color,
    borderColor: Color,
    stitchColor: Color,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val strapW = if (compact) 38.dp else 54.dp
    val strapH = if (compact) 26.dp else 36.dp
    val shape = RoundedCornerShape(topStart = strapH / 2, bottomStart = strapH / 2)

    Box(
        modifier = modifier
            .width(strapW)
            .height(strapH)
            .clip(shape)
            .background(claspBg)
            .border(1.1.dp, borderColor.copy(alpha = 0.85f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = if (compact) 3.dp.toPx() else 3.8.dp.toPx()
            val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 4.5f), 0f)
            // Dashed inner stitch curve along strap
            drawRoundRect(
                color = stitchColor,
                topLeft = Offset(inset, inset),
                size = Size(size.width + inset * 2f, size.height - inset * 2f),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                style = Stroke(width = 1.dp.toPx(), pathEffect = dash)
            )
            // Circular snap button
            val radius = if (compact) 7.dp.toPx() else 9.5.dp.toPx()
            val cx = if (compact) 14.dp.toPx() else 19.dp.toPx()
            val cy = size.height / 2f
            drawCircle(
                color = snapColor,
                radius = radius,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = borderColor.copy(alpha = 0.78f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )
            // Subtle inner recessed button slot
            drawLine(
                color = stitchColor.copy(alpha = 0.9f),
                start = Offset(cx - radius * 0.36f, cy),
                end = Offset(cx + radius * 0.36f, cy),
                strokeWidth = 1.5.dp.toPx()
            )
        }
    }
}

@Composable
fun ArchivePatternCanvas(
    baseColor: Color,
    patternColor: Color,
    pattern: ArchiveCoverPattern,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRect(color = baseColor)
        when (pattern) {
            ArchiveCoverPattern.SOLID -> Unit

            ArchiveCoverPattern.GINGHAM -> {
                val cell = 18.dp.toPx()
                val stripeColor = patternColor.copy(alpha = 0.58f)
                var x = 0f
                var col = 0
                while (x < size.width) {
                    if (col % 2 == 0) {
                        drawRect(
                            color = stripeColor,
                            topLeft = Offset(x, 0f),
                            size = Size(cell, size.height)
                        )
                    }
                    x += cell
                    col++
                }
                var y = 0f
                var row = 0
                while (y < size.height) {
                    if (row % 2 == 0) {
                        drawRect(
                            color = stripeColor,
                            topLeft = Offset(0f, y),
                            size = Size(size.width, cell)
                        )
                    }
                    y += cell
                    row++
                }
            }

            ArchiveCoverPattern.DOTS -> {
                val step = 22.dp.toPx()
                val dotRadius = 3.2.dp.toPx()
                var y = step / 2f
                var row = 0
                while (y < size.height + step) {
                    val xOffset = if (row % 2 == 1) step / 2f else 0f
                    var x = xOffset + step / 2f - step
                    while (x < size.width + step) {
                        drawCircle(
                            color = patternColor.copy(alpha = 0.78f),
                            radius = dotRadius,
                            center = Offset(x, y)
                        )
                        x += step
                    }
                    y += step
                    row++
                }
            }

            ArchiveCoverPattern.HEARTS -> {
                val step = 26.dp.toPx()
                val hs = 4.6.dp.toPx()
                var y = step * 0.6f
                var row = 0
                while (y < size.height + step) {
                    val xOffset = if (row % 2 == 1) step / 2f else 0f
                    var x = xOffset + step * 0.5f - step
                    while (x < size.width + step) {
                        val p = Path().apply {
                            moveTo(x, y + hs * 0.65f)
                            cubicTo(
                                x - hs * 1.1f, y - hs * 0.05f,
                                x - hs * 0.65f, y - hs * 0.9f,
                                x, y - hs * 0.35f
                            )
                            cubicTo(
                                x + hs * 0.65f, y - hs * 0.9f,
                                x + hs * 1.1f, y - hs * 0.05f,
                                x, y + hs * 0.65f
                            )
                            close()
                        }
                        drawPath(path = p, color = patternColor.copy(alpha = 0.85f))
                        x += step
                    }
                    y += step
                    row++
                }
            }
        }
    }
}

/**
 * Customization modal allowing users to pick pastel cover colors, cute patterns,
 * an optional custom title, or upload ANY custom image from the gallery (Photo Picker).
 */
@Composable
fun ArchiveCoverEditorDialog(
    year: Int,
    userId: String,
    tasksCount: Int,
    isCurrentYear: Boolean,
    initialStyle: ArchiveCoverStyle,
    existingCoverFile: File?,
    coverVersion: Int,
    onDismiss: () -> Unit,
    onSaved: (newStyle: ArchiveCoverStyle, photoChanged: Boolean) -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalNubeColors.current
    val isDark = extra.isDark

    var selectedColor by remember { mutableStateOf(initialStyle.color) }
    var selectedPattern by remember { mutableStateOf(initialStyle.pattern) }
    var customTitle by remember { mutableStateOf(initialStyle.customTitle) }
    var draftImageUri by remember { mutableStateOf<Uri?>(null) }
    var removeExistingPhoto by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val existingRequest = rememberLocalPhotoRequest(existingCoverFile, coverVersion)
    val previewModel: Any? = when {
        draftImageUri != null -> draftImageUri
        removeExistingPhoto -> null
        else -> existingRequest
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            draftImageUri = uri
            removeExistingPhoto = false
        }
    }

    val windowBorder = extra.accentStrong
    val titleBg = extra.accentContainer
    val titleInk = extra.accentInk

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.35.dp, windowBorder),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Retro pastel window header bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(titleBg)
                        .height(40.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterStart),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(10.dp).clip(CircleShape)
                                .background(extra.secondaryAccent)
                        )
                        Box(
                            Modifier.size(10.dp).clip(CircleShape)
                                .background(extra.tertiaryAccent)
                                .border(0.8.dp, windowBorder.copy(alpha = 0.5f), CircleShape)
                        )
                        Box(
                            Modifier.size(10.dp).clip(CircleShape)
                                .background(windowBorder)
                        )
                    }
                    Text(
                        text = "portada · $year",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = titleInk
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = windowBorder.copy(alpha = 0.65f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live mini binder preview
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        ArchiveBinderCard(
                            year = year,
                            tasksCount = tasksCount,
                            isCurrentYear = isCurrentYear,
                            style = ArchiveCoverStyle(
                                year = year,
                                color = selectedColor,
                                pattern = selectedPattern,
                                customTitle = customTitle
                            ),
                            coverModel = previewModel,
                            onOpen = {},
                            onEditCover = {},
                            compactPreview = true,
                            modifier = Modifier.width(126.dp)
                        )
                    }

                    // Image picker actions (zero-permission Photo Picker)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.1.dp, windowBorder.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_archive_image_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (previewModel != null) "Cambiar foto" else "Subir imagen",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (previewModel != null) {
                            OutlinedButton(
                                onClick = {
                                    draftImageUri = null
                                    removeExistingPhoto = true
                                },
                                enabled = !isSaving,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("remove_archive_image_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Quitar imagen",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Title input
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { if (it.length <= 20) customTitle = it },
                        label = { Text("Nombre de la libreta") },
                        placeholder = { Text(year.toString()) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("archive_title_input")
                    )

                    // Multiple Pastel Colors
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = titleInk,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Color de portada",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (previewModel != null) {
                        Text(
                            text = "Foto activa: el color define el borde. Quita la foto para ver el estampado.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ArchiveCoverColor.entries.chunked(5).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowColors.forEach { colorOption ->
                                    val selected = selectedColor == colorOption
                                    val swatchFill = if (isDark) colorOption.baseDark else colorOption.patternLight
                                    val swatchBorder = if (isDark) colorOption.borderDark else colorOption.borderLight
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                selectedColor = colorOption
                                                if (previewModel != null) {
                                                    // Let user pick color smoothly; clearing photo happens only when user taps "Quitar"
                                                }
                                            }
                                            .padding(vertical = 4.dp)
                                            .testTag("archive_color_${colorOption.name.lowercase()}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(swatchFill)
                                                .border(
                                                    width = if (selected) 2.2.dp else 1.2.dp,
                                                    color = if (selected) windowBorder else swatchBorder,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Color seleccionado",
                                                    tint = titleInk,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = colorOption.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pattern pills (visible on default pastel cover)
                    Text(
                        text = "Estampado",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ArchiveCoverPattern.entries.forEach { pat ->
                            val selected = selectedPattern == pat
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) titleBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    width = if (selected) 1.3.dp else 0.9.dp,
                                    color = if (selected) windowBorder else extra.cardBorder.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedPattern = pat }
                                    .testTag("archive_pattern_${pat.name.lowercase()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = pat.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) titleInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Action Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancelar")
                        }
                        Button(
                            onClick = {
                                if (isSaving) return@Button
                                isSaving = true
                                scope.launch {
                                    var photoChanged = false
                                    val chosenUri = draftImageUri
                                    if (chosenUri != null) {
                                        val ok = LocalPhotoStorage.saveArchiveCover(context, userId, year, chosenUri)
                                        if (!ok) {
                                            isSaving = false
                                            onError("No se pudo guardar la imagen seleccionada")
                                            return@launch
                                        }
                                        photoChanged = true
                                    } else if (removeExistingPhoto) {
                                        LocalPhotoStorage.clearArchiveCover(context, userId, year)
                                        photoChanged = true
                                    }

                                    val newStyle = ArchiveCoverStyle(
                                        year = year,
                                        color = selectedColor,
                                        pattern = selectedPattern,
                                        customTitle = customTitle.trim()
                                    )
                                    isSaving = false
                                    onSaved(newStyle, photoChanged)
                                }
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_archive_cover_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Text("Guardar")
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Detail modal opened when tapping a year's binder card, showing its stats summary and task records.
 */
@Composable
fun ArchiveYearDetailDialog(
    year: Int,
    isCurrentYear: Boolean,
    style: ArchiveCoverStyle,
    tasks: List<StudyTask>,
    onDismiss: () -> Unit,
    onEditCover: () -> Unit
) {
    val extra = LocalNubeColors.current
    val isDark = extra.isDark
    val borderColor = if (isDark) style.color.borderDark else style.color.borderLight
    val headerBg = extra.windowTitleBg
    val ink = extra.accentInk
    val accentSecondary = extra.secondaryBoxBorder
    val accentTertiary = extra.tertiaryBoxBorder
    val doneCount = remember(tasks) { tasks.count { it.done } }
    val pendingCount = (tasks.size - doneCount).coerceAtLeast(0)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.35.dp, borderColor),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = style.displayTitle(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isCurrentYear) "Año en curso · $year" else "Archivo guardado · $year",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SpaceMonoFontFamily
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onEditCover,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Personalizar portada",
                            tint = ink
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar archivo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = borderColor.copy(alpha = 0.6f))

                // Summary pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniSummaryPill(
                        label = "Total",
                        value = tasks.size.toString(),
                        bg = extra.secondaryBoxBg,
                        ink = extra.secondaryBoxInk,
                        border = extra.secondaryBoxBorder,
                        modifier = Modifier.weight(1f)
                    )
                    MiniSummaryPill(
                        label = "Listas",
                        value = doneCount.toString(),
                        bg = extra.whiteBoxBg,
                        ink = extra.whiteBoxInk,
                        border = extra.whiteBoxBorder,
                        modifier = Modifier.weight(1f)
                    )
                    MiniSummaryPill(
                        label = "Pend.",
                        value = pendingCount.toString(),
                        bg = extra.tertiaryBoxBg,
                        ink = extra.tertiaryBoxInk,
                        border = extra.tertiaryBoxBorder,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Task list
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (tasks.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = headerBg.copy(alpha = 0.55f),
                            border = BorderStroke(0.9.dp, borderColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Aún no hay registros en esta libreta. Cuando agregues tareas o finalice el año, aparecerán aquí.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    } else {
                        tasks.sortedByDescending { effectiveTaskMillis(it) }.forEach { task ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) extra.panelTrack else extra.accentContainer.copy(alpha = 0.48f),
                                border = BorderStroke(0.8.dp, borderColor.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (task.done) accentSecondary else accentTertiary)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                textDecoration = if (task.done) TextDecoration.LineThrough else null
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = listOfNotNull(
                                            task.courseName.takeIf { it.isNotBlank() },
                                            task.resolvedKind.label,
                                            DateTimeUtils.formatDueDate(effectiveTaskMillis(task))
                                        ).joinToString(" · ")
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.End)
                            .height(48.dp)
                    ) {
                        Text("Listo")
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSummaryPill(
    label: String,
    value: String,
    bg: Color,
    ink: Color,
    border: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = SpaceMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = ink
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = ink.copy(alpha = 0.85f)
            )
        }
    }
}
