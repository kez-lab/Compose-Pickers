package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kezlab.compose.pickers.date.DateRange
import io.github.kezlab.compose.pickers.time.TimePeriod
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

class PublicConfigValueSemanticsTest {

    @Test
    fun dateRange_copyEqualsHashCodeToString() {
        val original = DateRange(
            startDate = LocalDate(2026, 5, 1),
            endDate = LocalDate(2026, 5, 10)
        )
        val same = original.copy()
        val changed = original.copy(endDate = LocalDate(2026, 5, 15))

        assertEquals(original, same)
        assertEquals(original.hashCode(), same.hashCode())
        assertNotEquals(original, changed)
        assertTrue(original.toString().contains("DateRange("))
    }

    @Test
    fun constraints_copyEqualsHashCodeToString() {
        val time = TimePickerConstraints(minTime = LocalTime(9, 0), maxTime = LocalTime(18, 0))
        assertEquals(time, time.copy())
        assertEquals(time.hashCode(), time.copy().hashCode())
        assertNotEquals(time, time.copy(maxTime = LocalTime(17, 0)))
        assertTrue(time.toString().contains("TimePickerConstraints("))

        val date = DatePickerConstraints(minDate = LocalDate(2026, 1, 1), maxDate = LocalDate(2026, 12, 31))
        assertEquals(date, date.copy())
        assertEquals(date.hashCode(), date.copy().hashCode())
        assertNotEquals(date, date.copy(minDate = LocalDate(2026, 2, 1)))
        assertTrue(date.toString().contains("DatePickerConstraints("))

        val ym = YearMonthPickerConstraints(minYearMonth = YearMonth(2026, 1), maxYearMonth = YearMonth(2026, 12))
        assertEquals(ym, ym.copy())
        assertEquals(ym.hashCode(), ym.copy().hashCode())
        assertNotEquals(ym, ym.copy(maxYearMonth = YearMonth(2026, 6)))
        assertTrue(ym.toString().contains("YearMonthPickerConstraints("))

        val duration = DurationPickerConstraints(minDuration = 15.minutes, maxDuration = 2.hours)
        assertEquals(duration, duration.copy())
        assertEquals(duration.hashCode(), duration.copy().hashCode())
        assertNotEquals(duration, duration.copy(minDuration = 30.minutes))
        assertTrue(duration.toString().contains("DurationPickerConstraints("))

        val dateTime = DateTimePickerConstraints(
            minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
            maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
        )
        assertEquals(dateTime, dateTime.copy())
        assertEquals(dateTime.hashCode(), dateTime.copy().hashCode())
        assertNotEquals(dateTime, dateTime.copy(maxDateTime = LocalDateTime(2026, 3, 1, 1, 0)))
        assertTrue(dateTime.toString().contains("DateTimePickerConstraints("))
    }

    @Test
    fun items_copyEqualsHashCodeToString() {
        val timeItems = TimePickerItems(
            minuteItems = listOf(0, 15, 30, 45),
            hour24Items = (0..23).toList(),
            hour12Items = (1..12).toList(),
            periodItems = listOf(TimePeriod.AM, TimePeriod.PM)
        )
        assertEquals(timeItems, timeItems.copy())
        assertEquals(timeItems.hashCode(), timeItems.copy().hashCode())
        assertNotEquals(timeItems, timeItems.copy(minuteItems = listOf(0, 30)))
        assertTrue(timeItems.toString().contains("TimePickerItems("))

        val dateItems = DatePickerItems(
            yearItems = listOf(2025, 2026),
            monthItems = (1..12).toList(),
            dayItems = (1..31).toList()
        )
        assertEquals(dateItems, dateItems.copy())
        assertEquals(dateItems.hashCode(), dateItems.copy().hashCode())
        assertNotEquals(dateItems, dateItems.copy(yearItems = listOf(2026)))
        assertTrue(dateItems.toString().contains("DatePickerItems("))

        val ymItems = YearMonthPickerItems(
            yearItems = listOf(2025, 2026),
            monthItems = (1..12).toList()
        )
        assertEquals(ymItems, ymItems.copy())
        assertEquals(ymItems.hashCode(), ymItems.copy().hashCode())
        assertNotEquals(ymItems, ymItems.copy(monthItems = listOf(1, 2, 3)))
        assertTrue(ymItems.toString().contains("YearMonthPickerItems("))

        val durationItems = DurationPickerItems(
            hourItems = (0..5).toList(),
            minuteItems = listOf(0, 15, 30, 45)
        )
        assertEquals(durationItems, durationItems.copy())
        assertEquals(durationItems.hashCode(), durationItems.copy().hashCode())
        assertNotEquals(durationItems, durationItems.copy(hourItems = listOf(0, 1)))
        assertTrue(durationItems.toString().contains("DurationPickerItems("))

        val dateTimeItems = DateTimePickerItems(
            yearItems = listOf(2026),
            monthItems = listOf(2, 3),
            dayItems = (1..31).toList(),
            hourItems = (0..23).toList(),
            minuteItems = listOf(0, 30)
        )
        assertEquals(dateTimeItems, dateTimeItems.copy())
        assertEquals(dateTimeItems.hashCode(), dateTimeItems.copy().hashCode())
        assertNotEquals(dateTimeItems, dateTimeItems.copy(minuteItems = listOf(0)))
        assertTrue(dateTimeItems.toString().contains("DateTimePickerItems("))
    }

