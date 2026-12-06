# Comparison with other Compose wheel pickers

[README](../../README.md) | [Integration recipes](recipes.md) | [레시피 (한국어)](recipes-ko.md)

An engineering-focused comparison of Compose-Pickers with three other Compose wheel picker
libraries. It is meant to help you decide, not to win: each library below is a reasonable choice for
some projects.

> **How to read this page.** Facts about other libraries come from their public READMEs, release
> pages, and source code as inspected on **2026-12-06** (default branch, shallow clone). They change.
> Check the linked repositories before depending on any row, and open a PR if something here is out
> of date. Compose-Pickers facts describe `0.8.0` (`io.github.kez-lab:compose-pickers:0.8.0`).

## The libraries

| Library | One-line scope |
| :--- | :--- |
| [`kez-lab/Compose-Pickers`](https://github.com/kez-lab/Compose-Pickers) | Generic `WheelPicker<T>` plus `TimePicker`, `DatePicker`, `DateRangePicker`, `YearMonthPicker`, and `DurationPicker` presets, built around constraint-aware multi-column selection. |
| [`commandiron/WheelPickerCompose`](https://github.com/commandiron/WheelPickerCompose) | Android date, time, and date-time wheels (`WheelDatePicker`, `WheelTimePicker`, `WheelDateTimePicker`). |
| [`darkokoa/compose-datetime-wheel-picker`](https://github.com/darkokoa/compose-datetime-wheel-picker) | Multiplatform date, time, and date-time wheels with barrel (iOS-style) projection and built-in localization. |
| [`software-mansion-labs/kmp-wheel-picker`](https://github.com/software-mansion-labs/kmp-wheel-picker) | Multiplatform generic wheel core: you draw the items and the selection window. No date or time presets. |

## Feature comparison

| | Compose-Pickers | commandiron/WheelPickerCompose | darkokoa/compose-datetime-wheel-picker | software-mansion-labs/kmp-wheel-picker |
| :--- | :--- | :--- | :--- | :--- |
| **Platforms** | Android, iOS (`iosArm64`, `iosSimulatorArm64`), Desktop (JVM), Web (Wasm) | Android only (Android library, minSdk 21, distributed through JitPack) | Android, JVM, iOS (`iosArm64`, `iosSimulatorArm64`), JS, Wasm | Android, iOS, Desktop, Web (Wasm) per README |
| **Generic wheel** | Yes: `WheelPicker<T>` for any `List<T>`, with format, optional custom item content (`PickerItemScope<T>`), and semantics. | `WheelTextPicker` (list of text). | `WheelTextPicker` (list of text). | Yes, and it is the whole library: index-based `WheelPickerState` with item content you draw yourself. |
| **Temporal presets** | `TimePicker`, `DatePicker`, `DateRangePicker`, `YearMonthPicker` (first-class `YearMonth`), `DurationPicker` | Date, time, date-time | Date, time, date-time | None |
| **Min / max bounds** | Exact inclusive bounds (`minDate`/`maxDate`, `minTime`/`maxTime`, `minYearMonth`/`maxYearMonth`, `minDuration`/`maxDuration`); the picker validates items and state against them. | `minDate`/`maxDate`, `minDateTime`/`maxDateTime` | `minDate`/`maxDate`, `yearsRange`; time and date-time min/max are not covered here, check the repository. | N/A |
| **Dependent-column handling** | Columns are rebuilt from one logical value: a day that no longer exists is moved to the closest valid day, month and hour lists shrink to what the bounds allow, and the user's interaction commits one final valid value. | Each column's snap is checked against the bounds inside the picker; there is no public constraint or repair API. | Same approach: the resulting date is checked against the bounds inside the picker; there is no public constraint or repair API. | N/A (single column) |
| **Saveable state** | Preset state objects (`rememberTimePickerState`, `rememberDatePickerState`, ...) are `rememberSaveable`. The generic `WheelPicker<T>` is controlled: you own the selected value. | No public state object. The initial value is a parameter (`startDate`, ...); the current value lives in internal `remember`. | No public state object. The initial value is a parameter (`startDate`, ...). | `rememberWheelPickerState` is saveable (it saves the selected index). |
| **Programmatic selection** | `state.selectDate(...)` / `selectTime(...)` and `items.coerce*` helpers; these do not fire the user callback. | Change the start parameter. | Change the start parameter. | `scrollTo` / `animateScrollTo` on the state. |
| **Callbacks** | Generic: live `onSelectedItemChange` plus `onSelectionSettled`. Presets: one `onSelected*Change` after the changed column settles and dependent columns are repaired. | `onSnappedDate` / `onSnappedTime` / `onSnappedDateTime`, fired when scrolling finishes. | Live `onSnappedDateChanged` plus final `onSnappedDate` (and the time / date-time equivalents). | No callback; read observable `state.index` and the continuous `state.value`. |
| **Accessibility semantics** | Built in: column label, selected state, previous/next custom actions, disabled state, and per-value content descriptions, all localizable through `PickerSemantics` and `PickerItemFormat`. | None found in the library source (searched for `semantics` and `contentDescription`). | None found in the library source (same search). | None found in the library source (same search); you control item composables yourself. |
| **Localization** | None built in; you pass format, layout, and semantics (see [recipes](recipes.md#2-locale-formatting-column-order-and-accessibility-labels)). | Not built in. | Built in: 30 languages, locale-aware date order and 12/24-hour time, CJK suffixes, localized numerals. | N/A |
| **Visual style** | Flat wheel with a shared selection band; colors, text styles, divider, and visible item count through `PickerStyle`. | Configurable text style, color, size, and selector. | Configurable text style, color, and selector, plus barrel projection with configurable rim angle and fade. | Fully custom: you supply item and window composables. |
| **License** | Apache 2.0 | Apache 2.0 | Apache 2.0 | MIT |
| **Latest release (as inspected)** | `0.8.0`, 2026-12-06; active default branch. | `1.1.11`, 2023-06-05; last commit on the default branch the same day. | `v1.5.0`, 2026-10-03; active default branch. | `v0.3.0`, 2026-01-08; last commit on the default branch the same day. |

"No public repair API" and "none found" describe what the code and README expose. They are
statements about the inspected source, not claims about every possible configuration.

### What Compose-Pickers does not do

- **It is not the most visually elaborate.** It has no barrel/cylinder projection and no built-in
  locale tables. If you want an iOS-style drum look or automatic formatting for many languages
  out of the box, `darkokoa/compose-datetime-wheel-picker` covers more of that.
- **It is not a completely unstyled wheel primitive.** `WheelPicker<T>` supports custom item
  composables through `content: @Composable ((PickerItemScope<T>) -> Unit)?`, but row height is
  still measured from single-line formatted text and the wheel chrome (fading edge, selection band,
  snap behavior) follows the library's fixed layout model. If you want full control over both item
  geometry and the selection window or scroll physics, `kmp-wheel-picker` fits that shape better.
- **It is pre-1.0.** `0.8.0` is a deliberate breaking release with no compatibility layer, and the
  stability guarantees are written down in [api-stability-policy.md](../product/api-stability-policy.md).
- **It is not an Android-native Material component.** Android's own Compose date and time pickers use
  calendar and dial interfaces; Compose-Pickers is for wheel interfaces specifically.

## When to choose which

**Choose Compose-Pickers when**

- Several columns depend on each other and you do not want to write the repair logic: month length,
  exact min/max dates or times, an hour list that depends on AM/PM, a minute list that depends on
  the hour.
- You need a state object that survives configuration change and process death, plus an explicit
  committed-value vs draft-value flow in sheets and dialogs (see
  [recipes](recipes.md#1-bottom-sheet-and-dialog-confirm--cancel)).
- Accessibility labels and spoken values must be localized and testable.
- You target Compose Multiplatform and want identical logical behavior on Android, iOS, Desktop, and
  Web.
- You want non-date selection (durations, quantity + unit) to follow the same contract as date and
  time.

**Choose `darkokoa/compose-datetime-wheel-picker` when**

- You want a multiplatform date/time wheel with an iOS-style barrel look and broad built-in
  localization, with the least configuration.
- Its parameter-driven API (initial value in, snapped value out) fits your screen, and you do not
  need exact cross-column constraints or built-in screen-reader semantics.

**Choose `software-mansion-labs/kmp-wheel-picker` when**

- You are building a custom wheel (non-text items, unusual windows, custom animation or friction)
  and want a small, modular core to build on rather than a date or time component.

**Choose `commandiron/WheelPickerCompose` when**

- You maintain an existing Android-only project that already uses it and its behavior is good enough.
  Note that its last release is from 2023, so check that it still works with your Compose and Kotlin
  versions before starting something new on it.

**Use none of them when**

- A calendar or dial is the better interaction. Material's own date and time pickers are the right
  default for many forms; wheels are a better fit for compact, repeated, or iOS-familiar selection.

## Corrections

If a fact here is wrong or out of date, please open an issue or PR with a link to the source of truth
(a README line, a release page, or a source file).
