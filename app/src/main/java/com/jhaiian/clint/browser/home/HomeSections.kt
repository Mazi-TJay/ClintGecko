package com.jhaiian.clint.browser.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.layer.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.rememberClintFavicon
import com.jhaiian.clint.ui.glass.GlassGroup
import com.jhaiian.clint.ui.glass.GlassScope
import com.jhaiian.clint.ui.theme.LocalClintColors

internal val LocalHomeGlassScope = compositionLocalOf<GlassScope?> { null }
internal val LocalHomeGlassEnabled = compositionLocalOf { false }

private fun homeGlassRimBrush(isLight: Boolean): Brush = Brush.verticalGradient(
    if (isLight) {
        listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.25f))
    } else {
        listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.06f))
    }
)

@Composable
internal fun HomeHero(isIncognito: Boolean, showGlow: Boolean, compact: Boolean, greeting: String, style: String, title: String) {
    val colors = LocalClintColors.current
    val glassScope = LocalHomeGlassScope.current
    val glassEnabled = LocalHomeGlassEnabled.current
    val glowSize = if (compact) 84.dp else 112.dp
    val cardSize = if (compact) 64.dp else 84.dp
    val shape = if (glassEnabled) CircleShape else RoundedCornerShape(22.dp)
    val showLogo = style != HOMEPAGE_HERO_TEXT
    val showText = style != HOMEPAGE_HERO_LOGO
    val heroInteraction = remember { MutableInteractionSource() }
    val heroPressed by heroInteraction.collectIsPressedAsState()
    var spinTarget by remember { mutableFloatStateOf(0f) }
    val spinAngle by animateFloatAsState(
        targetValue = spinTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "heroSpin"
    )
    val heroScale by animateFloatAsState(
        targetValue = if (heroPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "heroScale"
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (showLogo) Box(modifier = Modifier.size(glowSize), contentAlignment = Alignment.Center) {
            if (showGlow || (glassEnabled && !colors.isLight)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFF38BDF8).copy(alpha = if (glassEnabled) 0.24f else 0.30f),
                                    colors.primary.copy(alpha = if (glassEnabled) 0.14f else 0.0f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
            }
            val medallionModifier = if (glassScope != null) {
                with(glassScope) {
                    Modifier
                        .size(cardSize)
                        .graphicsLayer { scaleX = heroScale; scaleY = heroScale }
                        .glass(
                            cornerRadius = cardSize / 2,
                            tint = colors.cardBackground.copy(alpha = if (colors.isLight) 0.55f else 0.34f)
                        )
                        .border(1.2.dp, homeGlassRimBrush(colors.isLight), shape)
                        .clickable(interactionSource = heroInteraction, indication = null) {
                            if (!isIncognito) spinTarget += 360f
                        }
                }
            } else {
                Modifier
                    .size(cardSize)
                    .clip(shape)
                    .background(colors.cardBackground.copy(alpha = LocalHomeCardAlpha.current))
                    .border(1.dp, colors.primary.copy(alpha = 0.25f), shape)
            }
            Box(
                modifier = medallionModifier,
                contentAlignment = Alignment.Center
            ) {
                if (isIncognito) {
                    Icon(
                        painter = painterResource(R.drawable.pui_ic_incognito),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(if (compact) 30.dp else 38.dp)
                    )
                } else {
                    Image(
                        painter = painterResource(R.drawable.ic_clint_logo),
                        contentDescription = null,
                        modifier = Modifier
                            .size(if (compact) 44.dp else 60.dp)
                            .graphicsLayer { rotationZ = spinAngle }
                    )
                }
            }
        }
        if (showLogo && showText) Spacer(Modifier.height(if (compact) 8.dp else 14.dp))
        if (showText && isIncognito) {
            Text(
                text = stringResource(R.string.incognito),
                color = colors.onSurface,
                fontSize = if (compact) 26.sp else 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.home_incognito_message),
                color = colors.secondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp)
            )
        } else if (showText) {
            if (greeting.isNotEmpty()) {
                Text(
                    text = greeting,
                    color = colors.secondaryText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Text(
                text = title,
                color = colors.onSurface,
                fontSize = if (compact) 28.sp else 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = (-0.5).sp
            )
        }
    }
}

@Composable
internal fun HomeSearchPill(
    hint: String,
    onClick: () -> Unit,
    onVoice: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    corner: Dp = 28.dp,
    showVoice: Boolean = true
) {
    val colors = LocalClintColors.current
    val glassScope = LocalHomeGlassScope.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "searchScale"
    )
    val pillContent: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = if (showVoice) 8.dp else 18.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.pui_ic_search),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = hint,
                color = colors.secondaryText,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = 12.dp, end = 8.dp)
            )
            if (showVoice) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .then(
                            if (glassScope != null) {
                                Modifier
                                    .background(Color.White.copy(alpha = if (colors.isLight) 0.38f else 0.08f))
                                    .border(1.dp, homeGlassRimBrush(colors.isLight), CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable(onClick = onVoice),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.pui_ic_mic),
                        contentDescription = stringResource(R.string.voice_search),
                        tint = colors.iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
    if (glassScope != null) {
        with(glassScope) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(height)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .glass(
                        cornerRadius = corner,
                        tint = colors.addressBarColor.copy(alpha = if (colors.isLight) 0.68f else 0.46f)
                    )
                    .border(1.dp, homeGlassRimBrush(colors.isLight), RoundedCornerShape(corner))
                    .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            ) {
                pillContent()
            }
        }
    } else {
        Surface(
            onClick = onClick,
            color = colors.addressBarColor,
            shape = RoundedCornerShape(corner),
            border = BorderStroke(1.dp, colors.divider),
            shadowElevation = if (colors.isLight) 2.dp else 0.dp,
            modifier = modifier.fillMaxWidth().height(height)
        ) {
            pillContent()
        }
    }
}

