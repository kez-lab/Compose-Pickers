# Integration recipes

[한국어](recipes-ko.md) | [Comparison with other wheel pickers](comparison.md) | [README](../../README.md)

Copy-pasteable patterns for the two integration questions that come up most often:

1. [Showing a picker in a bottom sheet or dialog with Confirm / Cancel](#1-bottom-sheet-and-dialog-confirm--cancel)
2. [Formatting values and ordering columns for a locale](#2-locale-formatting-column-order-and-accessibility-labels)

> **Version:** these snippets target `io.github.kez-lab:compose-pickers:0.8.0`
> (`io.github.kezlab.compose.pickers.*`). If you are upgrading from `0.7.0`, see the
> [0.7 → 0.8 migration guide](../migration/0.7-to-0.8.md) for the package moves.

The snippets use `androidx.compose.material3` for the sheet and dialog because it is already a
transitive dependency of the library. Nothing in the picker API depends on it, so the same state
handling works with any other container.

## 1. Bottom sheet and dialog: Confirm / Cancel

### The rule: committed state vs draft state

A picker mutates its own state object while the user scrolls. If you hand a container the
*committed* value's state object directly, every wheel movement changes app data even when the user
then taps Cancel or swipes the sheet away. Keep two values instead:

| Value | Owner | Changes when |
| :--- | :--- | :--- |
| **Committed value** | Your app (`rememberSaveable`, `ViewModel`, ...) | Only when the user confirms. |
| **Draft state** | `remember*State(...)` created *inside* the sheet or dialog content | On every wheel settle while the container is open. |

How the lifecycle works out:

- The draft state is created with `initialDate = committedDate` (or `initialTime`) in the branch that
  only composes while the container is visible. Closing the container removes it from the
  composition, so the draft is discarded. Opening it again starts from the committed value, which
  is what makes **Cancel and dismiss revert automatically**: there is nothing to undo.
- **Confirm** is the only place that reads `draftState.selectedDate` / `selectedTime` and writes it
  to app state.
- `remember*State` is saveable, so a rotation while the sheet is open keeps the draft. Keep the
  visibility flag in `rememberSaveable` too so the sheet and its draft come back together.
- `initialDate` / `initialTime` are first-composition defaults. Do not try to reset the draft by
  changing them; recreate it by leaving and re-entering the composition, as below.
- You do not need `onSelectedDateChange` / `onSelectedTimeChange` for this flow. Those callbacks
  exist to mirror live changes into app state, which is exactly what a draft must not do.

### Recipe A: `DatePicker` in a `ModalBottomSheet`

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

// LocalDate is not Bundle-friendly on its own; an ISO string round-trips it.
private val LocalDateSaver = Saver<LocalDate, String>(
    save = { it.toString() },
    restore = { LocalDate.parse(it) }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateSheetRecipe() {
    // Committed value: app-owned, changes only on Confirm.
    var committedDate by rememberSaveable(stateSaver = LocalDateSaver) {
        mutableStateOf(LocalDate(2026, 12, 5))
    }
    var isSheetVisible by rememberSaveable { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Date: $committedDate")
        Button(onClick = { isSheetVisible = true }) { Text("Select date") }
    }

    if (isSheetVisible) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val scope = rememberCoroutineScope()

        // Draft state: exists only while the sheet is composed, starts from the committed value.
        val draftState = rememberDatePickerState(initialDate = committedDate)

        // Animate the sheet away first, then drop it from the composition (which drops the draft).
        fun closeSheet() {
            scope.launch { sheetState.hide() }.invokeOnCompletion {
                if (!sheetState.isVisible) isSheetVisible = false
            }
        }

        ModalBottomSheet(
            // Swipe down, scrim tap, or back: discard the draft. Nothing is committed.
            onDismissRequest = { isSheetVisible = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DatePicker(state = draftState)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { closeSheet() }, // Cancel: leave committedDate untouched.
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancel") }

                    Button(
                        onClick = {
                            committedDate = draftState.selectedDate // Confirm: the only write.
                            closeSheet()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Confirm") }
                }
            }
        }
    }
}
```

`DatePicker` repairs impossible combinations itself (for example Jan 31 → Feb 28 when the month
column moves to February), so `draftState.selectedDate` is always a valid date at the moment
Confirm is tapped. A wheel that is still moving when the user taps Confirm commits the last
*settled* value, not an in-flight one.

#### Variant: bounded dates

When the date must stay inside `minDate`..`maxDate`, build the `items` once and pass the **same**
object to both the state and the picker. Creating the state with `items` coerces the committed value
into range before the first composition, so a stale restored value cannot make the picker throw.

```kotlin
val items = remember {
    PickerDefaults.datePickerItems(
        minDate = LocalDate(2026, 1, 1),
        maxDate = LocalDate(2027, 12, 31)
    )
}
val draftState = rememberDatePickerState(items = items, initialDate = committedDate)

DatePicker(state = draftState, items = items)
```

`PickerDefaults` is `io.github.kezlab.compose.pickers.PickerDefaults`. If `committedDate` can change
while the sheet is open (it normally cannot), call `draftState.selectDate(newDate, items)` instead
of recreating the state.

### Recipe B: `TimePicker` in an `AlertDialog`

The same two-value pattern works for a dialog. The draft state is created inside the
`if (isDialogVisible)` branch, so it is created and discarded together with the dialog.

```kotlin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalTime

private val LocalTimeSaver = Saver<LocalTime, String>(
    save = { it.toString() },
    restore = { LocalTime.parse(it) }
)

@Composable
fun TimeDialogRecipe() {
    var committedTime by rememberSaveable(stateSaver = LocalTimeSaver) {
        mutableStateOf(LocalTime(9, 30))
    }
    var isDialogVisible by rememberSaveable { mutableStateOf(false) }

    Button(onClick = { isDialogVisible = true }) {
        Text("Alarm: $committedTime")
    }

    if (isDialogVisible) {
        // The draft is created here and disappears with the dialog.
        val draftState = rememberTimePickerState(
            initialTime = committedTime,
            timeFormat = TimeFormat.HOUR_12
        )

        AlertDialog(
            // Outside tap and back press: discard the draft.
            onDismissRequest = { isDialogVisible = false },
            title = { Text("Set time") },
            text = { TimePicker(state = draftState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        committedTime = draftState.selectedTime // Confirm: the only write.
                        isDialogVisible = false
                    }
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { isDialogVisible = false }) { Text("Cancel") }
            }
        )
    }
}
```

`TimePickerState.selectedTime` is always a 24-hour `LocalTime`, whatever `timeFormat` the picker
displays, so the committed value does not depend on the 12/24-hour setting.

For bounded times, create the state and picker from one `PickerDefaults.timePickerItems(minTime = ...,
maxTime = ...)` object exactly as in the date variant: `rememberTimePickerState(items = items,
initialTime = committedTime, timeFormat = ...)` plus `TimePicker(state = draftState, items = items)`.

### Checklist

- [ ] The committed value is the only thing that survives closing the container.
- [ ] The draft state is created inside the `if (isVisible)` branch, from the committed value.
- [ ] Confirm is the only handler that writes `draftState.selected*` into app state.
- [ ] Cancel and `onDismissRequest` do not read the draft.
- [ ] Bounded pickers pass the same `items` to `remember*State` and the picker composable.

## 2. Locale formatting, column order, and accessibility labels

Three independent option objects control how a picker looks and sounds in a given locale:

| Concern | Option object | Factory | What it controls |
| :--- | :--- | :--- | :--- |
| Visible text | `DatePickerFormat` / `TimePickerFormat` | `PickerDefaults.datePickerFormat(...)` / `timePickerFormat(...)` | Text of each wheel item, and optionally a different screen-reader value. |
| Column order and width | `DatePickerLayout` / `TimePickerLayout` | `PickerDefaults.datePickerLayout(...)` / `timePickerLayout(...)` | Left-to-right order and relative width of the columns. |
| Column labels and actions | `DatePickerSemantics` / `TimePickerSemantics` | `PickerDefaults.datePickerSemantics(...)` / `timePickerSemantics(...)` | "Year" / "Hour" labels and the previous / next accessibility action labels. |

Things worth knowing before the recipes:

- The picker does not read the device locale. Format, layout, and semantics are plain parameters, so
  you stay in control and the same code behaves identically on Android, iOS, Desktop, and Web.
- Default labels (`"Year"`, `"Month"`, `"Day"`, `"Hour"`, `"Minute"`, `"AM/PM"`, `"Select previous
  item"`, `"Select next item"`) and the default period text (`AM` / `PM`, the enum name) are English.
- `itemContentDescription` defaults to `itemText`. Only set it when the spoken value should differ
  from the visible one (a suffix, an abbreviation, a trailing comma).
- Column order is purely visual. The logical value, the repair rules, and the single
  `onSelected*Change` callback behave the same in every order.
- In 24-hour mode the `PERIOD` column is not shown, but `columnOrder` must still list every
  column exactly once.

### Recipe C: Korean (`2026년 12월 5일`, `오전` / `오후`)

Year → month → day, suffix characters on every item, `오전` / `오후` before the hour.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.kezlab.compose.pickers.DatePickerColumn
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.TimePickerColumn
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.DatePickerState
import io.github.kezlab.compose.pickers.time.TimePeriod
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.TimePickerState

@Composable
fun KoreanDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    DatePicker(
        modifier = modifier,
        state = state,
        // Visible "2026년 | 12월 | 5일". The suffixed text is also what a screen reader speaks,
        // because itemContentDescription defaults to itemText.
        format = PickerDefaults.datePickerFormat(
            yearItemText = { "${it}년" },
            monthItemText = { "${it}월" },
            dayItemText = { "${it}일" }
        ),
        layout = PickerDefaults.datePickerLayout(
            columnOrder = listOf(
                DatePickerColumn.YEAR,
                DatePickerColumn.MONTH,
                DatePickerColumn.DAY
            )
        ),
        semantics = PickerDefaults.datePickerSemantics(
            yearPickerLabel = "연도",
            monthPickerLabel = "월",
            dayPickerLabel = "일",
            previousItemActionLabel = "이전 값 선택",
            nextItemActionLabel = "다음 값 선택"
        )
    )
}

@Composable
fun KoreanTimePicker(state: TimePickerState, modifier: Modifier = Modifier) {
    TimePicker(
        modifier = modifier,
        state = state,
        // Visible "오후 | 3시 | 30분".
        format = PickerDefaults.timePickerFormat(
            hourItemText = { "${it}시" },
            minuteItemText = { "${it.toString().padStart(2, '0')}분" },
            periodItemText = { period ->
                when (period) {
                    TimePeriod.AM -> "오전"
                    TimePeriod.PM -> "오후"
                }
            }
        ),
        layout = PickerDefaults.timePickerLayout(
            columnOrder = listOf(
                TimePickerColumn.PERIOD,
                TimePickerColumn.HOUR,
                TimePickerColumn.MINUTE
            )
        ),
        semantics = PickerDefaults.timePickerSemantics(
            hourPickerLabel = "시",
            minutePickerLabel = "분",
            periodPickerLabel = "오전 오후",
            previousItemActionLabel = "이전 값 선택",
            nextItemActionLabel = "다음 값 선택"
        )
    )
}
```

The `YEAR → MONTH → DAY` and `PERIOD → HOUR → MINUTE` orders above are also the library defaults;
spelling them out keeps the locale recipe self-contained and makes the intent visible in review.

### Recipe D: English (`Dec 5, 2026`, `AM` / `PM`)

Month → day → year, abbreviated month names that screen readers speak in full, and the AM/PM
column after the minutes.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.kezlab.compose.pickers.DatePickerColumn
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.TimePickerColumn
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.DatePickerState
import io.github.kezlab.compose.pickers.time.TimePeriod
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.TimePickerState

private val MonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

@Composable
fun EnglishDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    DatePicker(
        modifier = modifier,
        state = state,
        // Visible "Dec | 5, | 2026". The trailing comma is cosmetic, so the day column
        // gets its own spoken value without it, and months are spoken in full.
        format = PickerDefaults.datePickerFormat(
            monthItemText = { MonthNames[it - 1].take(3) },
            monthItemContentDescription = { MonthNames[it - 1] },
            dayItemText = { "$it," },
            dayItemContentDescription = { it.toString() }
        ),
        layout = PickerDefaults.datePickerLayout(
            yearWeight = 1f,
            monthWeight = 1f,
            dayWeight = 0.7f,
            columnOrder = listOf(
                DatePickerColumn.MONTH,
                DatePickerColumn.DAY,
                DatePickerColumn.YEAR
            )
        ),
        semantics = PickerDefaults.datePickerSemantics(
            yearPickerLabel = "Year",
            monthPickerLabel = "Month",
            dayPickerLabel = "Day",
            previousItemActionLabel = "Select previous value",
            nextItemActionLabel = "Select next value"
        )
    )
}

@Composable
fun EnglishTimePicker(state: TimePickerState, modifier: Modifier = Modifier) {
    TimePicker(
        modifier = modifier,
        state = state,
        // Visible "3 | 30 | PM". The default period text is the enum name; mapping it
        // explicitly keeps the visible text independent of the enum's identifier.
        format = PickerDefaults.timePickerFormat(
            hourItemText = { it.toString() },
            minuteItemText = { it.toString().padStart(2, '0') },
            periodItemText = { period ->
                when (period) {
                    TimePeriod.AM -> "AM"
                    TimePeriod.PM -> "PM"
                }
            }
        ),
        layout = PickerDefaults.timePickerLayout(
            columnOrder = listOf(
                TimePickerColumn.HOUR,
                TimePickerColumn.MINUTE,
                TimePickerColumn.PERIOD
            )
        ),
        semantics = PickerDefaults.timePickerSemantics(
            hourPickerLabel = "Hour",
            minutePickerLabel = "Minute",
            periodPickerLabel = "AM or PM",
            previousItemActionLabel = "Select previous value",
            nextItemActionLabel = "Select next value"
        )
    )
}
```

### Choosing the recipe at runtime

Because format, layout, and semantics are ordinary values, you can pick them from any locale source
your app already has. The recipes above take the state as a parameter, so the state is created once
by whoever owns the value and the locale only changes how it is rendered. Switching the locale
re-labels the wheels without resetting the selection.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import io.github.kezlab.compose.pickers.date.DatePickerState

@Composable
fun LocalizedDatePicker(state: DatePickerState, modifier: Modifier = Modifier) {
    when (Locale.current.language) {
        "ko" -> KoreanDatePicker(state, modifier)
        else -> EnglishDatePicker(state, modifier)
    }
}
```

### Putting the recipes together

Inside a container recipe, replace `DatePicker(state = draftState)` with
`LocalizedDatePicker(state = draftState)` (or `TimePicker(state = draftState)` with
`KoreanTimePicker(state = draftState)`). The draft/committed contract does not change.

## Related

- [README: Usage](../../README.md#usage) and [API Reference](../../README.md#api-reference)
- [How Compose-Pickers compares with other Compose wheel pickers](comparison.md)
- [Date and time picker contract](../product/date-time-picker-contract.md)
