package io.github.kezlab.compose.pickers

import androidx.compose.runtime.Immutable
import io.github.kezlab.compose.pickers.date.daysInMonth
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number
import kotlin.math.abs

/**
 * Inclusive date-time constraints applied by [DateTimePickerItems].
 *
 * @param minDateTime The earliest selectable date-time, inclusive. Pass null to omit the lower bound.
 * @param maxDateTime The latest selectable date-time, inclusive. Pass null to omit the upper bound.
 * @throws IllegalArgumentException if both bounds are provided and [minDateTime] is after [maxDateTime].
 */
@Immutable
public class DateTimePickerConstraints(
    public val minDateTime: LocalDateTime? = null,
    public val maxDateTime: LocalDateTime? = null
) {
    init {
        if (minDateTime != null && maxDateTime != null) {
            require(minDateTime <= maxDateTime) {
                "DateTimePicker minDateTime must be on or before maxDateTime. " +
                        "minDateTime=$minDateTime, maxDateTime=$maxDateTime. If app input can " +
                        "arrive in either order, sort it before creating DateTimePickerConstraints."
            }
        }
    }

    /**
     * Returns whether [dateTime] is inside the configured inclusive bounds.
     */
    public fun contains(dateTime: LocalDateTime): Boolean =
        (minDateTime == null || dateTime >= minDateTime) &&
                (maxDateTime == null || dateTime <= maxDateTime)

    internal val isUnbounded: Boolean
        get() = minDateTime == null && maxDateTime == null

    public fun copy(
        minDateTime: LocalDateTime? = this.minDateTime,
        maxDateTime: LocalDateTime? = this.maxDateTime
    ): DateTimePickerConstraints = DateTimePickerConstraints(
        minDateTime = minDateTime,
        maxDateTime = maxDateTime
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateTimePickerConstraints) return false
        return minDateTime == other.minDateTime &&
                maxDateTime == other.maxDateTime
    }

    override fun hashCode(): Int {
        var result = minDateTime?.hashCode() ?: 0
        result = 31 * result + (maxDateTime?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String =
        "DateTimePickerConstraints(minDateTime=$minDateTime, maxDateTime=$maxDateTime)"
}

/**
 * Selectable item lists for [io.github.kezlab.compose.pickers.datetime.DateTimePicker].
 *
 * Lists must be non-empty, contain distinct values, stay within their documented ranges, and contain
 * the current state selection after calendar validity and [constraints] are applied. Treat item lists
 * as immutable after passing them to a picker; create a new [DateTimePickerItems] when available
 * values change.
 *
 * @param yearItems Year values available for selection. Values must be in `1000..9999`.
 * @param monthItems Month values available for selection. Values must be in `1..12`.
 * @param dayItems Day-of-month values available for selection. Values must be in `1..31`.
 * @param hourItems 24-hour clock hour values available for selection. Values must be in `0..23`.
 * @param minuteItems Minute values available for selection. Values must be in `0..59`.
 * @param constraints Inclusive date-time bounds applied after the column item lists.
 * @see PickerDefaults.dateTimePickerItems
 */
@Immutable
public class DateTimePickerItems(
    public val yearItems: List<Int>,
    public val monthItems: List<Int>,
    public val dayItems: List<Int>,
    public val hourItems: List<Int>,
    public val minuteItems: List<Int>,
    public val constraints: DateTimePickerConstraints = DateTimePickerConstraints()
) {
    /**
     * Returns whether [dateTime] is directly selectable.
     *
     * This membership check does not validate the complete item-list configuration. Invalid,
     * duplicate, empty, or unsatisfiable sources are rejected by [coerceDateTime] and by
     * `DateTimePicker` composition.
     */
    public fun contains(dateTime: LocalDateTime): Boolean {
        val month = dateTime.month.number
        return dateTime.year in yearItems &&
                month in monthItems &&
                dateTime.day <= daysInMonth(dateTime.year, month) &&
                dateTime.day in dayItems &&
                dateTime.hour in hourItems &&
                dateTime.minute in minuteItems &&
                constraints.contains(dateTime)
    }

    /**
     * Returns whether [year], [month], [day], [hour], and [minute] form a directly selectable
     * date-time.
     *
     * Values outside the supported ranges or a [day] greater than the maximum valid day for [year]
     * and [month] return false.
     */
    public fun contains(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): Boolean {
        if (year !in 1000..9999 || month !in 1..12 || day < 1 || hour !in 0..23 || minute !in 0..59) {
            return false
        }
        if (day > daysInMonth(year, month)) return false
        return contains(
            LocalDateTime(
                year = year,
                month = month,
                day = day,
                hour = hour,
                minute = minute
            )
        )
    }

    /**
     * Returns the closest selectable whole-minute [LocalDateTime] for [dateTime].
     *
     * Candidates are compared as whole [LocalDateTime] values by civil-minute distance instead of
     * independently coercing each column. If two candidates are equally close, the earlier one is
     * returned.
     *
     * @throws IllegalArgumentException if the configured item lists are empty, contain duplicates,
     * contain values outside their supported ranges, or contain no date-time allowed by
     * [constraints].
     */
    public fun coerceDateTime(dateTime: LocalDateTime): LocalDateTime {
        requireValid()
        val normalizedTarget = LocalDateTime(
            year = dateTime.year,
            month = dateTime.month.number,
            day = dateTime.day,
            hour = dateTime.hour,
            minute = dateTime.minute
        )
        if (contains(normalizedTarget)) return normalizedTarget

        val sortedYears = yearItems.sorted()
        val sortedMonths = monthItems.sorted()
        val sortedDays = dayItems.sorted()
        val sortedHours = hourItems.sorted()
        val sortedMinutes = minuteItems.sorted()

        val previous = largestSelectableAtOrBefore(
            upper = normalizedTarget,
            sortedYears = sortedYears,
            sortedMonths = sortedMonths,
            sortedDays = sortedDays,
            sortedHours = sortedHours,
            sortedMinutes = sortedMinutes
        )
        val next = smallestSelectableAtOrAfter(
            lower = normalizedTarget,
            sortedYears = sortedYears,
            sortedMonths = sortedMonths,
            sortedDays = sortedDays,
            sortedHours = sortedHours,
            sortedMinutes = sortedMinutes
        )

        return when {
            previous != null && next != null -> {
                val targetOrdinal = normalizedTarget.toCivilMinuteOrdinal()
                val prevDistance = abs(targetOrdinal - previous.toCivilMinuteOrdinal())
                val nextDistance = abs(next.toCivilMinuteOrdinal() - targetOrdinal)
                if (prevDistance <= nextDistance) previous else next
            }

            previous != null -> previous
            next != null -> next
            else -> error("DateTimePickerItems validated as satisfiable but produced no candidate.")
        }
    }

    /**
     * Returns the closest selectable whole-minute [LocalDateTime] for [year], [month], [day],
     * [hour], and [minute].
     *
     * If [day] is greater than the maximum day for [year] and [month], it is clamped before
     * applying this item's selectable values and bounds.
     *
     * @throws IllegalArgumentException if any part is outside its supported range, or if the
     * configured item lists are invalid or unsatisfiable.
     */
    public fun coerceDateTime(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int
    ): LocalDateTime = coerceDateTime(
        dateTimeFromParts(
            year = year,
            month = month,
            day = day,
            hour = hour,
            minute = minute
        )
    )

    internal fun selectableYearItems(): List<Int> =
        yearItems.filter { year -> hasSelectableDateTimeInYear(year) }

    internal fun selectableMonthItemsFor(year: Int): List<Int> =
        monthItems.filter { month ->
            selectableDayItemsFor(year = year, month = month).isNotEmpty()
        }

    internal fun selectableDayItemsFor(year: Int, month: Int): List<Int> =
        dayItems.filter { day ->
            hasSelectableDateTimeOnDate(year = year, month = month, day = day)
        }

    internal fun selectableHourItemsFor(year: Int, month: Int, day: Int): List<Int> {
        if (day > daysInMonth(year, month)) return emptyList()
        return hourItems.filter { hour ->
            selectableMinuteItemsFor(
                year = year,
                month = month,
                day = day,
                hour = hour
            ).isNotEmpty()
        }
    }

    internal fun selectableMinuteItemsFor(
        year: Int,
        month: Int,
        day: Int,
        hour: Int
    ): List<Int> {
        if (day > daysInMonth(year, month)) return emptyList()
        return minuteItems.filter { minute ->
            constraints.contains(
                LocalDateTime(
                    year = year,
                    month = month,
                    day = day,
                    hour = hour,
                    minute = minute
                )
            )
        }
    }

    internal fun requireValid() {
        yearItems.requireIntItems(name = "DateTimePicker yearItems", range = 1000..9999)
        monthItems.requireIntItems(name = "DateTimePicker monthItems", range = 1..12)
        dayItems.requireIntItems(name = "DateTimePicker dayItems", range = 1..31)
        hourItems.requireIntItems(name = "DateTimePicker hourItems", range = 0..23)
        minuteItems.requireIntItems(name = "DateTimePicker minuteItems", range = 0..59)

        if (constraints.isUnbounded) {
            val minimumMaxDay = minimumMaxDayFor(yearItems, monthItems)
            require(dayItems.any { it <= minimumMaxDay }) {
                "DateTimePicker dayItems must contain at least one day valid for every selectable " +
                        "year/month combination. Smallest maximum day is $minimumMaxDay."
            }
        } else {
            val hasSelectable = smallestSelectableAtOrAfter(
                lower = constraints.minDateTime ?: LocalDateTime(1000, 1, 1, 0, 0),
                sortedYears = yearItems.sorted(),
                sortedMonths = monthItems.sorted(),
                sortedDays = dayItems.sorted(),
                sortedHours = hourItems.sorted(),
                sortedMinutes = minuteItems.sorted()
            ) != null
            require(hasSelectable) {
                "DateTimePicker items must contain at least one date-time allowed by constraints. " +
                        "Adjust minDateTime/maxDateTime or include an item combination inside the " +
                        "allowed range."
            }
        }
    }

    private fun hasSelectableDateTimeInYear(year: Int): Boolean {
        val minDateTime = constraints.minDateTime
        val maxDateTime = constraints.maxDateTime
        if (minDateTime != null && year < minDateTime.year) return false
        if (maxDateTime != null && year > maxDateTime.year) return false
        if ((minDateTime == null || year > minDateTime.year) &&
            (maxDateTime == null || year < maxDateTime.year)
        ) {
            if (hourItems.isEmpty() || minuteItems.isEmpty()) return false
            return monthItems.any { month ->
                val maxDay = daysInMonth(year, month)
                dayItems.any { day -> day <= maxDay }
            }
        }
        return monthItems.any { month ->
            selectableDayItemsFor(year = year, month = month).isNotEmpty()
        }
    }

    private fun hasSelectableDateTimeOnDate(year: Int, month: Int, day: Int): Boolean {
        if (day > daysInMonth(year, month)) return false
        val date = LocalDate(year = year, month = month, day = day)
        val minDateTime = constraints.minDateTime
        val maxDateTime = constraints.maxDateTime
        if (minDateTime != null && date < minDateTime.date) return false
        if (maxDateTime != null && date > maxDateTime.date) return false
        if ((minDateTime == null || date > minDateTime.date) &&
            (maxDateTime == null || date < maxDateTime.date)
        ) {
            return hourItems.isNotEmpty() && minuteItems.isNotEmpty()
        }
        return hourItems.any { hour ->
            selectableMinuteItemsFor(year = year, month = month, day = day, hour = hour).isNotEmpty()
        }
    }

    private fun largestSelectableAtOrBefore(
        upper: LocalDateTime,
        sortedYears: List<Int>,
        sortedMonths: List<Int>,
        sortedDays: List<Int>,
        sortedHours: List<Int>,
        sortedMinutes: List<Int>
    ): LocalDateTime? {
        val effectiveUpper = constraints.maxDateTime?.let { max ->
            if (max < upper) max else upper
        } ?: upper
        val minBound = constraints.minDateTime
        if (minBound != null && effectiveUpper < minBound) return null

        val startYearIndex = sortedYears.lastIndexAtOrBefore(effectiveUpper.year)
        for (yi in startYearIndex downTo 0) {
            val year = sortedYears[yi]
            if (minBound != null && year < minBound.year) break
            val sameYear = year == effectiveUpper.year
            val maxMonth = if (sameYear) effectiveUpper.month.number else 12
            val startMonthIndex = sortedMonths.lastIndexAtOrBefore(maxMonth)
            for (mi in startMonthIndex downTo 0) {
                val month = sortedMonths[mi]
                if (minBound != null && year == minBound.year && month < minBound.month.number) break
                val sameMonth = sameYear && month == effectiveUpper.month.number
                val monthMaxDay = daysInMonth(year, month)
                val maxDay = if (sameMonth) minOf(effectiveUpper.day, monthMaxDay) else monthMaxDay
                val startDayIndex = sortedDays.lastIndexAtOrBefore(maxDay)
                for (di in startDayIndex downTo 0) {
                    val day = sortedDays[di]
                    if (minBound != null &&
                        year == minBound.year &&
                        month == minBound.month.number &&
                        day < minBound.day
                    ) {
                        break
                    }
                    val sameDay = sameMonth && day == effectiveUpper.day
                    val maxHour = if (sameDay) effectiveUpper.hour else 23
                    val startHourIndex = sortedHours.lastIndexAtOrBefore(maxHour)
                    for (hi in startHourIndex downTo 0) {
                        val hour = sortedHours[hi]
                        val sameHour = sameDay && hour == effectiveUpper.hour
                        val maxMinute = if (sameHour) effectiveUpper.minute else 59
                        val startMinuteIndex = sortedMinutes.lastIndexAtOrBefore(maxMinute)
                        for (mni in startMinuteIndex downTo 0) {
                            val minute = sortedMinutes[mni]
                            val candidate = LocalDateTime(
                                year = year,
                                month = month,
                                day = day,
                                hour = hour,
                                minute = minute
                            )
                            if (candidate <= effectiveUpper && constraints.contains(candidate)) {
                                return candidate
                            }
                        }
                    }
                }
            }
        }
        return null
    }

    private fun smallestSelectableAtOrAfter(
        lower: LocalDateTime,
        sortedYears: List<Int>,
        sortedMonths: List<Int>,
        sortedDays: List<Int>,
        sortedHours: List<Int>,
        sortedMinutes: List<Int>
    ): LocalDateTime? {
        val effectiveLower = constraints.minDateTime?.let { min ->
            if (min > lower) min else lower
        } ?: lower
        val maxBound = constraints.maxDateTime
        if (maxBound != null && effectiveLower > maxBound) return null

        val startYearIndex = sortedYears.firstIndexAtOrAfter(effectiveLower.year)
        for (yi in startYearIndex until sortedYears.size) {
            val year = sortedYears[yi]
            if (maxBound != null && year > maxBound.year) break
            val sameYear = year == effectiveLower.year
            val minMonth = if (sameYear) effectiveLower.month.number else 1
            val startMonthIndex = sortedMonths.firstIndexAtOrAfter(minMonth)
            for (mi in startMonthIndex until sortedMonths.size) {
                val month = sortedMonths[mi]
                if (maxBound != null && year == maxBound.year && month > maxBound.month.number) break
                val sameMonth = sameYear && month == effectiveLower.month.number
                val monthMaxDay = daysInMonth(year, month)
                val minDay = if (sameMonth) effectiveLower.day else 1
                val startDayIndex = sortedDays.firstIndexAtOrAfter(minDay)
                for (di in startDayIndex until sortedDays.size) {
                    val day = sortedDays[di]
                    if (day > monthMaxDay) break
                    if (maxBound != null &&
                        year == maxBound.year &&
                        month == maxBound.month.number &&
                        day > maxBound.day
                    ) {
                        break
                    }
                    val sameDay = sameMonth && day == effectiveLower.day
                    val minHour = if (sameDay) effectiveLower.hour else 0
                    val startHourIndex = sortedHours.firstIndexAtOrAfter(minHour)
                    for (hi in startHourIndex until sortedHours.size) {
                        val hour = sortedHours[hi]
                        val sameHour = sameDay && hour == effectiveLower.hour
                        val minMinute = if (sameHour) effectiveLower.minute else 0
                        val startMinuteIndex = sortedMinutes.firstIndexAtOrAfter(minMinute)
                        for (mni in startMinuteIndex until sortedMinutes.size) {
                            val minute = sortedMinutes[mni]
                            val candidate = LocalDateTime(
                                year = year,
                                month = month,
                                day = day,
                                hour = hour,
                                minute = minute
                            )
                            if (candidate >= effectiveLower && constraints.contains(candidate)) {
                                return candidate
                            }
                        }
                    }
                }
            }
        }
        return null
    }

    public fun copy(
        yearItems: List<Int> = this.yearItems,
        monthItems: List<Int> = this.monthItems,
        dayItems: List<Int> = this.dayItems,
        hourItems: List<Int> = this.hourItems,
        minuteItems: List<Int> = this.minuteItems,
        constraints: DateTimePickerConstraints = this.constraints
    ): DateTimePickerItems = DateTimePickerItems(
        yearItems = yearItems,
        monthItems = monthItems,
        dayItems = dayItems,
        hourItems = hourItems,
        minuteItems = minuteItems,
        constraints = constraints
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateTimePickerItems) return false
        return yearItems == other.yearItems &&
                monthItems == other.monthItems &&
                dayItems == other.dayItems &&
                hourItems == other.hourItems &&
                minuteItems == other.minuteItems &&
                constraints == other.constraints
    }

    override fun hashCode(): Int {
        var result = yearItems.hashCode()
        result = 31 * result + monthItems.hashCode()
        result = 31 * result + dayItems.hashCode()
        result = 31 * result + hourItems.hashCode()
        result = 31 * result + minuteItems.hashCode()
        result = 31 * result + constraints.hashCode()
        return result
    }

    override fun toString(): String =
        "DateTimePickerItems(yearItems=$yearItems, monthItems=$monthItems, dayItems=$dayItems, " +
                "hourItems=$hourItems, minuteItems=$minuteItems, constraints=$constraints)"
}

