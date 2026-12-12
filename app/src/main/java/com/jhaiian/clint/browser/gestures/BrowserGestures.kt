package com.jhaiian.clint.browser.gestures

import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.preference.PreferenceManager
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.browser.delegates.closeTabFromStrip
import com.jhaiian.clint.browser.delegates.mountMediaCaptureDialog
import com.jhaiian.clint.browser.delegates.navGoBack
import com.jhaiian.clint.browser.delegates.navGoForward
import com.jhaiian.clint.browser.delegates.navGoHome
import com.jhaiian.clint.browser.delegates.navRefreshOrStop
import com.jhaiian.clint.browser.delegates.navToggleBookmark
import com.jhaiian.clint.browser.delegates.openTranslatePage
import com.jhaiian.clint.browser.delegates.toggleDesktopMode
import com.jhaiian.clint.browser.find.openFind
import com.jhaiian.clint.browser.menu.onMenuBookmarks
import com.jhaiian.clint.browser.menu.onMenuDownloads
import com.jhaiian.clint.browser.menu.onMenuHistory
import com.jhaiian.clint.browser.menu.onMenuSettings
import com.jhaiian.clint.browser.menu.onMenuShare
import com.jhaiian.clint.browser.menu.openReaderMode

enum class GestureSlot(val prefKey: String, val title: String, val defaultActionId: String) {
    BAR_SWIPE_LEFT("gesture_bar_swipe_left", "Address bar: Swipe left", "next_tab"),
    BAR_SWIPE_RIGHT("gesture_bar_swipe_right", "Address bar: Swipe right", "prev_tab"),
    BAR_SWIPE_UP("gesture_bar_swipe_up", "Address bar: Swipe up", "open_tabs"),
    BAR_SWIPE_DOWN("gesture_bar_swipe_down", "Address bar: Swipe down", "open_tabs"),
    BAR_DOUBLE_TAP("gesture_bar_double_tap", "Address bar: Double-tap", "none"),
    TWO_FINGER_LEFT("gesture_2f_left", "2-finger swipe left", "none"),
    TWO_FINGER_RIGHT("gesture_2f_right", "2-finger swipe right", "none"),
    TWO_FINGER_UP("gesture_2f_up", "2-finger swipe up", "none"),
    TWO_FINGER_DOWN("gesture_2f_down", "2-finger swipe down", "none"),
    EDGE_LEFT("gesture_edge_left", "Left edge swipe in", "none"),
    EDGE_RIGHT("gesture_edge_right", "Right edge swipe in", "none")
}

enum class DrawGestureShape(
    val prefKey: String,
    val symbol: String,
    val title: String,
    val defaultActionId: String
) {
    CHEVRON_LEFT("draw_chevron_left", "<", "Draw < (Left chevron)", "back"),
    CHEVRON_RIGHT("draw_chevron_right", ">", "Draw > (Right chevron)", "forward"),
    CHEVRON_UP("draw_chevron_up", "^", "Draw ^ (Up chevron)", "scroll_top"),
    CHEVRON_DOWN("draw_chevron_down", "v", "Draw v (Down chevron)", "scroll_bottom"),
    SHAPE_L("draw_shape_l", "L", "Draw L (Down → Right)", "close_tab"),
    SHAPE_REV_L("draw_shape_rev_l", "┘", "Draw ┘ (Down → Left)", "new_tab"),
    SHAPE_UP_RIGHT("draw_shape_up_right", "┌", "Draw ┌ (Up → Right)", "next_tab"),
    SHAPE_UP_LEFT("draw_shape_up_left", "┐", "Draw ┐ (Up → Left)", "prev_tab"),
    CIRCLE("draw_circle", "O", "Draw O (Circle)", "reload"),
    ZIGZAG_Z("draw_zigzag_z", "Z", "Draw Z (Zig-zag)", "downloads")
}

enum class DrawTriggerMode(val key: String, val label: String) {
    DIRECT_PAGE("direct", "Draw directly on webpages (default)"),
    FLOATING_HANDLE("floating", "Floating draw handle"),
    BOTH("both", "Both (Direct on webpages + Floating handle)"),
    OFF("off", "Off");

