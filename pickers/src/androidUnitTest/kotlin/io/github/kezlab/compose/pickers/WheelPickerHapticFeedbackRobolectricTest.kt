package io.github.kezlab.compose.pickers

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.TimePickerState
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WheelPickerHapticFeedbackRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class RecordingHapticFeedback : HapticFeedback {
        val performed = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            performed += hapticFeedbackType
        }
    }

    @Test
    fun wheelPicker_initialComposition_performsNoHapticFeedback() {
        val haptics = RecordingHapticFeedback()

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                WheelPicker(
                    items = listOf(1, 2, 3, 4),
                    selectedItem = 2,
                    onSelectedItemChange = {},
                    style = PickerDefaults.style(visibleItemsCount = 3),
                    semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                    isInfinity = false
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)
    }

    @Test
    fun wheelPicker_userSelectionChange_withHapticEnabled_performsTickFeedback() {
        val haptics = RecordingHapticFeedback()
        var currentSelected = 2

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                var selectedItem by remember { mutableStateOf(2) }
                WheelPicker(
                    items = listOf(1, 2, 3, 4),
                    selectedItem = selectedItem,
                    onSelectedItemChange = { item ->
                        selectedItem = item
                        currentSelected = item
                    },
                    modifier = Modifier.testTag(PICKER_TAG),
                    style = PickerDefaults.style(
                        visibleItemsCount = 3,
                        hapticFeedbackEnabled = true
                    ),
                    semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                    isInfinity = false
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)

        // Keyboard selection change triggers tick
        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }
        waitUntilSelectedItem("Value: 3")

        composeRule.runOnIdle {
            assertEquals(3, currentSelected)
            assertEquals(listOf(HapticFeedbackType.SegmentFrequentTick), haptics.performed)
        }

        // Click selection change triggers tick
        haptics.performed.clear()
        composeRule.onNodeWithContentDescription("Value: 2").performClick()
        waitUntilSelectedItem("Value: 2")

        composeRule.runOnIdle {
            assertEquals(2, currentSelected)
            assertEquals(listOf(HapticFeedbackType.SegmentFrequentTick), haptics.performed)
        }
    }

    @Test
    fun wheelPicker_userSelectionChange_withHapticDisabled_performsNoHapticFeedback() {
        val haptics = RecordingHapticFeedback()
        var currentSelected = 2

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                var selectedItem by remember { mutableStateOf(2) }
                WheelPicker(
                    items = listOf(1, 2, 3, 4),
                    selectedItem = selectedItem,
                    onSelectedItemChange = { item ->
                        selectedItem = item
                        currentSelected = item
                    },
                    modifier = Modifier.testTag(PICKER_TAG),
                    style = PickerDefaults.style(
                        visibleItemsCount = 3,
                        hapticFeedbackEnabled = false
                    ),
                    semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                    isInfinity = false
                )
            }
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }
        waitUntilSelectedItem("Value: 3")

        composeRule.onNodeWithContentDescription("Value: 2").performClick()
        waitUntilSelectedItem("Value: 2")

        composeRule.runOnIdle {
            assertEquals(2, currentSelected)
            assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)
        }
    }

    @Test
    fun wheelPicker_disabled_performsNoHapticFeedback() {
        val haptics = RecordingHapticFeedback()

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                WheelPicker(
                    items = listOf(1, 2, 3, 4),
                    selectedItem = 2,
                    onSelectedItemChange = {},
                    enabled = false,
                    modifier = Modifier.testTag(PICKER_TAG),
                    style = PickerDefaults.style(
                        visibleItemsCount = 3,
                        hapticFeedbackEnabled = true
                    ),
                    semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                    isInfinity = false
                )
            }
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.onNodeWithContentDescription("Value: 3").performClick()

        composeRule.waitForIdle()
        assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)
    }

    @Test
    fun wheelPicker_programmaticSelectionChange_performsNoHapticFeedback() {
        val haptics = RecordingHapticFeedback()
        val externalSelection = mutableStateOf(2)

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                WheelPicker(
                    items = listOf(1, 2, 3, 4, 5),
                    selectedItem = externalSelection.value,
                    onSelectedItemChange = { externalSelection.value = it },
                    style = PickerDefaults.style(
                        visibleItemsCount = 3,
                        hapticFeedbackEnabled = true
                    ),
                    semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                    isInfinity = false
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)

        composeRule.runOnIdle {
            externalSelection.value = 5
        }
        waitUntilSelectedItem("Value: 5")

        composeRule.runOnIdle {
            assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)
        }
    }

    @Test
    fun timePicker_userChangeTriggersHaptic_andProgrammaticSelectDoesNot() {
        val haptics = RecordingHapticFeedback()
        lateinit var state: TimePickerState

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                state = rememberTimePickerState(
                    initialTime = LocalTime(hour = 10, minute = 15),
                    timeFormat = TimeFormat.HOUR_24
                )
                TimePicker(
                    state = state,
                    style = PickerDefaults.style(
                        visibleItemsCount = 3,
                        hapticFeedbackEnabled = true
                    )
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)

        // Programmatic state.selectTime must not trigger haptic feedback
        composeRule.runOnIdle {
            state.selectTime(LocalTime(hour = 14, minute = 30))
        }
        waitUntilSelectedItem("Hour: 14")
        waitUntilSelectedItem("Minute: 30")

        composeRule.runOnIdle {
            assertEquals(emptyList<HapticFeedbackType>(), haptics.performed)
        }

        // User click on an adjacent hour triggers haptic tick
        composeRule.onNodeWithContentDescription("Hour: 15").performClick()
        waitUntilSelectedItem("Hour: 15")

        composeRule.runOnIdle {
            assertEquals(LocalTime(hour = 15, minute = 30), state.selectedTime)
            assertTrue(haptics.performed.isNotEmpty())
            assertTrue(haptics.performed.all { it == HapticFeedbackType.SegmentFrequentTick })
        }
    }

    private fun waitUntilSelectedItem(description: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasContentDescription(description) and isSelected())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private companion object {
        const val PICKER_TAG = "haptic-wheel-picker"
    }
}
