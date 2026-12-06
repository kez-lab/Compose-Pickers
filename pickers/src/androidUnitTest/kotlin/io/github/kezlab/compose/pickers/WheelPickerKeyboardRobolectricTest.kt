package io.github.kezlab.compose.pickers

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WheelPickerKeyboardRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun wheelPicker_directionDownAndUp_movesSelectionAndFiresCallbacks() {
        val events = mutableListOf<String>()
        var currentSelected = 2

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(2) }
            WheelPicker(
                items = listOf(1, 2, 3, 4),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    events += "change:$item"
                    selectedItem = item
                    currentSelected = item
                },
                onSelectionSettled = { item -> events += "settled:$item" },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = false
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }

        waitUntilSelectedItem("Value: 3")

        composeRule.runOnIdle {
            assertEquals(3, currentSelected)
            assertEquals(listOf("change:3", "settled:3"), events)
        }

        events.clear()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionUp)
        }

        waitUntilSelectedItem("Value: 2")

        composeRule.runOnIdle {
            assertEquals(2, currentSelected)
            assertEquals(listOf("change:2", "settled:2"), events)
        }
    }

    @Test
    fun wheelPicker_boundedMode_clampsAtStartAndEnd() {
        val events = mutableListOf<String>()
        var currentSelected = 1

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(1) }
            WheelPicker(
                items = listOf(1, 2, 3),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    events += "change:$item"
                    selectedItem = item
                    currentSelected = item
                },
                onSelectionSettled = { item -> events += "settled:$item" },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = false
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()

        // Pressing Up at the first item stays clamped at 1
        pickerNode.performKeyInput {
            pressKey(Key.DirectionUp)
        }

        composeRule.runOnIdle {
            assertEquals(1, currentSelected)
            assertEquals(emptyList<String>(), events)
        }

        // Jump to end and verify Down stays clamped at 3
        pickerNode.performKeyInput {
            pressKey(Key.MoveEnd)
        }
        waitUntilSelectedItem("Value: 3")

        events.clear()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }

        composeRule.runOnIdle {
            assertEquals(3, currentSelected)
            assertEquals(emptyList<String>(), events)
        }
    }

    @Test
    fun wheelPicker_infiniteMode_wrapsCleanlyAtBothEnds() {
        val settled = mutableListOf<Int>()
        var currentSelected = 1

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(1) }
            WheelPicker(
                items = listOf(1, 2, 3),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    selectedItem = item
                    currentSelected = item
                },
                onSelectionSettled = { item -> settled += item },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = true
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()

        // Wrap backward from 1 -> 3
        pickerNode.performKeyInput {
            pressKey(Key.DirectionUp)
        }
        waitUntilSelectedItem("Value: 3")

        composeRule.runOnIdle {
            assertEquals(3, currentSelected)
            assertEquals(listOf(3), settled)
        }

        // Wrap forward from 3 -> 1
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }
        waitUntilSelectedItem("Value: 1")

        composeRule.runOnIdle {
            assertEquals(1, currentSelected)
            assertEquals(listOf(3, 1), settled)
        }

        // MoveHome / MoveEnd are ignored in infinite mode
        pickerNode.performKeyInput {
            pressKey(Key.MoveHome)
            pressKey(Key.MoveEnd)
        }

        composeRule.runOnIdle {
            assertEquals(1, currentSelected)
            assertEquals(listOf(3, 1), settled)
        }
    }

    @Test
    fun wheelPicker_pageUpDownAndHomeEnd_navigateBoundedItems() {
        val settled = mutableListOf<Int>()
        var currentSelected = 1

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(1) }
            WheelPicker(
                items = (1..10).toList(),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    selectedItem = item
                    currentSelected = item
                },
                onSelectionSettled = { item -> settled += item },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = false
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()

        // PageDown steps by visibleItemsCount (3): 1 -> 4
        pickerNode.performKeyInput {
            pressKey(Key.PageDown)
        }
        waitUntilSelectedItem("Value: 4")
        composeRule.runOnIdle {
            assertEquals(4, currentSelected)
            assertEquals(4, settled.last())
        }

        // PageUp steps back by visibleItemsCount (3): 4 -> 1
        pickerNode.performKeyInput {
            pressKey(Key.PageUp)
        }
        waitUntilSelectedItem("Value: 1")
        composeRule.runOnIdle {
            assertEquals(1, currentSelected)
            assertEquals(1, settled.last())
        }

        // MoveEnd jumps to 10
        pickerNode.performKeyInput {
            pressKey(Key.MoveEnd)
        }
        waitUntilSelectedItem("Value: 10")
        composeRule.runOnIdle {
            assertEquals(10, currentSelected)
            assertEquals(10, settled.last())
        }

        // MoveHome jumps to 1
        pickerNode.performKeyInput {
            pressKey(Key.MoveHome)
        }
        waitUntilSelectedItem("Value: 1")
        composeRule.runOnIdle {
            assertEquals(1, currentSelected)
            assertEquals(1, settled.last())
        }
    }

    @Test
    fun wheelPicker_disabled_ignoresKeyboardInput() {
        val events = mutableListOf<String>()
        var currentSelected = 2

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(2) }
            WheelPicker(
                items = listOf(1, 2, 3),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    events += "change:$item"
                    selectedItem = item
                    currentSelected = item
                },
                onSelectionSettled = { item -> events += "settled:$item" },
                modifier = Modifier.testTag(PICKER_TAG),
                enabled = false,
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = false
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
            pressKey(Key.DirectionUp)
            pressKey(Key.PageDown)
            pressKey(Key.MoveEnd)
        }

        composeRule.runOnIdle {
            assertEquals(2, currentSelected)
            assertEquals(emptyList<String>(), events)
        }
    }

    @Test
    fun wheelPicker_singleItem_ignoresKeyboardNavigationSafely() {
        val events = mutableListOf<String>()

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(1) }
            WheelPicker(
                items = listOf(1),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    events += "change:$item"
                    selectedItem = item
                },
                onSelectionSettled = { item -> events += "settled:$item" },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = true
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
            pressKey(Key.DirectionUp)
            pressKey(Key.PageDown)
            pressKey(Key.PageUp)
            pressKey(Key.MoveHome)
            pressKey(Key.MoveEnd)
        }

        composeRule.runOnIdle {
            assertEquals(emptyList<String>(), events)
        }
    }

    @Test
    fun picker_settledOnlyContract_dispatchesOnceOnKeyboardNavigation() {
        val settledItems = mutableListOf<Int>()

        composeRule.setContent {
            var selectedItem by remember { mutableStateOf(2) }
            Picker(
                items = listOf(1, 2, 3, 4),
                selectedItem = selectedItem,
                onSelectedItemChange = { item ->
                    settledItems += item
                    selectedItem = item
                },
                modifier = Modifier.testTag(PICKER_TAG),
                style = PickerDefaults.style(visibleItemsCount = 3),
                semantics = PickerDefaults.semantics(pickerLabel = "Value"),
                isInfinity = false
            )
        }

        val pickerNode = composeRule.onNodeWithTag(PICKER_TAG)
        pickerNode.requestFocus()
        pickerNode.performKeyInput {
            pressKey(Key.DirectionDown)
        }

        waitUntilSelectedItem("Value: 3")

        composeRule.runOnIdle {
            assertEquals(listOf(3), settledItems)
        }
    }

    private fun waitUntilSelectedItem(contentDescription: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(
                    hasContentDescription(contentDescription) and isSelected()
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private companion object {
        const val PICKER_TAG = "wheel_picker"
    }
}
