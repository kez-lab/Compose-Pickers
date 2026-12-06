package io.github.kezlab.compose.pickers

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import io.github.kezlab.compose.pickers.datetime.DateTimePicker
import io.github.kezlab.compose.pickers.datetime.DateTimePickerState
import io.github.kezlab.compose.pickers.datetime.rememberDateTimePickerState
import kotlinx.datetime.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DateTimePickerRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val crossMidnightItems = PickerDefaults.dateTimePickerItems(
        yearItems = listOf(2026),
        minuteItems = listOf(0, 30),
        minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
        maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
    )

    @Test
    fun nonDefaultOrder_commitsOneRepairedDateTimeAfterState() {
        lateinit var state: DateTimePickerState
        val committedDateTimes = mutableListOf<LocalDateTime>()

        composeRule.setContent {
            state = rememberDateTimePickerState(
                items = crossMidnightItems,
                initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
            )
            DateTimePicker(
                state = state,
                items = crossMidnightItems,
                onSelectedDateTimeChange = { dateTime ->
                    assertEquals(dateTime, state.selectedDateTime)
                    committedDateTimes += dateTime
                },
                layout = PickerDefaults.dateTimePickerLayout(
                    columnOrder = DateTimePickerColumn.entries.reversed()
                ),
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        val selectedLefts = listOf(
            "Minute: 30",
            "Hour: 23",
            "Day: 28",
            "Month: 2",
            "Year: 2026"
        ).map { description ->
            composeRule
                .onNode(hasContentDescription(description) and isSelected())
                .fetchSemanticsNode()
                .boundsInRoot
                .left
        }
        assertTrue(
            "Reversed layout must render minute through year left-to-right.",
            selectedLefts.zipWithNext().all { (left, right) -> left < right }
        )

        composeRule.onAllNodes(hasContentDescription("Month: 3"))[0].performClick()
        waitUntilSelected("Month: 3")
        waitUntilSelected("Day: 1")
        waitUntilSelected("Hour: 1")
        waitUntilSelected("Minute: 30")

        composeRule.runOnIdle {
            val expected = LocalDateTime(2026, 3, 1, 1, 30)
            assertEquals(expected, state.selectedDateTime)
            assertEquals(listOf(expected), committedDateTimes)
            assertTrue(crossMidnightItems.contains(state.selectedDateTime))
        }
    }

    @Test
    fun programmaticSelectionCancelsInFlightUserSettleWithoutCallback() {
        lateinit var state: DateTimePickerState
        val committedDateTimes = mutableListOf<LocalDateTime>()

        composeRule.setContent {
            state = rememberDateTimePickerState(
                items = crossMidnightItems,
                initialDateTime = LocalDateTime(2026, 3, 1, 0, 0)
            )
            DateTimePicker(
                state = state,
                items = crossMidnightItems,
                onSelectedDateTimeChange = committedDateTimes::add,
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        composeRule.mainClock.autoAdvance = false
        val targetTopsBefore = nodeTops("Minute: 30")
        composeRule.onAllNodes(hasContentDescription("Minute: 30"))[0].performClick()
        composeRule.mainClock.advanceTimeBy(100)
        val targetTopsDuring = nodeTops("Minute: 30")
        assertTrue(
            "The minute animation must start before programmatic selection replaces it.",
            targetTopsDuring != targetTopsBefore
        )

        composeRule.runOnIdle {
            state.selectDateTime(LocalDateTime(2026, 3, 1, 1, 0), crossMidnightItems)
        }
        composeRule.mainClock.advanceTimeBy(5_000)
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        waitUntilSelected("Hour: 1")
        waitUntilSelected("Minute: 0")
        composeRule.runOnIdle {
            assertEquals(LocalDateTime(2026, 3, 1, 1, 0), state.selectedDateTime)
            assertEquals(emptyList<LocalDateTime>(), committedDateTimes)
        }
    }

    @Test
    fun programmaticSelectionSynchronizesColumnsWithoutUserCallback() {
        lateinit var state: DateTimePickerState
        val committedDateTimes = mutableListOf<LocalDateTime>()

        composeRule.setContent {
            state = rememberDateTimePickerState(
                items = crossMidnightItems,
                initialDateTime = LocalDateTime(2026, 2, 28, 23, 0)
            )
            DateTimePicker(
                state = state,
                items = crossMidnightItems,
                onSelectedDateTimeChange = committedDateTimes::add,
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        composeRule.runOnIdle {
            state.selectDateTime(LocalDateTime(2026, 3, 1, 0, 30), crossMidnightItems)
        }
        waitUntilSelected("Month: 3")
        waitUntilSelected("Day: 1")
        waitUntilSelected("Hour: 0")
        waitUntilSelected("Minute: 30")

        composeRule.runOnIdle {
            assertEquals(LocalDateTime(2026, 3, 1, 0, 30), state.selectedDateTime)
            assertEquals(emptyList<LocalDateTime>(), committedDateTimes)
        }
    }

    @Test
    fun disabledColumnsKeepSelectedSemanticsAndExposeDisabledState() {
        lateinit var state: DateTimePickerState
        val committedDateTimes = mutableListOf<LocalDateTime>()

        composeRule.setContent {
            state = rememberDateTimePickerState(
                items = crossMidnightItems,
                initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
            )
            DateTimePicker(
                state = state,
                items = crossMidnightItems,
                enabled = false,
                onSelectedDateTimeChange = committedDateTimes::add,
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        listOf("Year: 2026", "Month: 2", "Day: 28", "Hour: 23", "Minute: 30").forEach { desc ->
            composeRule
                .onNode(hasContentDescription(desc) and isSelected())
                .assertIsNotEnabled()
            assertNoCustomAccessibilityActions(desc)
        }
        composeRule.runOnIdle {
            assertEquals(LocalDateTime(2026, 2, 28, 23, 30), state.selectedDateTime)
            assertEquals(emptyList<LocalDateTime>(), committedDateTimes)
        }
    }

    @Test
    fun customSemanticsAndFormatAreExposedOnEachColumn() {
        composeRule.setContent {
            DateTimePicker(
                state = rememberDateTimePickerState(
                    items = crossMidnightItems,
                    initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
                ),
                items = crossMidnightItems,
                format = PickerDefaults.dateTimePickerFormat(
                    yearItemContentDescription = { "${it}년" },
                    monthItemContentDescription = { "${it}월" },
                    dayItemContentDescription = { "${it}일" },
                    hourItemContentDescription = { "${it}시" },
                    minuteItemContentDescription = { "${it}분" }
                ),
                semantics = PickerDefaults.dateTimePickerSemantics(
                    yearPickerLabel = "연도",
                    monthPickerLabel = "월",
                    dayPickerLabel = "일",
                    hourPickerLabel = "시",
                    minutePickerLabel = "분"
                ),
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        waitUntilSelected("연도: 2026년")
        waitUntilSelected("월: 2월")
        waitUntilSelected("일: 28일")
        waitUntilSelected("시: 23시")
        waitUntilSelected("분: 30분")
    }

    @Test
    fun itemsAwareRestoreCoercesSavedValueWithoutUserCallback() {
        lateinit var state: DateTimePickerState
        val committedDateTimes = mutableListOf<LocalDateTime>()
        val restorationTester = StateRestorationTester(composeRule)
        var recreatedItems = crossMidnightItems

        restorationTester.setContent {
            state = rememberDateTimePickerState(
                items = recreatedItems,
                initialDateTime = LocalDateTime(2026, 2, 28, 23, 0)
            )
            DateTimePicker(
                state = state,
                items = recreatedItems,
                onSelectedDateTimeChange = committedDateTimes::add,
                style = PickerDefaults.style(visibleItemsCount = 3)
            )
        }

        composeRule.runOnIdle {
            state.selectDateTime(LocalDateTime(2026, 3, 1, 1, 30), crossMidnightItems)
            recreatedItems = PickerDefaults.dateTimePickerItems(
                yearItems = listOf(2026),
                minuteItems = listOf(0, 30),
                minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
                maxDateTime = LocalDateTime(2026, 2, 28, 23, 30)
            )
        }

        restorationTester.emulateSavedInstanceStateRestore()
        waitUntilSelected("Month: 2")
        waitUntilSelected("Day: 28")
        waitUntilSelected("Hour: 23")
        waitUntilSelected("Minute: 30")

        composeRule.runOnIdle {
            assertEquals(LocalDateTime(2026, 2, 28, 23, 30), state.selectedDateTime)
            assertEquals(emptyList<LocalDateTime>(), committedDateTimes)
        }
    }

    private fun waitUntilSelected(contentDescription: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule
                .onAllNodes(hasContentDescription(contentDescription) and isSelected())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun nodeTops(contentDescription: String): List<Float> =
        composeRule
            .onAllNodes(hasContentDescription(contentDescription))
            .fetchSemanticsNodes()
            .map { it.boundsInRoot.top }

    private fun assertNoCustomAccessibilityActions(contentDescription: String) {
        val actions = composeRule
            .onAllNodes(hasContentDescription(contentDescription))
            .fetchSemanticsNodes()
            .flatMap { node ->
                node.config
                    .getOrNull(SemanticsActions.CustomActions)
                    .orEmpty()
            }

        assertTrue(actions.isEmpty())
    }
}
