package io.github.kezlab.compose.pickers.date

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.DatePickerFormat
import io.github.kezlab.compose.pickers.DatePickerItems
import io.github.kezlab.compose.pickers.DatePickerLayout
import io.github.kezlab.compose.pickers.DateRangePickerSemantics
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.PickerItemScope
import io.github.kezlab.compose.pickers.PickerSelectionIndicator
import io.github.kezlab.compose.pickers.PickerStyle
import kotlinx.datetime.LocalDate

/**
 * A date range picker composed from two ordered [DatePicker] components.
 *
 * @param modifier The modifier to be applied to the component.
 * @param pickerModifier The modifier to be applied to each child picker column.
 * @param state The state object to control the selected date range.
 * @param onSelectedDateRangeChange Called after user interaction changes the selected range.
 * Programmatic [DateRangePickerState.selectDateRange], [DateRangePickerState.selectStartDate], and
 * [DateRangePickerState.selectEndDate] calls update [state] directly and do not invoke this
 * callback. When app code changes the picker from a button, preset, or external value, update any
 * app-owned state in the same handler.
 * @param enabled Whether user scroll, click, and semantics selection actions are enabled.
 * @param items Selectable year/month/day item lists plus optional inclusive date bounds.
 * @param format Visible item text and optional accessibility value descriptions shared by both child pickers.
 * @param style Visual and layout styling for each picker column. Per-column divider settings do not
 * apply here; use [selectionIndicator] for the shared selection band instead.
 * @param selectionIndicator The single selection band drawn across each child [DatePicker]. Defaults
 * to a band derived from [style].
 * @param layout Column layout weights and visual order for each child [DatePicker].
 * @param spacingBetweenPickers Horizontal spacing between columns inside each child [DatePicker].
 * @param spacingBetweenDatePickers Vertical spacing between start and end pickers.
 * @param startLabel Optional visible label displayed above the start picker.
 * @param endLabel Optional visible label displayed above the end picker.
 * @param semantics Accessibility labels for the start and end pickers.
 * @param itemContent Optional custom composable for rendering each formatted item text across
 * both child [DatePicker] components.
 */
@Composable
public fun DateRangePicker(
    modifier: Modifier = Modifier,
    pickerModifier: Modifier = Modifier,
    state: DateRangePickerState = rememberDateRangePickerState(),
    onSelectedDateRangeChange: (DateRange) -> Unit = {},
    enabled: Boolean = true,
    items: DatePickerItems = PickerDefaults.datePickerItems(),
    format: DatePickerFormat = PickerDefaults.datePickerFormat(),
    style: PickerStyle = PickerDefaults.style(),
    selectionIndicator: PickerSelectionIndicator = PickerDefaults.selectionIndicator(style),
    layout: DatePickerLayout = PickerDefaults.datePickerLayout(),
    spacingBetweenPickers: Dp = PickerDefaults.SpacingBetweenPickers,
    spacingBetweenDatePickers: Dp = 16.dp,
    startLabel: (@Composable () -> Unit)? = { DateRangePickerLabel("Start date") },
    endLabel: (@Composable () -> Unit)? = { DateRangePickerLabel("End date") },
    semantics: DateRangePickerSemantics = PickerDefaults.dateRangePickerSemantics(),
    itemContent: (@Composable (PickerItemScope<String>) -> Unit)? = null
) {
    var lastObservedRange by remember(state) { mutableStateOf(state.selectedDateRange) }

    SideEffect {
        lastObservedRange = state.selectedDateRange
    }

    fun updateSelectedDateRange(update: () -> Unit) {
        update()
        val nextRange = state.selectedDateRange
        if (nextRange != lastObservedRange) {
            lastObservedRange = nextRange
            onSelectedDateRangeChange(nextRange)
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacingBetweenDatePickers)
    ) {
        key("start-date-picker") {
            DateRangePickerSection(label = startLabel) {
                DatePicker(
                    pickerModifier = pickerModifier,
                    state = state.startDatePickerState,
                    onSelectedDateChange = { date: LocalDate ->
                        updateSelectedDateRange {
                            state.selectStartDate(date, items)
                        }
                    },
                    enabled = enabled,
                    items = items,
                    format = format,
                    style = style,
                    selectionIndicator = selectionIndicator,
                    layout = layout,
                    spacingBetweenPickers = spacingBetweenPickers,
                    semantics = semantics.start,
                    itemContent = itemContent
                )
            }
        }

        key("end-date-picker") {
            DateRangePickerSection(label = endLabel) {
                DatePicker(
                    pickerModifier = pickerModifier,
                    state = state.endDatePickerState,
                    onSelectedDateChange = { date: LocalDate ->
                        updateSelectedDateRange {
                            state.selectEndDate(date, items)
                        }
                    },
                    enabled = enabled,
                    items = items,
                    format = format,
                    style = style,
                    selectionIndicator = selectionIndicator,
                    layout = layout,
                    spacingBetweenPickers = spacingBetweenPickers,
                    semantics = semantics.end,
                    itemContent = itemContent
                )
            }
        }
    }
}

@Composable
private fun DateRangePickerSection(
    label: (@Composable () -> Unit)?,
    content: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        label?.invoke()
        content()
    }
}

@Composable
private fun DateRangePickerLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
