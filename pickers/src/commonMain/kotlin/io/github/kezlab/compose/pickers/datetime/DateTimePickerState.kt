package io.github.kezlab.compose.pickers.datetime

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.kezlab.compose.pickers.DateTimePickerItems
import io.github.kezlab.compose.pickers.currentDateTime
import io.github.kezlab.compose.pickers.date.daysInMonth
import io.github.kezlab.compose.pickers.dateTimeFromParts
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number

/**
 * Creates and remembers a [DateTimePickerState].
 *
 * Initial date-time values are read only when the state is first created. Sub-minute seconds and
 * nanoseconds from [initialDateTime] are truncated to whole minutes because [DateTimePicker]
 * selects down to minute precision.
 *
 * @param initialDateTime The initial date-time to be selected. Defaults to the current date-time.
 * @return A saveable [DateTimePickerState] initialized with [initialDateTime].
 * @throws IllegalArgumentException if [initialDateTime]'s year is outside `1000..9999`.
 */
@Composable
public fun rememberDateTimePickerState(
    initialDateTime: LocalDateTime = currentDateTime()
): DateTimePickerState {
    val rememberedInitialDateTime = remember { initialDateTime }
    return rememberSaveable(saver = DateTimePickerState.Saver) {
        DateTimePickerState(initialDateTime = rememberedInitialDateTime)
    }
}

/**
 * Creates and remembers a [DateTimePickerState] with explicit year, month, day, hour, and minute
 * values.
 *
 * Initial values are read only when the state is first created. If [initialDay] exceeds the
 * maximum valid day for [initialYear] and [initialMonth], it is clamped to that maximum.
 *
 * @param initialYear The initial year in `1000..9999`.
 * @param initialMonth The initial month in `1..12`.
 * @param initialDay The initial day-of-month, at least `1`.
 * @param initialHour The initial 24-hour clock hour in `0..23`.
 * @param initialMinute The initial minute in `0..59`.
 * @return A saveable [DateTimePickerState] initialized with the given values.
 * @throws IllegalArgumentException if any part is outside its supported range.
 */
@Composable
public fun rememberDateTimePickerState(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    initialHour: Int,
    initialMinute: Int
): DateTimePickerState {
    val rememberedInitialYear = remember { initialYear }
    val rememberedInitialMonth = remember { initialMonth }
    val rememberedInitialDay = remember { initialDay }
    val rememberedInitialHour = remember { initialHour }
    val rememberedInitialMinute = remember { initialMinute }
    return rememberSaveable(saver = DateTimePickerState.Saver) {
        DateTimePickerState(
            initialYear = rememberedInitialYear,
            initialMonth = rememberedInitialMonth,
            initialDay = rememberedInitialDay,
            initialHour = rememberedInitialHour,
            initialMinute = rememberedInitialMinute
        )
    }
}

/**
 * Creates and remembers a [DateTimePickerState] whose initial value is coerced by [items].
 *
 * Initial values and [items] are read when the state is first created. On recreation, the [items]
 * supplied by the recreated composition also coerce the saved value, so the picker cannot restore
 * outside its current custom lists or date-time bounds.
 *
 * @param items Selectable values and constraints used to coerce [initialDateTime].
 * @param initialDateTime The requested initial date-time. Defaults to the current date-time.
 * @return A saveable [DateTimePickerState] initialized to the closest selectable date-time.
 * @throws IllegalArgumentException if the configured item lists are invalid or contain no
 * date-time allowed by their constraints.
 */
@Composable
public fun rememberDateTimePickerState(
    items: DateTimePickerItems,
    initialDateTime: LocalDateTime = currentDateTime()
): DateTimePickerState {
    val rememberedInitialDateTime = remember { initialDateTime }
    val rememberedItems = remember { items }
    val coercedInitialDateTime = remember(rememberedInitialDateTime, rememberedItems) {
        rememberedItems.coerceDateTime(rememberedInitialDateTime)
    }
    val saver = remember(rememberedItems) { dateTimePickerStateSaver(rememberedItems) }
    return rememberSaveable(saver = saver) {
        DateTimePickerState(initialDateTime = coercedInitialDateTime)
    }
}

