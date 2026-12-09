package com.jhaiian.clint.settings.browser

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.PreferenceManager
import com.jhaiian.clint.browser.gestures.BrowserGestureSettings
import com.jhaiian.clint.browser.gestures.DrawGestureShape
import com.jhaiian.clint.browser.gestures.DrawTriggerMode
import com.jhaiian.clint.browser.gestures.GestureAction
import com.jhaiian.clint.browser.gestures.GestureSensitivity
import com.jhaiian.clint.browser.gestures.GestureSlot
import com.jhaiian.clint.settings.SettingsActivity
import com.jhaiian.clint.settings.common.RowDivider
import com.jhaiian.clint.settings.common.SettingsRow
import com.jhaiian.clint.settings.common.SettingsScreenScaffold
import com.jhaiian.clint.settings.common.SettingsSection
import com.jhaiian.clint.settings.common.SettingsSectionLabel
import com.jhaiian.clint.setup.CheckSlot
import com.jhaiian.clint.setup.SelectableCard
import com.jhaiian.clint.ui.ClintDialog
import com.jhaiian.clint.ui.ClintSwitch
import com.jhaiian.clint.ui.theme.LocalClintColors

@Composable
fun GesturesSettingsPane(activity: SettingsActivity) {
    val colors = LocalClintColors.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(activity) }
    val hideStatusBar = prefs.getBoolean("hide_status_bar", false)
    val hideSystemNavigation = prefs.getBoolean("hide_system_navigation", false)

    var enabled by remember { mutableStateOf(BrowserGestureSettings.isEnabled(activity)) }
    var showFeedback by remember { mutableStateOf(BrowserGestureSettings.isShowFeedback(activity)) }
    var haptic by remember { mutableStateOf(BrowserGestureSettings.isHaptic(activity)) }
    var sensitivity by remember { mutableStateOf(BrowserGestureSettings.sensitivity(activity)) }
    var drawTriggerMode by remember { mutableStateOf(BrowserGestureSettings.drawTriggerMode(activity)) }
    var revision by remember { mutableIntStateOf(0) }

    var activeSlot by remember { mutableStateOf<GestureSlot?>(null) }
    var activeDrawShape by remember { mutableStateOf<DrawGestureShape?>(null) }
    var sensitivityDialogOpen by remember { mutableStateOf(false) }
    var drawTriggerDialogOpen by remember { mutableStateOf(false) }

    fun actionLabel(slot: GestureSlot): String {
        revision // read to recompose on update
        return BrowserGestureSettings.actionFor(activity, slot).label
    }

    fun drawActionLabel(shape: DrawGestureShape): String {
        revision // read to recompose on update
        return BrowserGestureSettings.drawActionFor(activity, shape).label
    }

    SettingsScreenScaffold(
        overlay = {
            activeSlot?.let { slot ->
                val current = BrowserGestureSettings.actionFor(activity, slot)
                val scrollState = rememberScrollState()
                ClintDialog(
                    title = slot.title,
                    hideStatusBar = hideStatusBar,
                    hideSystemNavigation = hideSystemNavigation,
                    onDismiss = { activeSlot = null },
                    scrollState = scrollState
                ) {
                    GestureAction.entries.forEach { action ->
                        val selected = action == current
                        SelectableCard(
                            selected = selected,
                            onClick = {
                                BrowserGestureSettings.setAction(activity, slot, action)
                                revision++
                                activeSlot = null
                            },
                            cardBackground = colors.surfaceVariant,
                            primary = colors.primary
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = action.label,
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            CheckSlot(selected, colors.primary)
                        }
                    }
                }
            }
            activeDrawShape?.let { shape ->
                val current = BrowserGestureSettings.drawActionFor(activity, shape)
                val scrollState = rememberScrollState()
                ClintDialog(
                    title = shape.title,
                    hideStatusBar = hideStatusBar,
                    hideSystemNavigation = hideSystemNavigation,
                    onDismiss = { activeDrawShape = null },
                    scrollState = scrollState
                ) {
                    GestureAction.entries.forEach { action ->
                        val selected = action == current
                        SelectableCard(
                            selected = selected,
                            onClick = {
                                BrowserGestureSettings.setDrawAction(activity, shape, action)
                                revision++
                                activeDrawShape = null
                            },
                            cardBackground = colors.surfaceVariant,
                            primary = colors.primary
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = action.label,
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            CheckSlot(selected, colors.primary)
                        }
                    }
                }
            }
            if (drawTriggerDialogOpen) {
                val scrollState = rememberScrollState()
                ClintDialog(
                    title = "Draw Gesture Trigger",
                    hideStatusBar = hideStatusBar,
                    hideSystemNavigation = hideSystemNavigation,
                    onDismiss = { drawTriggerDialogOpen = false },
                    scrollState = scrollState
                ) {
                    DrawTriggerMode.entries.forEach { option ->
                        val selected = option == drawTriggerMode
                        SelectableCard(
                            selected = selected,
                            onClick = {
                                BrowserGestureSettings.setDrawTriggerMode(activity, option)
                                drawTriggerMode = option
                                drawTriggerDialogOpen = false
                            },
                            cardBackground = colors.surfaceVariant,
                            primary = colors.primary
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = option.label,
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            CheckSlot(selected, colors.primary)
                        }
                    }
                }
            }
            if (sensitivityDialogOpen) {
                val scrollState = rememberScrollState()
                ClintDialog(
                    title = "Trigger Sensitivity",
                    hideStatusBar = hideStatusBar,
                    hideSystemNavigation = hideSystemNavigation,
                    onDismiss = { sensitivityDialogOpen = false },
                    scrollState = scrollState
                ) {
                    GestureSensitivity.entries.forEach { option ->
                        val selected = option == sensitivity
                        SelectableCard(
                            selected = selected,
                            onClick = {
                                prefs.edit().putString(BrowserGestureSettings.PREF_SENSITIVITY, option.key).apply()
                                sensitivity = option
                                sensitivityDialogOpen = false
                            },
                            cardBackground = colors.surfaceVariant,
                            primary = colors.primary
                        ) {
                            Column(Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = option.label,
                                    color = colors.onSurface,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            CheckSlot(selected, colors.primary)
                        }
                    }
                }
            }
        }
    ) {
        SettingsSectionLabel("General")
        SettingsSection(colors.cardBackground) {
            SettingsRow(
                icon = Icons.Filled.TouchApp,
                title = "Enable Gestures",
                summary = "Use custom draw, address bar, 2-finger, and edge gestures",
                colors = colors,
                onClick = {
                    enabled = !enabled
                    prefs.edit().putBoolean(BrowserGestureSettings.PREF_ENABLED, enabled).apply()
                },
                trailing = { ClintSwitch(checked = enabled) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                icon = Icons.Filled.Notifications,
                title = "Onscreen Confirmation",
                summary = "Briefly show the triggered action name on screen",
                colors = colors,
                enabled = enabled,
                onClick = {
                    showFeedback = !showFeedback
                    prefs.edit().putBoolean(BrowserGestureSettings.PREF_SHOW_FEEDBACK, showFeedback).apply()
                },
                trailing = { ClintSwitch(checked = showFeedback) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                icon = Icons.Filled.Vibration,
                title = "Haptic Feedback",
                summary = "Subtle vibration when a gesture triggers",
                colors = colors,
                enabled = enabled,
                onClick = {
                    haptic = !haptic
                    prefs.edit().putBoolean(BrowserGestureSettings.PREF_HAPTIC, haptic).apply()
                },
                trailing = { ClintSwitch(checked = haptic) }
            )
            RowDivider(colors.divider)
            SettingsRow(
                icon = Icons.Filled.Tune,
                title = "Trigger Sensitivity",
                summary = sensitivity.label,
                colors = colors,
                enabled = enabled,
                onClick = { sensitivityDialogOpen = true }
            )
        }

        SettingsSectionLabel("Draw Gestures")
        SettingsSection(colors.cardBackground) {
            SettingsRow(
                icon = Icons.Filled.Gesture,
                title = "Draw Gesture Trigger",
                summary = drawTriggerMode.label,
                colors = colors,
                enabled = enabled,
                onClick = { drawTriggerDialogOpen = true }
            )
            DrawGestureShape.entries.forEach { shape ->
                RowDivider(colors.divider)
                SettingsRow(
                    icon = Icons.Filled.Gesture,
                    title = shape.title,
                    summary = drawActionLabel(shape),
                    colors = colors,
                    enabled = enabled && drawTriggerMode != DrawTriggerMode.OFF,
                    onClick = { activeDrawShape = shape }
                )
            }
        }

        SettingsSectionLabel("Address Bar Gestures")
        SettingsSection(colors.cardBackground) {
            val barSlots = listOf(
                GestureSlot.BAR_SWIPE_LEFT,
                GestureSlot.BAR_SWIPE_RIGHT,
                GestureSlot.BAR_SWIPE_UP,
                GestureSlot.BAR_SWIPE_DOWN,
                GestureSlot.BAR_DOUBLE_TAP
            )
            barSlots.forEachIndexed { index, slot ->
                if (index > 0) RowDivider(colors.divider)
                SettingsRow(
                    icon = Icons.Filled.Swipe,
                    title = slot.title,
                    summary = actionLabel(slot),
                    colors = colors,
                    enabled = enabled,
                    onClick = { activeSlot = slot }
                )
            }
        }

        SettingsSectionLabel("2-Finger Page Gestures")
        SettingsSection(colors.cardBackground) {
            val twoFingerSlots = listOf(
                GestureSlot.TWO_FINGER_LEFT,
                GestureSlot.TWO_FINGER_RIGHT,
                GestureSlot.TWO_FINGER_UP,
                GestureSlot.TWO_FINGER_DOWN
            )
            twoFingerSlots.forEachIndexed { index, slot ->
                if (index > 0) RowDivider(colors.divider)
                SettingsRow(
                    icon = Icons.Filled.Gesture,
                    title = slot.title,
                    summary = actionLabel(slot),
                    colors = colors,
                    enabled = enabled,
                    onClick = { activeSlot = slot }
                )
            }
        }

        SettingsSectionLabel("Edge Swipes (Optional)")
        SettingsSection(colors.cardBackground) {
            val edgeSlots = listOf(
                GestureSlot.EDGE_LEFT,
                GestureSlot.EDGE_RIGHT
            )
            edgeSlots.forEachIndexed { index, slot ->
                if (index > 0) RowDivider(colors.divider)
                SettingsRow(
                    icon = Icons.Filled.Swipe,
                    title = slot.title,
                    summary = actionLabel(slot),
                    colors = colors,
                    enabled = enabled,
                    onClick = { activeSlot = slot }
                )
            }
        }

        SettingsSection(colors.cardBackground) {
            SettingsRow(
                icon = Icons.Filled.Restore,
                title = "Reset to defaults",
                summary = "Restore all gesture bindings and options",
                colors = colors,
                onClick = {
                    BrowserGestureSettings.resetAll(activity)
                    enabled = BrowserGestureSettings.isEnabled(activity)
                    showFeedback = BrowserGestureSettings.isShowFeedback(activity)
                    haptic = BrowserGestureSettings.isHaptic(activity)
                    sensitivity = BrowserGestureSettings.sensitivity(activity)
                    drawTriggerMode = BrowserGestureSettings.drawTriggerMode(activity)
                    revision++
                }
            )
        }
    }
}
