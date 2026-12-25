package com.jhaiian.clint.browser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.R
import com.jhaiian.clint.ui.theme.LocalClintColors

internal object ElementZapperScripts {
    const val ENABLE_JS = """
        (function() {
            if (window.__vortexZapActive) return;
            window.__vortexZapActive = true;
            window.__vortexZapped = window.__vortexZapped || [];
            var lastHighlighted = null;
            var lastOutline = '';
            window.__vortexZapTouch = function(e) {
                var el = e.target;
                if (!el || el === document.documentElement || el === document.body) return;
                if (lastHighlighted && lastHighlighted !== el) {
                    lastHighlighted.style.outline = lastOutline;
                }
                lastOutline = el.style.outline || '';
                el.style.outline = '2px solid #38BDF8';
                lastHighlighted = el;
            };
            window.__vortexZapClick = function(e) {
                if (!window.__vortexZapActive) return;
                var el = e.target;
                if (!el || el === document.documentElement || el === document.body) return;
                e.preventDefault();
                e.stopPropagation();
                e.stopImmediatePropagation();
                if (lastHighlighted) {
                    lastHighlighted.style.outline = lastOutline;
                    lastHighlighted = null;
                }
                window.__vortexZapped.push([el, el.style.getPropertyValue('display'), el.style.getPropertyPriority('display')]);
                el.style.setProperty('display', 'none', 'important');
            };
            document.addEventListener('touchstart', window.__vortexZapTouch, true);
            document.addEventListener('click', window.__vortexZapClick, true);
        })();
    """

    const val UNDO_JS = """
        (function() {
            var stack = window.__vortexZapped;
            if (!stack || !stack.length) return;
            var entry = stack.pop();
            if (entry && entry[0]) {
                if (entry[1]) entry[0].style.setProperty('display', entry[1], entry[2] || '');
                else entry[0].style.removeProperty('display');
            }
        })();
    """

    const val DISABLE_JS = """
        (function() {
            window.__vortexZapActive = false;
            if (window.__vortexZapTouch) document.removeEventListener('touchstart', window.__vortexZapTouch, true);
            if (window.__vortexZapClick) document.removeEventListener('click', window.__vortexZapClick, true);
        })();
    """
}

internal fun MainActivity.startElementZapper() {
    val wv = tabManager.activeTab?.webView ?: return
    wv.evaluateJavascript(ElementZapperScripts.ENABLE_JS, null)
    uiState.elementZapperActive = true
}

internal fun MainActivity.undoElementZap() {
    tabManager.activeTab?.webView?.evaluateJavascript(ElementZapperScripts.UNDO_JS, null)
}

internal fun MainActivity.stopElementZapper() {
    tabManager.activeTab?.webView?.evaluateJavascript(ElementZapperScripts.DISABLE_JS, null)
    uiState.elementZapperActive = false
}

@Composable
internal fun ElementZapperBar(
    activity: MainActivity,
    state: MainUiState,
    modifier: Modifier = Modifier
) {
    val colors = LocalClintColors.current
    val density = LocalDensity.current
    val bottomPadding = with(density) { maxOf(state.contentPaddingBottomPx, state.imeInsetPx).toDp() } + 16.dp
    val rimBrush = Brush.verticalGradient(
        listOf(
            Color.White.copy(alpha = if (colors.isLight) 0.5f else 0.28f),
            Color.White.copy(alpha = if (colors.isLight) 0.14f else 0.08f)
        )
    )
    AnimatedVisibility(
        visible = state.elementZapperActive && !state.isHomePage && !state.isFullscreen,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier.padding(horizontal = 16.dp, vertical = 0.dp).padding(bottom = bottomPadding)
    ) {
        Surface(
            shape = CircleShape,
            color = colors.addressBarColor.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, rimBrush),
            shadowElevation = 8.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.element_zapper_hint),
                    color = colors.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                TextButton(onClick = { activity.undoElementZap() }) {
                    Text(stringResource(R.string.action_undo), color = colors.secondaryText, fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = { activity.stopElementZapper() }) {
                    Text(stringResource(R.string.element_zapper_done), color = colors.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