    @Test
    fun formats_copyEqualsHashCodeToString() {
        val intFmt = PickerItemFormat<Int>(itemText = { "$it" })
        val otherIntFmt = PickerItemFormat<Int>(itemText = { "#$it" })
        val periodFmt = PickerItemFormat<TimePeriod>(itemText = { it.name })

        assertEquals(intFmt, intFmt.copy())
        assertEquals(intFmt.hashCode(), intFmt.copy().hashCode())
        assertNotEquals(intFmt, otherIntFmt)
        assertTrue(intFmt.toString().contains("PickerItemFormat("))

        val timeFmt = TimePickerFormat(hour = intFmt, minute = intFmt, period = periodFmt)
        assertEquals(timeFmt, timeFmt.copy())
        assertEquals(timeFmt.hashCode(), timeFmt.copy().hashCode())
        assertNotEquals(timeFmt, timeFmt.copy(hour = otherIntFmt))
        assertTrue(timeFmt.toString().contains("TimePickerFormat("))

        val dateFmt = DatePickerFormat(year = intFmt, month = intFmt, day = intFmt)
        assertEquals(dateFmt, dateFmt.copy())
        assertEquals(dateFmt.hashCode(), dateFmt.copy().hashCode())
        assertNotEquals(dateFmt, dateFmt.copy(day = otherIntFmt))
        assertTrue(dateFmt.toString().contains("DatePickerFormat("))

        val ymFmt = YearMonthPickerFormat(year = intFmt, month = intFmt)
        assertEquals(ymFmt, ymFmt.copy())
        assertEquals(ymFmt.hashCode(), ymFmt.copy().hashCode())
        assertNotEquals(ymFmt, ymFmt.copy(month = otherIntFmt))
        assertTrue(ymFmt.toString().contains("YearMonthPickerFormat("))

        val durationFmt = DurationPickerFormat(hour = intFmt, minute = intFmt)
        assertEquals(durationFmt, durationFmt.copy())
        assertEquals(durationFmt.hashCode(), durationFmt.copy().hashCode())
        assertNotEquals(durationFmt, durationFmt.copy(minute = otherIntFmt))
        assertTrue(durationFmt.toString().contains("DurationPickerFormat("))

        val dateTimeFmt = DateTimePickerFormat(
            year = intFmt,
            month = intFmt,
            day = intFmt,
            hour = intFmt,
            minute = intFmt
        )
        assertEquals(dateTimeFmt, dateTimeFmt.copy())
        assertEquals(dateTimeFmt.hashCode(), dateTimeFmt.copy().hashCode())
        assertNotEquals(dateTimeFmt, dateTimeFmt.copy(hour = otherIntFmt))
        assertTrue(dateTimeFmt.toString().contains("DateTimePickerFormat("))
    }

