package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Course
import com.example.data.CourseFileStorage
import com.example.data.CourseResource
import com.example.data.DraftFlashcard
import com.example.data.Flashcard
import com.example.data.FlashcardGenerator
import com.example.data.ResourceKind
import com.example.ui.components.RetroWindowDialog
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun CourseFlashcardsTab(
    course: Course,
    flashcards: List<Flashcard>,
    courseFiles: List<CourseResource>,
    initialGenerateFromResource: CourseResource?,
    onConsumeInitialGenerate: () -> Unit,
    onSaveFlashcard: (cardId: String?, front: String, back: String, mastered: Boolean) -> Unit,
    onSaveGeneratedFlashcards: (sourceResourceId: String, drafts: List<DraftFlashcard>) -> Unit,
    onToggleMastered: (Flashcard) -> Unit,
    onDeleteFlashcard: (String) -> Unit,
    onNotify: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = LocalNubeColors.current
    val chip = extra.chip(course.resolvedColor)

    var studyIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var shuffledOrder by remember { mutableStateOf<List<String>?>(null) }

    var showCardEditor by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<Flashcard?>(null) }
    var showCourseFilePicker by remember { mutableStateOf(false) }
    var showGeneratorDialog by remember { mutableStateOf(false) }
    var generatorSourceName by remember { mutableStateOf("") }
    var generatorSourceId by remember { mutableStateOf("") }
    var generatorText by remember { mutableStateOf("") }
    var generatorBinaryNotice by remember { mutableStateOf<String?>(null) }
    var cardPendingDelete by remember { mutableStateOf<Flashcard?>(null) }

    // Open generator automatically when triggered from a file row
    if (initialGenerateFromResource != null) {
        generatorSourceName = initialGenerateFromResource.title
        generatorSourceId = initialGenerateFromResource.id
        if (initialGenerateFromResource.extractedText.isNotBlank()) {
            generatorText = initialGenerateFromResource.extractedText
            generatorBinaryNotice = null
        } else {
            generatorText = ""
            generatorBinaryNotice =
                "Este archivo (${initialGenerateFromResource.fileName.ifBlank { initialGenerateFromResource.title }}) no es texto plano. Pega tus apuntes abajo para generar tarjetas al instante (la lectura automática de PDF/imágenes requiere IA en la nube)."
        }
        showGeneratorDialog = true
        onConsumeInitialGenerate()
    }

    val openDocForFlashcards = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val res = CourseFileStorage.readTextFromUri(context, uri)
                res.onSuccess { (displayName, text) ->
                    generatorSourceName = displayName
                    generatorSourceId = ""
                    if (text.isNotBlank()) {
                        generatorText = text
                        generatorBinaryNotice = null
                    } else {
                        generatorText = ""
                        generatorBinaryNotice =
                            "\"$displayName\" es un PDF o imagen binaria. Pega aquí el texto o conceptos que quieras convertir en flashcards (la extracción automática con IA de PDF/imágenes requiere activar Firebase AI Logic)."
                    }
                    showGeneratorDialog = true
                }.onFailure { err ->
                    onNotify(err.localizedMessage ?: "No se pudo leer el archivo.", true)
                }
            }
        }
    }

    val orderedCards = remember(flashcards, shuffledOrder) {
        val order = shuffledOrder
        if (order == null) flashcards
        else {
            val map = flashcards.associateBy { it.id }
            val arranged = order.mapNotNull { map[it] }
            val extras = flashcards.filter { it.id !in order }
            arranged + extras
        }
    }
    val safeIndex = if (orderedCards.isEmpty()) 0 else studyIndex.coerceIn(0, orderedCards.lastIndex)
    val currentCard = orderedCards.getOrNull(safeIndex)
    val masteredCount = flashcards.count { it.mastered }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Action row: create manually, from device file, from course file
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    editingCard = null
                    showCardEditor = true
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("add_flashcard_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Nueva", maxLines = 1)
            }
            OutlinedButton(
                onClick = { openDocForFlashcards.launch(arrayOf("*/*")) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, extra.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("generate_flashcards_device_btn")
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Archivo", maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    if (courseFiles.isEmpty()) {
                        generatorSourceName = "Apuntes de ${course.name}"
                        generatorSourceId = ""
                        generatorText = ""
                        generatorBinaryNotice = null
                        showGeneratorDialog = true
                    } else {
                        showCourseFilePicker = true
                    }
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, extra.cardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("generate_flashcards_course_btn")
            ) {
                Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (courseFiles.isEmpty()) "Pegar" else "De clase", maxLines = 1)
            }
        }

        if (currentCard == null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, extra.cardBorder.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Style,
                        contentDescription = null,
                        tint = chip.content,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Crea tus flashcards de ${course.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Sube un archivo de texto (.txt, .md, .csv) desde tu dispositivo o esta clase, pega tus apuntes o créalas manualmente. Todas se guardan en tu cuenta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Interactive flip study card
            val rotation by animateFloatAsState(
                targetValue = if (isFlipped) 180f else 0f,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "flashcardFlip"
            )
            val density = LocalDensity.current.density

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tarjeta ${safeIndex + 1} de ${orderedCards.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = SpaceMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$masteredCount/${orderedCards.size} dominadas",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = SpaceMonoFontFamily),
                    color = chip.content
                )
            }

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (rotation <= 90f) chip.container else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, chip.dot.copy(alpha = 0.9f)),
                shadowElevation = if (extra.isDark) 0.dp else 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 196.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { isFlipped = !isFlipped }
                    .testTag("flashcard_study_surface")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                        .graphicsLayer {
                            if (rotation > 90f) rotationY = 180f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flip,
                                contentDescription = null,
                                tint = chip.content.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (rotation <= 90f) "PREGUNTA · TOCA PARA VOLTEAR" else "RESPUESTA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = SpaceMonoFontFamily,
                                    letterSpacing = 0.8.sp
                                ),
                                color = chip.content.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = if (rotation <= 90f) currentCard.front else currentCard.back,
                            style = if (rotation <= 90f) MaterialTheme.typography.titleLarge
                            else MaterialTheme.typography.bodyLarge,
                            color = if (rotation <= 90f) chip.content else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Study controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        isFlipped = false
                        studyIndex = if (safeIndex == 0) orderedCards.lastIndex else safeIndex - 1
                    },
                    modifier = Modifier.testTag("flashcard_prev_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Anterior")
                }

                IconButton(
                    onClick = {
                        isFlipped = false
                        shuffledOrder = flashcards.shuffled().map { it.id }
                        studyIndex = 0
                    },
                    modifier = Modifier.testTag("flashcard_shuffle_btn")
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Mezclar tarjetas")
                }

                Surface(
                    onClick = { onToggleMastered(currentCard) },
                    shape = RoundedCornerShape(50),
                    color = if (currentCard.mastered) chip.container else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (currentCard.mastered) chip.dot else extra.cardBorder.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("flashcard_mastered_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (currentCard.mastered) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                            contentDescription = null,
                            tint = if (currentCard.mastered) chip.content else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (currentCard.mastered) "Dominada" else "Marcar",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (currentCard.mastered) chip.content else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = {
                        isFlipped = false
                        studyIndex = if (safeIndex >= orderedCards.lastIndex) 0 else safeIndex + 1
                    },
                    modifier = Modifier.testTag("flashcard_next_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Siguiente")
                }
            }

            HorizontalDivider(color = extra.cardBorder.copy(alpha = 0.4f))
            Text(
                text = "Todas las flashcards (${flashcards.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = SpaceMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            flashcards.forEachIndexed { idx, card ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (currentCard.id == card.id) 1.5.dp else 1.dp,
                        color = if (currentCard.id == card.id) chip.dot else extra.cardBorder.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isFlipped = false
                            val pos = orderedCards.indexOfFirst { it.id == card.id }
                            if (pos >= 0) studyIndex = pos
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.front,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = card.back,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (card.mastered) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Dominada",
                                tint = chip.dot,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                editingCard = card
                                showCardEditor = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editar tarjeta ${idx + 1}",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { cardPendingDelete = card }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Borrar tarjeta ${idx + 1}",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCardEditor) {
        FlashcardEditorDialog(
            editing = editingCard,
            onDismiss = { showCardEditor = false },
            onSave = { front, back ->
                onSaveFlashcard(editingCard?.id, front, back, editingCard?.mastered ?: false)
                showCardEditor = false
            }
        )
    }

    if (showCourseFilePicker) {
        CourseFilesPickerDialog(
            files = courseFiles,
            onDismiss = { showCourseFilePicker = false },
            onPickFile = { res ->
                showCourseFilePicker = false
                generatorSourceName = res.title
                generatorSourceId = res.id
                if (res.extractedText.isNotBlank()) {
                    generatorText = res.extractedText
                    generatorBinaryNotice = null
                } else {
                    generatorText = ""
                    generatorBinaryNotice =
                        "\"${res.title}\" no es texto plano. Pega el contenido que quieras convertir en tarjetas (la extracción automática con IA de PDF/imágenes no está activada)."
                }
                showGeneratorDialog = true
            },
            onPasteInstead = {
                showCourseFilePicker = false
                generatorSourceName = "Apuntes de ${course.name}"
                generatorSourceId = ""
                generatorText = ""
                generatorBinaryNotice = null
                showGeneratorDialog = true
            }
        )
    }

    if (showGeneratorDialog) {
        FlashcardGeneratorDialog(
            sourceName = generatorSourceName,
            initialText = generatorText,
            binaryNotice = generatorBinaryNotice,
            onDismiss = { showGeneratorDialog = false },
            onSaveDrafts = { drafts ->
                onSaveGeneratedFlashcards(generatorSourceId, drafts)
                showGeneratorDialog = false
                isFlipped = false
                studyIndex = 0
            }
        )
    }

    cardPendingDelete?.let { card ->
        RetroWindowDialog(
            windowTitle = "borrar.flashcard",
            heading = "¿Borrar esta flashcard?",
            message = "\"${card.front.take(80)}\" se eliminará de tu cuenta.",
            icon = Icons.Rounded.DeleteOutline,
            isDestructive = true,
            confirmLabel = "Borrar",
            dismissLabel = "Cancelar",
            onDismiss = { cardPendingDelete = null },
            onConfirm = {
                onDeleteFlashcard(card.id)
                cardPendingDelete = null
            }
        )
    }
}