/**
 * Value formatting for [io.github.kezlab.compose.pickers.datetime.DateTimePicker].
 *
 * @param year Formatting for year values.
 * @param month Formatting for month values.
 * @param day Formatting for day values.
 * @param hour Formatting for 24-hour clock hour values.
 * @param minute Formatting for minute values.
 * @see PickerDefaults.dateTimePickerFormat
 */
@Immutable
public class DateTimePickerFormat(
    public val year: PickerItemFormat<Int>,
    public val month: PickerItemFormat<Int>,
    public val day: PickerItemFormat<Int>,
    public val hour: PickerItemFormat<Int>,
    public val minute: PickerItemFormat<Int>
) {
    public fun copy(
        year: PickerItemFormat<Int> = this.year,
        month: PickerItemFormat<Int> = this.month,
        day: PickerItemFormat<Int> = this.day,
        hour: PickerItemFormat<Int> = this.hour,
        minute: PickerItemFormat<Int> = this.minute
    ): DateTimePickerFormat = DateTimePickerFormat(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateTimePickerFormat) return false
        return year == other.year &&
                month == other.month &&
                day == other.day &&
                hour == other.hour &&
                minute == other.minute
    }

    override fun hashCode(): Int {
        var result = year.hashCode()
        result = 31 * result + month.hashCode()
        result = 31 * result + day.hashCode()
        result = 31 * result + hour.hashCode()
        result = 31 * result + minute.hashCode()
        return result
    }

    override fun toString(): String =
        "DateTimePickerFormat(year=$year, month=$month, day=$day, hour=$hour, minute=$minute)"
}