/**
 * Creates and remembers a [DateTimePickerState] whose explicit initial date-time parts are coerced
 * by [items].
 *
 * Initial values and [items] are read when the state is first created. If [initialDay] is greater
 * than the maximum day for [initialYear] and [initialMonth], it is clamped before applying [items].
 * On recreation, the [items] supplied by the recreated composition also coerce the saved value.
 *
 * @param items Selectable values and constraints used to coerce the initial parts.
 * @param initialYear The requested initial year in `1000..9999`.
 * @param initialMonth The requested initial month in `1..12`.
 * @param initialDay The requested initial day-of-month, at least `1`.
 * @param initialHour The requested initial 24-hour clock hour in `0..23`.
 * @param initialMinute The requested initial minute in `0..59`.
 * @return A saveable [DateTimePickerState] initialized to the closest selectable date-time.
 * @throws IllegalArgumentException if any initial part is outside its supported range, or if the
 * configured item lists are invalid or contain no date-time allowed by their constraints.
 */
@Composable
public fun rememberDateTimePickerState(
    items: DateTimePickerItems,
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    initialHour: Int,
    initialMinute: Int
): DateTimePickerState {
    val rememberedInitialYear = remember { initialYear }
    val rememberedInitialMonth = remember { initialMonth }
    val rememberedInitialDay = remember { initialDay }
    val rememberedInitialHour = remember { initialHour }
    val rememberedInitialMinute = remember { initialMinute }
    val rememberedItems = remember { items }
    val coercedInitialDateTime = remember(
        rememberedInitialYear,
        rememberedInitialMonth,
        rememberedInitialDay,
        rememberedInitialHour,
        rememberedInitialMinute,
        rememberedItems
    ) {
        rememberedItems.coerceDateTime(
            year = rememberedInitialYear,
            month = rememberedInitialMonth,
            day = rememberedInitialDay,
            hour = rememberedInitialHour,
            minute = rememberedInitialMinute
        )
    }
    return rememberDateTimePickerState(
        items = rememberedItems,
        initialDateTime = coercedInitialDateTime
    )
}

private fun dateTimePickerStateSaver(
    items: DateTimePickerItems
): Saver<DateTimePickerState, Any> = listSaver(
    save = { state ->
        listOf(
            state.selectedYear,
            state.selectedMonth,
            state.selectedDay,
            state.selectedHour,
            state.selectedMinute
        )
    },
    restore = { saved ->
        DateTimePickerState(
            initialDateTime = items.coerceDateTime(
                year = saved[0],
                month = saved[1],
                day = saved[2],
                hour = saved[3],
                minute = saved[4]
            )
        )
    }
)

/**
 * Saveable logical state holder for [DateTimePicker].
 *
 * The state owns one whole-minute [LocalDateTime] selection. [selectedDate], [selectedTime], and
 * the individual field getters are derived views of that single value, so programmatic multi-field
 * updates never expose an intermediate torn state.
 *
 * @param initialYear The initial year in `1000..9999`.
 * @param initialMonth The initial month in `1..12`.
 * @param initialDay The initial day-of-month, at least `1`. Values greater than the maximum valid
 * day for [initialYear] and [initialMonth] are clamped to that maximum.
 * @param initialHour The initial 24-hour clock hour in `0..23`.
 * @param initialMinute The initial minute in `0..59`.
 * @throws IllegalArgumentException if any part is outside its supported range.
 */
