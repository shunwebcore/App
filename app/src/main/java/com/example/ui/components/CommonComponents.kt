package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CourseIconId
import com.example.data.PastelColorId
import com.example.data.PastelThemeId
import com.example.ui.theme.CoralPrimaryLight
import com.example.ui.theme.CoralSecondaryLight
import com.example.ui.theme.CoralTertiaryContainerLight
import com.example.ui.theme.LavPrimaryLight
import com.example.ui.theme.LavSecondaryLight
import com.example.ui.theme.LavTertiaryContainerLight
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.MintPrimaryLight
import com.example.ui.theme.MintSecondaryLight
import com.example.ui.theme.MintTertiaryContainerLight
import com.example.ui.theme.MonoPrimaryLight
import com.example.ui.theme.MonoSecondaryLight
import com.example.ui.theme.MonoTertiaryContainerLight
import com.example.ui.theme.PeachPrimaryLight
import com.example.ui.theme.PeachSecondaryLight
import com.example.ui.theme.PeachTertiaryContainerLight
import com.example.ui.theme.RosePrimaryLight
import com.example.ui.theme.RoseSecondaryLight
import com.example.ui.theme.RoseTertiaryContainerLight
import com.example.ui.theme.SkyPrimaryLight
import com.example.ui.theme.SkySecondaryLight
import com.example.ui.theme.SkyTertiaryContainerLight
import com.example.ui.theme.SunPrimaryLight
import com.example.ui.theme.SunSecondaryLight
import com.example.ui.theme.SunTertiaryContainerLight

fun courseIconVector(iconId: CourseIconId): ImageVector = when (iconId) {
    CourseIconId.BOOK -> Icons.Rounded.MenuBook
    CourseIconId.MATH -> Icons.Rounded.Calculate
    CourseIconId.SCIENCE -> Icons.Rounded.Science
    CourseIconId.CODE -> Icons.Rounded.Code
    CourseIconId.ART -> Icons.Rounded.Brush
    CourseIconId.LANG -> Icons.Rounded.Translate
    CourseIconId.MUSIC -> Icons.Rounded.MusicNote
    CourseIconId.HISTORY -> Icons.Rounded.HistoryEdu
    CourseIconId.GLOBE -> Icons.Rounded.Public
    CourseIconId.PSYCH -> Icons.Rounded.Psychology
    CourseIconId.LAW -> Icons.Rounded.Gavel
    CourseIconId.SPORTS -> Icons.Rounded.SportsSoccer
    CourseIconId.BIO -> Icons.Rounded.Biotech
    CourseIconId.CAMERA -> Icons.Rounded.CameraAlt
    CourseIconId.DESIGN -> Icons.Rounded.DesignServices
    CourseIconId.ECONOMY -> Icons.Rounded.AccountBalance
}

fun avatarIconVector(avatarIndex: Int): ImageVector = when (avatarIndex) {
    0 -> Icons.Rounded.AutoAwesome
    1 -> Icons.Rounded.Favorite
    2 -> Icons.Rounded.Spa
    else -> Icons.Rounded.Psychology
}

fun avatarColorId(avatarIndex: Int): PastelColorId = when (avatarIndex) {
    0 -> PastelColorId.BLUE
    1 -> PastelColorId.PINK
    2 -> PastelColorId.MINT
    else -> PastelColorId.LAVENDER
}

fun themePreviewColor(themeId: PastelThemeId): Color = when (themeId) {
    PastelThemeId.MINT -> MintPrimaryLight
    PastelThemeId.LAVENDER -> LavPrimaryLight
    PastelThemeId.YELLOW -> SunPrimaryLight
    PastelThemeId.BLUE -> SkyPrimaryLight
    PastelThemeId.RED -> CoralPrimaryLight
    PastelThemeId.PINK -> RosePrimaryLight
    PastelThemeId.ORANGE -> PeachPrimaryLight
    PastelThemeId.MONO -> Color.White
}

fun themeSecondaryPreviewColor(themeId: PastelThemeId): Color = when (themeId) {
    PastelThemeId.MINT -> MintSecondaryLight
    PastelThemeId.LAVENDER -> LavSecondaryLight
    PastelThemeId.YELLOW -> SunSecondaryLight
    PastelThemeId.BLUE -> SkySecondaryLight
    PastelThemeId.RED -> CoralSecondaryLight
    PastelThemeId.PINK -> RoseSecondaryLight
    PastelThemeId.ORANGE -> PeachSecondaryLight
    PastelThemeId.MONO -> MonoSecondaryLight
}

fun themeTertiaryPreviewColor(themeId: PastelThemeId): Color = when (themeId) {
    PastelThemeId.MINT -> MintTertiaryContainerLight
    PastelThemeId.LAVENDER -> LavTertiaryContainerLight
    PastelThemeId.YELLOW -> SunTertiaryContainerLight
    PastelThemeId.BLUE -> SkyTertiaryContainerLight
    PastelThemeId.RED -> CoralTertiaryContainerLight
    PastelThemeId.PINK -> RoseTertiaryContainerLight
    PastelThemeId.ORANGE -> PeachTertiaryContainerLight
    PastelThemeId.MONO -> MonoPrimaryLight
}