/**
 * Accessibility configuration for [io.github.kezlab.compose.pickers.datetime.DateTimePicker].
 *
 * @param year Structural semantics for the year column.
 * @param month Structural semantics for the month column.
 * @param day Structural semantics for the day column.
 * @param hour Structural semantics for the hour column.
 * @param minute Structural semantics for the minute column.
 * @see PickerDefaults.dateTimePickerSemantics
 */
@Immutable
public class DateTimePickerSemantics(
    public val year: PickerSemantics,
    public val month: PickerSemantics,
    public val day: PickerSemantics,
    public val hour: PickerSemantics,
    public val minute: PickerSemantics
) {
    public fun copy(
        year: PickerSemantics = this.year,
        month: PickerSemantics = this.month,
        day: PickerSemantics = this.day,
        hour: PickerSemantics = this.hour,
        minute: PickerSemantics = this.minute
    ): DateTimePickerSemantics = DateTimePickerSemantics(
        year = year,
        month = month,
        day = day,
        hour = hour,
        minute = minute
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateTimePickerSemantics) return false
        return year == other.year &&
                month == other.month &&
                day == other.day &&
                hour == other.hour &&
                minute == other.minute
    }

    override fun hashCode(): Int {
        var result = year.hashCode()
        result = 31 * result + month.hashCode()
        result = 31 * result + day.hashCode()
        result = 31 * result + hour.hashCode()
        result = 31 * result + minute.hashCode()
        return result
    }

    override fun toString(): String =
        "DateTimePickerSemantics(year=$year, month=$month, day=$day, hour=$hour, minute=$minute)"
}

