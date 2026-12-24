package com.jhaiian.clint.ui.glass

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.preference.PreferenceManager
import com.jhaiian.clint.ui.theme.ClintColors

object LiquidGlassPrefs {
    const val PREF_LIQUID_GLASS = "liquid_glass_enabled"

    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    fun isEnabled(context: Context): Boolean =
        isSupported() && PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_LIQUID_GLASS, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context)
            .edit()
            .putBoolean(PREF_LIQUID_GLASS, enabled)
            .apply()
    }
}

@Composable
fun rememberLiquidGlassEnabled(): Boolean {
    val context = LocalContext.current
    if (!LiquidGlassPrefs.isSupported()) return false
    val prefs = remember(context) { PreferenceManager.getDefaultSharedPreferences(context) }
    var enabled by remember(prefs) { mutableStateOf(prefs.getBoolean(LiquidGlassPrefs.PREF_LIQUID_GLASS, true)) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == LiquidGlassPrefs.PREF_LIQUID_GLASS) {
                enabled = sp.getBoolean(LiquidGlassPrefs.PREF_LIQUID_GLASS, true)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}

fun vortexGlassTintAlpha(colors: ClintColors): Float = if (colors.isLight) 0.74f else 0.64f

fun vortexGlassToolbarColors(colors: ClintColors): FloatingToolbarColors = FloatingToolbarColors(
    toolbarContainerColor = colors.popupBackground,
    toolbarContentColor = colors.onSurface,
    fabContainerColor = colors.primary,
    fabContentColor = colors.onPrimary,
)

fun vortexGlassDangerToolbarColors(colors: ClintColors): FloatingToolbarColors = FloatingToolbarColors(
    toolbarContainerColor = colors.popupBackground,
    toolbarContentColor = colors.onSurface,
    fabContainerColor = colors.colorError,
    fabContentColor = colors.onPrimary,
)

fun vortexGlassFabMenuColors(colors: ClintColors): GlassFabMenuColors = GlassFabMenuColors(
    fabContainerColor = colors.primary,
    fabContentColor = colors.onPrimary,
    closeContainerColor = colors.primary,
    closeContentColor = colors.onPrimary,
    itemContainerColor = colors.popupBackground,
    itemContentColor = colors.onSurface,
)

fun vortexGlassButtonGroupColors(colors: ClintColors): GlassButtonGroupColors = GlassButtonGroupColors(
    containerColor = colors.cardBackground,
    contentColor = colors.onSurface,
    checkedContainerColor = colors.primary,
    checkedContentColor = colors.onPrimary,
)
