package com.jhaiian.clint.mediacapture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.MainUiState
import com.jhaiian.clint.browser.delegates.mountMediaCaptureDialog
import com.jhaiian.clint.ui.status.formatCompactCount
import com.jhaiian.clint.ui.theme.LocalClintColors
import kotlin.math.roundToInt

private const val PREF_FAB_LEFT = "media_capture_fab_left"
private const val PREF_FAB_Y_FRAC = "media_capture_fab_y_frac"

@Composable
internal fun MediaCaptureFloatingButton(
    activity: MainActivity,
    state: MainUiState,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val mode = state.mediaCaptureButtonMode
    val floatingEnabled = mode == MediaCaptureButtonMode.FLOATING_ON_DETECT ||
        mode == MediaCaptureButtonMode.FLOATING_ALWAYS
    val activeTabId = state.activeTabId
    val mediaCount = if (state.isMediaCaptureEnabled && floatingEnabled && activeTabId != null) {
        val items by MediaCaptureStore.observe(activeTabId).collectAsState()
        items.size
    } else 0
    val shouldShow = visible && state.isMediaCaptureEnabled && floatingEnabled &&
        (mode == MediaCaptureButtonMode.FLOATING_ALWAYS || (mode == MediaCaptureButtonMode.FLOATING_ON_DETECT && mediaCount > 0))
    val hasMegaFab = activeTabId?.let { state.megaOffers[it] } != null
    val findBottom = if (state.find.open && !state.find.barAtTop) state.find.barHeightPx else 0
    val bottomPx = maxOf(state.contentPaddingBottomPx, state.imeInsetPx) + findBottom
    val bottomMarginPx = bottomPx + with(density) { (16.dp + if (hasMegaFab) 72.dp else 0.dp).toPx() }
    val topMarginPx = state.statusBarInsetPx + with(density) { 16.dp.toPx() }
    val sideMarginPx = with(density) { 16.dp.toPx() }
    val fabSizeDp = 52.dp
    val fabSizePx = with(density) { fabSizeDp.toPx() }

    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (colors.isLight) 0.55f else 0.30f),
            Color.White.copy(alpha = if (colors.isLight) 0.14f else 0.08f)
        )
    )

    var dockLeft by remember { mutableStateOf(activity.prefs.getBoolean(PREF_FAB_LEFT, false)) }
    var yFrac by remember { mutableFloatStateOf(activity.prefs.getFloat(PREF_FAB_Y_FRAC, 0.78f)) }
    var isDragging by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxW = with(density) { maxWidth.toPx() }
        val maxH = with(density) { maxHeight.toPx() }
        val minY = topMarginPx.coerceAtMost((maxH - fabSizePx).coerceAtLeast(0f))
        val maxY = (maxH - bottomMarginPx - fabSizePx).coerceAtLeast(minY)
        val snapX = if (dockLeft) sideMarginPx else (maxW - fabSizePx - sideMarginPx).coerceAtLeast(sideMarginPx)
        val snapY = (minY + (maxY - minY) * yFrac.coerceIn(0f, 1f)).coerceIn(minY, maxY)

        val animX by animateFloatAsState(
            targetValue = if (isDragging) dragX else snapX,
            animationSpec = spring(stiffness = 500f, dampingRatio = 0.8f),
            label = "mediaFabX"
        )
        val animY by animateFloatAsState(
            targetValue = if (isDragging) dragY else snapY,
            animationSpec = spring(stiffness = 500f, dampingRatio = 0.85f),
            label = "mediaFabY"
        )

        val renderX = if (isDragging) dragX else animX
        val renderY = if (isDragging) dragY else animY

        AnimatedVisibility(
            visible = shouldShow,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 0.7f),
            modifier = Modifier.offset { IntOffset(renderX.roundToInt(), renderY.roundToInt()) }
        ) {
            Box(
                modifier = Modifier
                    .size(fabSizeDp)
                    .pointerInput(maxW, maxH, minY, maxY) {
                        detectDragGestures(
                            onDragStart = {
                                isDragging = true
                                dragX = snapX
                                dragY = snapY
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                dragX = (dragX + amount.x).coerceIn(0f, (maxW - fabSizePx).coerceAtLeast(0f))
                                dragY = (dragY + amount.y).coerceIn(minY, maxY)
                            },
                            onDragEnd = {
                                val centerX = dragX + fabSizePx / 2f
                                val newLeft = centerX < maxW / 2f
                                val range = (maxY - minY).coerceAtLeast(1f)
                                val newFrac = ((dragY - minY) / range).coerceIn(0f, 1f)
                                dockLeft = newLeft
                                yFrac = newFrac
                                isDragging = false
                                activity.prefs.edit()
                                    .putBoolean(PREF_FAB_LEFT, newLeft)
                                    .putFloat(PREF_FAB_Y_FRAC, newFrac)
                                    .apply()
                            },
                            onDragCancel = {
                                isDragging = false
                            }
                        )
                    }
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.addressBarColor.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, rimBrush),
                    shadowElevation = if (isDragging) 12.dp else 6.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { activity.mountMediaCaptureDialog() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.pui_ic_video),
                            contentDescription = stringResource(R.string.menu_media_capture),
                            tint = if (mediaCount > 0) colors.primary else colors.iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (mediaCount > 0) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 1.dp, y = 1.dp)
                            .defaultMinSize(minWidth = 17.dp)
                            .height(17.dp)
                            .clip(RoundedCornerShape(8.5.dp))
                            .background(colors.primary)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = formatCompactCount(mediaCount.toLong()),
                            color = colors.onPrimary,
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
