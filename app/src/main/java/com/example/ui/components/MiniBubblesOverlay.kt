package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.BubbleCustomization
import com.example.data.BubbleIconStyle
import com.example.ui.theme.EspressoInk
import com.example.ui.theme.LocalPetalPalette
import kotlin.math.roundToInt
import kotlin.math.sin

fun bubbleStyleIcon(style: BubbleIconStyle): ImageVector = when (style) {
    BubbleIconStyle.PETAL -> Icons.Filled.LocalFlorist
    BubbleIconStyle.DROP -> Icons.Filled.WaterDrop
    BubbleIconStyle.MIC -> Icons.Filled.Mic
    BubbleIconStyle.HEART -> Icons.Filled.Favorite
    BubbleIconStyle.STAR -> Icons.Filled.Star
    BubbleIconStyle.MOON -> Icons.Filled.Bedtime
}

@Composable
fun MiniBubblesOverlay(
    customization: BubbleCustomization,
    expanded: Boolean,
    todayWaterMl: Int,
    goalWaterMl: Int,
    onToggleExpand: () -> Unit,
    onQuickSip: () -> Unit,
    onOpenMic: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenReminders: () -> Unit,
    onAddToolIdea: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPetalPalette.current
    val bobTransition = rememberInfiniteTransition(label = "bubble_bob")
    val rawPhase by bobTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble_phase"
    )
    val phase = if (customization.bobAnimation) rawPhase else 0f

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val sizeDp = customization.sizeDp.coerceIn(48, 92).dp
        val bubbleSizePx = with(density) { sizeDp.toPx() }
        val maxXPx = (with(density) { maxWidth.toPx() } - bubbleSizePx - with(density) { 10.dp.toPx() }).coerceAtLeast(0f)
        val maxYPx = (with(density) { maxHeight.toPx() } - bubbleSizePx - with(density) { 100.dp.toPx() }).coerceAtLeast(0f)
        val minYPx = with(density) { 56.dp.toPx() }

        var offsetX by remember(maxXPx) { mutableFloatStateOf(maxXPx) }
        var offsetY by remember(maxYPx) { mutableFloatStateOf((maxYPx * 0.65f).coerceIn(minYPx, maxYPx)) }

        val onRightSide = offsetX > maxXPx / 2f
        val bobY = if (customization.bobAnimation) sin(phase.toDouble()).toFloat() * with(density) { 3.dp.toPx() } else 0f
        val bp = customization.palette

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), (offsetY + bobY).roundToInt()) }
        ) {
            Column(
                horizontalAlignment = if (onRightSide) Alignment.End else Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) + scaleIn(
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        initialScale = 0.6f
                    ),
                    exit = fadeOut() + scaleOut(targetScale = 0.6f)
                ) {
                    Column(
                        horizontalAlignment = if (onRightSide) Alignment.End else Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Mini3DActionBubble(
                            label = "+250ml (${todayWaterMl}/${goalWaterMl})",
                            icon = Icons.Filled.WaterDrop,
                            iconTint = palette.tertiaryAccent,
                            mainColor = palette.tertiaryMain,
                            secondaryColor = palette.tertiarySoft,
                            opacity = customization.opacity,
                            alignRight = onRightSide,
                            onClick = {
                                onQuickSip()
                                onToggleExpand()
                            },
                            testTag = "bubble_quick_water"
                        )
                        Mini3DActionBubble(
                            label = "Speech Studio",
                            icon = Icons.Filled.Mic,
                            iconTint = palette.primaryAccent,
                            mainColor = palette.primaryMain,
                            secondaryColor = palette.primarySoft,
                            opacity = customization.opacity,
                            alignRight = onRightSide,
                            onClick = onOpenMic,
                            testTag = "bubble_quick_mic"
                        )
                        Mini3DActionBubble(
                            label = "Sleep Garden",
                            icon = Icons.Filled.Bedtime,
                            iconTint = Color(0xFF5D4B8A),
                            mainColor = Color(0xFFC5A8E0),
                            secondaryColor = Color(0xFFEDE4F8),
                            opacity = customization.opacity,
                            alignRight = onRightSide,
                            onClick = onOpenSleep,
                            testTag = "bubble_quick_sleep"
                        )
                        Mini3DActionBubble(
                            label = "Reminders",
                            icon = Icons.Filled.NotificationsActive,
                            iconTint = palette.warmAccent,
                            mainColor = palette.warmMain,
                            secondaryColor = palette.warmSoft,
                            opacity = customization.opacity,
                            alignRight = onRightSide,
                            onClick = onOpenReminders,
                            testTag = "bubble_quick_reminders"
                        )
                        Mini3DActionBubble(
                            label = "Add Tool Slot",
                            icon = Icons.Filled.Add,
                            iconTint = palette.secondaryAccent,
                            mainColor = palette.secondaryMain,
                            secondaryColor = palette.secondarySoft,
                            opacity = customization.opacity,
                            alignRight = onRightSide,
                            onClick = {
                                onToggleExpand()
                                onAddToolIdea()
                            },
                            testTag = "bubble_add_tool"
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(sizeDp)
                        .clickable { onToggleExpand() }
                        .pointerInput(maxXPx, maxYPx, customization.edgeSnap) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (customization.edgeSnap) {
                                        offsetX = if (offsetX > maxXPx / 2f) maxXPx else with(density) { 10.dp.toPx() }
                                    }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                offsetX = (offsetX + dragAmount.x).coerceIn(
                                    with(density) { 10.dp.toPx() },
                                    maxXPx
                                )
                                offsetY = (offsetY + dragAmount.y).coerceIn(minYPx, maxYPx)
                            }
                        }
                        .testTag("mini_bubbles_anchor"),
                    contentAlignment = Alignment.Center
                ) {
                    Glossy3DBubbleSphere(
                        sizeDp = sizeDp,
                        mainColor = Color(bp.mainHex),
                        secondaryColor = Color(bp.secondaryHex),
                        rimColor = Color(bp.rimHex),
                        opacity = customization.opacity,
                        sheenPhase = phase,
                        icon = if (expanded) Icons.Filled.Close else bubbleStyleIcon(customization.iconStyle),
                        iconTint = EspressoInk,
                        contentDescription = if (expanded) "Close 3D bubble menu" else "Open 3D bubble menu"
                    )
                }
            }
        }
    }
}

