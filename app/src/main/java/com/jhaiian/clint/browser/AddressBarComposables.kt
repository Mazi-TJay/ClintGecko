package com.jhaiian.clint.browser
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VisibilityOff

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.jhaiian.clint.browser.delegates.navGoBack
import com.jhaiian.clint.browser.delegates.navGoForward
import com.jhaiian.clint.browser.delegates.navRefreshOrStop
import com.jhaiian.clint.browser.delegates.navToggleBookmark
import com.jhaiian.clint.browser.delegates.switchToTabMode
import com.jhaiian.clint.browser.gestures.BrowserGestureSettings
import com.jhaiian.clint.browser.gestures.GestureAction
import com.jhaiian.clint.browser.gestures.GestureSlot
import com.jhaiian.clint.browser.gestures.executeBrowserGesture
import com.jhaiian.clint.browser.menu.onMenuBookmarks
import com.jhaiian.clint.browser.menu.onMenuDownloads
import com.jhaiian.clint.browser.menu.onMenuHistory
import com.jhaiian.clint.browser.menu.onMenuShare
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.delegates.clipboardHasText
import com.jhaiian.clint.browser.delegates.copyCurrentPageLink
import com.jhaiian.clint.browser.delegates.pasteAndGo
import com.jhaiian.clint.browser.delegates.pasteIntoSearch
import com.jhaiian.clint.browser.delegates.openTranslatePage
import com.jhaiian.clint.extensions.ClintExtensions
import com.jhaiian.clint.extensions.ExtensionIconTile
import com.jhaiian.clint.extensions.ExtensionInfo
import com.jhaiian.clint.extensions.ExtensionStatus
import com.jhaiian.clint.ui.theme.LocalClintColors
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.browser.menu.ExtensionsSearchBarButton
import com.jhaiian.clint.browser.menu.MenuTriggerButton
import com.jhaiian.clint.browser.menu.onMenuExtensionClick
import com.jhaiian.clint.browser.menu.onMenuOpenExtensionSettings
import com.jhaiian.clint.browser.home.HOMEPAGE_SHAPE_PILL
import com.jhaiian.clint.browser.home.HOMEPAGE_SHAPE_ROUNDED
import com.jhaiian.clint.browser.toolbar.PROGRESS_PILL_FILL
import com.jhaiian.clint.browser.toolbar.PROGRESS_RIM_TRACE
import com.jhaiian.clint.browser.toolbar.PROGRESS_RING
import com.jhaiian.clint.browser.toolbar.ToolbarButton
import com.jhaiian.clint.browser.toolbar.ToolbarSlotAction
import com.jhaiian.clint.browser.toolbar.iconRes
import com.jhaiian.clint.browser.toolbar.searchBarShape
import com.jhaiian.clint.browser.toolbar.titleRes
import com.jhaiian.clint.mediacapture.MediaCaptureButtonMode
import com.jhaiian.clint.mediacapture.MediaCaptureStore
import com.jhaiian.clint.profiles.ProfileToolbarButton
import com.jhaiian.clint.translation.EmptyPageTranslationState
import com.jhaiian.clint.ui.status.formatCompactCount
import com.jhaiian.clint.util.stripUrlForDisplay