/** Identifies a [io.github.kezlab.compose.pickers.datetime.DateTimePicker] column for visual ordering. */
public enum class DateTimePickerColumn {
    /** Year column. */
    YEAR,

    /** Month column. */
    MONTH,

    /** Day-of-month column. */
    DAY,

    /** 24-hour clock hour column. */
    HOUR,

    /** Minute column. */
    MINUTE
}

/**
 * Layout options for [io.github.kezlab.compose.pickers.datetime.DateTimePicker].
 *
 * A null weight leaves that column unweighted so `pickerModifier` can provide an explicit width.
 *
 * @param yearWeight The year column weight, or null for an unweighted column.
 * @param monthWeight The month column weight, or null for an unweighted column.
 * @param dayWeight The day column weight, or null for an unweighted column.
 * @param hourWeight The hour column weight, or null for an unweighted column.
 * @param minuteWeight The minute column weight, or null for an unweighted column.
 * @param columnOrder The visual order containing each [DateTimePickerColumn] exactly once.
 * @throws IllegalArgumentException if a provided weight is not positive or [columnOrder] does not
 * contain each column exactly once.
 * @see PickerDefaults.dateTimePickerLayout
 */
@Immutable
public class DateTimePickerLayout(
    public val yearWeight: Float?,
    public val monthWeight: Float?,
    public val dayWeight: Float?,
    public val hourWeight: Float?,
    public val minuteWeight: Float?,
    public val columnOrder: ImmutableList<DateTimePickerColumn> = persistentListOf(
        DateTimePickerColumn.YEAR,
        DateTimePickerColumn.MONTH,
        DateTimePickerColumn.DAY,
        DateTimePickerColumn.HOUR,
        DateTimePickerColumn.MINUTE
    )
) {
    init {
        require(yearWeight == null || yearWeight > 0f) {
            "yearWeight must be positive when provided, but was $yearWeight."
        }
        require(monthWeight == null || monthWeight > 0f) {
            "monthWeight must be positive when provided, but was $monthWeight."
        }
        require(dayWeight == null || dayWeight > 0f) {
            "dayWeight must be positive when provided, but was $dayWeight."
        }
        require(hourWeight == null || hourWeight > 0f) {
            "hourWeight must be positive when provided, but was $hourWeight."
        }
        require(minuteWeight == null || minuteWeight > 0f) {
            "minuteWeight must be positive when provided, but was $minuteWeight."
        }
        require(
            columnOrder.size == DateTimePickerColumn.entries.size &&
                    columnOrder.toSet() == DateTimePickerColumn.entries.toSet()
        ) {
            "DateTimePickerLayout.columnOrder must contain each of " +
                    "${DateTimePickerColumn.entries} exactly once, but was $columnOrder."
        }
    }

    public fun copy(
        yearWeight: Float? = this.yearWeight,
        monthWeight: Float? = this.monthWeight,
        dayWeight: Float? = this.dayWeight,
        hourWeight: Float? = this.hourWeight,
        minuteWeight: Float? = this.minuteWeight,
        columnOrder: ImmutableList<DateTimePickerColumn> = this.columnOrder
    ): DateTimePickerLayout = DateTimePickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        dayWeight = dayWeight,
        hourWeight = hourWeight,
        minuteWeight = minuteWeight,
        columnOrder = columnOrder
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DateTimePickerLayout) return false
        return yearWeight == other.yearWeight &&
                monthWeight == other.monthWeight &&
                dayWeight == other.dayWeight &&
                hourWeight == other.hourWeight &&
                minuteWeight == other.minuteWeight &&
                columnOrder == other.columnOrder
    }

    override fun hashCode(): Int {
        var result = yearWeight?.hashCode() ?: 0
        result = 31 * result + (monthWeight?.hashCode() ?: 0)
        result = 31 * result + (dayWeight?.hashCode() ?: 0)
        result = 31 * result + (hourWeight?.hashCode() ?: 0)
        result = 31 * result + (minuteWeight?.hashCode() ?: 0)
        result = 31 * result + columnOrder.hashCode()
        return result
    }

    override fun toString(): String =
        "DateTimePickerLayout(yearWeight=$yearWeight, monthWeight=$monthWeight, " +
                "dayWeight=$dayWeight, hourWeight=$hourWeight, minuteWeight=$minuteWeight, " +
                "columnOrder=$columnOrder)"
}