@Composable
fun NubeCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalNubeColors.current
    val shape = RoundedCornerShape(18.dp)
    val border = BorderStroke(1.1.dp, extra.cardBorder)
    if (onClick != null) {
        Surface(
            modifier = modifier,
            onClick = onClick,
            shape = shape,
            color = containerColor,
            border = border,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = border,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun SparkleGlyphCanvas(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(cx, h * 0.08f)
            quadraticTo(cx * 1.08f, cy * 0.92f, w * 0.92f, cy)
            quadraticTo(cx * 1.08f, cy * 1.08f, cx, h * 0.92f)
            quadraticTo(cx * 0.92f, cy * 1.08f, w * 0.08f, cy)
            quadraticTo(cx * 0.92f, cy * 0.92f, cx, h * 0.08f)
            close()
        }
        drawPath(path = path, color = color)
    }
}

@Composable
fun CloudSyncPill(
    label: String = "Sincronizado",
    modifier: Modifier = Modifier
) {
    val extra = LocalNubeColors.current
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, extra.cardBorder.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudDone,
                contentDescription = label,
                modifier = Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun PastelCourseBadge(
    icon: ImageVector,
    colorId: PastelColorId,
    emoji: String = "",
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    contentDescription: String? = null
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(colorId)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(chip.container)
            .border(1.dp, extra.windowBorder.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (emoji.isNotBlank()) {
            Text(
                text = emoji.trim().take(4),
                fontSize = (size.value * 0.44f).sp
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = chip.content,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun AnimatedTaskCheckbox(
    checked: Boolean,
    colorId: PastelColorId,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    boxSize: Dp = 32.dp
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(colorId)
    val bgColor by animateColorAsState(
        targetValue = if (checked) chip.dot else Color.Transparent,
        animationSpec = spring(),
        label = "checkBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) chip.dot else extra.windowBorder.copy(alpha = 0.85f),
        animationSpec = spring(),
        label = "checkBorder"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "checkScale"
    )
    val shape = RoundedCornerShape(9.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(shape)
                .background(bgColor)
                .border(1.3.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            if (checkScale > 0.01f) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = if (checked) "Completada" else "Pendiente",
                    tint = Color.White,
                    modifier = Modifier
                        .size(boxSize * 0.62f)
                        .scale(checkScale)
                )
            }
        }
    }
}

@Composable
fun ProgressRingCanvas(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 78.dp,
    strokeWidth: Dp = 8.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 200f),
        label = "ringProgress"
    )
    val trackColor = MaterialTheme.colorScheme.primaryContainer
    val arcColor = MaterialTheme.colorScheme.primary
    val percentText = "${(animatedProgress * 100).toInt()}%"

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Text(
            text = percentText,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PastelColorPickerRow(
    selected: PastelColorId,
    onSelect: (PastelColorId) -> Unit
) {
    val extra = LocalNubeColors.current
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(PastelColorId.entries) { colorId ->
            val chip = extra.chip(colorId)
            val isSelected = selected == colorId
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onSelect(colorId) }
                    .testTag("color_pick_${colorId.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(chip.dot)
                        .then(
                            if (isSelected) {
                                Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = colorId.label,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

private val quickCourseEmojis = listOf(
    "📘", "📐", "🔬", "💻", "🎨", "🌎", "🎵", "⚖️", "🧬", "🎬", "🧠", "⚽", "📊", "☕", "🌸", "⭐"
)

@Composable
fun CourseIconPickerRow(
    selected: CourseIconId,
    colorId: PastelColorId,
    useEmoji: Boolean = false,
    onSelect: (CourseIconId) -> Unit
) {
    val chip = LocalNubeColors.current.chip(colorId)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(CourseIconId.entries) { iconId ->
            val isSelected = !useEmoji && selected == iconId
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .testTag("icon_pick_${iconId.name.lowercase()}"),
                onClick = { onSelect(iconId) },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) chip.container else MaterialTheme.colorScheme.surfaceVariant,
                border = if (isSelected) BorderStroke(1.5.dp, chip.dot) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = courseIconVector(iconId),
                        contentDescription = iconId.label,
                        tint = if (isSelected) chip.content else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SubjectIconAndEmojiPicker(
    iconId: CourseIconId,
    emoji: String,
    useEmoji: Boolean,
    colorId: PastelColorId,
    onSelectIcon: (CourseIconId) -> Unit,
    onToggleUseEmoji: (Boolean) -> Unit,
    onEmojiChange: (String) -> Unit
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(colorId)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectablePill(
                label = "Ícono",
                selected = !useEmoji,
                onClick = { onToggleUseEmoji(false) },
                modifier = Modifier.weight(1f)
            )
            SelectablePill(
                label = "Emoji",
                selected = useEmoji,
                onClick = { onToggleUseEmoji(true) },
                modifier = Modifier.weight(1f)
            )
        }
        if (!useEmoji) {
            CourseIconPickerRow(
                selected = iconId,
                colorId = colorId,
                useEmoji = false,
                onSelect = {
                    onToggleUseEmoji(false)
                    onSelectIcon(it)
                }
            )
        } else {
            OutlinedTextField(
                value = emoji,
                onValueChange = { onEmojiChange(it.take(8)) },
                placeholder = { Text("Escribe o pega cualquier emoji ✨") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(quickCourseEmojis) { item ->
                    val picked = emoji == item
                    Surface(
                        onClick = { onEmojiChange(item) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) chip.container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            if (picked) 1.5.dp else 0.8.dp,
                            if (picked) extra.windowBorder else extra.cardBorder.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = item, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateIllustrationCard(
    drawableRes: Int,
    contentDescription: String,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    NubeCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = drawableRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(148.dp)
                    .clip(RoundedCornerShape(24.dp))
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = onAction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PillTag(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    trailing: String? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (trailing != null) {
            if (onTrailingClick != null) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onTrailingClick)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            } else {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun FormLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
    )
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    testTag: String? = null
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) containerColor else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) contentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