@Stable
public class DateTimePickerState(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    initialHour: Int,
    initialMinute: Int
) {
    /**
     * Creates a [DateTimePickerState] from [initialDateTime].
     *
     * Sub-minute seconds and nanoseconds are truncated to whole minutes.
     */
    public constructor(initialDateTime: LocalDateTime) : this(
        initialYear = initialDateTime.year,
        initialMonth = initialDateTime.month.number,
        initialDay = initialDateTime.day,
        initialHour = initialDateTime.hour,
        initialMinute = initialDateTime.minute
    )

    private var mutableSelectedDateTime: LocalDateTime by mutableStateOf(
        dateTimeFromParts(
            year = initialYear,
            month = initialMonth,
            day = initialDay,
            hour = initialHour,
            minute = initialMinute
        )
    )

    /** The currently selected year. */
    public val selectedYear: Int
        get() = mutableSelectedDateTime.year

    /** The currently selected month (`1..12`). */
    public val selectedMonth: Int
        get() = mutableSelectedDateTime.month.number

    /** The currently selected day-of-month (`1..31`). */
    public val selectedDay: Int
        get() = mutableSelectedDateTime.day

    /** The currently selected 24-hour clock hour (`0..23`). */
    public val selectedHour: Int
        get() = mutableSelectedDateTime.hour

    /** The currently selected minute (`0..59`). */
    public val selectedMinute: Int
        get() = mutableSelectedDateTime.minute

    /** The currently selected date component. */
    public val selectedDate: LocalDate
        get() = mutableSelectedDateTime.date

    /** The currently selected time component (whole-minute precision). */
    public val selectedTime: LocalTime
        get() = mutableSelectedDateTime.time

    /** The currently selected date-time (whole-minute precision). */
    public val selectedDateTime: LocalDateTime
        get() = mutableSelectedDateTime

    /** The maximum valid day-of-month for the currently selected year and month. */
    public val maxDay: Int
        get() = daysInMonth(selectedYear, selectedMonth)

    /**
     * Programmatically selects [dateTime] without invoking `DateTimePicker`'s user callback.
     *
     * Sub-minute seconds and nanoseconds are truncated to whole minutes. When app code changes the
     * picker from a button, preset, or external value, update any app-owned state in the same
     * handler.
     *
     * @throws IllegalArgumentException if [dateTime]'s year is outside `1000..9999`.
     */
    public fun selectDateTime(dateTime: LocalDateTime) {
        mutableSelectedDateTime = dateTimeFromParts(
            year = dateTime.year,
            month = dateTime.month.number,
            day = dateTime.day,
            hour = dateTime.hour,
            minute = dateTime.minute
        )
    }

    /**
     * Programmatically selects [year], [month], [day], [hour], and [minute] without invoking
     * `DateTimePicker`'s user callback.
     *
     * If [day] is greater than the maximum valid day for [year] and [month], it is clamped to that
     * maximum.
     *
     * @throws IllegalArgumentException if any part is outside its supported range.
     */
    public fun selectDateTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ) {
        mutableSelectedDateTime = dateTimeFromParts(
            year = year,
            month = month,
            day = day,
            hour = hour,
            minute = minute
        )
    }

    /**
     * Programmatically selects the closest date-time to [dateTime] allowed by [items] without
     * invoking `DateTimePicker`'s user callback.
     *
     * Use this overload when app-owned state or presets can fall outside custom picker lists or
     * date-time bounds.
     *
     * @throws IllegalArgumentException if [items] is invalid or unsatisfiable.
     */
    public fun selectDateTime(dateTime: LocalDateTime, items: DateTimePickerItems) {
        selectDateTime(items.coerceDateTime(dateTime))
    }

    /**
     * Programmatically selects the closest date-time to [year], [month], [day], [hour], and
     * [minute] allowed by [items] without invoking `DateTimePicker`'s user callback.
     *
     * If [day] exceeds the maximum valid day for [year] and [month], it is clamped before applying
     * [items].
     *
     * @throws IllegalArgumentException if any part is outside its supported range, or if [items] is
     * invalid or unsatisfiable.
     */
    public fun selectDateTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        items: DateTimePickerItems
    ) {
        selectDateTime(
            items.coerceDateTime(
                year = year,
                month = month,
                day = day,
                hour = hour,
                minute = minute
            )
        )
    }

    public companion object {
        /** Saves and restores [DateTimePickerState] across configuration changes. */
        public val Saver: Saver<DateTimePickerState, Any> = listSaver(
            save = { state ->
                listOf(
                    state.selectedYear,
                    state.selectedMonth,
                    state.selectedDay,
                    state.selectedHour,
                    state.selectedMinute
                )
            },
            restore = { saved ->
                DateTimePickerState(
                    initialYear = saved[0],
                    initialMonth = saved[1],
                    initialDay = saved[2],
                    initialHour = saved[3],
                    initialMinute = saved[4]
                )
            }
        )
    }
}