@Composable
internal fun HomeQuickActions(actions: List<HomeAction>) {
    val colors = LocalClintColors.current
    val glassScope = LocalHomeGlassScope.current
    val baseCorner = LocalHomeCardCorner.current * 0.9f
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        actions.chunked(4).forEach { rowActions ->
            val group = remember { GlassGroup(mergeRadius = 0.dp) }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                rowActions.forEach { action ->
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val tileScale by animateFloatAsState(
                        targetValue = if (pressed) 1.07f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                        label = "actionScale"
                    )
                    val tileCorner by animateDpAsState(
                        targetValue = if (pressed) 14.dp else baseCorner,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                        label = "actionCorner"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(interactionSource = interaction, indication = null, onClick = action.onClick)
                            .padding(vertical = 8.dp)
                    ) {
                        val iconBoxMod = if (glassScope != null) {
                            with(glassScope) {
                                Modifier
                                    .size(58.dp)
                                    .graphicsLayer { scaleX = tileScale; scaleY = tileScale }
                                    .glass(
                                        cornerRadius = tileCorner,
                                        tint = colors.cardBackground.copy(alpha = if (colors.isLight) 0.66f else 0.44f),
                                        group = group
                                    )
                                    .border(1.dp, homeGlassRimBrush(colors.isLight), RoundedCornerShape(tileCorner))
                            }
                        } else {
                            Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(baseCorner))
                                .background(colors.cardBackground.copy(alpha = LocalHomeCardAlpha.current))
                        }
                        Box(
                            modifier = iconBoxMod,
                            contentAlignment = Alignment.Center
                        ) {
                            val res = action.iconRes
                            if (res != null) {
                                Icon(
                                    painter = painterResource(res),
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(action.labelRes),
                            color = colors.secondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp)
                        )
                    }
                }
                if (actions.size > 4) repeat(4 - rowActions.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun HomeSectionTitle(text: String) {
    val colors = LocalClintColors.current
    Text(
        text = text.uppercase(),
        color = colors.primary,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.sp,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 10.dp)
    )
}

@Composable
internal fun HomeEmptyFavorites(onAdd: () -> Unit) {
    val colors = LocalClintColors.current
    Surface(
        onClick = onAdd,
        color = colors.cardBackground.copy(alpha = LocalHomeCardAlpha.current),
        shape = RoundedCornerShape(LocalHomeCardCorner.current),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.pui_ic_add),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = stringResource(R.string.home_favorites_empty),
                color = colors.secondaryText,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 14.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeRecentCard(sites: List<HomeSite>, onOpen: (HomeSite) -> Unit, menuFor: (HomeSite) -> List<HomeMenuEntry>) {
    val colors = LocalClintColors.current
    val glassEnabled = LocalHomeGlassEnabled.current
    var menuUrl by remember { mutableStateOf<String?>(null) }
    val cardShape = RoundedCornerShape(LocalHomeCardCorner.current)
    Surface(
        color = colors.cardBackground.copy(alpha = if (glassEnabled) (LocalHomeCardAlpha.current * 0.72f) else LocalHomeCardAlpha.current),
        shape = cardShape,
        border = if (glassEnabled) BorderStroke(1.dp, homeGlassRimBrush(colors.isLight)) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            sites.forEachIndexed { index, site ->
                Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(onClick = { onOpen(site) }, onLongClick = { menuUrl = site.url })
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    SiteIcon(site, 40.dp, 22.dp, 12.dp, colors.surfaceVariant)
                    Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(
                            text = labelOf(site),
                            color = colors.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = hostOf(site.url),
                            color = colors.secondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (menuUrl == site.url) {
                    HomeTileMenu(menuFor(site)) { menuUrl = null }
                }
                }
                if (index < sites.lastIndex) {
                    HorizontalDivider(
                        color = colors.divider,
                        thickness = 1.dp,
                        modifier = Modifier.padding(start = 68.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SiteIcon(site: HomeSite, boxSize: Dp, iconSize: Dp, corner: Dp, background: Color) {
    val colors = LocalClintColors.current
    val bitmap = rememberClintFavicon(site.url, site.faviconUrl)
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(corner))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.size(iconSize).clip(RoundedCornerShape(6.dp))
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.pui_ic_link),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
internal fun HomeTilesSection(
    tiles: List<HomeTile>,
    columns: Int,
    desktop: Boolean,
    iconVersion: Int,
    onOpen: (HomeTile) -> Unit,
    onDrop: (List<HomeTile>, String, String?) -> Unit,
    onAdd: () -> Unit,
    menuFor: (HomeTile) -> List<HomeMenuEntry>
) {
    HomeSectionTitle(stringResource(R.string.home_favorites))
    if (tiles.isEmpty()) {
        HomeEmptyFavorites(onAdd)
    } else {
        HomeTileGrid(
            tiles = tiles,
            columns = columns,
            desktop = desktop,
            iconVersion = iconVersion,
            allowMerge = true,
            showAdd = true,
            onOpen = onOpen,
            onDrop = onDrop,
            onAdd = onAdd,
            menu = { tile, dismiss -> HomeTileMenu(menuFor(tile), dismiss) }
        )
    }
}

@Composable
internal fun HomeRecentSection(recent: List<HomeSite>, onOpen: (HomeSite) -> Unit, menuFor: (HomeSite) -> List<HomeMenuEntry>) {
    HomeSectionTitle(stringResource(R.string.home_recent))
    HomeRecentCard(sites = recent, onOpen = onOpen, menuFor = menuFor)
}

@Composable
internal fun HomeDesktopHero(isIncognito: Boolean, showGlow: Boolean, compact: Boolean, greeting: String, date: String, style: String, title: String) {
    val colors = LocalClintColors.current
    val cardSize = if (compact) 56.dp else 76.dp
    val shape = RoundedCornerShape(22.dp)
    val showLogo = style != HOMEPAGE_HERO_TEXT
    val showText = style != HOMEPAGE_HERO_LOGO
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showLogo) Box(modifier = Modifier.size(cardSize + 24.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(listOf(colors.primary.copy(alpha = 0.30f), Color.Transparent)),
                            CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .size(cardSize)
                        .clip(shape)
                        .background(colors.cardBackground.copy(alpha = LocalHomeCardAlpha.current))
                        .border(1.dp, colors.primary.copy(alpha = 0.25f), shape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isIncognito) {
                        Icon(
                            imageVector = Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(if (compact) 28.dp else 38.dp)
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.ic_clint_logo),
                            contentDescription = null,
                            modifier = Modifier.size(if (compact) 40.dp else 54.dp)
                        )
                    }
                }
            }
            if (showLogo && showText) Spacer(Modifier.width(8.dp))
            if (showText) Column {
                if (!isIncognito && greeting.isNotEmpty()) {
                    Text(
                        text = greeting,
                        color = colors.secondaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = if (isIncognito) stringResource(R.string.incognito) else title,
                    color = colors.onSurface,
                    fontSize = if (compact) 32.sp else 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                if (!isIncognito) {
                    Text(
                        text = date,
                        color = colors.secondaryText,
                        fontSize = 14.sp
                    )
                }
            }
        }
        if (isIncognito) {
            Text(
                text = stringResource(R.string.home_incognito_message),
                color = colors.secondaryText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 480.dp).padding(top = 8.dp, start = 12.dp, end = 12.dp)
            )
        }
    }
}

@Composable
internal fun HomeDesktopActions(actions: List<HomeAction>, perRow: Int) {
    val colors = LocalClintColors.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        actions.chunked(perRow).forEach { rowActions ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowActions.forEach { action ->
                    Surface(
                        onClick = action.onClick,
                        color = colors.cardBackground.copy(alpha = LocalHomeCardAlpha.current),
                        shape = RoundedCornerShape(LocalHomeCardCorner.current * 0.8f),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
                        ) {
                            val res = action.iconRes
                            if (res != null) {
                                Icon(
                                    painter = painterResource(res),
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = stringResource(action.labelRes),
                                color = colors.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 10.dp)
                            )
                        }
                    }
                }
                repeat(perRow - rowActions.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
