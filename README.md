# Compose Pickers

[![Maven Central](https://img.shields.io/maven-central/v/io.github.kez-lab/compose-pickers?label=maven%20central)](https://central.sonatype.com/artifact/io.github.kez-lab/compose-pickers)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](./LICENSE)
[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS%20%7C%20Desktop%20%7C%20Web-4F46E5)](#)
[![Live demo](https://img.shields.io/badge/live%20demo-try%20it%20in%20your%20browser-4F46E5)](https://kez-lab.org/Compose-Pickers/)
[![Read in Korean](https://img.shields.io/badge/README-Korean-green)](./README_KO.md)

**Constraint-aware wheel selection for Compose Multiplatform.**

One generic `WheelPicker<T>` for any list of values, plus date, time, and duration presets built on
top of it. When several wheels depend on each other, the library keeps them in a single valid
logical state instead of leaving your app to repair impossible combinations.

**[▶ Try the live demo](https://kez-lab.org/Compose-Pickers/)** — the sample app running in your browser via Kotlin/Wasm.

<p align="center">
  <img src="docs/images/demo-overview.gif" alt="Compose Pickers constraint-aware wheel selection demo showing DatePicker leap-day repair and bounded DurationPicker repair" width="748" />
</p>

<p align="center">
  <img src="docs/images/sample/sample-home.png" alt="Sample app home screen" width="23%" />
  <img src="docs/images/sample/sample-wheel-picker.png" alt="Generic WheelPicker sample screen" width="23%" />
  <img src="docs/images/sample/sample-date-picker.png" alt="DatePicker sample screen" width="23%" />
  <img src="docs/images/sample/sample-time-picker.png" alt="TimePicker sample screen" width="23%" />
</p>

## Quick start

Pick any list of values with the generic wheel:

```kotlin
var size by remember { mutableStateOf("Medium") }

WheelPicker(
    items = listOf("Small", "Medium", "Large"),
    selectedItem = size,
    onSelectedItemChange = { size = it }
)
```

Or use a temporal preset, which owns its own state:

```kotlin
val state = rememberTimePickerState()

TimePicker(
    state = state,
    onSelectedTimeChange = { time -> /* mirror into app state */ }
)
```

Everything else on this page — bounds, custom item lists, styling, column order, accessibility
labels, programmatic selection — is optional configuration on top of these two shapes.

## What you get

| Component | Use it for |
| :--- | :--- |
| `WheelPicker<T>` | Any single column of values, with live changes and a separate settled callback. |
| `TimePicker` | 12-hour (AM/PM) or 24-hour time, with optional inclusive `minTime`/`maxTime`. |
| `DatePicker` | Year, month, and day with automatic day repair and optional `minDate`/`maxDate`. |
| `DateRangePicker` | Ordered start/end dates for booking, filtering, and reporting flows. |
| `YearMonthPicker` | Year and month only, as a first-class `YearMonth` value. |
| `DurationPicker` | One bounded elapsed duration across dependent hour/minute columns. |
| `DateTimePicker` | Combined year, month, day, hour, and minute selection as one `LocalDateTime`, with optional inclusive `minDateTime`/`maxDateTime`. |

Every component is a controlled Compose API: state is saveable, user-driven changes arrive through a
single `onSelected*Change` callback after dependent columns settle, and programmatic `state.select*`
calls never fire that callback. Accessibility semantics (column labels, current value, previous/next
actions, disabled state) are built in and localizable.

Shared across all of them:

- **Multiplatform**: Android, iOS, Desktop (JVM), and Web (Wasm) from one codebase. Published iOS
  targets are `iosArm64` (device) and `iosSimulatorArm64` (Apple Silicon simulator); `iosX64`
  (Intel Mac simulator) is no longer published as of `0.8.0`, following Compose Multiplatform 1.11.
- **Customizable**: `PickerStyle`, format, layout, and semantics option objects instead of an
  ever-growing parameter list.
- **Constraint repair**: public `contains` / `coerce*` helpers so restored values and presets can be
  normalized with the same rules the picker enforces.

## Sample app

The repository includes a Compose Multiplatform sample app covering the generic wheel, the temporal
presets, dependent quantity/unit and date-time contracts, bottom sheet integration, and styling.

```bash
./gradlew :sample:desktopRun
```

The same app is deployed to [GitHub Pages](https://kez-lab.org/Compose-Pickers/) on every push to `main`, so you can try the
pickers without building anything. The generated
[API reference](https://kez-lab.org/Compose-Pickers/api/) is published from the same build.

<p align="center">
  <img src="docs/images/sample/sample-duration-picker.png" alt="DurationPicker sample screen" width="23%" />
  <img src="docs/images/sample/sample-date-range-picker.png" alt="DateRangePicker sample screen" width="23%" />
  <img src="docs/images/sample/sample-year-month-picker.png" alt="YearMonthPicker sample screen" width="23%" />
  <img src="docs/images/sample/sample-bottom-sheet.png" alt="Bottom sheet picker sample screen" width="23%" />
</p>

Two of those flows — **Quantity + Unit** and **Exact Date-Time Slots** — are repository contract
evidence only. They demonstrate dependent-column repair outside the date/time domain and are not
part of the published artifact API.

## Installation

Add the dependency to your version catalog or build file.

### Version Catalog (libs.versions.toml)

```toml
[versions]
composePickers = "0.9.0"

[libraries]
compose-pickers = { module = "io.github.kez-lab:compose-pickers", version.ref = "composePickers" }
```

### Gradle (build.gradle.kts)

```kotlin
dependencies {
    implementation("io.github.kez-lab:compose-pickers:0.9.0")
}
```

> **Upgrading from `0.8.0`:** `0.9.0` replaces the library's own `date.YearMonth` with
> `kotlinx.datetime.YearMonth` and converts public `data class` configuration types into regular
> `@Immutable` classes (removing `componentN()` destructuring). See
> [docs/migration/0.8-to-0.9.md](docs/migration/0.8-to-0.9.md) for the migration checklist, or use
> the `0.8.0` tag for documentation matching that release.
>
> **Upgrading from `0.7.0`:** `0.8.0` is a breaking release with no compatibility layer: every
> Kotlin import moves from `com.kez.picker` to `io.github.kezlab.compose.pickers`, the generic
> `Picker` composable is replaced by `WheelPicker`, and the `util` package has been removed. If you
> are still on `0.7.0`, see the `0.7.0` tag for documentation matching that release.

[Migrating from 0.8.0](docs/migration/0.8-to-0.9.md) covers the `YearMonth` change.
[Migrating from 0.7.0](docs/migration/0.7-to-0.8.md) lists every rename and the mechanical steps to
apply them. For release notes and upgrade-impact details, see [CHANGELOG.md](CHANGELOG.md). What the
library promises about API stability is in
[docs/product/api-stability-policy.md](docs/product/api-stability-policy.md).

### Dependencies

The artifact exposes Compose runtime, foundation, and UI plus `kotlinx-datetime` and
`kotlinx-collections-immutable` as `api` dependencies, because they appear in the public API
(`LocalDate`, `LocalTime`, `YearMonth`, `Duration`, `ImmutableList`). Both are `0.x` upstream
libraries; the version policy for them is in
[docs/product/api-stability-policy.md](docs/product/api-stability-policy.md#0x-upstream-public-dependencies).

It also pulls in **`compose-material3`** transitively. No material3 type appears in the public API,
but `PickerDefaults.colors(...)` and `PickerDefaults.textStyles(...)` read `LocalContentColor` and
`LocalTextStyle` from it, which is how default picker colors and text styles follow the host
`MaterialTheme` including dark theme. Apps that do not use material3 still work: pass an explicit
`PickerStyle` and the defaults are never read.

The Android Studio preview renderer (`ui-tooling`) is **not** published with the release artifact.

## Usage

### State and Callback Pattern

For `TimePicker`, `DurationPicker`, `DatePicker`, `DateTimePicker`, `DateRangePicker`, and `YearMonthPicker`, create the picker state
once with `remember*State(...)` and pass that same state object to the composable. Inside the picker
UI, that state object is the source of truth for the currently selected value.

- Read the current value from `state.selectedTime`, `state.selectedDuration`, `state.selectedDate`,
  `state.selectedDateRange`, or `state.selectedYearMonth`.
- Use `onSelected*Change` when you need to mirror user-driven picker changes into app state,
  a `ViewModel`, or form data.
- `TimePicker`, `DurationPicker`, `DatePicker`, and `DateTimePicker` dispatch that callback once after the changed column settles and all
  dependent values are repaired. The callback receives the final selectable logical value, which is
  already committed to the picker state; visual `columnOrder` does not change that transition.
- A changed column value is preserved only while it still belongs to the active constrained source.
  A late value that is no longer selectable in that source is ignored. If an upstream settle replaces
  a dependent source while that child wheel is moving, the invalidated child interaction is cancelled
  without a callback.
- `onSelected*Change` is not called when your app calls `state.select*` programmatically. If a
  button, preset, or external value changes the picker, call `state.select*(...)` and update your
  app-owned value in the same handler.
- Do not recreate `remember*State` just to reset the picker. Keep the state instance and call its
  public `select*` method.

### TimePicker

Use `TimePicker` for time selection. It supports both 12-hour and 24-hour formats.

#### 1. 24-Hour Format

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.currentDateTime

@Composable
fun TimePicker24hExample() {
    val initialTime = remember { currentDateTime().time }
    val state = rememberTimePickerState(
        initialTime = initialTime,
        timeFormat = TimeFormat.HOUR_24
    )

    TimePicker(
        state = state,
        onSelectedTimeChange = { selectedTime ->
            // Update app state, ViewModel, or form data here.
        }
    )

    // Use state.selectedTime when passing the result to app logic.
}
```

#### 2. 12-Hour Format (AM/PM)

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.currentDateTime

@Composable
fun TimePicker12hExample() {
    // Handling of 12-hour format conversion is now done internally by the state
    val initialTime = remember { currentDateTime().time }
    val state = rememberTimePickerState(
        initialTime = initialTime,
        timeFormat = TimeFormat.HOUR_12
    )

    TimePicker(
        state = state
    )

    // state.selectedTime is always a kotlinx.datetime.LocalTime.
}
```

#### 3. Constrained Hours

Use `PickerDefaults.timePickerItems(minTime = ..., maxTime = ...)` when a form should only allow an
inclusive time range. Create state with the same `items` object so restored or preset values are
coerced before the picker renders.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalTime

@Composable
fun BusinessHoursTimePickerExample() {
    val items = remember {
        PickerDefaults.timePickerItems(
            minuteItems = listOf(0, 15, 30, 45),
            minTime = LocalTime(8, 0),
            maxTime = LocalTime(18, 0)
        )
    }
    val state = rememberTimePickerState(
        items = items,
        initialHour = 7,
        initialMinute = 30
    )

    TimePicker(
        state = state,
        items = items
    )
}
```

### DurationPicker

Use `DurationPicker` when hour and minute columns must commit one bounded elapsed duration. This
example permits `0..90` minutes in five-minute steps. Create state with the same `items` object so
initial and restored values use the same scalar coercion rules. For an app-driven preset, call
`state.selectDuration(value, items)` to apply those rules before rendering.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.duration.DurationPicker
import io.github.kezlab.compose.pickers.duration.rememberDurationPickerState
import kotlin.time.Duration.Companion.minutes

@Composable
fun WorkoutDurationExample() {
    val items = remember {
        PickerDefaults.durationPickerItems(
            hourItems = listOf(0, 1),
            minuteItems = (0..55 step 5).toList(),
            minDuration = 0.minutes,
            maxDuration = 90.minutes
        )
    }
    val state = rememberDurationPickerState(
        items = items,
        initialDuration = 45.minutes
    )

    DurationPicker(
        state = state,
        items = items,
        onSelectedDurationChange = { duration ->
            // The repaired value is already committed to state.selectedDuration.
        }
    )
}
```

`DurationPicker` uses finite, non-negative, whole-minute `kotlin.time.Duration` values. Its hour
column represents elapsed whole hours rather than time-of-day. A changed hour preserves the current
minute when possible, then repairs it to the closest selectable minute inside the inclusive scalar
bounds. Numeric ties prefer the smaller duration. Negative, infinite, or sub-minute state and bound
values throw `IllegalArgumentException` instead of being silently truncated.

### Quantity + Unit dependent sample

The sample app includes a sample-local `QuantityUnitPicker` vertical slice for coarse allowed-weight
buckets. It is not yet a supported library API. The slice intentionally validates the
core source-repair and state-first callback path before the repository proposes a generic
multi-column wheel engine API or a domain-specific quantity preset.

- grams use `100..5000` in 100 g steps;
- kilograms use `1..5` in 1 kg steps;
- changing the unit replaces the quantity source, value formatting, and accessibility description;
- `2500 g` repairs to `2 kg` because equal-distance ties choose the smaller normalized mass;
- user-settled changes commit state before one callback, while programmatic presets dispatch none.

The deliberately coarse integer grids make repair behavior easy to inspect; this is a constrained
selection example, not a precision unit converter. See the reference implementation's
[state and constraint contract](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/quantity/QuantityUnitPickerContract.kt),
[picker composable](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/quantity/QuantityUnitPicker.kt),
and [sample screen](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/QuantityUnitPickerSampleScreen.kt).
The first two files contain the core reference; the screen uses repository-specific presentation
components and is not a standalone copy target.
This sample is evidence for the future engine API, not a promise that mass conversion belongs in the
core picker library.

### DateTimePicker

Use `DateTimePicker` when year, month, day, hour, and minute must commit one logical
`LocalDateTime` across dependent columns with optional inclusive `minDateTime`/`maxDateTime` bounds.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.datetime.DateTimePicker
import io.github.kezlab.compose.pickers.datetime.rememberDateTimePickerState
import kotlinx.datetime.LocalDateTime

@Composable
fun BoundedDateTimePickerExample() {
    val items = remember {
        PickerDefaults.dateTimePickerItems(
            yearItems = listOf(2026),
            minuteItems = listOf(0, 30),
            minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
            maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
        )
    }
    val state = rememberDateTimePickerState(
        items = items,
        initialDateTime = LocalDateTime(2026, 2, 28, 23, 30)
    )

    DateTimePicker(
        state = state,
        items = items,
        onSelectedDateTimeChange = { selectedDateTime ->
            println("Selected date-time: $selectedDateTime")
        }
    )
}
```

`DateTimePicker` repairs dependent columns in dependency order (`YEAR -> MONTH -> DAY -> HOUR -> MINUTE`)
before committing one selectable `LocalDateTime` to `state`. Programmatic `state.selectDateTime(...)`
calls update `state` without invoking `onSelectedDateTimeChange` and cancel any in-flight child
wheel animation. See the [sample screen](sample/src/commonMain/kotlin/io/github/kezlab/compose/pickers/sample/ui/screen/DateTimePickerSampleScreen.kt)
for a complete cross-midnight example.

### DateTimePicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The saveable state object holding one whole-minute `LocalDateTime`. | `rememberDateTimePickerState()` |
| `onSelectedDateTimeChange` | Called once with the committed selectable `LocalDateTime` after a changed column settles and dependent columns are repaired. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Selectable year/month/day/hour/minute lists plus optional inclusive `minDateTime`/`maxDateTime` bounds. | `PickerDefaults.dateTimePickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for all five columns. | `PickerDefaults.dateTimePickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for all five columns. Use `null` weights for explicit-width columns. | `PickerDefaults.dateTimePickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for all five columns. | `PickerDefaults.dateTimePickerSemantics()` |

**DateTimePickerState Properties:**

- `selectedDateTime`: The selected whole-minute `LocalDateTime`.
- `selectedDate`: The selected `LocalDate`.
- `selectedTime`: The selected whole-minute `LocalTime`.
- `selectedYear`, `selectedMonth`, `selectedDay`, `selectedHour`, `selectedMinute`: Individual selected field values.
- `maxDay`: Maximum valid day-of-month for the currently selected year and month.

Use `rememberDateTimePickerState(items = items, initialDateTime = value)` when the initial or
restored value must be coerced before first composition. Call `state.selectDateTime(value)` for an
already selectable value, or `state.selectDateTime(value, items)` to coerce through custom item
lists and `minDateTime`/`maxDateTime` bounds. Invalid, duplicate, empty, out-of-range, or
unsatisfiable item sources throw `IllegalArgumentException`.

### DatePicker

Use `DatePicker` for selecting a complete date (year, month, and day). The component automatically
adjusts the day when the selected month changes (e.g., Feb 30 → Feb 28).

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.LocalDate
import kotlinx.datetime.number

@Composable
fun DatePickerExample() {
    val initialDate = remember { currentDate() }
    val minDate = remember(initialDate.year) {
        LocalDate(initialDate.year, 1, 1)
    }
    val maxDate = remember(initialDate.year) {
        LocalDate(initialDate.year + 1, 12, 31)
    }
    val selectableYears = remember(minDate.year, maxDate.year) {
        (minDate.year..maxDate.year).toList()
    }
    val selectableDays = remember(initialDate.day) {
        listOf(1, 15, initialDate.day).distinct().sorted()
    }
    val items = remember(selectableYears, selectableDays, minDate, maxDate) {
        PickerDefaults.datePickerItems(
            yearItems = selectableYears,
            dayItems = selectableDays,
            minDate = minDate,
            maxDate = maxDate
        )
    }
    val state = rememberDatePickerState(
        items = items,
        initialYear = initialDate.year,
        initialMonth = initialDate.month.number,
        initialDay = initialDate.day
    )

    DatePicker(
        state = state,
        onSelectedDateChange = { selectedDate ->
            // Update app state, ViewModel, or form data here.
        },
        items = items
    )

    // Use state.selectedDate when passing the result to app logic.
}
```

When you restrict selectable item lists or date bounds with `PickerDefaults.*Items(...)`, keep the
remembered initial or restored state value inside those rules, or create state with
`rememberDatePickerState(items = items, initialDate = value)` or
`rememberDatePickerState(items = items, initialYear = year, initialMonth = month, initialDay = day)`
to coerce it before first composition. If an external date changes after composition, call
`state.selectDate(newDate, items)` or `state.selectDate(year, month, day, items)` instead of relying
on new initial arguments.

### DateRangePicker

Use `DateRangePicker` when users need to select an ordered start and end date.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.DateRange
import io.github.kezlab.compose.pickers.date.DateRangePicker
import io.github.kezlab.compose.pickers.date.rememberDateRangePickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.LocalDate

@Composable
fun DateRangePickerExample() {
    val today = remember { currentDate() }
    val todayRange = remember(today) {
        DateRange(startDate = today, endDate = today)
    }
    val items = remember(today.year) {
        PickerDefaults.datePickerItems(
            yearItems = listOf(today.year),
            minDate = LocalDate(today.year, 1, 1),
            maxDate = LocalDate(today.year, 12, 31)
        )
    }
    val state = rememberDateRangePickerState(
        items = items,
        initialDateRange = todayRange
    )

    DateRangePicker(
        state = state,
        items = items,
        onSelectedDateRangeChange = { selectedRange: DateRange ->
            // Update app state, ViewModel, or form data here.
        }
    )
}
```

### YearMonthPicker

Use `YearMonthPicker` for selecting a specific month in a year.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.date.YearMonthPicker
import io.github.kezlab.compose.pickers.date.rememberYearMonthPickerState
import io.github.kezlab.compose.pickers.currentDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

@Composable
fun YearMonthPickerExample() {
    val initialYearMonth = remember { currentDate().yearMonth }
    val minYearMonth = initialYearMonth
    val maxYearMonth = remember {
        YearMonth(year = initialYearMonth.year + 1, month = initialYearMonth.month)
    }
    val items = remember {
        PickerDefaults.yearMonthPickerItems(
            minYearMonth = minYearMonth,
            maxYearMonth = maxYearMonth
        )
    }
    val state = rememberYearMonthPickerState(
        items = items,
        initialYearMonth = initialYearMonth
    )

    YearMonthPicker(
        state = state,
        items = items,
        onSelectedYearMonthChange = { selectedYearMonth: YearMonth ->
            // Update app state, ViewModel, or form data here.
        }
    )

    // state.selectedYearMonth is a kotlinx.datetime.YearMonth.
    // state.selectedMonthDate is still available for LocalDate interoperability.
}
```

### BottomSheet Integration

The pickers work seamlessly within a `ModalBottomSheet` or other dialog components. Keep the
committed value separate from the temporary sheet state so dismissing the sheet does not accidentally
change app state.

```kotlin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimePicker
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetPickerExample() {
    var committedHour by rememberSaveable { mutableIntStateOf(9) }
    var committedMinute by rememberSaveable { mutableIntStateOf(30) }
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val committedTime = LocalTime(committedHour, committedMinute)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Selected time: $committedTime")

        Button(onClick = { showBottomSheet = true }) {
            Text("Select Time")
        }
    }

    if (showBottomSheet) {
        val draftState = rememberTimePickerState(initialTime = committedTime)

        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TimePicker(state = draftState)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showBottomSheet = false },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val selected = draftState.selectedTime
                            committedHour = selected.hour
                            committedMinute = selected.minute
                            showBottomSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Apply")
                    }
                }
            }
        }
    }
}
```

The example stores hour and minute separately because primitive values work with `rememberSaveable`;
`LocalTime` is recreated as a derived value before creating the draft picker state.

### Style Presets & Wheel Curvature

Use built-in presets on `PickerDefaults` for one-line iOS/Cupertino or Material 3 styling, or opt
into subtle 3D wheel perspective curvature (`0f..1f`) on any `PickerStyle`:

```kotlin
// iOS/Cupertino feel: rounded selection pill, 5 visible rows, subtle 3D wheel curvature
DatePicker(
    state = dateState,
    style = PickerDefaults.cupertinoStyle()
)

// Material 3 tonal container feel: follows MaterialTheme.colorScheme & typography (light/dark)
TimePicker(
    state = timeState,
    style = PickerDefaults.material3Style()
)

// Customize curvature or override any preset parameter (or use .copy(...))
WheelPicker(
    items = items,
    selectedItem = selected,
    onSelectedItemChange = { selected = it },
    style = PickerDefaults.style(wheelCurvature = 0.4f)
)
```

`PickerStyle.wheelCurvature` defaults to `0f` (flat) and must be a finite value in `0f..1f`
(throws `IllegalArgumentException` otherwise).

### Custom Side-by-Side Wheels & Item Content Injection

When placing multiple standalone `WheelPicker` columns side by side (optionally with separators
such as `:` or unit labels), wrap them in `WheelPickerGroup` so they share one continuous
selection band without rounded corner seams between columns:

```kotlin
val style = PickerDefaults.cupertinoStyle()
WheelPickerGroup(
    style = style,
    spacing = 8.dp
) {
    WheelPicker(
        items = hours,
        selectedItem = selectedHour,
        onSelectedItemChange = { selectedHour = it },
        modifier = Modifier.weight(1f)
    )
    Text(":", style = style.textStyles.selectedTextStyle)
    WheelPicker(
        items = minutes,
        selectedItem = selectedMinute,
        onSelectedItemChange = { selectedMinute = it },
        modifier = Modifier.weight(1f)
    )
}
```

For composite pickers (`DatePicker`, `TimePicker`, `YearMonthPicker`, `DurationPicker`,
`DateTimePicker`, `DateRangePicker`), you can also:

- Keep a single shared pill background even when `spacingBetweenPickers > 0.dp` by passing
  `selectionIndicator = PickerDefaults.selectionIndicator(style, backgroundMode = PickerSelectionBackgroundMode.SHARED)`
  (or force independent column pills with `PickerSelectionBackgroundMode.PER_COLUMN`).
- Inject a custom row composable across all columns via `itemContent: (@Composable (PickerItemScope<String>) -> Unit)?`.

## API Reference

Public state APIs live beside their components: `TimePicker`, `TimePickerState`, and
`rememberTimePickerState` are in `io.github.kezlab.compose.pickers.time`; `DurationPicker`, `DurationPickerState`, and
`rememberDurationPickerState` are in `io.github.kezlab.compose.pickers.duration`; `DateTimePicker`,
`DateTimePickerState`, and `rememberDateTimePickerState` are in
`io.github.kezlab.compose.pickers.datetime`; `DatePicker`, `DatePickerState`,
`YearMonthPicker`, `YearMonthPickerState`, and their `remember*State` functions are in
`io.github.kezlab.compose.pickers.date`.

Format options customize visible item text and optional accessibility value descriptions. If an
item-specific content description is omitted, the picker uses the visible item text as the default
accessibility value. This prevents visible text and screen-reader values from silently diverging, but
apps should still provide explicit descriptions when TalkBack should read a more natural phrase such
as "1 hour", "January", or "PM".

Semantics options customize the structural picker-column label and previous/next action labels.
Selection is exposed through Compose `selected` semantics rather than appended as a hardcoded English
phrase. Use `PickerDefaults.itemFormat(...)` on a generic `WheelPicker<T>`, or
`PickerDefaults.timePickerFormat(...)`, `durationPickerFormat(...)`, `datePickerFormat(...)`, and
`yearMonthPickerFormat(...)` for composite picker values. Use `PickerDefaults.semantics(...)`,
`timePickerSemantics(...)`, `durationPickerSemantics(...)`, `datePickerSemantics(...)`, or
`yearMonthPickerSemantics(...)` for reusable localized labels and actions.

```kotlin
TimePicker(
    state = state,
    format = PickerDefaults.timePickerFormat(
        hourItemText = { it.toString().padStart(2, '0') },
        minuteItemText = { it.toString().padStart(2, '0') },
        hourItemContentDescription = { "$it hour" },
        minuteItemContentDescription = { "$it minute" }
    ),
    semantics = PickerDefaults.timePickerSemantics(
        hourPickerLabel = "Hour",
        minutePickerLabel = "Minute",
        previousItemActionLabel = "Select previous value",
        nextItemActionLabel = "Select next value"
    )
)
```

### Generic WheelPicker

Use `WheelPicker<T>` when you need a controlled single custom wheel column.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.WheelPicker

@Composable
fun SizePickerExample() {
    val items = listOf("Small", "Medium", "Large")
    var selectedSize by rememberSaveable { mutableStateOf("Medium") }

    WheelPicker(
        items = items,
        selectedItem = selectedSize,
        onSelectedItemChange = { selectedSize = it },
        onSelectionSettled = { size ->
            // Commit the preview or start expensive work with size.
        },
        enabled = true,
        isInfinity = false,
        format = PickerDefaults.itemFormat(
            itemText = { size -> size.uppercase() },
            itemContentDescription = { it }
        ),
        semantics = PickerDefaults.semantics(
            pickerLabel = "Size"
        )
    )
}
```

`WheelPicker<T>` is a controlled component. Keep the selected value in app state, pass it through
`selectedItem`, and update it synchronously from `onSelectedItemChange`. That callback runs live as
user scrolling, item clicks, or semantics actions move a different item into the center.
`onSelectionSettled` runs once after an interaction that changed the centered item stops, so it is
the appropriate place to start an expensive query or commit a preview. App-driven `selectedItem`
changes move the wheel without invoking either callback.

To react only to settled selections, leave `onSelectedItemChange` empty and handle
`onSelectionSettled`. Composite temporal pickers use exactly that contract internally, so a
dependent column never rebuilds while a neighboring column is still scrolling.

For both APIs, `items` must be non-empty and distinct, and `selectedItem` must exist in `items`. If
`items` can change, update or coerce the
app-owned `selectedItem` to one of the new values before rendering the picker. Treat `items` as
immutable while the picker is composed; create and pass a new list when available values change. If `T` is not
saveable, store a saveable key in your app state and map that key back to an item before rendering
the picker.
Pass `enabled = false` to prevent user scroll, click, and semantics selection actions while still
showing the current value. Disabled pickers use the disabled slots from `PickerDefaults.colors(...)`
for default text, dividers, and selected-item backgrounds.

Custom `content` receives `PickerItemScope<T>` so custom rows can reuse the default formatted text,
selected/enabled state, distance fraction, text style, and content color:

```kotlin
WheelPicker(
    items = items,
    selectedItem = selectedSize,
    onSelectedItemChange = { selectedSize = it },
    content = { item ->
        Text(
            text = if (item.isSelected) "[${item.text}]" else item.text,
            style = item.textStyle,
            color = item.contentColor
        )
    }
)
```

Use `style = PickerDefaults.style(...)` to customize visible item count, colors, text styles,
dividers, item padding, selected item background, and fading edge behavior with one reusable object.
Use `format.itemText` for visible text and `format.itemContentDescription` for screen-reader value
text when those two strings should differ.

`PickerStyle` groups the visual settings that can be shared across `WheelPicker` and composite
pickers:

| Option | Use it for |
| :--- | :--- |
| `visibleItemsCount` | Number of rows visible in the wheel. |
| `colors` | Default/selected/disabled text colors, divider colors, and selected-item background colors. |
| `textStyles` | Default and selected text styles. |
| `selectedItemBackgroundShape` | Shape of the selected item background. |
| `itemPadding` | Padding applied around each rendered item. |
| `fadingEdgeGradient` | Top/bottom fading edge mask. |
| `horizontalAlignment` | Horizontal alignment of item content inside each column. |
| `dividerThickness`, `dividerShape`, `dividerWidth`, `isDividerVisible` | Standalone `WheelPicker` selection divider settings. Composite pickers use `selectionIndicator` for the shared band. |
| `hapticFeedbackEnabled` | Whether `HapticFeedbackType.SegmentFrequentTick` fires via `LocalHapticFeedback` when user interaction moves the centered item to a different item (default `true`). Does not fire on initial composition, disabled pickers, or programmatic selection sync. |

For a standalone `WheelPicker`, control the selection divider length with `dividerWidth`. Use
`PickerDividerWidth.Fill` (default) to span the full column width, `PickerDividerWidth.Fraction(0f..1f)`
for a proportional length, or `PickerDividerWidth.Fixed(Dp)` for an absolute length. The divider stays
centered horizontally. `Fraction` accepts only values in `0f..1f`; `Fixed` width must be a finite,
non-negative `Dp`.

```kotlin
WheelPicker(
    items = items,
    selectedItem = selectedItem,
    onSelectedItemChange = { selectedItem = it },
    style = PickerDefaults.style(dividerWidth = PickerDividerWidth.Fraction(0.6f))
)
```

Composite pickers (`TimePicker`, `DatePicker`, `YearMonthPicker`, `DateRangePicker`) draw a **single
selection band** spanning the whole picker instead of one divider per column, so the selection lines
stay aligned regardless of column widths and column spacing. Control it with `selectionIndicator`
rather than the per-column `style` divider settings (which do not apply to composites). The default
`selectionIndicator` is derived from `style`, so existing `dividerColor` / `dividerThickness` /
`disabledDividerColor` / `isDividerVisible` customizations still take effect. Use `horizontalInset`
to inset the band from the picker edges. `thickness` and `horizontalInset` must be finite,
non-negative `Dp` values.

`PickerSelectionIndicator` keeps the composite band settings separate from per-column item styling:

| Option | Use it for |
| :--- | :--- |
| `color` | Selection band line color while the picker is enabled. |
| `disabledColor` | Selection band line color while the picker is disabled. |
| `thickness` | Thickness of each band line. Must be a finite, non-negative `Dp`. |
| `shape` | Shape of each band line. |
| `horizontalInset` | Inset applied to both horizontal edges of the band. Must be a finite, non-negative `Dp`. |
| `isVisible` | Whether the band is drawn. |

```kotlin
TimePicker(
    selectionIndicator = PickerDefaults.selectionIndicator(horizontalInset = 16.dp),
)
```

When a custom `PickerStyle` should drive the band defaults, pass that style explicitly:

```kotlin
val style = PickerDefaults.style(
    colors = PickerDefaults.colors(
        dividerColor = Color(0xFF1565C0),
        disabledDividerColor = Color(0x551565C0),
    ),
)

TimePicker(
    style = style,
    selectionIndicator = PickerDefaults.selectionIndicator(style = style),
)
```

### Programmatic Selection

Create picker state with `remember*State`, pass it to the picker, then call the public selection method
from an event handler or a `LaunchedEffect(externalValue)`. `LaunchedEffect` is suitable while the
active item source still contains the current value. When replacing an item source or constraints,
coerce the state with the replacement source before publishing that source to the picker. Do not
recreate the state just to reset the selection.

| State | Method |
| :--- | :--- |
| Generic `WheelPicker<T>` | Update the app-owned `selectedItem` value |
| `time.TimePickerState` | `selectTime(LocalTime(...))`, `selectTime(hour, minute)`, or the matching `items` overloads |
| `duration.DurationPickerState` | `selectDuration(Duration)`, `selectDuration(hours, minutes)`, or the matching `items` overloads |
| `datetime.DateTimePickerState` | `selectDateTime(LocalDateTime)`, `selectDateTime(year, month, day, hour, minute)`, or the matching `items` overloads |
| `date.DatePickerState` | `selectDate(LocalDate(...))`, `selectDate(year, month, day)`, or the matching `items` overloads |
| `date.DateRangePickerState` | `selectDateRange(DateRange(...))`, `selectDateRange(startDate, endDate)`, `selectDateRange(startYear, startMonth, startDay, endYear, endMonth, endDay)`, `selectStartDate(...)`, `selectEndDate(...)`, or the matching `items` overloads |
| `date.YearMonthPickerState` | `selectYearMonth(YearMonth(...))`, `selectYearMonth(year, month)`, `selectDate(LocalDate(...))`, or the matching `items` overloads |

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import io.github.kezlab.compose.pickers.time.TimePicker
import kotlinx.datetime.LocalTime

@Composable
fun ProgrammaticTimePickerExample() {
    val state = rememberTimePickerState(initialTime = LocalTime(8, 0))

    Column {
        Button(onClick = { state.selectTime(hour = 9, minute = 30) }) {
            Text("Set 09:30")
        }

        TimePicker(state = state)
    }
}
```

For a dynamic item-source replacement, update the logical state and source in that order in the same
event handler:

```kotlin
fun replaceItems(newItems: TimePickerItems, requestedTime: LocalTime) {
    state.selectTime(requestedTime, newItems)
    items = newItems
}
```

The picker scroll position is synchronized when the current item lists contain the requested values. Custom
item lists are strict: they must be non-empty, distinct, within the supported value ranges, and contain the
current selected value. `TimePicker` filters hour, minute, and AM/PM columns through optional
`minTime`/`maxTime` bounds. `DurationPicker` filters hour/minute combinations through optional scalar
`minDuration`/`maxDuration` bounds. `DatePicker` filters `dayItems` by the selected year/month maximum day and
optional `minDate`/`maxDate` bounds. If an app can restore or request values outside a custom list or
configured bounds, call `items.contains(...)` to check primitive or value objects before rejecting a
value, or call the `state.select*(value, items)` overload or `items.coerce*` helper to move to the
closest selectable value before rendering the picker.
For first composition, use `remember*State(items = items, initial... = value)` to apply the same coercion
before the picker is rendered. These items-aware state overloads also coerce a saved value against the
items supplied by the recreated composition, so changed constraints cannot restore an invalid logical
value.

`onSelectedTimeChange`, `onSelectedDurationChange`, `onSelectedDateChange`,
`onSelectedDateRangeChange`, and `onSelectedYearMonthChange` are called for user-driven picker
changes. Programmatic `state.select*`
calls update the state directly; update your app-owned value in the same event handler when you
trigger programmatic changes. `TimePicker`, `DurationPicker`, and `DatePicker` wait for the changed child wheel to
settle, repair dependent columns against the active constraints, commit one logical value, and then
invoke the callback once. A compatible item-source replacement is app-driven and invokes no callback;
if the new source excludes the current value, coerce the state with that new source before composing.
Date repair preserves the accepted changed column and then repairs year/month/day dependencies; Time
repair does the same in period/hour/minute dependency order. Duration repair treats hour and minute
columns as one scalar elapsed value. Numeric ties choose the smaller value.

Use `PickerDefaults.timePickerLayout(...)`, `durationPickerLayout(...)`, `datePickerLayout(...)`, or
`yearMonthPickerLayout(...)`
when a composite picker needs different column proportions. Pass `null` for a column weight to let
`pickerModifier` provide an explicit width for that column. Use `columnOrder` when locale, product,
or form conventions need a different order, such as month/day/year:

```kotlin
DatePicker(
    state = state,
    layout = PickerDefaults.datePickerLayout(
        columnOrder = listOf(
            DatePickerColumn.MONTH,
            DatePickerColumn.DAY,
            DatePickerColumn.YEAR
        )
    )
)
```

`columnOrder` must contain each column exactly once. For `TimePicker`, `TimePickerColumn.PERIOD`
is rendered only in 12-hour mode and ignored in 24-hour mode.

### TimePicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The state object to control the picker. | `rememberTimePickerState()` |
| `onSelectedTimeChange` | Called once with the committed selectable `LocalTime` after a changed column settles and dependent values are repaired. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Selectable minute, 24-hour hour, 12-hour format-hour, and AM/PM item lists plus optional inclusive `minTime`/`maxTime` bounds. | `PickerDefaults.timePickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for each picker column. | `PickerDefaults.timePickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for period, hour, and minute picker columns. Use `null` weights for explicit-width columns. | `PickerDefaults.timePickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for each picker column. | `PickerDefaults.timePickerSemantics()` |

**TimePickerState Properties:**

- `selectedHour`: The selected hour shown by the picker.
- `selectedMinute`: The selected minute (0-59).
- `selectedPeriod`: The selected AM/PM period when using 12-hour format.
- `selectedHourOfDay`: The selected hour converted to 24-hour clock time (0-23).
- `selectedTime`: The selected value as `kotlinx.datetime.LocalTime`.

`rememberTimePickerState` uses saveable state. On Android, selected values can be restored across Activity recreation when the platform saveable registry is available.

For initial values, use either `rememberTimePickerState(initialTime = LocalTime(...))` or the
explicit `initialHour`/`initialMinute` parameters. Pass the same `items` object when the initial time
or parts should be coerced before first composition.

To change the selection after state creation, call `state.selectTime(LocalTime(...))` or
`state.selectTime(hour, minute)`. Use the overloads that accept `items` when custom item lists or
time bounds should be applied at the same time. The integer hour is interpreted as hour-of-day in
`0..23`. If app-owned 12-hour form or preset values are stored as a display hour plus AM/PM, use
`items.coerceTime(displayHour = ..., minute = ..., period = ...)` or
`state.selectTime(displayHour = ..., minute = ..., period = ..., items = ...)`; `displayHour` is in
`1..12`.

Invalid custom item values, duplicate items, empty required lists, or current selections missing from custom lists or time bounds throw `IllegalArgumentException` during composition. Treat custom item lists as immutable after passing them to the picker; create a new `items` object when available values change. In 12-hour mode, `PickerDefaults.timePickerItems(hour12Items = ...)` uses format-hour values (`1..12`): `initialHour = 13` becomes `state.selectedHour == 1` with `PM`.

### DurationPicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The state object holding one elapsed `Duration`. | `rememberDurationPickerState()` |
| `onSelectedDurationChange` | Called once with the committed selectable `Duration` after a changed column settles and dependent values are repaired. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Non-negative elapsed-hour and minute-within-hour lists plus optional inclusive scalar `minDuration`/`maxDuration` bounds. The default hour source is `0..23`; pass custom hours for durations of 24 hours or longer. | `PickerDefaults.durationPickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for both columns. | `PickerDefaults.durationPickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for elapsed-hour and minute columns. Use `null` weights for explicit-width columns. | `PickerDefaults.durationPickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for both columns. | `PickerDefaults.durationPickerSemantics()` |

**DurationPickerState Properties:**

- `selectedDuration`: The selected finite, non-negative, whole-minute `kotlin.time.Duration`.
- `selectedHours`: The elapsed whole-hour component. It is not limited to time-of-day values.
- `selectedMinutes`: The minute-within-hour component (`0..59`).

Use `rememberDurationPickerState(items = items, initialDuration = value)` when the initial or restored
value must be coerced before first composition. Call `state.selectDuration(value)` for an already
selectable app-driven value, or `state.selectDuration(value, items)` to coerce it through custom item
sources and scalar bounds. Programmatic calls do not invoke `onSelectedDurationChange`.

Durations must be finite, non-negative, and aligned to a whole minute. Hour items are elapsed hours,
so custom sources may include values above `23`; minute items must remain in `0..59`. Invalid,
duplicate, empty, or unsatisfiable item sources throw `IllegalArgumentException`. Equal-distance
coercion chooses the smaller duration.

### DateTimePicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The saveable state object holding one whole-minute `LocalDateTime`. | `rememberDateTimePickerState()` |
| `onSelectedDateTimeChange` | Called once with the committed selectable `LocalDateTime` after a changed column settles and dependent columns are repaired. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Selectable year/month/day/hour/minute lists plus optional inclusive `minDateTime`/`maxDateTime` bounds. | `PickerDefaults.dateTimePickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for all five columns. | `PickerDefaults.dateTimePickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for all five columns. Use `null` weights for explicit-width columns. | `PickerDefaults.dateTimePickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for all five columns. | `PickerDefaults.dateTimePickerSemantics()` |

**DateTimePickerState Properties:**

- `selectedDateTime`: The selected whole-minute `LocalDateTime`.
- `selectedDate`: The selected `LocalDate`.
- `selectedTime`: The selected whole-minute `LocalTime`.
- `selectedYear`, `selectedMonth`, `selectedDay`, `selectedHour`, `selectedMinute`: Individual selected field values.
- `maxDay`: Maximum valid day-of-month for the currently selected year and month.

Use `rememberDateTimePickerState(items = items, initialDateTime = value)` when the initial or
restored value must be coerced before first composition. Call `state.selectDateTime(value)` for an
already selectable value, or `state.selectDateTime(value, items)` to coerce through custom item
lists and `minDateTime`/`maxDateTime` bounds. Invalid, duplicate, empty, out-of-range, or
unsatisfiable item sources throw `IllegalArgumentException`.

### DatePicker

| Parameter           | Description                             | Default                     |
|:--------------------|:----------------------------------------|:----------------------------|
| `state`             | The state object to control the picker. | `rememberDatePickerState()` |
| `onSelectedDateChange` | Called once with the committed selectable `LocalDate` after a changed column settles and dependent values are repaired. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items`             | Selectable year/month/day item lists plus optional inclusive `minDate`/`maxDate` bounds. Values must be in `1000..9999`, `1..12`, and `1..31`. | `PickerDefaults.datePickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for each picker column. | `PickerDefaults.datePickerFormat()` |
| `style`             | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for year, month, and day picker columns. Use `null` weights for explicit-width columns. | `PickerDefaults.datePickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for each picker column. | `PickerDefaults.datePickerSemantics()` |

**DatePickerState Properties:**

- `selectedYear`: The currently selected year.
- `selectedMonth`: The currently selected month (1-12).
- `selectedDay`: The currently selected day (1-31, auto-adjusted based on month).
- `selectedDate`: The selected value as `kotlinx.datetime.LocalDate`.
- `maxDay`: The maximum valid day for the selected year and month.

`rememberDatePickerState` uses saveable state. On Android, selected values can be restored across Activity recreation when the platform saveable registry is available.

For initial values, use either `rememberDatePickerState(initialDate = LocalDate(...))` or the
explicit `initialYear`/`initialMonth`/`initialDay` parameters. Pass the same `items` object when the
initial value or parts should be coerced before first composition. Initial years must be in
`1000..9999`, months in `1..12`, and days must be at least `1`. If `initialDay` is greater than the
maximum valid day for the initial year/month, it is clamped to that maximum.

To change the selection after state creation, call `state.selectDate(LocalDate(...))` or
`state.selectDate(year, month, day)`. Use the overloads that accept `items` when custom item lists
or date bounds should be applied at the same time.

Invalid custom item values, duplicate items, empty lists, or current selected year/month/day values missing from custom lists or date bounds throw `IllegalArgumentException` during composition. Treat custom item lists as immutable after passing them to the picker; create a new `items` object when available values change. If a year/month change makes the selected month or day unavailable, the picker selects the closest available value for the configured constraints.

### DateRangePicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The state object to control the selected start and end dates. | `rememberDateRangePickerState()` |
| `onSelectedDateRangeChange` | Called after user interaction changes the selected `DateRange`. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Shared selectable year/month/day item lists plus optional inclusive `minDate`/`maxDate` bounds. | `PickerDefaults.datePickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for each picker column. | `PickerDefaults.datePickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across each child `DatePicker`. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for each child `DatePicker`. | `PickerDefaults.datePickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between columns inside each child `DatePicker`. | `0.dp` |
| `spacingBetweenDatePickers` | Vertical spacing between the start and end child pickers. | `16.dp` |
| `startLabel` / `endLabel` | Optional visible labels above each child picker. | `"Start date"` / `"End date"` |
| `semantics` | Picker labels and custom action labels for the start and end child pickers. | `PickerDefaults.dateRangePickerSemantics()` |

`DateRangePickerState` keeps `selectedStartDate <= selectedEndDate`. If a user moves the start after
the current end, the end moves to the same date. If a user moves the end before the current start,
the start moves to the same date.

For initial values, use `rememberDateRangePickerState(initialDateRange = DateRange(...))`,
`rememberDateRangePickerState(initialStartDate = ..., initialEndDate = ...)`, or the explicit
`initialStartYear`/`initialStartMonth`/`initialStartDay` and matching end-date parameters. To change
the selection after state creation, call `state.selectDateRange(...)`, `state.selectStartDate(...)`,
or `state.selectEndDate(...)` with `DateRange`, `LocalDate`, or explicit year/month/day values.
`DateRange` can also be created from explicit start/end year, month, and day parts. If app-owned
start/end fields may be entered in either order, use `DateRange.ordered(startDate, endDate)` or the
matching year/month/day overload before passing the value to state. When custom `items` or
`minDate`/`maxDate` bounds should normalize app-owned presets, use `items.coerceDateRange(...)`,
`rememberDateRangePickerState(items = ..., initialStartDate = ..., initialEndDate = ...)`, or the
`state.selectDateRange(..., items)` overloads; they coerce both boundaries to the closest selectable
dates and return, create, or select an ordered `DateRange`. If a preset should be rejected instead
of coerced, call `items.contains(DateRange(...))` or the matching start/end overload first; these
helpers check the selectable start and end boundaries only, not every date inside the range. Use
`range.contains(year, month, day)` when app-owned form fields need an inclusive range check before
creating a `LocalDate`. Use `date in range`, `childRange in range`, and
`range.overlaps(blockedRange)` for inclusive date and range checks. Use
`range.intersection(blockedRange)` when apps need the shared sub-range itself. Use
`range.isSingleDay` for one-day selections and `range.dayCount` to display the inclusive number of
calendar days in the selected range.

### YearMonthPicker

| Parameter | Description | Default |
| :--- | :--- | :--- |
| `state` | The state object to control the picker. | `rememberYearMonthPickerState()` |
| `onSelectedYearMonthChange` | Called after user interaction changes the selected `YearMonth`. | `{}` |
| `enabled` | Whether user scroll, click, and semantics selection actions are enabled. | `true` |
| `items` | Selectable year/month item lists plus optional inclusive `minYearMonth`/`maxYearMonth` bounds. Values must be in `1000..9999` and `1..12`. | `PickerDefaults.yearMonthPickerItems()` |
| `format` | Visible item text and optional accessibility value descriptions for each picker column. | `PickerDefaults.yearMonthPickerFormat()` |
| `style` | Visual and layout styling for each picker column. | `PickerDefaults.style()` |
| `selectionIndicator` | Shared selection band drawn across the whole picker. | `PickerDefaults.selectionIndicator(style)` |
| `layout` | Column weights and visual order for year and month picker columns. Use `null` weights for explicit-width columns. | `PickerDefaults.yearMonthPickerLayout()` |
| `spacingBetweenPickers` | Horizontal spacing between picker columns. | `0.dp` |
| `semantics` | Picker labels and custom action labels for each picker column. | `PickerDefaults.yearMonthPickerSemantics()` |

**YearMonthPickerState Properties:**

- `selectedYear`: The currently selected year.
- `selectedMonth`: The currently selected month (1-12).
- `selectedYearMonth`: The selected value as `kotlinx.datetime.YearMonth`.
- `selectedMonthDate`: The selected year/month represented as the first day of that month.

`rememberYearMonthPickerState` uses saveable state. On Android, selected values can be restored across Activity recreation when the platform saveable registry is available.

For initial values, prefer `rememberYearMonthPickerState(initialYearMonth = YearMonth(...))` for year/month-only selections. You can also initialize from `initialDate = LocalDate(...)` for date interop, or use the explicit `initialYear`/`initialMonth` parameters. Initial years must be in `1000..9999`; a `kotlinx.datetime.YearMonth` outside that year range (the type itself allows a wider range) throws `IllegalArgumentException`.

To change the selection after state creation, call `state.selectYearMonth(YearMonth(...))`,
`state.selectYearMonth(year, month)`, or `state.selectDate(LocalDate(...))`.

Invalid custom item values, duplicate items, empty lists, or current selected year/month values missing from custom lists or year/month bounds throw `IllegalArgumentException` during composition. Treat custom item lists as immutable after passing them to the picker; create a new `items` object when available values change. If a year change makes the current month unavailable, the picker moves to the closest available `YearMonth`.

## Guides

- [Integration recipes](docs/guides/recipes.md) ([한국어](docs/guides/recipes-ko.md)) — bottom sheet / dialog Confirm & Cancel patterns and Korean / English locale formatting, column order, and accessibility labels.
- [Comparison with other Compose wheel pickers](docs/guides/comparison.md) — factual feature comparison and when to choose Compose-Pickers vs alternatives.

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) for local setup, API and
binary-compatibility rules, and required checks before opening a pull request. Participation is
governed by the [Code of Conduct](CODE_OF_CONDUCT.md). To report a security issue privately, see
[SECURITY.md](SECURITY.md).

## License

```
Copyright 2024 KEZ Lab

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