@Composable
private fun FlashcardEditorDialog(
    editing: Flashcard?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var front by remember { mutableStateOf(editing?.front ?: "") }
    var back by remember { mutableStateOf(editing?.back ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, LocalNubeColors.current.windowBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (editing == null) "Nueva flashcard" else "Editar flashcard",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = front,
                    onValueChange = {
                        front = it.take(240)
                        error = null
                    },
                    label = { Text("Pregunta o concepto (frente)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = back,
                    onValueChange = {
                        back = it.take(600)
                        error = null
                    },
                    label = { Text("Respuesta o definición (reverso)") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = {
                            if (front.trim().isEmpty() || back.trim().isEmpty()) {
                                error = "Completa frente y reverso."
                            } else {
                                onSave(front.trim(), back.trim())
                            }
                        },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

@Composable
private fun CourseFilesPickerDialog(
    files: List<CourseResource>,
    onDismiss: () -> Unit,
    onPickFile: (CourseResource) -> Unit,
    onPasteInstead: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, LocalNubeColors.current.windowBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Crear flashcards desde archivo",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Elige un archivo subido a esta clase:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    files.filter { it.resolvedKind == ResourceKind.FILE }.forEach { res ->
                        Surface(
                            onClick = { onPickFile(res) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (res.extractedText.isNotBlank()) Icons.Outlined.Description
                                    else Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (res.extractedText.isNotBlank()) "Texto listo para convertir"
                                        else "Sin texto legible automático",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onPasteInstead) { Text("Pegar apuntes") }
                    TextButton(onClick = onDismiss) { Text("Cerrar") }
                }
            }
        }
    }
}

@Composable
private fun FlashcardGeneratorDialog(
    sourceName: String,
    initialText: String,
    binaryNotice: String?,
    onDismiss: () -> Unit,
    onSaveDrafts: (List<DraftFlashcard>) -> Unit
) {
    val extra = LocalNubeColors.current
    var text by remember(initialText) { mutableStateOf(initialText) }
    var previewDrafts by remember { mutableStateOf<List<DraftFlashcard>?>(null) }
    val selectedIndices = remember { mutableStateListOf<Int>() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, extra.windowBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (previewDrafts == null) "Generar flashcards" else "Revisar tarjetas (${selectedIndices.size})",
                    style = MaterialTheme.typography.titleLarge
                )
                if (sourceName.isNotBlank()) {
                    Text(
                        text = "Origen: $sourceName",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (previewDrafts == null) {
                    if (binaryNotice != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = binaryNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Text(
                        text = "Soporta pares \"Término: Definición\", \"P: / R:\", CSV/TSV o párrafos separados.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(7500) },
                        placeholder = { Text("Ej.\nMitosis: División celular que genera 2 células idénticas\nMeiosis: División que reduce cromosomas a la mitad") },
                        minLines = 6,
                        maxLines = 10,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flashcard_generator_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Cancelar") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val parsed = FlashcardGenerator.parseFromText(text)
                                selectedIndices.clear()
                                parsed.indices.forEach { selectedIndices.add(it) }
                                previewDrafts = parsed
                            },
                            enabled = text.trim().length >= 4,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("flashcard_parse_btn")
                        ) {
                            Text("Previsualizar")
                        }
                    }
                } else {
                    val drafts = previewDrafts.orEmpty()
                    if (drafts.isEmpty()) {
                        Text(
                            text = "No se detectaron conceptos claros. Intenta escribir cada par en una línea como \"Concepto: Definición\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        drafts.forEachIndexed { idx, draft ->
                            val checked = selectedIndices.contains(idx)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedIndices.remove(idx) else selectedIndices.add(idx)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { on ->
                                            if (on && !selectedIndices.contains(idx)) selectedIndices.add(idx)
                                            else if (!on) selectedIndices.remove(idx)
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = draft.front,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = draft.back,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { previewDrafts = null }) { Text("Editar texto") }
                        Button(
                            onClick = {
                                val chosen = drafts.filterIndexed { idx, _ -> selectedIndices.contains(idx) }
                                onSaveDrafts(chosen)
                            },
                            enabled = selectedIndices.isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("flashcard_save_batch_btn")
                        ) {
                            Text("Guardar (${selectedIndices.size})")
                        }
                    }
                }
            }
        }
    }
}