internal fun dateTimeFromParts(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int
): LocalDateTime {
    require(year in 1000..9999) { "year must be in range [1000, 9999], but was $year" }
    require(month in 1..12) { "month must be in range [1, 12], but was $month" }
    require(day >= 1) { "day must be greater than or equal to 1, but was $day" }
    require(hour in 0..23) { "hour must be in range [0, 23], but was $hour" }
    require(minute in 0..59) { "minute must be in range [0, 59], but was $minute" }
    return LocalDateTime(
        year = year,
        month = month,
        day = day.coerceAtMost(daysInMonth(year, month)),
        hour = hour,
        minute = minute
    )
}

private fun List<Int>.requireIntItems(name: String, range: IntRange) {
    require(isNotEmpty()) { "$name must not be empty." }
    require(distinct().size == size) { "$name must not contain duplicate values." }
    val invalid = filterNot { it in range }.distinct()
    require(invalid.isEmpty()) {
        "$name must contain only values in range [${range.first}, ${range.last}]. " +
                "Invalid values: $invalid"
    }
}

private fun minimumMaxDayFor(yearItems: List<Int>, monthItems: List<Int>): Int =
    monthItems.minOf { month ->
        when (month) {
            2 -> if (yearItems.any { daysInMonth(it, month) == 28 }) 28 else 29
            4, 6, 9, 11 -> 30
            else -> 31
        }
    }

private fun LocalDateTime.toCivilMinuteOrdinal(): Long =
    date.toEpochDays().toLong() * MINUTES_PER_DAY + hour * MINUTES_PER_HOUR + minute

private fun List<Int>.lastIndexAtOrBefore(target: Int): Int {
    val index = binarySearch(target)
    return if (index >= 0) index else (-index - 1) - 1
}

private fun List<Int>.firstIndexAtOrAfter(target: Int): Int {
    val index = binarySearch(target)
    return if (index >= 0) index else -index - 1
}

private const val MINUTES_PER_DAY: Long = 24L * MINUTES_PER_HOUR