internal fun MainActivity.executeToolbarSlotAction(action: ToolbarSlotAction, onHomeClick: () -> Unit) {
    when (action) {
        ToolbarSlotAction.HOME -> onHomeClick()
        ToolbarSlotAction.DOWNLOADS -> onMenuDownloads()
        ToolbarSlotAction.BOOKMARKS -> onMenuBookmarks()
        ToolbarSlotAction.HISTORY -> onMenuHistory()
        ToolbarSlotAction.NEW_TAB -> if (uiState.isIncognito) onNewIncognitoTab() else onNewTab()
        ToolbarSlotAction.RELOAD -> navRefreshOrStop()
        ToolbarSlotAction.SHARE -> onMenuShare()
        ToolbarSlotAction.BACK -> navGoBack()
        ToolbarSlotAction.FORWARD -> navGoForward()
        ToolbarSlotAction.INCOGNITO -> switchToTabMode(!uiState.isIncognito)
        ToolbarSlotAction.NONE -> Unit
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FloatingGlassActionCircle(
    activity: MainActivity,
    tapAction: ToolbarSlotAction,
    longPressAction: ToolbarSlotAction,
    onHomeClick: () -> Unit,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val iconRes = tapAction.iconRes() ?: return
    val colors = LocalClintColors.current
    val haptic = LocalHapticFeedback.current
    val isDownloads = tapAction == ToolbarSlotAction.DOWNLOADS
    val activeDlCount = if (isDownloads) com.jhaiian.clint.downloads.ClintDownloadManager.activeCount() else 0
    val rimBrush = androidx.compose.ui.graphics.Brush.verticalGradient(
        listOf(
            androidx.compose.ui.graphics.Color.White.copy(alpha = if (colors.isLight) 0.65f else 0.34f),
            androidx.compose.ui.graphics.Color.White.copy(alpha = if (colors.isLight) 0.16f else 0.08f)
        )
    )
    Box(modifier = modifier.size(size)) {
        Surface(
            shape = CircleShape,
            color = colors.surface.copy(alpha = if (colors.isLight) 0.88f else 0.76f),
            border = BorderStroke(1.dp, rimBrush),
            shadowElevation = 8.dp,
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .combinedClickable(
                    onClick = { activity.executeToolbarSlotAction(tapAction, onHomeClick) },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (longPressAction != ToolbarSlotAction.NONE) {
                            activity.executeToolbarSlotAction(longPressAction, onHomeClick)
                        } else if (isDownloads) {
                            val i = android.content.Intent(activity, com.jhaiian.clint.settings.SettingsActivity::class.java)
                                .putExtra("destination", "downloads")
                            activity.startActivity(i)
                        }
                    }
                )
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = stringResource(tapAction.titleRes()),
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (activeDlCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .defaultMinSize(minWidth = 16.dp, minHeight = 16.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .padding(horizontal = 3.dp)
            ) {
                Text(
                    text = if (activeDlCount > 99) "99+" else activeDlCount.toString(),
                    color = colors.onPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ToolbarSlotActionButton(
    activity: MainActivity,
    action: ToolbarSlotAction,
    onHomeClick: () -> Unit,
    isPrimaryTint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val iconRes = action.iconRes() ?: return
    val colors = LocalClintColors.current
    val haptic = LocalHapticFeedback.current
    val isDownloads = action == ToolbarSlotAction.DOWNLOADS
    val activeDlCount = if (isDownloads) com.jhaiian.clint.downloads.ClintDownloadManager.activeCount() else 0
    val onClick: () -> Unit = { activity.executeToolbarSlotAction(action, onHomeClick) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .then(
                if (isDownloads) {
                    Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClickLabel = stringResource(R.string.download_settings_title),
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val i = android.content.Intent(activity, com.jhaiian.clint.settings.SettingsActivity::class.java)
                                .putExtra("destination", "downloads")
                            activity.startActivity(i)
                        }
                    )
                } else {
                    Modifier.clickable(onClick = onClick)
                }
            )
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = stringResource(action.titleRes()),
            tint = if (isPrimaryTint) colors.primary else colors.iconTint,
            modifier = Modifier.size(21.dp)
        )
        if (activeDlCount > 0) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 3.dp)
                    .defaultMinSize(minWidth = 15.dp, minHeight = 15.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .padding(horizontal = 3.dp)
            ) {
                Text(
                    text = if (activeDlCount > 99) "99+" else activeDlCount.toString(),
                    color = colors.onPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
        }
    }
}

@Composable
internal fun TopRimSheenOverlay(
    accentColor: Color,
    cornerRadiusPx: Float? = null,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "topRimSheen")
    val sweep by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "topRimSweep"
    )
    Canvas(modifier = modifier) {
        val inset = 1.dp.toPx()
        val r = (cornerRadiusPx ?: (size.height / 2f)).coerceIn(0f, size.height / 2f)
        val topPath = Path().apply {
            if (r > 2f) {
                moveTo(inset, r)
                arcTo(Rect(inset, inset, 2f * r - inset, 2f * r - inset), 180f, 90f, false)
                lineTo(size.width - r, inset)
                arcTo(Rect(size.width - 2f * r + inset, inset, size.width - inset, 2f * r - inset), 270f, 90f, false)
            } else {
                moveTo(inset, inset)
                lineTo(size.width - inset, inset)
            }
        }
        val centerX = sweep * size.width
        val halfSpan = size.width * 0.24f
        val sheenBrush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                accentColor.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.88f),
                accentColor.copy(alpha = 0.55f),
                Color.Transparent
            ),
            startX = centerX - halfSpan,
            endX = centerX + halfSpan
        )
        drawPath(
            path = topPath,
            brush = sheenBrush,
            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
        )
        drawPath(
            path = topPath,
            brush = sheenBrush,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
internal fun AddressBarRow(
    activity: MainActivity,
    isIncognito: Boolean,
    addressBarText: String,
    isSecure: Boolean,
    tabCountText: String,
    isMediaCaptureEnabled: Boolean,
    activeTabId: String?,
    onAddressBarClick: () -> Unit,
    onTabCountClick: () -> Unit,
    onMediaCaptureClick: () -> Unit,
    onSwipeTabChange: (Int) -> Boolean,
    onSiteInfoClick: () -> Unit = {},
    showHomeButton: Boolean = false,
    homeButtonOnRight: Boolean = false,
    stripUrlScheme: Boolean = false,
    onHomeClick: () -> Unit = {},
    openTabsSwipeDirection: Int = 0,
    isBottomBar: Boolean = false,
    floatingGlass: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val mediaCaptureCount = if (isMediaCaptureEnabled && activeTabId != null) {
        val items by MediaCaptureStore.observe(activeTabId).collectAsState()
        items.size
    } else 0
    val addressBarHint = stringResource(
        R.string.search_bar_hint,
        engineDisplayName(
            searchEngineFor(activity.prefs, activity.uiState.isIncognito),
            customSearchEngineName(activity.prefs, activity.uiState.isIncognito)
        )
    )
    val haptic = LocalHapticFeedback.current
    var showEditMenu by remember { mutableStateOf(false) }
    var canPaste by remember { mutableStateOf(false) }
    val activeWebView = remember(activeTabId, activity.uiState.tabsRevision) {
        activity.tabManager.find(activeTabId)?.webView
    }
    val translationState by (activeWebView?.translator?.state ?: EmptyPageTranslationState).collectAsState()
    val showTranslateButton = activity.uiState.showTranslateButton && addressBarText.isNotEmpty() &&
        (translationState.canTranslate || translationState.isRequested)
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var swipeDirection by remember { mutableIntStateOf(0) }
    val swipeThresholdPx = with(density) { 56.dp.toPx() }
    val maxDragPx = with(density) { 72.dp.toPx() }
    var verticalDrag by remember { mutableFloatStateOf(0f) }
    val openTabsThresholdPx = with(density) { 40.dp.toPx() }
    val openTabsFlingPx = with(density) { 600.dp.toPx() }
    val maxVerticalNudgePx = with(density) { 10.dp.toPx() }
    val verticalDragState = rememberDraggableState { delta -> verticalDrag += delta }
    LaunchedEffect(addressBarText) {
        if (swipeDirection != 0) {
            kotlinx.coroutines.delay(240)
            swipeDirection = 0
        }
    }
    val vPad = if (floatingGlass) 4.dp else if (activity.uiState.toolbarLayout.compact) 3.dp else 6.dp
    Row(
        modifier = modifier.fillMaxWidth().padding(
            start = if (floatingGlass) 6.dp else 8.dp,
            end = if (floatingGlass) 4.dp else 8.dp,
            top = vPad,
            bottom = vPad
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isIncognito) {
            Icon(
                painter = painterResource(R.drawable.pui_ic_incognito),
                contentDescription = stringResource(R.string.incognito),
                tint = colors.iconTint,
                modifier = Modifier.padding(end = 8.dp).size(20.dp)
            )
        }
        val homeAction = activity.uiState.toolbarLayout.homeSlotAction
        val showHomeSlot = !floatingGlass && showHomeButton && homeAction != ToolbarSlotAction.NONE
        if (showHomeSlot && !homeButtonOnRight) {
            ToolbarSlotActionButton(activity, homeAction, onHomeClick, modifier = Modifier.padding(end = 6.dp))
        }
        Surface(
            color = if (floatingGlass) colors.addressBarColor.copy(alpha = if (colors.isLight) 0.72f else 0.56f) else colors.addressBarColor,
            shape = if (floatingGlass) CircleShape else searchBarShape(activity.uiState.toolbarLayout.searchShape),
            border = if (floatingGlass) BorderStroke(0.75.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = if (colors.isLight) 0.45f else 0.16f)) else null,
            modifier = Modifier
                .weight(1f)
                .height(
                    if (floatingGlass) {
                        if (activity.uiState.toolbarLayout.compact) 36.dp else 40.dp
                    } else {
                        if (activity.uiState.toolbarLayout.compact) 40.dp else 48.dp
                    }
                )
                .combinedClickable(
                    onClick = onAddressBarClick,
                    onLongClick = {
                        canPaste = activity.clipboardHasText()
                        if (addressBarText.isNotEmpty() || canPaste) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showEditMenu = true
                        }
                    }
                )
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { delta ->
                        dragOffset = (dragOffset + delta).coerceIn(-maxDragPx, maxDragPx)
                    },
                    onDragStopped = {
                        val value = dragOffset
                        val settle: suspend (Float) -> Unit = { start ->
                            androidx.compose.animation.core.animate(start, 0f, animationSpec = tween(220)) { v, _ -> dragOffset = v }
                        }
                        val gesturesEnabled = BrowserGestureSettings.isEnabled(activity)
                        when {
                            value <= -swipeThresholdPx -> {
                                if (gesturesEnabled) {
                                    val action = BrowserGestureSettings.actionFor(activity, GestureSlot.BAR_SWIPE_LEFT)
                                    when (action) {
                                        GestureAction.NEXT_TAB -> {
                                            swipeDirection = -1
                                            if (onSwipeTabChange(-1)) dragOffset = 0f else settle(value)
                                        }
                                        GestureAction.PREV_TAB -> {
                                            swipeDirection = 1
                                            if (onSwipeTabChange(1)) dragOffset = 0f else settle(value)
                                        }
                                        GestureAction.NONE -> settle(value)
                                        else -> {
                                            activity.executeBrowserGesture(action)
                                            settle(value)
                                        }
                                    }
                                } else {
                                    swipeDirection = -1
                                    if (onSwipeTabChange(-1)) dragOffset = 0f else settle(value)
                                }
                            }
                            value >= swipeThresholdPx -> {
                                if (gesturesEnabled) {
                                    val action = BrowserGestureSettings.actionFor(activity, GestureSlot.BAR_SWIPE_RIGHT)
                                    when (action) {
                                        GestureAction.PREV_TAB -> {
                                            swipeDirection = 1
                                            if (onSwipeTabChange(1)) dragOffset = 0f else settle(value)
                                        }
                                        GestureAction.NEXT_TAB -> {
                                            swipeDirection = -1
                                            if (onSwipeTabChange(-1)) dragOffset = 0f else settle(value)
                                        }
                                        GestureAction.NONE -> settle(value)
                                        else -> {
                                            activity.executeBrowserGesture(action)
                                            settle(value)
                                        }
                                    }
                                } else {
                                    swipeDirection = 1
                                    if (onSwipeTabChange(1)) dragOffset = 0f else settle(value)
                                }
                            }
                            else -> settle(value)
                        }
                    }
                )
                .draggable(
                    orientation = Orientation.Vertical,
                    enabled = openTabsSwipeDirection != 0,
                    state = verticalDragState,
                    onDragStopped = { velocity ->
                        val distance = verticalDrag * openTabsSwipeDirection
                        val fling = velocity * openTabsSwipeDirection
                        verticalDrag = 0f
                        if (distance >= openTabsThresholdPx || (distance > 0f && fling >= openTabsFlingPx)) onTabCountClick()
                    }
                )
        ) {
            if (showEditMenu) {
                AddressBarEditMenu(
                    above = isBottomBar,
                    showCopy = addressBarText.isNotEmpty(),
                    showPaste = canPaste,
                    onCopy = {
                        showEditMenu = false
                        activity.copyCurrentPageLink(addressBarText)
                    },
                    onPaste = {
                        showEditMenu = false
                        activity.pasteIntoSearch(isBottomBar)
                    },
                    onPasteAndGo = {
                        showEditMenu = false
                        activity.pasteAndGo(isBottomBar)
                    },
                    onDismiss = { showEditMenu = false }
                )
            }
            val isLoading = activity.uiState.isPageLoading
            val loadProgress = activity.uiState.pageLoadProgress
            val progressStyle = activity.uiState.toolbarLayout.progressStyle
            val activelyLoading = isLoading && loadProgress < 100
            val animatedLoadProgress by animateFloatAsState(
                targetValue = (loadProgress / 100f).coerceIn(0f, 1f),
                animationSpec = tween(180),
                label = "urlPillProgress"
            )
            val showPillFill = progressStyle == PROGRESS_PILL_FILL && activelyLoading
            val showRimTrace = progressStyle == PROGRESS_RIM_TRACE && activelyLoading
            val showRing = progressStyle == PROGRESS_RING && activelyLoading
            val searchShapeKey = activity.uiState.toolbarLayout.searchShape
            Box(modifier = Modifier.fillMaxSize()) {
                if (showPillFill) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = (size.width * animatedLoadProgress.coerceAtLeast(0.05f)).coerceAtMost(size.width)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    colors.primary.copy(alpha = 0.12f),
                                    colors.primary.copy(alpha = 0.24f),
                                    colors.primary.copy(alpha = 0.36f)
                                ),
                                startX = 0f,
                                endX = w
                            ),
                            size = Size(w, size.height)
                        )
                        drawRect(
                            color = Color.White.copy(alpha = 0.22f),
                            size = Size(w, 1.dp.toPx())
                        )
                        val haloLeft = w - 10.dp.toPx()
                        val haloRight = w + 4.dp.toPx()
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    colors.primary.copy(alpha = 0.42f),
                                    Color.White.copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                startX = haloLeft,
                                endX = haloRight
                            ),
                            topLeft = Offset(haloLeft, 0f),
                            size = Size(14.dp.toPx(), size.height)
                        )
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    colors.primary.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.85f),
                                    colors.primary.copy(alpha = 0.55f)
                                ),
                                startY = 0f,
                                endY = size.height
                            ),
                            start = Offset(w, 0f),
                            end = Offset(w, size.height),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 6.dp, end = 16.dp)
                        .graphicsLayer {
                            translationX = dragOffset
                            translationY = (verticalDrag * openTabsSwipeDirection).coerceIn(0f, maxVerticalNudgePx) * openTabsSwipeDirection
                        }
                ) {
                    val hasSiteInfo = addressBarText.isNotEmpty()
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .then(
                                if (hasSiteInfo) {
                                    Modifier.clickable(
                                        onClickLabel = stringResource(R.string.site_info_title),
                                        onClick = onSiteInfoClick
                                    )
                                } else Modifier
                            )
                    ) {
                        AnimatedContent(
                            targetState = showRing,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.75f)) togetherWith
                                    (fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.75f))
                            },
                            label = "padlockMorph"
                        ) { ringActive ->
                            when {
                                ringActive -> CircularProgressIndicator(
                                    color = colors.primary,
                                    trackColor = colors.primary.copy(alpha = 0.20f),
                                    strokeWidth = 2.2.dp,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier.size(18.dp)
                                )
                                !hasSiteInfo -> Icon(
                                    painter = painterResource(R.drawable.pui_ic_search),
                                    contentDescription = null,
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                isSecure -> Icon(
                                    painter = painterResource(R.drawable.pui_ic_lock),
                                    contentDescription = stringResource(R.string.site_info_title),
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                                else -> Icon(
                                    imageVector = Icons.Filled.LockOpen,
                                    contentDescription = stringResource(R.string.site_info_title),
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    AnimatedContent(
                        targetState = addressBarText,
                        transitionSpec = {
                            if (swipeDirection < 0) {
                                (slideInHorizontally(tween(220)) { it } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(220)) { -it } + fadeOut(tween(220)))
                            } else if (swipeDirection > 0) {
                                (slideInHorizontally(tween(220)) { -it } + fadeIn(tween(220))) togetherWith
                                    (slideOutHorizontally(tween(220)) { it } + fadeOut(tween(220)))
                            } else {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(180))
                            }
                        },
                        modifier = Modifier.padding(start = 4.dp).weight(1f)
                    ) { text ->
                        Text(
                            text = if (text.isEmpty()) addressBarHint else if (stripUrlScheme) stripUrlForDisplay(text) else text,
                            color = if (text.isEmpty()) colors.secondaryText else colors.onSurface,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (showTranslateButton) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(
                                    onClickLabel = stringResource(R.string.translation_menu_translate),
                                    onClick = { activity.openTranslatePage() }
                                )
                        ) {
                            if (translationState.isTranslating) {
                                CircularProgressIndicator(
                                    color = colors.primary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = stringResource(R.string.translation_menu_translate),
                                    tint = if (translationState.isTranslated) colors.primary else colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                if (showRimTrace) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val inset = 1.25.dp.toPx()
                        val r = when {
                            floatingGlass || searchShapeKey == HOMEPAGE_SHAPE_PILL -> size.height / 2f
                            searchShapeKey == HOMEPAGE_SHAPE_ROUNDED -> 12.dp.toPx().coerceAtMost(size.height / 2f)
                            else -> 0f
                        }
                        val topPath = Path().apply {
                            if (r > 2f) {
                                moveTo(inset, r)
                                arcTo(Rect(inset, inset, 2f * r - inset, 2f * r - inset), 180f, 90f, false)
                                lineTo(size.width - r, inset)
                                arcTo(Rect(size.width - 2f * r + inset, inset, size.width - inset, 2f * r - inset), 270f, 90f, false)
                            } else {
                                moveTo(inset, inset)
                                lineTo(size.width - inset, inset)
                            }
                        }
                        val measure = PathMeasure().apply { setPath(topPath, false) }
                        val dstPath = Path()
                        val stopDistance = measure.length * animatedLoadProgress.coerceAtLeast(0.06f)
                        measure.getSegment(0f, stopDistance, dstPath, true)
                        drawPath(
                            path = dstPath,
                            color = colors.primary.copy(alpha = 0.30f),
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = dstPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    colors.primary.copy(alpha = 0.70f),
                                    colors.primary,
                                    Color.White.copy(alpha = 0.88f)
                                )
                            ),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                if (!floatingGlass && showRing) {
                    val cornerRadiusPx = when (searchShapeKey) {
                        HOMEPAGE_SHAPE_PILL -> null
                        HOMEPAGE_SHAPE_ROUNDED -> with(density) { 12.dp.toPx() }
                        else -> 0f
                    }
                    TopRimSheenOverlay(
                        accentColor = colors.primary,
                        cornerRadiusPx = cornerRadiusPx,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        if (showHomeSlot && homeButtonOnRight) {
            ToolbarSlotActionButton(activity, homeAction, onHomeClick, modifier = Modifier.padding(start = 6.dp))
        }
        activity.uiState.toolbarLayout.visibleButtons.forEach { button ->
            when (button) {
                ToolbarButton.EXTENSIONS -> {
                    val pinnedLimit = ClintExtensions.pinnedLimit(LocalConfiguration.current.screenWidthDp)
                    val pinnedExtensions = visiblePinnedExtensions(isIncognito)
                    val overflowIds = pinnedExtensions.drop(pinnedLimit).map { it.id }.toSet()
                    PinnedExtensionButtons(activity, pinnedExtensions.take(pinnedLimit))
                    if (ClintExtensions.buttonPinned || overflowIds.isNotEmpty()) {
                        ExtensionsSearchBarButton(activity, overflowIds)
                    }
                }
                ToolbarButton.MEDIA_CAPTURE -> {
                    if (isMediaCaptureEnabled && activity.uiState.mediaCaptureButtonMode == MediaCaptureButtonMode.TOOLBAR) {
                        Box(
                            modifier = Modifier
                                .padding(start = 10.dp)
                                .size(34.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onMediaCaptureClick)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pui_ic_video),
                                    contentDescription = stringResource(R.string.menu_media_capture),
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (mediaCaptureCount > 0) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .defaultMinSize(minWidth = 13.dp)
                                        .height(13.dp)
                                        .clip(RoundedCornerShape(6.5.dp))
                                        .background(colors.primary)
                                        .padding(horizontal = 3.dp)
                                ) {
                                    Text(
                                        text = formatCompactCount(mediaCaptureCount.toLong()),
                                        color = colors.onPrimary,
                                        fontSize = 9.sp,
                                        lineHeight = 9.sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                ToolbarButton.PROFILE -> {
                    if (!isIncognito) ProfileToolbarButton(activity)
                }
                ToolbarButton.DOWNLOADS -> {
                    if (!floatingGlass) {
                        val dlAction = activity.uiState.toolbarLayout.downloadsSlotAction
                        if (dlAction != ToolbarSlotAction.NONE) {
                            ToolbarSlotActionButton(
                                activity = activity,
                                action = dlAction,
                                onHomeClick = onHomeClick,
                                isPrimaryTint = dlAction == ToolbarSlotAction.DOWNLOADS,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }
                }
                ToolbarButton.TAB_COUNT -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .defaultMinSize(minWidth = 34.dp, minHeight = 26.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .border(2.dp, colors.primary, RoundedCornerShape(5.dp))
                            .combinedClickable(
                                onClick = onTabCountClick,
                                onLongClickLabel = stringResource(if (isIncognito) R.string.new_incognito_tab else R.string.new_tab),
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isIncognito) activity.onNewIncognitoTab() else activity.onNewTab()
                                }
                            )
                            .padding(horizontal = 5.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = tabCountText,
                            color = colors.primary,
                            fontSize = 12.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 0.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            style = LocalTextStyle.current.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            )
                        )
                    }
                }
                ToolbarButton.MENU -> {
                    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
                    if (isTablet) {
                        val ui = activity.uiState
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            IconButton(
                                onClick = { activity.navGoBack() },
                                enabled = ui.canGoBack,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pui_ic_back),
                                    contentDescription = stringResource(R.string.back),
                                    tint = colors.iconTint.copy(alpha = if (ui.canGoBack) 1f else 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { activity.navGoForward() },
                                enabled = ui.canGoForward,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pui_ic_forward),
                                    contentDescription = "Forward",
                                    tint = colors.iconTint.copy(alpha = if (ui.canGoForward) 1f else 0.35f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { activity.navRefreshOrStop() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(if (ui.isPageLoading) R.drawable.pui_ic_close else R.drawable.pui_ic_reload),
                                    contentDescription = if (ui.isPageLoading) "Stop" else "Refresh",
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { activity.navToggleBookmark() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pui_ic_bookmark),
                                    contentDescription = stringResource(R.string.menu_bookmarks),
                                    tint = if (ui.isBookmarked) colors.primary else colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { activity.onMenuShare() },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.pui_ic_share),
                                    contentDescription = stringResource(R.string.download_menu_share),
                                    tint = colors.iconTint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.padding(start = 4.dp).size(40.dp), contentAlignment = Alignment.Center) {
                        MenuTriggerButton(activity)
                    }
                }
            }
        }
    }
}

private fun visiblePinnedExtensions(isIncognito: Boolean): List<ExtensionInfo> {
    val pinnedIds = ClintExtensions.pinnedIds
    if (pinnedIds.isEmpty()) return emptyList()
    return ClintExtensions.extensions.filter {
        it.id in pinnedIds && it.status == ExtensionStatus.ON && (!isIncognito || it.allowedInPrivate)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedExtensionButtons(activity: MainActivity, pinned: List<ExtensionInfo>) {
    val colors = LocalClintColors.current
    pinned.forEach { info ->
        val action = ClintExtensions.actionFor(info.id)
        val actionable = action != null && action.enabled != false
        val badge = action?.badgeText?.takeIf { it.isNotBlank() }
        val bitmap = ClintExtensions.actionIcons[info.id] ?: ClintExtensions.icons[info.id]
        Box(
            modifier = Modifier
                .padding(start = 10.dp)
                .size(34.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        onClickLabel = info.name,
                        onClick = { activity.onMenuExtensionClick(info.id, actionable) },
                        onLongClick = { activity.onMenuOpenExtensionSettings(info.id) }
                    )
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = info.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(22.dp).alpha(if (actionable || action == null) 1f else 0.5f)
                    )
                } else {
                    ExtensionIconTile(null, info.id, info.name, 22.dp)
                }
            }
            if (badge != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 2.dp, y = (-2).dp)
                        .defaultMinSize(minWidth = 13.dp)
                        .height(13.dp)
                        .clip(RoundedCornerShape(6.5.dp))
                        .background(colors.primary)
                        .padding(horizontal = 3.dp)
                ) {
                    Text(
                        text = badge,
                        color = colors.onPrimary,
                        fontSize = 9.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private class AddressBarEditMenuPositionProvider(
    private val above: Boolean,
    private val gapPx: Int,
    private val insetPx: Int
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val x = if (layoutDirection == LayoutDirection.Ltr) {
            anchorBounds.left + insetPx
        } else {
            anchorBounds.right - insetPx - popupContentSize.width
        }
        val y = if (above) anchorBounds.top - gapPx - popupContentSize.height else anchorBounds.bottom + gapPx
        return IntOffset(
            x.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
            y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0))
        )
    }
}

@Composable
private fun AddressBarEditMenu(
    above: Boolean,
    showCopy: Boolean,
    showPaste: Boolean,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onPasteAndGo: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val positionProvider = remember(above, density) {
        with(density) {
            AddressBarEditMenuPositionProvider(above, 6.dp.roundToPx(), 16.dp.roundToPx())
        }
    }
    Popup(
        popupPositionProvider = positionProvider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            color = colors.popupBackground,
            contentColor = colors.popupText,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, colors.popupStroke),
            shadowElevation = 6.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                if (showCopy) AddressBarEditMenuAction(stringResource(R.string.action_copy), onCopy)
                if (showPaste) {
                    AddressBarEditMenuAction(stringResource(R.string.address_bar_paste), onPaste)
                    AddressBarEditMenuAction(stringResource(R.string.address_bar_paste_and_go), onPasteAndGo)
                }
            }
        }
    }
}

@Composable
private fun AddressBarEditMenuAction(text: String, onClick: () -> Unit) {
    val colors = LocalClintColors.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = colors.popupText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}
