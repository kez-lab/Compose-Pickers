package io.github.kezlab.compose.pickers.datetime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import io.github.kezlab.compose.pickers.DateTimePickerColumn
import io.github.kezlab.compose.pickers.DateTimePickerFormat
import io.github.kezlab.compose.pickers.DateTimePickerItems
import io.github.kezlab.compose.pickers.DateTimePickerLayout
import io.github.kezlab.compose.pickers.DateTimePickerSemantics
import io.github.kezlab.compose.pickers.Picker
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.PickerItemScope
import io.github.kezlab.compose.pickers.PickerSelectionBand
import io.github.kezlab.compose.pickers.PickerSelectionIndicator
import io.github.kezlab.compose.pickers.PickerStyle
import io.github.kezlab.compose.pickers.asCompositeColumnStyle
import io.github.kezlab.compose.pickers.commitMultiWheelSelection
import io.github.kezlab.compose.pickers.maxPickerItemHeight
import io.github.kezlab.compose.pickers.pickerColumnModifier
import io.github.kezlab.compose.pickers.rememberAdaptedPickerItemContent
import io.github.kezlab.compose.pickers.rememberPickerItemHeight
import io.github.kezlab.compose.pickers.selectionBandBackgroundColor
import io.github.kezlab.compose.pickers.shouldUseSharedSelectionBackground
import kotlinx.datetime.LocalDateTime

/**
 * A combined date-time picker component that selects year, month, day, 24-hour clock hour, and
 * minute as one logical [LocalDateTime].
 *
 * Each user-settled column change repairs dependent columns in dependency order
 * (`YEAR -> MONTH -> DAY -> HOUR -> MINUTE`) before committing a single selectable [LocalDateTime]
 * to [state]. Programmatic [DateTimePickerState.selectDateTime] calls update [state] directly
 * without invoking [onSelectedDateTimeChange] and replace any in-flight child wheel animation.
 *
 * @param modifier The modifier to be applied to the component.
 * @param pickerModifier The modifier to be applied to each child picker column.
 * @param state The saveable state object controlling the selected [LocalDateTime].
 * @param onSelectedDateTimeChange Called once after a user interaction settles on a new column
 * value, dependent columns are repaired, and the final selectable [LocalDateTime] is committed to
 * [state]. Programmatic [DateTimePickerState.selectDateTime] calls do not invoke this callback;
 * update any app-owned state in the same handler.
 * @param enabled Whether user scroll, click, and semantics selection actions are enabled.
 * @param items Selectable year, month, day, hour, and minute lists plus optional inclusive
 * [io.github.kezlab.compose.pickers.DateTimePickerConstraints].
 * @param format Visible item text and optional accessibility value descriptions for each column.
 * @param style Visual and layout styling for each picker column. Per-column divider settings do not
 * apply here; use [selectionIndicator] for the shared selection band instead.
 * @param selectionIndicator The single selection band drawn across the whole picker. Defaults to a
 * band derived from [style].
 * @param layout Column layout weights and visual order for each column.
 * @param spacingBetweenPickers Horizontal spacing between child picker columns.
 * @param semantics Accessibility labels and custom action labels for each column.
 * @param itemContent Optional custom composable for rendering each formatted item text across
 * every column. Receives [PickerItemScope] with the formatted text and interpolated style.
 * @throws IllegalArgumentException if custom item lists are empty, contain duplicates, contain
 * values outside supported ranges, have no combination allowed by constraints, or omit the current
 * selection in [state].
 */
