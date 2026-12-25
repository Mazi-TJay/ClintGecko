package com.jhaiian.clint.mediacapture

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.MainUiState
import com.jhaiian.clint.browser.delegates.mountMediaCaptureDialog
import com.jhaiian.clint.ui.status.formatCompactCount
import com.jhaiian.clint.ui.theme.LocalClintColors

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
    val bottomPadding = with(density) { bottomPx.toDp() } + 16.dp + if (hasMegaFab) 72.dp else 0.dp

    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (colors.isLight) 0.55f else 0.30f),
            Color.White.copy(alpha = if (colors.isLight) 0.14f else 0.08f)
        )
    )

    AnimatedVisibility(
        visible = shouldShow,
        enter = fadeIn() + scaleIn(initialScale = 0.7f),
        exit = fadeOut() + scaleOut(targetScale = 0.7f),
        modifier = modifier.padding(end = 16.dp, bottom = bottomPadding)
    ) {
        Box(modifier = Modifier.size(52.dp)) {
            Surface(
                shape = CircleShape,
                color = colors.addressBarColor.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, rimBrush),
                shadowElevation = 6.dp,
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