    @Test
    fun semantics_copyEqualsHashCodeToString() {
        val base = PickerSemantics(pickerLabel = "Hour")
        val other = base.copy(pickerLabel = "Minute")
        assertEquals(base, base.copy())
        assertEquals(base.hashCode(), base.copy().hashCode())
        assertNotEquals(base, other)
        assertTrue(base.toString().contains("PickerSemantics("))

        val timeSem = TimePickerSemantics(hour = base, minute = other, period = base)
        assertEquals(timeSem, timeSem.copy())
        assertEquals(timeSem.hashCode(), timeSem.copy().hashCode())
        assertNotEquals(timeSem, timeSem.copy(period = other))
        assertTrue(timeSem.toString().contains("TimePickerSemantics("))

        val dateSem = DatePickerSemantics(year = base, month = base, day = base)
        assertEquals(dateSem, dateSem.copy())
        assertEquals(dateSem.hashCode(), dateSem.copy().hashCode())
        assertNotEquals(dateSem, dateSem.copy(day = other))
        assertTrue(dateSem.toString().contains("DatePickerSemantics("))

        val rangeSem = DateRangePickerSemantics(start = dateSem, end = dateSem)
        assertEquals(rangeSem, rangeSem.copy())
        assertEquals(rangeSem.hashCode(), rangeSem.copy().hashCode())
        assertNotEquals(rangeSem, rangeSem.copy(end = dateSem.copy(year = other)))
        assertTrue(rangeSem.toString().contains("DateRangePickerSemantics("))

        val ymSem = YearMonthPickerSemantics(year = base, month = base)
        assertEquals(ymSem, ymSem.copy())
        assertEquals(ymSem.hashCode(), ymSem.copy().hashCode())
        assertNotEquals(ymSem, ymSem.copy(month = other))
        assertTrue(ymSem.toString().contains("YearMonthPickerSemantics("))

        val durationSem = DurationPickerSemantics(hour = base, minute = base)
        assertEquals(durationSem, durationSem.copy())
        assertEquals(durationSem.hashCode(), durationSem.copy().hashCode())
        assertNotEquals(durationSem, durationSem.copy(minute = other))
        assertTrue(durationSem.toString().contains("DurationPickerSemantics("))

        val dateTimeSem = DateTimePickerSemantics(
            year = base,
            month = base,
            day = base,
            hour = base,
            minute = base
        )
        assertEquals(dateTimeSem, dateTimeSem.copy())
        assertEquals(dateTimeSem.hashCode(), dateTimeSem.copy().hashCode())
        assertNotEquals(dateTimeSem, dateTimeSem.copy(minute = other))
        assertTrue(dateTimeSem.toString().contains("DateTimePickerSemantics("))
    }

