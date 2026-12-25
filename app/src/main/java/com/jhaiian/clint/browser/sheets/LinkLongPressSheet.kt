package com.jhaiian.clint.browser.sheets
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Workspaces
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.PreferenceManager
import com.jhaiian.clint.R
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.ui.ClintSheetWindowInsets
import com.jhaiian.clint.ui.FaviconCache
import com.jhaiian.clint.ui.rememberClintSheetState
import com.jhaiian.clint.ui.rememberSheetFlingConnection
import com.jhaiian.clint.ui.theme.LocalClintColors
import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import com.jhaiian.clint.lucky.LuckyHandoff
import com.jhaiian.clint.lucky.luckyIcon
import com.jhaiian.clint.ui.ClintDialogStatusBarEffect
import com.jhaiian.clint.ui.theme.ClintColors

data class LinkLongPressRequest(val url: String, val linkText: String, val imageUrl: String = "", val imageAlt: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LinkLongPressSheet(request: LinkLongPressRequest, activity: MainActivity, onDismiss: () -> Unit) {
    val colors = LocalClintColors.current
    val context = LocalContext.current
    val sheetState = rememberClintSheetState()
    val flingBoundaryConnection = rememberSheetFlingConnection(sheetState, consumeFling = false)
    var favicon by remember(request.url) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(request.url) {
        val faviconUrl = FaviconCache.faviconUrlFor(request.url)
        if (faviconUrl.isNotEmpty()) FaviconCache.load(context, faviconUrl, incognito = activity.isIncognitoActive()) { bmp -> favicon = bmp }
    }

    fun dismissAnd(action: () -> Unit) {
        onDismiss()
        action()
    }

    val hasLinkText = request.linkText.isNotEmpty() && request.linkText != request.url
    val isVideoLink = remember(request.url) { LuckyHandoff.isVideoLink(request.url) }
    val incognito = remember { activity.isIncognitoActive() }
    val groupsEnabled = remember { activity.isTabGroupsEnabled() }
    val listState = rememberLazyListState()
    val configuration = LocalConfiguration.current

    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
    val maxSheetHeight = if (isPortrait) {
        (configuration.screenHeightDp.dp * 0.8f).coerceAtLeast(320.dp)
    } else {
        (configuration.screenHeightDp.dp - 96.dp).coerceAtLeast(320.dp)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        contentWindowInsets = { ClintSheetWindowInsets },
        containerColor = colors.popupBackground,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.divider) }
    ) {
        ClintDialogStatusBarEffect()
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = maxSheetHeight).nestedScroll(flingBoundaryConnection), state = listState) {
        item {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().widthIn(max = LongPressContentMaxWidth).padding(bottom = 8.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinkFaviconChip(favicon, colors)
                Column(Modifier.padding(start = 14.dp)) {
                    if (hasLinkText) {
                        Text(request.linkText, color = colors.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Text(request.url, color = colors.secondaryText, fontSize = 12.5.sp, maxLines = 2)
                }
            }

            LongPressSheetDivider()

            LongPressActionRow(Icons.AutoMirrored.Filled.OpenInNew, stringResource(R.string.link_open_in_new_tab), iconRes = R.drawable.pui_ic_open_in_new) {
                dismissAnd { activity.onLinkOpenInNewTab(request.url) }
            }
            LongPressActionRow(Icons.Filled.Tab, stringResource(R.string.link_open_new_tab_background), iconRes = R.drawable.pui_ic_tab) {
                dismissAnd { activity.onLinkOpenNewTabBackground(request.url) }
            }
            if (groupsEnabled) {
                LongPressActionRow(Icons.Filled.Workspaces, stringResource(R.string.link_open_in_new_tab_in_group), iconRes = R.drawable.pui_ic_group) {
                    dismissAnd { activity.onLinkOpenInNewTabInGroup(request.url) }
                }
            }
            if (incognito) {
                LongPressActionRow(Icons.Filled.Visibility, stringResource(R.string.link_open_in_normal_tab), iconRes = R.drawable.pui_ic_eye) {
                    dismissAnd { activity.onLinkOpenInNormalTab(request.url) }
                }
            } else {
                LongPressActionRow(Icons.Filled.VisibilityOff, stringResource(R.string.link_open_incognito), iconRes = R.drawable.pui_ic_incognito) {
                    dismissAnd { activity.onLinkOpenIncognito(request.url) }
                }
            }
            LongPressActionRow(Icons.Filled.ZoomIn, stringResource(R.string.link_preview_page), iconRes = R.drawable.pui_ic_zoom) {
                dismissAnd { activity.onLinkPreviewPage(request.url) }
            }
            LongPressActionRow(Icons.Filled.ContentCopy, stringResource(R.string.link_copy_address), iconRes = R.drawable.pui_ic_copy) {
                dismissAnd { activity.onLinkCopyAddress(request.url) }
            }
            if (hasLinkText) {
                LongPressActionRow(Icons.Filled.ContentCopy, stringResource(R.string.link_copy_text), iconRes = R.drawable.pui_ic_copy) {
                    dismissAnd { activity.onLinkCopyText(request.url, request.linkText) }
                }
            }
            LongPressActionRow(Icons.Filled.Share, stringResource(R.string.link_share), iconRes = R.drawable.pui_ic_share) {
                dismissAnd { activity.onLinkShare(request.url) }
            }
            if (isVideoLink) {
                LongPressActionRow(luckyIcon(), stringResource(R.string.lucky_play_with)) {
                    dismissAnd { activity.onLinkPlayWithLucky(request.url, request.linkText) }
                }
            }
            if (request.imageUrl.isNotEmpty()) {
                LongPressSheetDivider()
                LongPressActionRow(Icons.Filled.Download, stringResource(R.string.image_download), iconRes = R.drawable.pui_ic_download) {
                    dismissAnd { activity.onImageDownload(request.imageUrl, request.imageAlt) }
                }
                LongPressActionRow(Icons.Filled.Image, stringResource(R.string.image_preview), iconRes = R.drawable.pui_ic_image) {
                    dismissAnd { activity.onImagePreview(request.imageUrl) }
                }
                LongPressActionRow(Icons.AutoMirrored.Filled.OpenInNew, stringResource(R.string.image_open_in_new_tab), iconRes = R.drawable.pui_ic_open_in_new) {
                    dismissAnd { activity.onImageOpenInNewTab(request.imageUrl) }
                }
                LongPressActionRow(Icons.Filled.ContentCopy, stringResource(R.string.image_copy), iconRes = R.drawable.pui_ic_copy) {
                    dismissAnd { activity.onImageCopy(request.imageUrl) }
                }
                LongPressActionRow(Icons.Filled.Share, stringResource(R.string.image_share), iconRes = R.drawable.pui_ic_share) {
                    dismissAnd { activity.onImageShare(request.imageUrl) }
                }
            }
        }
        }
        }
        }
    }
}

@Composable
private fun LinkFaviconChip(favicon: Bitmap?, colors: ClintColors) {
    val chipShape = RoundedCornerShape(11.dp)
    val needsLightBacking = !colors.isLight && favicon != null && remember(favicon) { isDarkFavicon(favicon) }
    Box(
        Modifier.size(40.dp).clip(chipShape).background(colors.surfaceVariant).border(1.dp, colors.popupStroke, chipShape),
        contentAlignment = Alignment.Center
    ) {
        if (favicon != null) {
            if (needsLightBacking) {
                Box(
                    Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.90f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(22.dp))
                }
            } else {
                Image(favicon.asImageBitmap(), contentDescription = null, modifier = Modifier.size(22.dp))
            }
        } else {
            Icon(
                painter = androidx.compose.ui.res.painterResource(R.drawable.pui_ic_link),
                contentDescription = null,
                tint = colors.iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun isDarkFavicon(bmp: Bitmap): Boolean {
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
