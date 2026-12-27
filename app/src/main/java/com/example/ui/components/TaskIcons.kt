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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PastelColorId
import com.example.data.TaskIconId
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.StatsPastelColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun taskIconVector(iconId: TaskIconId): ImageVector = when (iconId) {
    TaskIconId.SPARKLE -> Icons.Rounded.AutoAwesome
    TaskIconId.BOOK -> Icons.Rounded.MenuBook
    TaskIconId.PENCIL -> Icons.Rounded.Edit
    TaskIconId.LAPTOP -> Icons.Rounded.LaptopMac
    TaskIconId.SCIENCE -> Icons.Rounded.Science
    TaskIconId.ART -> Icons.Rounded.Brush
    TaskIconId.MUSIC -> Icons.Rounded.MusicNote
    TaskIconId.FLAG -> Icons.Rounded.Flag
    TaskIconId.STAR -> Icons.Rounded.Star
    TaskIconId.BULB -> Icons.Rounded.Lightbulb
    TaskIconId.MATH -> Icons.Rounded.Calculate
    TaskIconId.GLOBE -> Icons.Rounded.Public
    TaskIconId.CAMERA -> Icons.Rounded.CameraAlt
    TaskIconId.CLOCK -> Icons.Rounded.Schedule
    TaskIconId.HEART -> Icons.Rounded.Favorite
    TaskIconId.COFFEE -> Icons.Rounded.Coffee
}

/**
 * Renders either the user's custom emoji or the chosen TaskIconId inside a crisp rounded square badge.
 */
@Composable
fun TaskGlyphBadge(
    emoji: String,
    iconId: TaskIconId,
    colorId: PastelColorId,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(colorId)
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(chip.container.copy(alpha = 0.72f))
            .border(1.dp, extra.windowBorder.copy(alpha = 0.8f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (emoji.isNotBlank()) {
            Text(
                text = emoji.trim().take(4),
                fontSize = 19.sp
            )
        } else {
            Icon(
                imageVector = taskIconVector(iconId),
                contentDescription = iconId.label,
                tint = chip.content,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/**
 * Cute rounded 5-point star marker for toggling subtasks!
 */
@Composable
fun RoundedStarCheckbox(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    starSize: Dp = 20.dp,
    testTag: String? = null
) {
    val extra = LocalNubeColors.current
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "starScale"
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) extra.secondaryAccent else Color.Transparent,
        label = "starFill"
    )
    val strokeColor by animateColorAsState(
        targetValue = if (checked) extra.windowBorder else extra.windowBorder.copy(alpha = 0.75f),
        label = "starStroke"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(starSize)
                .scale(scale)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val outerR = size.minDimension * 0.46f
            val innerR = size.minDimension * 0.23f
            val points = 5
            val path = Path()
            for (i in 0 until points * 2) {
                val angle = -PI / 2.0 + i * PI / points
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            if (checked) {
                drawPath(path = path, color = fillColor, style = Fill)
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(
                    width = 2.dp.toPx(),
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Composable
fun TaskIconPickerRow(
    selected: TaskIconId,
    useEmoji: Boolean,
    colorId: PastelColorId,
    onSelect: (TaskIconId) -> Unit
) {
    val extra = LocalNubeColors.current
    val chip = extra.chip(colorId)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(TaskIconId.entries) { iconId ->
            val isSelected = !useEmoji && selected == iconId
            val shape = RoundedCornerShape(13.dp)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(shape)
                    .background(if (isSelected) chip.container else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .border(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = if (isSelected) extra.windowBorder else extra.cardBorder.copy(alpha = 0.55f),
                        shape = shape
                    )
                    .clickable { onSelect(iconId) }
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = taskIconVector(iconId),
                    contentDescription = iconId.label,
                    tint = if (isSelected) chip.content else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