    @Test
    fun styleAndLayout_copyEqualsHashCodeToString() {
        val colors = PickerColors(
            dividerColor = Color.Gray,
            selectedItemBackgroundColor = Color.LightGray,
            textColor = Color.DarkGray,
            selectedTextColor = Color.Black
        )
        assertEquals(colors, colors.copy())
        assertEquals(colors.hashCode(), colors.copy().hashCode())
        assertNotEquals(colors, colors.copy(textColor = Color.Blue))
        assertTrue(colors.toString().contains("PickerColors("))

        val textStyles = PickerTextStyles(
            textStyle = TextStyle(fontSize = 14.sp),
            selectedTextStyle = TextStyle(fontSize = 18.sp)
        )
        assertEquals(textStyles, textStyles.copy())
        assertEquals(textStyles.hashCode(), textStyles.copy().hashCode())
        assertNotEquals(textStyles, textStyles.copy(textStyle = TextStyle(fontSize = 12.sp)))
        assertTrue(textStyles.toString().contains("PickerTextStyles("))

        val fraction = PickerDividerWidth.Fraction(0.5f)
        assertEquals(fraction, fraction.copy())
        assertEquals(fraction.hashCode(), fraction.copy().hashCode())
        assertNotEquals(fraction, fraction.copy(fraction = 0.8f))
        assertTrue(fraction.toString().contains("Fraction("))

        val fixed = PickerDividerWidth.Fixed(48.dp)
        assertEquals(fixed, fixed.copy())
        assertEquals(fixed.hashCode(), fixed.copy().hashCode())
        assertNotEquals(fixed, fixed.copy(width = 64.dp))
        assertTrue(fixed.toString().contains("Fixed("))

        val style = PickerStyle(
            visibleItemsCount = 3,
            colors = colors,
            textStyles = textStyles,
            selectedItemBackgroundShape = RoundedCornerShape(8.dp),
            itemPadding = PaddingValues(8.dp),
            fadingEdgeGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
            horizontalAlignment = Alignment.CenterHorizontally,
            dividerThickness = 1.dp,
            dividerShape = RoundedCornerShape(0.dp),
            dividerWidth = fraction,
            isDividerVisible = true
        )
        assertEquals(style, style.copy())
        assertEquals(style.hashCode(), style.copy().hashCode())
        assertNotEquals(style, style.copy(visibleItemsCount = 5))
        assertNotEquals(style, style.copy(wheelCurvature = 0.5f))
        assertEquals(0f, style.wheelCurvature)
        assertTrue(style.toString().contains("PickerStyle("))
        assertTrue(style.toString().contains("wheelCurvature=0.0"))

        val indicator = PickerSelectionIndicator(
            color = Color.Gray,
            thickness = 1.dp,
            shape = RoundedCornerShape(0.dp),
            horizontalInset = 8.dp,
            isVisible = true
        )
        assertEquals(indicator, indicator.copy())
        assertEquals(indicator.hashCode(), indicator.copy().hashCode())
        assertNotEquals(indicator, indicator.copy(isVisible = false))
        assertNotEquals(indicator, indicator.copy(backgroundMode = PickerSelectionBackgroundMode.SHARED))
        assertEquals(PickerSelectionBackgroundMode.AUTO, indicator.backgroundMode)
        assertTrue(indicator.toString().contains("PickerSelectionIndicator("))
        assertTrue(indicator.toString().contains("backgroundMode=AUTO"))

        val timeLayout = TimePickerLayout(periodWeight = 1f, hourWeight = 1f, minuteWeight = 1f)
        assertEquals(timeLayout, timeLayout.copy())
        assertEquals(timeLayout.hashCode(), timeLayout.copy().hashCode())
        assertNotEquals(timeLayout, timeLayout.copy(hourWeight = 2f))
        assertTrue(timeLayout.toString().contains("TimePickerLayout("))

        val dateLayout = DatePickerLayout(yearWeight = 1f, monthWeight = 1f, dayWeight = 1f)
        assertEquals(dateLayout, dateLayout.copy())
        assertEquals(dateLayout.hashCode(), dateLayout.copy().hashCode())
        assertNotEquals(dateLayout, dateLayout.copy(yearWeight = 2f))
        assertTrue(dateLayout.toString().contains("DatePickerLayout("))

        val ymLayout = YearMonthPickerLayout(yearWeight = 1f, monthWeight = 1f)
        assertEquals(ymLayout, ymLayout.copy())
        assertEquals(ymLayout.hashCode(), ymLayout.copy().hashCode())
        assertNotEquals(ymLayout, ymLayout.copy(monthWeight = 2f))
        assertTrue(ymLayout.toString().contains("YearMonthPickerLayout("))

        val durationLayout = DurationPickerLayout(
            hourWeight = 1f,
            minuteWeight = 1f,
            columnOrder = persistentListOf(DurationPickerColumn.HOUR, DurationPickerColumn.MINUTE)
        )
        assertEquals(durationLayout, durationLayout.copy())
        assertEquals(durationLayout.hashCode(), durationLayout.copy().hashCode())
        assertNotEquals(durationLayout, durationLayout.copy(hourWeight = 2f))
        assertTrue(durationLayout.toString().contains("DurationPickerLayout("))

        val dateTimeLayout = DateTimePickerLayout(
            yearWeight = 1.4f,
            monthWeight = 0.9f,
            dayWeight = 0.9f,
            hourWeight = 0.9f,
            minuteWeight = 0.9f,
            columnOrder = persistentListOf(
                DateTimePickerColumn.YEAR,
                DateTimePickerColumn.MONTH,
                DateTimePickerColumn.DAY,
                DateTimePickerColumn.HOUR,
                DateTimePickerColumn.MINUTE
            )
        )
        assertEquals(dateTimeLayout, dateTimeLayout.copy())
        assertEquals(dateTimeLayout.hashCode(), dateTimeLayout.copy().hashCode())
        assertNotEquals(dateTimeLayout, dateTimeLayout.copy(yearWeight = 2f))
        assertTrue(dateTimeLayout.toString().contains("DateTimePickerLayout("))
    }
}