    companion object {
        fun fromKey(key: String?): DrawTriggerMode = entries.firstOrNull { it.key == key } ?: DIRECT_PAGE
    }
}

enum class GestureAction(val id: String, val label: String) {
    NONE("none", "None"),
    BACK("back", "Back"),
    FORWARD("forward", "Forward"),
    RELOAD("reload", "Reload / Stop"),
    SCROLL_TOP("scroll_top", "Scroll to top"),
    SCROLL_BOTTOM("scroll_bottom", "Scroll to bottom"),
    NEW_TAB("new_tab", "New tab"),
    NEW_INCOGNITO_TAB("new_incognito_tab", "New incognito tab"),
    CLOSE_TAB("close_tab", "Close current tab"),
    PREV_TAB("prev_tab", "Previous tab"),
    NEXT_TAB("next_tab", "Next tab"),
    OPEN_TABS("open_tabs", "Open tabs"),
    HOME("home", "Home"),
    TOGGLE_BOOKMARK("toggle_bookmark", "Toggle bookmark"),
    BOOKMARKS("bookmarks", "Bookmarks"),
    DOWNLOADS("downloads", "Downloads"),
    HISTORY("history", "History"),
    FIND_IN_PAGE("find_in_page", "Find in page"),
    SHARE("share", "Share page"),
    DESKTOP_MODE("desktop_mode", "Desktop mode"),
    READER_MODE("reader_mode", "Reader mode"),
    MEDIA_CAPTURE("media_capture", "Media Capture"),
    TRANSLATE("translate", "Translate page"),
    SETTINGS("settings", "Settings");

    companion object {
        fun fromId(id: String?): GestureAction = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class GestureSensitivity(val key: String, val label: String, val triggerDp: Float) {
    HIGH("high", "High (short swipe)", 44f),
    MEDIUM("medium", "Medium (default)", 68f),
    LOW("low", "Low (long swipe)", 96f);

    companion object {
        fun fromKey(key: String?): GestureSensitivity = entries.firstOrNull { it.key == key } ?: MEDIUM
    }
}

object BrowserGestureSettings {
    const val PREF_ENABLED = "gestures_enabled"
    const val PREF_SENSITIVITY = "gestures_sensitivity"
    const val PREF_HAPTIC = "gestures_haptic"
    const val PREF_SHOW_FEEDBACK = "gestures_show_feedback"
    const val PREF_DRAW_TRIGGER_MODE = "gestures_draw_trigger_mode"
    const val PREF_DRAW_HANDLE_Y_FRAC = "gestures_draw_handle_y_frac"
    const val PREF_DRAW_HANDLE_RIGHT = "gestures_draw_handle_right"

    fun isEnabled(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_ENABLED, true)

    fun sensitivity(context: Context): GestureSensitivity =
        GestureSensitivity.fromKey(PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_SENSITIVITY, null))

    fun isHaptic(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_HAPTIC, true)

    fun isShowFeedback(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_SHOW_FEEDBACK, true)

    fun actionFor(context: Context, slot: GestureSlot): GestureAction {
        val id = PreferenceManager.getDefaultSharedPreferences(context).getString(slot.prefKey, slot.defaultActionId)
        return GestureAction.fromId(id)
    }

    fun setAction(context: Context, slot: GestureSlot, action: GestureAction) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString(slot.prefKey, action.id).apply()
    }

