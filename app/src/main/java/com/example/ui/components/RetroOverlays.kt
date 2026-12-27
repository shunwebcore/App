package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.LocalNubeColors
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.StatsPastelColors
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Retro pastel window popup dialog matching Nube's signature aesthetic.
 */
@Composable
fun RetroWindowDialog(
    windowTitle: String,
    heading: String,
    message: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    onDismissAction: (() -> Unit)? = null,
    isDestructive: Boolean = false,
    accentColor: Color? = null,
    icon: ImageVector? = null,
    confirmTestTag: String? = null
) {
    val extra = LocalNubeColors.current
    val isDark = extra.isDark
    val windowBorder = extra.windowBorder
    val titleBg = accentColor
        ?: if (isDestructive) MaterialTheme.colorScheme.errorContainer
        else extra.accentContainer
    val dot1 = if (isDestructive) MaterialTheme.colorScheme.error else extra.secondaryAccent
    val dot2 = extra.tertiaryAccent
    val dot3 = extra.accentStrong

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.35.dp, windowBorder),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Retro window bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(titleBg)
                        .height(38.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterStart),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(dot1))
                        Box(
                            Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dot2)
                                .border(0.8.dp, windowBorder.copy(alpha = 0.55f), CircleShape)
                        )
                        Box(
                            Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(dot3)
                                .border(0.8.dp, windowBorder.copy(alpha = 0.55f), CircleShape)
                        )
                    }
                    Text(
                        text = windowTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = SpaceMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isDestructive) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = windowBorder.copy(alpha = 0.78f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (icon != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDestructive) MaterialTheme.colorScheme.errorContainer
                                else extra.fieldTint,
                                border = BorderStroke(1.dp, windowBorder.copy(alpha = 0.65f)),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isDestructive) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (dismissLabel != null) {
                            OutlinedButton(
                                onClick = { onDismissAction?.invoke() ?: onDismiss() },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.1.dp, windowBorder.copy(alpha = 0.75f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = dismissLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Button(
                            onClick = onConfirm,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDestructive) {
                                ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .then(
                                    if (confirmTestTag != null) Modifier.testTag(confirmTestTag)
                                    else Modifier
                                )
                        ) {
                            Text(
                                text = confirmLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

data class IosBannerData(
    val id: Long = System.nanoTime(),
    val title: String = "Nube",
    val message: String,
    val isWarning: Boolean = false
)

/**
 * Fluid iOS-style notification banner dropping from the top edge with spring bounce physics,
 * frosted pastel look, auto-dismiss, and swipe-up dismissal.
 */
@Composable
fun IosNotificationBanner(
    banner: IosBannerData?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragOffsetY by remember(banner?.id) { mutableFloatStateOf(0f) }
    val animatedDragY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "iosBannerDrag"
    )

    LaunchedEffect(banner?.id) {
        if (banner != null) {
            delay(3600L)
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = banner != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 80 },
                animationSpec = spring(
                    dampingRatio = 0.68f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
            exit = slideOutVertically(
                targetOffsetY = { -it - 80 },
                animationSpec = spring(
                    dampingRatio = 0.9f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeOut()
        ) {
            val data = banner ?: return@AnimatedVisibility
            val extra = LocalNubeColors.current
            val pillColor = extra.bannerGlass
            val borderTint = if (data.isWarning) {
                MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
            } else {
                extra.windowBorder.copy(alpha = 0.48f)
            }
            val badgeBg = if (data.isWarning) {
                MaterialTheme.colorScheme.errorContainer
            } else if (extra.isDark) {
                extra.accentContainer
            } else {
                extra.accentFill
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .offset { IntOffset(0, animatedDragY.coerceAtMost(24f).roundToInt()) }
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = Color.Black.copy(alpha = 0.16f),
                        spotColor = Color.Black.copy(alpha = 0.18f)
                    )
                    .pointerInput(data.id) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                dragOffsetY = (dragOffsetY + dragAmount).coerceAtMost(18f)
                                if (dragOffsetY < -55f) {
                                    onDismiss()
                                }
                            },
                            onDragEnd = { dragOffsetY = 0f },
                            onDragCancel = { dragOffsetY = 0f }
                        )
                    }
                    .clickable(onClick = onDismiss)
                    .testTag("ios_notification_banner"),
                shape = RoundedCornerShape(24.dp),
                color = pillColor,
                border = BorderStroke(1.dp, borderTint)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(badgeBg)
                                .border(0.8.dp, borderTint, RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = if (data.isWarning) MaterialTheme.colorScheme.error
                                else extra.accentInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = data.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "ahora",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = SpaceMonoFontFamily,
                                        fontSize = 10.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                )
                            }
                            Text(
                                text = data.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Subtle iOS-style grab handle pill at bottom
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(34.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(extra.windowBorder.copy(alpha = 0.28f))
                        )
                    }
                }
            }
        }
    }
}