@Composable
private fun Mini3DActionBubble(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    mainColor: Color,
    secondaryColor: Color,
    opacity: Float,
    alignRight: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = LocalPetalPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        if (alignRight) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.card.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.35f)),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
        Glossy3DBubbleSphere(
            sizeDp = 46.dp,
            mainColor = mainColor,
            secondaryColor = secondaryColor,
            rimColor = Color.White,
            opacity = opacity,
            sheenPhase = 0f,
            icon = icon,
            iconTint = iconTint,
            contentDescription = label
        )
        if (!alignRight) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.card.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.iconBorder.copy(alpha = 0.35f)),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun Glossy3DBubbleSphere(
    sizeDp: Dp,
    mainColor: Color,
    secondaryColor: Color,
    rimColor: Color,
    sheenPhase: Float,
    icon: ImageVector,
    iconTint: Color,
    contentDescription: String,
    opacity: Float = 0.96f,
    modifier: Modifier = Modifier
) {
    val alphaFactor = opacity.coerceIn(0.45f, 1.0f)
    Box(modifier = modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f - w * 0.03f
            val r = (minOf(w, h) / 2f) * 0.80f

            // Soft 3D floating shadow
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(EspressoInk.copy(alpha = 0.28f * alphaFactor), Color.Transparent),
                    center = Offset(cx, cy + r * 0.92f),
                    radius = r * 0.85f
                ),
                topLeft = Offset(cx - r * 0.72f, cy + r * 0.72f),
                size = Size(r * 1.44f, r * 0.38f)
            )

            // Main iridescent 3D sphere
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFDF9).copy(alpha = 0.95f * alphaFactor),
                        mainColor.copy(alpha = 0.78f * alphaFactor),
                        secondaryColor.copy(alpha = 0.84f * alphaFactor),
                        mainColor.copy(alpha = 0.92f * alphaFactor)
                    ),
                    center = Offset(cx - r * 0.30f, cy - r * 0.34f),
                    radius = r * 1.38f
                ),
                radius = r,
                center = Offset(cx, cy)
            )

            // Sweeping glass rim light
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f * alphaFactor),
                        mainColor.copy(alpha = 0.55f * alphaFactor),
                        secondaryColor.copy(alpha = 0.65f * alphaFactor),
                        rimColor.copy(alpha = 0.55f * alphaFactor),
                        Color.White.copy(alpha = 0.85f * alphaFactor)
                    ),
                    center = Offset(cx, cy)
                ),
                radius = r - r * 0.05f,
                center = Offset(cx, cy),
                style = Stroke(width = r * 0.10f)
            )

            // Bottom caustic light bounce
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.60f * alphaFactor), Color.Transparent),
                    center = Offset(cx + r * 0.18f, cy + r * 0.52f),
                    radius = r * 0.55f
                ),
                radius = r * 0.44f,
                center = Offset(cx + r * 0.14f, cy + r * 0.42f)
            )

            // Crisp glossy top-left specular crescent highlight
            val wobble = sin(sheenPhase.toDouble()).toFloat() * r * 0.03f
            rotate(degrees = -34f, pivot = Offset(cx - r * 0.34f, cy - r * 0.40f + wobble)) {
                drawOval(
                    color = Color.White.copy(alpha = 0.90f * alphaFactor),
                    topLeft = Offset(cx - r * 0.56f, cy - r * 0.55f + wobble),
                    size = Size(r * 0.44f, r * 0.27f)
                )
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.85f * alphaFactor),
                radius = r * 0.075f,
                center = Offset(cx - r * 0.12f, cy - r * 0.56f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint.copy(alpha = alphaFactor.coerceAtLeast(0.75f)),
            modifier = Modifier.size(sizeDp * 0.40f)
        )
    }
}
