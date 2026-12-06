package io.github.kezlab.compose.pickers.time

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kezlab.compose.pickers.Picker
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.PickerItemScope
import io.github.kezlab.compose.pickers.PickerSelectionBand
import io.github.kezlab.compose.pickers.PickerSelectionIndicator
import io.github.kezlab.compose.pickers.PickerStyle
import io.github.kezlab.compose.pickers.asCompositeColumnStyle
import io.github.kezlab.compose.pickers.commitMultiWheelSelection
import io.github.kezlab.compose.pickers.TimePickerColumn
import io.github.kezlab.compose.pickers.TimePickerFormat
import io.github.kezlab.compose.pickers.TimePickerLayout
import io.github.kezlab.compose.pickers.TimePickerSemantics
import io.github.kezlab.compose.pickers.TimePickerItems
import io.github.kezlab.compose.pickers.maxPickerItemHeight
import io.github.kezlab.compose.pickers.pickerColumnModifier
import io.github.kezlab.compose.pickers.rememberAdaptedPickerItemContent
import io.github.kezlab.compose.pickers.rememberPickerItemHeight
import io.github.kezlab.compose.pickers.selectionBandBackgroundColor
import io.github.kezlab.compose.pickers.shouldUseSharedSelectionBackground
import io.github.kezlab.compose.pickers.time.TimeFormat
import kotlinx.datetime.LocalTime

/**
 * A time picker component that allows the user to select hours, minutes, and—when using the 12-hour format—the AM/PM period.
 *
 * @param modifier The modifier to be applied to the component.
 * @param pickerModifier The modifier to be applied to each picker.
 * @param state The state object to control the picker.
 * @param onSelectedTimeChange Called once after a user interaction settles on a new column value,
 * dependent period/hour/minute values are repaired, and the final selectable time is committed to
 * [state]. If an upstream settle replaces a still-moving dependent column source, that invalidated
 * child interaction is cancelled without a callback. Programmatic [TimePickerState.selectTime]
 * calls update [state] directly and do not invoke this callback. When app code changes the picker
 * from a button, preset, or external value, update any app-owned state in the same handler.
 * @param enabled Whether user scroll, click, and semantics selection actions are enabled.
 * @param items Selectable minute, hour, and period item lists for the picker.
 * @param format Visible item text and optional accessibility value descriptions for each picker column.
 * @param style Visual and layout styling for each picker column. Per-column divider settings do not
 * apply here; use [selectionIndicator] for the shared selection band instead.
 * @param selectionIndicator The single selection band drawn across the whole picker. Defaults to a
 * band derived from [style].
 * @param layout Column layout weights and visual order for each picker column.
 * @param spacingBetweenPickers The spacing between the pickers.
 * @param semantics Accessibility labels and custom action labels for each picker column.
 * @param itemContent Optional custom composable for rendering each formatted item text across
 * every column. Receives [PickerItemScope] with the formatted text and interpolated style.
 * @throws IllegalArgumentException if custom item lists are empty where required, contain duplicates, contain values outside the supported ranges, or omit the current selected value after time constraints are applied.
 */