@Composable
public fun DateTimePicker(
    modifier: Modifier = Modifier,
    pickerModifier: Modifier = Modifier,
    state: DateTimePickerState = rememberDateTimePickerState(),
    onSelectedDateTimeChange: (LocalDateTime) -> Unit = {},
    enabled: Boolean = true,
    items: DateTimePickerItems = PickerDefaults.dateTimePickerItems(),
    format: DateTimePickerFormat = PickerDefaults.dateTimePickerFormat(),
    style: PickerStyle = PickerDefaults.style(),
    selectionIndicator: PickerSelectionIndicator = PickerDefaults.selectionIndicator(style),
    layout: DateTimePickerLayout = PickerDefaults.dateTimePickerLayout(),
    spacingBetweenPickers: Dp = PickerDefaults.SpacingBetweenPickers,
    semantics: DateTimePickerSemantics = PickerDefaults.dateTimePickerSemantics(),
    itemContent: (@Composable (PickerItemScope<String>) -> Unit)? = null
) {
    val useSharedSelectionBackground = style.shouldUseSharedSelectionBackground(
        spacingBetweenPickers = spacingBetweenPickers,
        backgroundMode = selectionIndicator.backgroundMode
    )
    val columnStyle = remember(style, useSharedSelectionBackground) {
        style.asCompositeColumnStyle(useSharedSelectionBackground)
    }
    val intItemContent = rememberAdaptedPickerItemContent<Int>(itemContent)

    remember(items) { items.requireValid() }
    remember(items, state, state.selectedDateTime) {
        require(items.contains(state.selectedDateTime)) {
            "DateTimePicker selectedDateTime=${state.selectedDateTime} must be present in items " +
                    "and allowed by constraints. Use " +
                    "rememberDateTimePickerState(items = items, initialDateTime = ...) for " +
                    "initial values, or call state.selectDateTime(dateTime, items) before " +
                    "composing DateTimePicker."
        }
    }

    fun commitColumnChange(column: DateTimePickerColumn, value: Int) {
        val currentDateTime = state.selectedDateTime
        val nextDateTime = items.repairedDateTimeAfter(
            currentDateTime = currentDateTime,
            column = column,
            value = value
        )
        commitMultiWheelSelection(
            currentState = currentDateTime,
            nextState = nextDateTime,
            commitState = state::selectDateTime,
            onSelectionCommitted = onSelectedDateTimeChange
        )
    }

    val yearItems by remember(items) {
        derivedStateOf { items.selectableYearItems() }
    }
    val monthItems by remember(items, state) {
        derivedStateOf { items.selectableMonthItemsFor(year = state.selectedYear) }
    }
    val dayItems by remember(items, state) {
        derivedStateOf {
            items.selectableDayItemsFor(
                year = state.selectedYear,
                month = state.selectedMonth
            )
        }
    }
    val hourItems by remember(items, state) {
        derivedStateOf {
            items.selectableHourItemsFor(
                year = state.selectedYear,
                month = state.selectedMonth,
                day = state.selectedDay
            )
        }
    }
    val minuteItems by remember(items, state) {
        derivedStateOf {
            items.selectableMinuteItemsFor(
                year = state.selectedYear,
                month = state.selectedMonth,
                day = state.selectedDay,
                hour = state.selectedHour
            )
        }
    }

    val yearItemHeight = rememberPickerItemHeight(
        items = yearItems,
        format = format.year,
        style = columnStyle
    )
    val monthItemHeight = rememberPickerItemHeight(
        items = monthItems,
        format = format.month,
        style = columnStyle
    )
    val dayItemHeight = rememberPickerItemHeight(
        items = dayItems,
        format = format.day,
        style = columnStyle
    )
    val hourItemHeight = rememberPickerItemHeight(
        items = hourItems,
        format = format.hour,
        style = columnStyle
    )
    val minuteItemHeight = rememberPickerItemHeight(
        items = minuteItems,
        format = format.minute,
        style = columnStyle
    )

    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            PickerSelectionBand(
                indicator = selectionIndicator,
                itemHeight = maxPickerItemHeight(
                    maxPickerItemHeight(yearItemHeight, monthItemHeight, dayItemHeight),
                    hourItemHeight,
                    minuteItemHeight
                ),
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = style.selectionBandBackgroundColor(
                    enabled = enabled,
                    useSharedSelectionBackground = useSharedSelectionBackground
                ),
                backgroundShape = style.selectedItemBackgroundShape
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        spacingBetweenPickers,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    layout.columnOrder.forEach { column ->
                        key(column, state, items, state.selectedDateTime) {
                            when (column) {
                                DateTimePickerColumn.YEAR -> Picker(
                                    items = yearItems,
                                    selectedItem = state.selectedYear,
                                    onSelectedItemChange = { year ->
                                        commitColumnChange(DateTimePickerColumn.YEAR, year)
                                    },
                                    modifier = pickerColumnModifier(pickerModifier, layout.yearWeight),
                                    enabled = enabled,
                                    style = columnStyle,
                                    isInfinity = false,
                                    semantics = semantics.year,
                                    format = format.year,
                                    content = intItemContent
                                )

                                DateTimePickerColumn.MONTH -> Picker(
                                    items = monthItems,
                                    selectedItem = state.selectedMonth,
                                    onSelectedItemChange = { month ->
                                        commitColumnChange(DateTimePickerColumn.MONTH, month)
                                    },
                                    modifier = pickerColumnModifier(pickerModifier, layout.monthWeight),
                                    enabled = enabled,
                                    style = columnStyle,
                                    isInfinity = false,
                                    semantics = semantics.month,
                                    format = format.month,
                                    content = intItemContent
                                )

                                DateTimePickerColumn.DAY -> Picker(
                                    items = dayItems,
                                    selectedItem = state.selectedDay,
                                    onSelectedItemChange = { day ->
                                        commitColumnChange(DateTimePickerColumn.DAY, day)
                                    },
                                    modifier = pickerColumnModifier(pickerModifier, layout.dayWeight),
                                    enabled = enabled,
                                    style = columnStyle,
                                    isInfinity = false,
                                    semantics = semantics.day,
                                    format = format.day,
                                    content = intItemContent
                                )

                                DateTimePickerColumn.HOUR -> Picker(
                                    items = hourItems,
                                    selectedItem = state.selectedHour,
                                    onSelectedItemChange = { hour ->
                                        commitColumnChange(DateTimePickerColumn.HOUR, hour)
                                    },
                                    modifier = pickerColumnModifier(pickerModifier, layout.hourWeight),
                                    enabled = enabled,
                                    style = columnStyle,
                                    isInfinity = false,
                                    semantics = semantics.hour,
                                    format = format.hour,
                                    content = intItemContent
                                )

                                DateTimePickerColumn.MINUTE -> Picker(
                                    items = minuteItems,
                                    selectedItem = state.selectedMinute,
                                    onSelectedItemChange = { minute ->
                                        commitColumnChange(DateTimePickerColumn.MINUTE, minute)
                                    },
                                    modifier = pickerColumnModifier(pickerModifier, layout.minuteWeight),
                                    enabled = enabled,
                                    style = columnStyle,
                                    isInfinity = false,
                                    semantics = semantics.minute,
                                    format = format.minute,
                                    content = intItemContent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Default", group = "DateTimePicker", showBackground = true)
@Composable
private fun DateTimePickerPreview() {
    DateTimePicker(
        state = rememberDateTimePickerState(
            initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
        )
    )
}
