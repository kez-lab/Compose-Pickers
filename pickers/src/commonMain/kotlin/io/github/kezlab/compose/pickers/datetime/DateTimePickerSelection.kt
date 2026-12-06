package io.github.kezlab.compose.pickers.datetime

import io.github.kezlab.compose.pickers.DateTimePickerColumn
import io.github.kezlab.compose.pickers.DateTimePickerItems
import io.github.kezlab.compose.pickers.closestPickerValueTo
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

/**
 * Applies one DateTimePicker column change and repairs every dependent part in dependency order
 * (`YEAR -> MONTH -> DAY -> HOUR -> MINUTE`) as one logical value.
 */
internal fun DateTimePickerItems.repairedDateTimeAfter(
    currentDateTime: LocalDateTime,
    column: DateTimePickerColumn,
    value: Int
): LocalDateTime {
    val isActiveValue = when (column) {
        DateTimePickerColumn.YEAR ->
            value in selectableYearItems()

        DateTimePickerColumn.MONTH ->
            value in selectableMonthItemsFor(year = currentDateTime.year)

        DateTimePickerColumn.DAY ->
            value in selectableDayItemsFor(
                year = currentDateTime.year,
                month = currentDateTime.month.number
            )

        DateTimePickerColumn.HOUR ->
            value in selectableHourItemsFor(
                year = currentDateTime.year,
                month = currentDateTime.month.number,
                day = currentDateTime.day
            )

        DateTimePickerColumn.MINUTE ->
            value in selectableMinuteItemsFor(
                year = currentDateTime.year,
                month = currentDateTime.month.number,
                day = currentDateTime.day,
                hour = currentDateTime.hour
            )
    }
    if (!isActiveValue) return currentDateTime

    val nextYear = if (column == DateTimePickerColumn.YEAR) value else currentDateTime.year
    val nextMonth = if (column == DateTimePickerColumn.MONTH) {
        value
    } else {
        selectableMonthItemsFor(year = nextYear).closestPickerValueTo(
            value = currentDateTime.month.number,
            sourceName = "DateTimePicker dependent month items for year=$nextYear"
        )
    }
    val nextDay = if (column == DateTimePickerColumn.DAY) {
        value
    } else {
        selectableDayItemsFor(year = nextYear, month = nextMonth).closestPickerValueTo(
            value = currentDateTime.day,
            sourceName = "DateTimePicker dependent day items for year=$nextYear, month=$nextMonth"
        )
    }
    val nextHour = if (column == DateTimePickerColumn.HOUR) {
        value
    } else {
        selectableHourItemsFor(
            year = nextYear,
            month = nextMonth,
            day = nextDay
        ).closestPickerValueTo(
            value = currentDateTime.hour,
            sourceName = "DateTimePicker dependent hour items for year=$nextYear, month=$nextMonth, day=$nextDay"
        )
    }
    val nextMinute = if (column == DateTimePickerColumn.MINUTE) {
        value
    } else {
        selectableMinuteItemsFor(
            year = nextYear,
            month = nextMonth,
            day = nextDay,
            hour = nextHour
        ).closestPickerValueTo(
            value = currentDateTime.minute,
            sourceName = "DateTimePicker dependent minute items for year=$nextYear, month=$nextMonth, day=$nextDay, hour=$nextHour"
        )
    }

    return LocalDateTime(
        year = nextYear,
        month = nextMonth,
        day = nextDay,
        hour = nextHour,
        minute = nextMinute
    )
}