@Composable
public fun TimePicker(
    modifier: Modifier = Modifier,
    pickerModifier: Modifier = Modifier,
    state: TimePickerState = rememberTimePickerState(),
    onSelectedTimeChange: (LocalTime) -> Unit = {},
    enabled: Boolean = true,
    items: TimePickerItems = PickerDefaults.timePickerItems(),
    format: TimePickerFormat = PickerDefaults.timePickerFormat(),
    style: PickerStyle = PickerDefaults.style(),
    selectionIndicator: PickerSelectionIndicator = PickerDefaults.selectionIndicator(style),
    layout: TimePickerLayout = PickerDefaults.timePickerLayout(),
    spacingBetweenPickers: Dp = PickerDefaults.SpacingBetweenPickers,
    semantics: TimePickerSemantics = PickerDefaults.timePickerSemantics(),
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
    val periodItemContent = rememberAdaptedPickerItemContent<TimePeriod>(itemContent)

    remember(items, state.timeFormat) {
        validateTimePickerItemConfiguration(timeFormat = state.timeFormat, items = items)
    }
    remember(items, state, state.selectedTime, state.selectedHour, state.selectedPeriod, state.timeFormat) {
        validateTimePickerSelection(state = state, items = items)
    }

    fun commitColumnChange(repair: (LocalTime) -> LocalTime) {
        val currentTime = state.selectedTime
        val nextTime = repair(currentTime)
        commitMultiWheelSelection(
            currentState = currentTime,
            nextState = nextTime,
            commitState = state::selectTime,
            onSelectionCommitted = onSelectedTimeChange
        )
    }

    val periodItems by remember(items) {
        derivedStateOf { items.selectablePeriodItems() }
    }
    val hourItems by remember(items, state) {
        derivedStateOf {
            items.selectableHourItemsFor(
                timeFormat = state.timeFormat,
                period = state.selectedPeriod
            )
        }
    }
    val minuteItems by remember(items, state) {
        derivedStateOf {
            items.selectableMinuteItemsFor(hourOfDay = state.selectedHourOfDay)
        }
    }
    val periodItemHeight = rememberPickerItemHeight(
        items = periodItems,
        format = format.period,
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
    val selectionItemHeight = if (state.timeFormat == TimeFormat.HOUR_12) {
        maxPickerItemHeight(periodItemHeight, hourItemHeight, minuteItemHeight)
    } else {
        maxPickerItemHeight(hourItemHeight, minuteItemHeight)
    }

    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            PickerSelectionBand(
                indicator = selectionIndicator,
                itemHeight = selectionItemHeight,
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
                        key(column, state, items) {
                            when (column) {
                                TimePickerColumn.PERIOD -> {
                                    if (state.timeFormat == TimeFormat.HOUR_12) {
                                        Picker(
                                            items = periodItems,
                                            selectedItem = state.selectedPeriod,
                                            onSelectedItemChange = { period ->
                                                commitColumnChange { currentTime ->
                                                    items.repairedTimeAfterPeriod(
                                                        currentTime = currentTime,
                                                        period = period
                                                    )
                                                }
                                            },
                                            modifier = pickerColumnModifier(pickerModifier, layout.periodWeight),
                                            enabled = enabled,
                                            style = columnStyle,
                                            isInfinity = false,
                                            semantics = semantics.period,
                                            format = format.period,
                                            content = periodItemContent
                                        )
                                    }
                                }

                                TimePickerColumn.HOUR -> {
                                    Picker(
                                        items = hourItems,
                                        selectedItem = state.selectedHour,
                                        onSelectedItemChange = { hour ->
                                            commitColumnChange { currentTime ->
                                                items.repairedTimeAfterHour(
                                                    currentTime = currentTime,
                                                    timeFormat = state.timeFormat,
                                                    hour = hour
                                                )
                                            }
                                        },
                                        modifier = pickerColumnModifier(pickerModifier, layout.hourWeight),
                                        enabled = enabled,
                                        style = columnStyle,
                                        semantics = semantics.hour,
                                        format = format.hour,
                                        content = intItemContent
                                    )
                                }

                                TimePickerColumn.MINUTE -> {
                                    Picker(
                                        items = minuteItems,
                                        selectedItem = state.selectedMinute,
                                        onSelectedItemChange = { minute ->
                                            commitColumnChange { currentTime ->
                                                items.repairedTimeAfterMinute(
                                                    currentTime = currentTime,
                                                    timeFormat = state.timeFormat,
                                                    minute = minute
                                                )
                                            }
                                        },
                                        modifier = pickerColumnModifier(pickerModifier, layout.minuteWeight),
                                        enabled = enabled,
                                        style = columnStyle,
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
}

internal fun validateTimePickerItems(
    state: TimePickerState,
    items: TimePickerItems
) {
    validateTimePickerItemConfiguration(timeFormat = state.timeFormat, items = items)
    validateTimePickerSelection(state = state, items = items)
}

private fun validateTimePickerItemConfiguration(
    timeFormat: TimeFormat,
    items: TimePickerItems
) {
    val minuteItems = items.minuteItems
    val hourItems = items.hourItemsFor(timeFormat)
    val periodItems = items.periodItems

    val minuteRange = 0..59
    val invalidMinutes = minuteItems.invalidValuesFor(minuteRange)
    require(minuteItems.isNotEmpty()) { "TimePicker minuteItems must not be empty." }
    require(minuteItems.distinct().size == minuteItems.size) {
        "TimePicker minuteItems must not contain duplicate values."
    }
    require(invalidMinutes.isEmpty()) {
        "TimePicker minuteItems must contain only values in range [0, 59]. " +
                "Invalid values: $invalidMinutes"
    }
    val isHour12 = timeFormat == TimeFormat.HOUR_12
    val hourItemsName = if (isHour12) "hour12Items" else "hour24Items"
    val hourRange = if (isHour12) 1..12 else 0..23
    val hourRangeLabel = if (isHour12) "1, 12" else "0, 23"
    val invalidHours = hourItems.invalidValuesFor(hourRange)
    require(hourItems.isNotEmpty()) { "TimePicker $hourItemsName must not be empty." }
    require(hourItems.distinct().size == hourItems.size) {
        "TimePicker $hourItemsName must not contain duplicate values."
    }
    require(invalidHours.isEmpty()) {
        "TimePicker $hourItemsName must contain only values in range [$hourRangeLabel] " +
                "for timeFormat=$timeFormat. Invalid values: $invalidHours"
    }

    if (isHour12) {
        require(periodItems.isNotEmpty()) {
            "TimePicker periodItems must not be empty for timeFormat=${TimeFormat.HOUR_12}."
        }
        require(periodItems.distinct().size == periodItems.size) {
            "TimePicker periodItems must not contain duplicate values."
        }
    }
}

private fun validateTimePickerSelection(state: TimePickerState, items: TimePickerItems) {
    require(state.selectedMinute in items.minuteItems) {
        "TimePicker minuteItems must contain state.selectedMinute=${state.selectedMinute}. " +
                timePickerStateItemsAdvice()
    }
    val hourItems = items.hourItemsFor(state.timeFormat)
    val hourItemsName = if (state.timeFormat == TimeFormat.HOUR_12) "hour12Items" else "hour24Items"
    require(state.selectedHour in hourItems) {
        "TimePicker $hourItemsName must contain state.selectedHour=${state.selectedHour} " +
                "for timeFormat=${state.timeFormat}. " +
                timePickerStateItemsAdvice()
    }

    if (state.timeFormat == TimeFormat.HOUR_12) {
        require(state.selectedPeriod in items.periodItems) {
            "TimePicker periodItems must contain state.selectedPeriod=${state.selectedPeriod}. " +
                    timePickerStateItemsAdvice()
        }
        val availablePeriodItems = items.selectablePeriodItems()
        require(state.selectedPeriod in availablePeriodItems) {
            "TimePicker constraints must allow state.selectedPeriod=${state.selectedPeriod}. " +
                    timePickerStateItemsAdvice()
        }
    }

    val availableHourItems = items.selectableHourItemsFor(
        timeFormat = state.timeFormat,
        period = state.selectedPeriod
    )
    require(state.selectedHour in availableHourItems) {
        "TimePicker constraints must allow state.selectedHour=${state.selectedHour} " +
                "for timeFormat=${state.timeFormat}. " +
                timePickerStateItemsAdvice()
    }
    val availableMinuteItems = items.selectableMinuteItemsFor(
        hourOfDay = state.selectedHourOfDay
    )
    require(state.selectedMinute in availableMinuteItems) {
        "TimePicker minuteItems and constraints must allow state.selectedMinute=${state.selectedMinute} " +
                "for selectedHourOfDay=${state.selectedHourOfDay}. " +
                timePickerStateItemsAdvice()
    }
}

private fun timePickerStateItemsAdvice(): String =
    "Use rememberTimePickerState(items = items, initialTime = ...) for initial values. For later " +
            "programmatic changes, coerce app values with items.coerceTime(...) and call " +
            "state.selectTime(time, items) before composing TimePicker."

private fun List<Int>.invalidValuesFor(range: IntRange): List<Int> =
    filterNot { it in range }.distinct()

@Preview(name = "24-Hour Format", group = "TimePicker - Formats", showBackground = true)
@Composable
private fun TimePickerPreview24Hour() {
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_24)
    )
}

@Preview(name = "12-Hour Format with AM/PM", group = "TimePicker - Formats", showBackground = true)
@Composable
private fun TimePickerPreview12Hour() {
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_12)
    )
}

@Preview(name = "No Divider", group = "TimePicker - Styles", showBackground = true)
@Composable
private fun TimePickerNoDividerPreview() {
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_24),
        style = PickerDefaults.style(isDividerVisible = false)
    )
}

