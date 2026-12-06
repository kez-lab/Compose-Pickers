package io.github.kezlab.compose.pickers.datetime

import androidx.compose.runtime.saveable.SaverScope
import io.github.kezlab.compose.pickers.DateTimePickerColumn
import io.github.kezlab.compose.pickers.DateTimePickerConstraints
import io.github.kezlab.compose.pickers.DateTimePickerItems
import io.github.kezlab.compose.pickers.DateTimePickerLayout
import io.github.kezlab.compose.pickers.PickerDefaults
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DateTimePickerStateTest {

    private val crossMidnightItems = PickerDefaults.dateTimePickerItems(
        yearItems = listOf(2026),
        minuteItems = listOf(0, 30),
        minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
        maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
    )

    @Test
    fun state_exposesDateAndTimeViewsAndTruncatesSubMinuteSeconds() {
        val state = DateTimePickerState(LocalDateTime(2026, 2, 28, 23, 30, 45, 123_000_000))

        assertEquals(2026, state.selectedYear)
        assertEquals(2, state.selectedMonth)
        assertEquals(28, state.selectedDay)
        assertEquals(23, state.selectedHour)
        assertEquals(30, state.selectedMinute)
        assertEquals(LocalDate(2026, 2, 28), state.selectedDate)
        assertEquals(LocalTime(23, 30), state.selectedTime)
        assertEquals(LocalDateTime(2026, 2, 28, 23, 30), state.selectedDateTime)
        assertEquals(28, state.maxDay)
    }

    @Test
    fun state_clampsDayToMonthMaximumOnInitAndSelect() {
        val state = DateTimePickerState(
            initialYear = 2025,
            initialMonth = 2,
            initialDay = 31,
            initialHour = 14,
            initialMinute = 15
        )
        assertEquals(LocalDateTime(2025, 2, 28, 14, 15), state.selectedDateTime)

        state.selectDateTime(year = 2024, month = 2, day = 31, hour = 9, minute = 45)
        assertEquals(LocalDateTime(2024, 2, 29, 9, 45), state.selectedDateTime)
        assertEquals(29, state.maxDay)
    }

    @Test
    fun state_rejectsInvalidParts() {
        assertFailsWith<IllegalArgumentException> {
            DateTimePickerState(999, 1, 1, 0, 0)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTimePickerState(2026, 13, 1, 0, 0)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTimePickerState(2026, 1, 0, 0, 0)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTimePickerState(2026, 1, 1, 24, 0)
        }
        assertFailsWith<IllegalArgumentException> {
            DateTimePickerState(2026, 1, 1, 0, 60)
        }
    }

    @Test
    fun state_selectDateTimeOverloadsAndSaverRoundTrip() {
        val state = DateTimePickerState(LocalDateTime(2026, 2, 28, 23, 0))

        state.selectDateTime(LocalDateTime(2026, 3, 1, 0, 45), crossMidnightItems)
        assertEquals(LocalDateTime(2026, 3, 1, 0, 30), state.selectedDateTime)

        state.selectDateTime(2026, 3, 1, 5, 0, crossMidnightItems)
        assertEquals(LocalDateTime(2026, 3, 1, 1, 30), state.selectedDateTime)

        val saved = with(DateTimePickerState.Saver) { SaverScope { true }.save(state) }
        val restored = DateTimePickerState.Saver.restore(saved!!)!!
        assertEquals(state.selectedDateTime, restored.selectedDateTime)
    }

    @Test
    fun constraints_validateOrderAndMembership() {
        val min = LocalDateTime(2026, 2, 28, 23, 0)
        val max = LocalDateTime(2026, 3, 1, 1, 30)
        val constraints = DateTimePickerConstraints(minDateTime = min, maxDateTime = max)

        assertTrue(constraints.contains(min))
        assertTrue(constraints.contains(max))
        assertTrue(constraints.contains(LocalDateTime(2026, 3, 1, 0, 0)))
        assertFalse(constraints.contains(LocalDateTime(2026, 2, 28, 22, 59)))
        assertFalse(constraints.contains(LocalDateTime(2026, 3, 1, 1, 31)))

        assertFailsWith<IllegalArgumentException> {
            DateTimePickerConstraints(minDateTime = max, maxDateTime = min)
        }
    }

    @Test
    fun items_containsChecksCalendarValidityAndBounds() {
        assertTrue(crossMidnightItems.contains(LocalDateTime(2026, 2, 28, 23, 0)))
        assertTrue(crossMidnightItems.contains(2026, 3, 1, 1, 30))
        assertFalse(crossMidnightItems.contains(LocalDateTime(2026, 2, 28, 23, 15)))
        assertFalse(crossMidnightItems.contains(LocalDateTime(2026, 2, 28, 22, 30)))
        assertFalse(crossMidnightItems.contains(2026, 2, 29, 23, 0))
        assertFalse(crossMidnightItems.contains(999, 1, 1, 0, 0))
        assertFalse(crossMidnightItems.contains(2026, 13, 1, 0, 0))
        assertFalse(crossMidnightItems.contains(2026, 1, 1, 24, 0))
        assertFalse(crossMidnightItems.contains(2026, 1, 1, 0, 60))
    }

    @Test
    fun items_rejectInvalidOrUnsatisfiableConfigurations() {
        val invalid = listOf(
            { PickerDefaults.dateTimePickerItems(yearItems = emptyList()) },
            { PickerDefaults.dateTimePickerItems(yearItems = listOf(2026, 2026)) },
            { PickerDefaults.dateTimePickerItems(yearItems = listOf(999)) },
            { PickerDefaults.dateTimePickerItems(monthItems = listOf(0)) },
            { PickerDefaults.dateTimePickerItems(dayItems = listOf(32)) },
            { PickerDefaults.dateTimePickerItems(hourItems = listOf(24)) },
            { PickerDefaults.dateTimePickerItems(minuteItems = listOf(60)) },
            {
                PickerDefaults.dateTimePickerItems(
                    yearItems = listOf(2025),
                    monthItems = listOf(2),
                    dayItems = listOf(29)
                )
            },
            {
                PickerDefaults.dateTimePickerItems(
                    yearItems = listOf(2026),
                    minuteItems = listOf(0, 30),
                    minDateTime = LocalDateTime(2026, 3, 1, 0, 10),
                    maxDateTime = LocalDateTime(2026, 3, 1, 0, 20)
                )
            }
        )
        invalid.forEach { create ->
            assertFailsWith<IllegalArgumentException> {
                create().coerceDateTime(LocalDateTime(2026, 3, 1, 0, 0))
            }
        }
    }

    @Test
    fun coerceDateTime_prefersEarlierOnEqualDistanceAndHandlesDefaultRange() {
        // Equal distance (15 min) between 23:30 and 00:00 -> earlier 23:30
        assertEquals(
            LocalDateTime(2026, 2, 28, 23, 30),
            crossMidnightItems.coerceDateTime(LocalDateTime(2026, 2, 28, 23, 45))
        )
        // Below min -> min
        assertEquals(
            LocalDateTime(2026, 2, 28, 23, 0),
            crossMidnightItems.coerceDateTime(LocalDateTime(2025, 1, 1, 0, 0))
        )
        // Above max -> max
        assertEquals(
            LocalDateTime(2026, 3, 1, 1, 30),
            crossMidnightItems.coerceDateTime(LocalDateTime(2027, 1, 1, 0, 0))
        )

        // Default 9000-year range with tight bounds executes immediately and coerces accurately
        val defaultBounded = PickerDefaults.dateTimePickerItems(
            minuteItems = listOf(0, 15, 30, 45),
            minDateTime = LocalDateTime(2026, 6, 15, 9, 0),
            maxDateTime = LocalDateTime(2026, 6, 15, 17, 0)
        )
        assertEquals(
            LocalDateTime(2026, 6, 15, 17, 0),
            defaultBounded.coerceDateTime(LocalDateTime(9999, 12, 31, 23, 59))
        )
        assertEquals(
            LocalDateTime(2026, 6, 15, 9, 0),
            defaultBounded.coerceDateTime(LocalDateTime(1000, 1, 1, 0, 0))
        )
    }

    @Test
    fun coerceDateTime_handlesLeapDayOnlySourceAcrossNonLeapYears() {
        val leapOnlyItems = PickerDefaults.dateTimePickerItems(
            yearItems = listOf(2023, 2024, 2025),
            monthItems = listOf(2),
            dayItems = listOf(29),
            hourItems = listOf(12),
            minuteItems = listOf(0),
            minDateTime = LocalDateTime(2023, 1, 1, 0, 0),
            maxDateTime = LocalDateTime(2025, 12, 31, 23, 59)
        )

        assertEquals(
            LocalDateTime(2024, 2, 29, 12, 0),
            leapOnlyItems.coerceDateTime(LocalDateTime(2023, 6, 1, 0, 0))
        )
        assertEquals(
            LocalDateTime(2024, 2, 29, 12, 0),
            leapOnlyItems.coerceDateTime(LocalDateTime(2025, 6, 1, 0, 0))
        )
    }

    @Test
    fun repairedDateTimeAfter_handlesLeapDayAndMonthEndPreservingTime() {
        val defaultItems = PickerDefaults.dateTimePickerItems()

        assertEquals(
            LocalDateTime(2025, 2, 28, 14, 30),
            defaultItems.repairedDateTimeAfter(
                currentDateTime = LocalDateTime(2024, 2, 29, 14, 30),
                column = DateTimePickerColumn.YEAR,
                value = 2025
            )
        )
        assertEquals(
            LocalDateTime(2024, 2, 29, 14, 30),
            defaultItems.repairedDateTimeAfter(
                currentDateTime = LocalDateTime(2024, 1, 31, 14, 30),
                column = DateTimePickerColumn.MONTH,
                value = 2
            )
        )
    }

    @Test
    fun repairedDateTimeAfter_handlesCrossMidnightBoundaryAndIgnoresLateInvalidValues() {
        // Cross-midnight month change repairs day, hour, and minute to a valid selectable value
        val repairedMarch = crossMidnightItems.repairedDateTimeAfter(
            currentDateTime = LocalDateTime(2026, 2, 28, 23, 30),
            column = DateTimePickerColumn.MONTH,
            value = 3
        )
        assertEquals(LocalDateTime(2026, 3, 1, 1, 30), repairedMarch)
        assertTrue(crossMidnightItems.contains(repairedMarch))

        // Hour change repairs minute when upper bound restricts minute
        val tightMaxItems = PickerDefaults.dateTimePickerItems(
            yearItems = listOf(2026),
            minuteItems = listOf(0, 30),
            minDateTime = LocalDateTime(2026, 3, 1, 0, 0),
            maxDateTime = LocalDateTime(2026, 3, 1, 1, 0)
        )
        assertEquals(
            LocalDateTime(2026, 3, 1, 1, 0),
            tightMaxItems.repairedDateTimeAfter(
                currentDateTime = LocalDateTime(2026, 3, 1, 0, 30),
                column = DateTimePickerColumn.HOUR,
                value = 1
            )
        )

        // Late invalid column value is ignored
        val current = LocalDateTime(2026, 3, 1, 0, 0)
        assertEquals(
            current,
            crossMidnightItems.repairedDateTimeAfter(
                currentDateTime = current,
                column = DateTimePickerColumn.DAY,
                value = 28
            )
        )
    }

    @Test
    fun layout_validatesWeightsAndColumnOrder() {
        assertFailsWith<IllegalArgumentException> {
            PickerDefaults.dateTimePickerLayout(yearWeight = 0f)
        }
        assertFailsWith<IllegalArgumentException> {
            PickerDefaults.dateTimePickerLayout(
                columnOrder = listOf(
                    DateTimePickerColumn.YEAR,
                    DateTimePickerColumn.MONTH,
                    DateTimePickerColumn.DAY,
                    DateTimePickerColumn.HOUR,
                    DateTimePickerColumn.HOUR
                )
            )
        }

        val reversed = PickerDefaults.dateTimePickerLayout(
            columnOrder = DateTimePickerColumn.entries.reversed()
        )
        assertEquals(DateTimePickerColumn.entries.reversed(), reversed.columnOrder)
    }
}