    fun drawTriggerMode(context: Context): DrawTriggerMode =
        DrawTriggerMode.fromKey(PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_DRAW_TRIGGER_MODE, null))

    fun setDrawTriggerMode(context: Context, mode: DrawTriggerMode) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString(PREF_DRAW_TRIGGER_MODE, mode.key).apply()
    }

    fun drawActionFor(context: Context, shape: DrawGestureShape): GestureAction {
        val id = PreferenceManager.getDefaultSharedPreferences(context).getString(shape.prefKey, shape.defaultActionId)
        return GestureAction.fromId(id)
    }

    fun setDrawAction(context: Context, shape: DrawGestureShape, action: GestureAction) {
        PreferenceManager.getDefaultSharedPreferences(context).edit().putString(shape.prefKey, action.id).apply()
    }

    fun handleYFrac(context: Context): Float =
        PreferenceManager.getDefaultSharedPreferences(context).getFloat(PREF_DRAW_HANDLE_Y_FRAC, 0.58f).coerceIn(0.18f, 0.78f)

    fun isHandleRight(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(PREF_DRAW_HANDLE_RIGHT, true)

    fun saveHandlePosition(context: Context, yFrac: Float, isRight: Boolean) {
        PreferenceManager.getDefaultSharedPreferences(context).edit()
            .putFloat(PREF_DRAW_HANDLE_Y_FRAC, yFrac.coerceIn(0.18f, 0.78f))
            .putBoolean(PREF_DRAW_HANDLE_RIGHT, isRight)
            .apply()
    }

    fun resetAll(context: Context) {
        val editor = PreferenceManager.getDefaultSharedPreferences(context).edit()
        editor.putBoolean(PREF_ENABLED, true)
        editor.putString(PREF_SENSITIVITY, GestureSensitivity.MEDIUM.key)
        editor.putBoolean(PREF_HAPTIC, true)
        editor.putBoolean(PREF_SHOW_FEEDBACK, true)
        editor.putString(PREF_DRAW_TRIGGER_MODE, DrawTriggerMode.DIRECT_PAGE.key)
        editor.putFloat(PREF_DRAW_HANDLE_Y_FRAC, 0.58f)
        editor.putBoolean(PREF_DRAW_HANDLE_RIGHT, true)
        GestureSlot.entries.forEach { editor.remove(it.prefKey) }
        DrawGestureShape.entries.forEach { editor.remove(it.prefKey) }
        editor.apply()
    }
}

internal fun MainActivity.showGestureFeedback(label: String) {
    if (BrowserGestureSettings.isHaptic(this)) {
        window.decorView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }
    if (BrowserGestureSettings.isShowFeedback(this)) {
        uiState.gestureFeedbackText = label
        uiState.gestureFeedbackStamp++
    }
}

internal fun MainActivity.executeBrowserGesture(action: GestureAction): Boolean {
    if (action == GestureAction.NONE) return false
    when (action) {
        GestureAction.NONE -> return false
        GestureAction.BACK -> navGoBack()
        GestureAction.FORWARD -> navGoForward()
        GestureAction.RELOAD -> navRefreshOrStop()
        GestureAction.SCROLL_TOP -> tabManager.activeTab?.webView?.evaluateJavascript(
            "window.scrollTo({top:0,behavior:'smooth'});",
            null
        )
        GestureAction.SCROLL_BOTTOM -> tabManager.activeTab?.webView?.evaluateJavascript(
            "window.scrollTo({top:Math.max(document.body.scrollHeight,document.documentElement.scrollHeight),behavior:'smooth'});",
            null
        )
        GestureAction.NEW_TAB -> onNewTab()
        GestureAction.NEW_INCOGNITO_TAB -> onNewIncognitoTab()
        GestureAction.CLOSE_TAB -> tabManager.activeTab?.id?.let { closeTabFromStrip(it) }
        GestureAction.PREV_TAB -> onSwipeTabChange(1)
        GestureAction.NEXT_TAB -> onSwipeTabChange(-1)
        GestureAction.OPEN_TABS -> uiState.gestureOpenTabsStamp++
        GestureAction.HOME -> navGoHome()
        GestureAction.TOGGLE_BOOKMARK -> navToggleBookmark()
        GestureAction.BOOKMARKS -> onMenuBookmarks()
        GestureAction.DOWNLOADS -> onMenuDownloads()
        GestureAction.HISTORY -> onMenuHistory()
        GestureAction.FIND_IN_PAGE -> openFind()
        GestureAction.SHARE -> onMenuShare()
        GestureAction.DESKTOP_MODE -> toggleDesktopMode()
        GestureAction.READER_MODE -> openReaderMode()
        GestureAction.MEDIA_CAPTURE -> mountMediaCaptureDialog()
        GestureAction.TRANSLATE -> openTranslatePage()
        GestureAction.SETTINGS -> onMenuSettings()
    }
    showGestureFeedback(action.label)
    return true
}
