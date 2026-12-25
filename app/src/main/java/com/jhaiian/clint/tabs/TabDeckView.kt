package com.jhaiian.clint.tabs

import android.graphics.Bitmap
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.FaviconCache
import com.jhaiian.clint.ui.theme.LocalClintColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.absoluteValue

enum class TabViewMode(val key: String) {
    GRID("grid"),
    LIST("list"),
    DECK("deck");

    companion object {
        fun fromKey(key: String?, legacyList: Boolean): TabViewMode =
            entries.find { it.key == key } ?: if (legacyList) LIST else GRID
    }
}

@Composable
internal fun TabDeckView(
    tabs: List<TabPreview>,
    groups: List<TabGroup>,
    scrollToGroupId: String?,
    onScrolledToGroup: () -> Unit,
    activeTabId: String?,
    glassEnabled: Boolean,
    onSelect: (String) -> Unit,
    onClose: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (tabs.isEmpty()) return
    val groupsById = remember(groups) { groups.associateBy { it.id } }
    val initialIndex = remember(tabs.size, activeTabId) {
        tabs.indexOfFirst { it.id == activeTabId }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { tabs.size })
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val bottomPadding = if (glassEnabled) 104.dp else 16.dp

    LaunchedEffect(scrollToGroupId, tabs) {
        val target = scrollToGroupId ?: return@LaunchedEffect
        val targetIdx = tabs.indexOfFirst { it.groupId == target }
        if (targetIdx >= 0) {
            pagerState.animateScrollToPage(targetIdx)
        }
        onScrolledToGroup()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp
        val contentPadding = if (isTablet) {
            PaddingValues(start = 28.dp, end = 28.dp, top = 12.dp, bottom = bottomPadding)
        } else {
            PaddingValues(start = 36.dp, end = 36.dp, top = 8.dp, bottom = bottomPadding)
        }
        val pageSize = if (isTablet) PageSize.Fixed(340.dp) else PageSize.Fill
        val pageSpacing = if (isTablet) 18.dp else 14.dp

        HorizontalPager(
            state = pagerState,
            pageSize = pageSize,
            contentPadding = contentPadding,
            pageSpacing = pageSpacing,
            key = { index -> tabs[index].id },
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val preview = tabs[page]
            val group = preview.groupId?.let { groupsById[it] }
            val isActive = preview.id == activeTabId
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                .absoluteValue.coerceIn(0f, 1f)
            var dragY by remember(preview.id) { mutableFloatStateOf(0f) }
            val scope = rememberCoroutineScope()

            TabDeckCard(
                preview = preview,
                group = group,
                isActive = isActive,
                onSelect = { onSelect(preview.id) },
                onClose = { onClose(preview.id) },
                onToggleMute = { onToggleMute(preview.id) },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - 0.06f * pageOffset
                        scaleX = scale
                        scaleY = scale
                        alpha = (1f - 0.25f * pageOffset) * (1f - (dragY.absoluteValue / (dismissThresholdPx * 2.2f)).coerceIn(0f, 0.5f))
                        translationY = dragY
                    }
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            dragY = (dragY + delta).coerceAtMost(0f)
                        },
                        onDragStopped = {
                            if (dragY < -dismissThresholdPx) {
                                onClose(preview.id)
                            } else {
                                scope.launch {
                                    animate(dragY, 0f, animationSpec = tween(180)) { value, _ -> dragY = value }
                                }
                            }
                        }
                    )
            )
        }
    }
}

@Composable
private fun TabDeckCard(
    preview: TabPreview,
    group: TabGroup?,
    isActive: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val context = LocalContext.current
    val thumbnail by produceState<Bitmap?>(TabThumbnailCache.peek(preview.id), preview.id) {
        if (value == null) value = withContext(Dispatchers.IO) { TabThumbnailCache.get(context, preview.id) }
    }
    var favicon by remember(preview.url, preview.isIncognito) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(preview.url, preview.isIncognito) {
        if (preview.url.startsWith("http")) {
            val faviconUrl = FaviconCache.faviconUrlFor(preview.url)
            FaviconCache.load(context, faviconUrl, incognito = preview.isIncognito) { bmp -> favicon = bmp }
        }
    }
    val needsLightFaviconBg = !colors.isLight && favicon != null && remember(favicon) { isDarkDeckFavicon(favicon!!) }
    val shape = RoundedCornerShape(24.dp)
    val label = preview.title.ifBlank { preview.url.ifBlank { stringResource(R.string.new_tab) } }
    val borderColor = when {
        group != null -> Color(group.color)
        isActive -> colors.primary
        else -> colors.divider
    }
    val borderWidth = if (isActive) 2.5.dp else if (group != null) 1.5.dp else 1.dp

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 0.dp, bottom = 6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (needsLightFaviconBg) Color.White.copy(alpha = 0.90f) else colors.surfaceVariant)
            ) {
                when {
                    preview.isIncognito -> Icon(
                        painter = painterResource(R.drawable.pui_ic_incognito),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    favicon != null -> Image(
                        bitmap = favicon!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(if (needsLightFaviconBg) 16.dp else 22.dp).clip(CircleShape)
                    )
                    else -> Icon(
                        painter = painterResource(R.drawable.pui_ic_globe),
                        contentDescription = null,
                        tint = colors.iconTint,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = label,
                color = colors.onSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (group != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .widthIn(max = 110.dp)
                        .clip(CircleShape)
                        .background(tabGroupTint(group.color, colors.isLight, strong = true))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    TabGroupDot(group.color, 7.dp)
                    Text(
                        text = tabGroupDisplayName(group),
                        color = colors.onSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (preview.audio != null && (preview.audio.audible || preview.audio.muted)) {
                IconButton(onClick = onToggleMute, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = if (preview.audio.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                Icon(
                    painter = painterResource(R.drawable.pui_ic_close),
                    contentDescription = stringResource(R.string.close_tab),
                    tint = colors.iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Surface(
            shape = shape,
            color = colors.cardBackground,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = if (isActive) 8.dp else 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(shape)
                .clickable(onClick = onSelect)
        ) {
            if (thumbnail != null) {
                Image(
                    bitmap = thumbnail!!.asImageBitmap(),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.Medium,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(colors.surfaceVariant)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.pui_ic_globe),
                            contentDescription = null,
                            tint = colors.secondaryText.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = preview.url.ifBlank { label },
                            color = colors.secondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun isDarkDeckFavicon(bmp: Bitmap): Boolean {
    if (bmp.width <= 0 || bmp.height <= 0) return false
    val stepX = (bmp.width / 16).coerceAtLeast(1)
    val stepY = (bmp.height / 16).coerceAtLeast(1)
    var totalLum = 0f
    var count = 0
    var y = 0
    while (y < bmp.height) {
        var x = 0
        while (x < bmp.width) {
            val pixel = bmp.getPixel(x, y)
            val a = (pixel ushr 24) and 0xFF
            if (a > 128) {
                val r = ((pixel ushr 16) and 0xFF) / 255f
                val g = ((pixel ushr 8) and 0xFF) / 255f
                val b = (pixel and 0xFF) / 255f
                totalLum += 0.2126f * r + 0.7152f * g + 0.0722f * b
                count++
            }
            x += stepX
        }
        y += stepY
    }
    return count > 0 && (totalLum / count) < 0.25f
}
