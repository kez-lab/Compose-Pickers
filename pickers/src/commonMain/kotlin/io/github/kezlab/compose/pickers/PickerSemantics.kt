package io.github.kezlab.compose.pickers

import androidx.compose.runtime.Immutable

/**
 * Semantics configuration for one [Picker] column.
 *
 * Value descriptions are configured through [PickerItemFormat]. This object only describes the
 * picker column and its custom accessibility actions.
 *
 * @param pickerLabel Optional label used as the accessibility prefix for the picker column.
 * @param previousItemActionLabel Accessibility action label for selecting the previous item. Pass null or blank to omit the action.
 * @param nextItemActionLabel Accessibility action label for selecting the next item. Pass null or blank to omit the action.
 * @see PickerDefaults.semantics
 */
@Immutable
public class PickerSemantics(
    public val pickerLabel: String? = null,
    public val previousItemActionLabel: String? = PickerDefaults.PreviousItemActionLabel,
    public val nextItemActionLabel: String? = PickerDefaults.NextItemActionLabel
) {
    public fun copy(
        pickerLabel: String? = this.pickerLabel,
        previousItemActionLabel: String? = this.previousItemActionLabel,
        nextItemActionLabel: String? = this.nextItemActionLabel
    ): PickerSemantics = PickerSemantics(
        pickerLabel = pickerLabel,
        previousItemActionLabel = previousItemActionLabel,
        nextItemActionLabel = nextItemActionLabel
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerSemantics) return false
        return pickerLabel == other.pickerLabel &&
                previousItemActionLabel == other.previousItemActionLabel &&
                nextItemActionLabel == other.nextItemActionLabel
    }

    override fun hashCode(): Int {
        var result = pickerLabel?.hashCode() ?: 0
        result = 31 * result + (previousItemActionLabel?.hashCode() ?: 0)
        result = 31 * result + (nextItemActionLabel?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String =
        "PickerSemantics(pickerLabel=$pickerLabel, " +
                "previousItemActionLabel=$previousItemActionLabel, " +
                "nextItemActionLabel=$nextItemActionLabel)"
}

/**
 * Semantics configuration for [io.github.kezlab.compose.pickers.time.TimePicker].
 *
 * @param hour Accessibility configuration for the hour picker column.
 * @param minute Accessibility configuration for the minute picker column.
 * @param period Accessibility configuration for the AM/PM picker column in 12-hour time.
 * @see PickerDefaults.timePickerSemantics
 */
@Immutable
public class TimePickerSemantics(
    public val hour: PickerSemantics,
    public val minute: PickerSemantics,
    public val period: PickerSemantics
) {
    public fun copy(
        hour: PickerSemantics = this.hour,
        minute: PickerSemantics = this.minute,
        period: PickerSemantics = this.period
    ): TimePickerSemantics = TimePickerSemantics(
        hour = hour,
        minute = minute,
        period = period
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TimePickerSemantics) return false
        return hour == other.hour &&
                minute == other.minute &&
                period == other.period
    }

    override fun hashCode(): Int {
        var result = hour.hashCode()
        result = 31 * result + minute.hashCode()
        result = 31 * result + period.hashCode()
        return result
    }

    override fun toString(): String =
        "TimePickerSemantics(hour=$hour, minute=$minute, period=$period)"
}

/**
 * Semantics configuration for [io.github.kezlab.compose.pickers.date.DatePicker].
 *
 * @param year Accessibility configuration for the year picker column.
 * @param month Accessibility configuration for the month picker column.
 * @param day Accessibility configuration for the day picker column.
 * @see PickerDefaults.datePickerSemantics
 */
@Immutable
public class DatePickerSemantics(
    public val year: PickerSemantics,
    public val month: PickerSemantics,
    public val day: PickerSemantics
) {
    public fun copy(
        year: PickerSemantics = this.year,
        month: PickerSemantics = this.month,
        day: PickerSemantics = this.day
    ): DatePickerSemantics = DatePickerSemantics(
        year = year,
        month = month,
        day = day
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DatePickerSemantics) return false
        return year == other.year &&
                month == other.month &&
                day == other.day
    }

    override fun hashCode(): Int {
        var result = year.hashCode()
        result = 31 * result + month.hashCode()
        result = 31 * result + day.hashCode()
        return result
    }

    override fun toString(): String =
        "DatePickerSemantics(year=$year, month=$month, day=$day)"
}

/**
 * Semantics configuration for [io.github.kezlab.compose.pickers.date.DateRangePicker].
 *
 * @param start Accessibility configuration for the start date picker.
 * @param end Accessibility configuration for the end date picker.
 * @see PickerDefaults.dateRangePickerSemantics
 */
@Immutable
public class DateRangePickerSemantics(
    public val start: DatePickerSemantics,
    public val end: DatePickerSemantics
) {
    public fun copy(
        start: DatePickerSemantics = this.start,
        end: DatePickerSemantics = this.end
    ): DateRangePickerSemantics = DateRangePickerSemantics(
        start = start,
        end = end
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateRangePickerSemantics) return false
        return start == other.start &&
                end == other.end
    }

    override fun hashCode(): Int {
        var result = start.hashCode()
        result = 31 * result + end.hashCode()
        return result
    }

    override fun toString(): String =
        "DateRangePickerSemantics(start=$start, end=$end)"
}

/**
 * Semantics configuration for [io.github.kezlab.compose.pickers.date.YearMonthPicker].
 *
 * @param year Accessibility configuration for the year picker column.
 * @param month Accessibility configuration for the month picker column.
 * @see PickerDefaults.yearMonthPickerSemantics
 */
@Immutable
public class YearMonthPickerSemantics(
    public val year: PickerSemantics,
    public val month: PickerSemantics
) {
    public fun copy(
        year: PickerSemantics = this.year,
        month: PickerSemantics = this.month
    ): YearMonthPickerSemantics = YearMonthPickerSemantics(
        year = year,
        month = month
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is YearMonthPickerSemantics) return false
        return year == other.year &&
                month == other.month
    }

    override fun hashCode(): Int {
        var result = year.hashCode()
        result = 31 * result + month.hashCode()
        return result
    }

    override fun toString(): String =
        "YearMonthPickerSemantics(year=$year, month=$month)"
}