@Preview(name = "Inset Selection Band", group = "TimePicker - Styles", showBackground = true)
@Composable
private fun TimePickerInsetSelectionBandPreview() {
    val style = PickerDefaults.style()
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_12),
        style = style,
        selectionIndicator = PickerDefaults.selectionIndicator(
            style = style,
            horizontalInset = 16.dp
        ),
        spacingBetweenPickers = 8.dp
    )
}

@Preview(name = "Custom Colors", group = "TimePicker - Styles", showBackground = true)
@Composable
private fun TimePickerCustomColorsPreview() {
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_12),
        style = PickerDefaults.style(
            colors = PickerDefaults.colors(
                textColor = Color.Gray,
                selectedTextColor = Color(0xFF6200EE),
                dividerColor = Color(0xFF6200EE)
            )
        )
    )
}

@Preview(name = "Large Text Size", group = "TimePicker - Styles", showBackground = true)
@Composable
private fun TimePickerLargeTextPreview() {
    TimePicker(
        state = rememberTimePickerState(timeFormat = TimeFormat.HOUR_24),
        style = PickerDefaults.style(
            textStyles = PickerDefaults.textStyles(
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp),
                selectedTextStyle = androidx.compose.ui.text.TextStyle(fontSize = 28.sp)
            ),
            visibleItemsCount = 5
        )
    )
}
