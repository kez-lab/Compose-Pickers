package io.github.kezlab.compose.pickers

import androidx.compose.runtime.Immutable
import io.github.kezlab.compose.pickers.time.TimePeriod

/**
 * Value formatting for one [Picker] column.
 *
 * [itemText] controls visible item text. [itemContentDescription] controls the accessibility
 * value description when screen reader output should differ from visible text. When
 * [itemContentDescription] is null, [Picker] uses [itemText] for the accessibility value too.
 *
 * @param itemText Text displayed for each item value.
 * @param itemContentDescription Optional accessibility description for each item value. When null,
 * [itemText] is used as the default value description.
 * @see PickerDefaults.itemFormat
 */
@Immutable
public class PickerItemFormat<T : Any>(
    public val itemText: (T) -> String = { it.toString() },
    public val itemContentDescription: ((T) -> String)? = null
) {
    public fun copy(
        itemText: (T) -> String = this.itemText,
        itemContentDescription: ((T) -> String)? = this.itemContentDescription
    ): PickerItemFormat<T> = PickerItemFormat(
        itemText = itemText,
        itemContentDescription = itemContentDescription
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerItemFormat<*>) return false
        return itemText == other.itemText &&
                itemContentDescription == other.itemContentDescription
    }

    override fun hashCode(): Int {
        var result = itemText.hashCode()
        result = 31 * result + (itemContentDescription?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String =
        "PickerItemFormat(itemText=$itemText, itemContentDescription=$itemContentDescription)"
}

/**
 * Value formatting for [io.github.kezlab.compose.pickers.time.TimePicker].
 *
 * @param hour Formatting for hour values.
 * @param minute Formatting for minute values.
 * @param period Formatting for AM/PM values.
 * @see PickerDefaults.timePickerFormat
 */
@Immutable
public class TimePickerFormat(
    public val hour: PickerItemFormat<Int>,
    public val minute: PickerItemFormat<Int>,
    public val period: PickerItemFormat<TimePeriod>
) {
    public fun copy(
        hour: PickerItemFormat<Int> = this.hour,
        minute: PickerItemFormat<Int> = this.minute,
        period: PickerItemFormat<TimePeriod> = this.period
    ): TimePickerFormat = TimePickerFormat(
        hour = hour,
        minute = minute,
        period = period
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TimePickerFormat) return false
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
        "TimePickerFormat(hour=$hour, minute=$minute, period=$period)"
}

/**
 * Value formatting for [io.github.kezlab.compose.pickers.date.DatePicker].
 *
 * @param year Formatting for year values.
 * @param month Formatting for month values.
 * @param day Formatting for day values.
 * @see PickerDefaults.datePickerFormat
 */
@Immutable
public class DatePickerFormat(
    public val year: PickerItemFormat<Int>,
    public val month: PickerItemFormat<Int>,
    public val day: PickerItemFormat<Int>
) {
    public fun copy(
        year: PickerItemFormat<Int> = this.year,
        month: PickerItemFormat<Int> = this.month,
        day: PickerItemFormat<Int> = this.day
    ): DatePickerFormat = DatePickerFormat(
        year = year,
        month = month,
        day = day
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DatePickerFormat) return false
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
        "DatePickerFormat(year=$year, month=$month, day=$day)"
}

/**
 * Value formatting for [io.github.kezlab.compose.pickers.date.YearMonthPicker].
 *
 * @param year Formatting for year values.
 * @param month Formatting for month values.
 * @see PickerDefaults.yearMonthPickerFormat
 */
@Immutable
public class YearMonthPickerFormat(
    public val year: PickerItemFormat<Int>,
    public val month: PickerItemFormat<Int>
) {
    public fun copy(
        year: PickerItemFormat<Int> = this.year,
        month: PickerItemFormat<Int> = this.month
    ): YearMonthPickerFormat = YearMonthPickerFormat(
        year = year,
        month = month
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is YearMonthPickerFormat) return false
        return year == other.year &&
                month == other.month
    }

    override fun hashCode(): Int {
        var result = year.hashCode()
        result = 31 * result + month.hashCode()
        return result
    }

    override fun toString(): String =
        "YearMonthPickerFormat(year=$year, month=$month)"
}
