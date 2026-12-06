package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.kezlab.compose.pickers.time.TimePeriod
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import kotlin.time.Duration

private const val DISABLED_CONTENT_ALPHA: Float = 0.38f
private const val DISABLED_CONTAINER_ALPHA: Float = 0.12f
private const val DEFAULT_INTEGER_ITEM_HEIGHT_PROBE_TEXT = "0123456789"
private const val DEFAULT_PERIOD_ITEM_HEIGHT_PROBE_TEXT = "AMPM"
private val DEFAULT_DURATION_HOUR_ITEMS = (0..23).toList()

/** Year values offered by the default year column (1000-9999). */
private val YEAR_RANGE = (1000..9999).toList()

/** Month numbers offered by the default month column (1-12). */
private val MONTH_RANGE = (1..12).toList()

/** Day-of-month values offered by the default day column (1-31). */
private val DAY_RANGE = (1..31).toList()

/** Hour values offered by the default 24-hour column (0-23). */
private val HOUR24_RANGE = (0..23).toList()

/** Hour values offered by the default 12-hour column (1-12). */
private val HOUR12_RANGE = (1..12).toList()

/** Minute values offered by the default minute column (0-59). */
private val MINUTE_RANGE = (0..59).toList()

private val DefaultIntegerItemText: (Int) -> String = { it.toString() }
private val DefaultPeriodItemText: (TimePeriod) -> String = { it.name }

internal fun defaultPickerItemHeightProbeText(itemText: Any): String? = when {
    itemText === DefaultIntegerItemText -> DEFAULT_INTEGER_ITEM_HEIGHT_PROBE_TEXT
    itemText === DefaultPeriodItemText -> DEFAULT_PERIOD_ITEM_HEIGHT_PROBE_TEXT
    else -> null
}

/**
 * Contains default values and factory methods for creating Picker styles.
 * Follows Material3 component design patterns.
 */
public object PickerDefaults {

    /**
     * Default number of visible items in the picker.
     * Must be an odd number for proper center alignment.
     */
    public const val VisibleItemsCount: Int = 3

    /**
     * Default padding around each item.
     */
    public val ItemPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 14.dp)

    /**
     * Default thickness of the dividers.
     */
    public val DividerThickness: Dp = 1.dp

    /**
     * Default spacing between pickers in composite components (e.g., TimePicker, DatePicker).
     */
    public val SpacingBetweenPickers: Dp = 0.dp

    /**
     * Default shape for the selected item background.
     */
    public val SelectedItemBackgroundShape: Shape = RoundedCornerShape(12.dp)

    /**
     * Default semantics action label for selecting the previous picker item.
     */
    public const val PreviousItemActionLabel: String = "Select previous item"

    /**
     * Default semantics action label for selecting the next picker item.
     */
    public const val NextItemActionLabel: String = "Select next item"

    /**
     * Default shape for the dividers.
     */
    public val DividerShape: Shape = RoundedCornerShape(10.dp)

    /**
     * Default width of the selection dividers. Defaults to filling the picker column width.
     */
    public val DividerWidth: PickerDividerWidth = PickerDividerWidth.Fill

    /**
     * Default horizontal inset applied to each side of a composite picker's selection indicator band.
     */
    public val SelectionIndicatorHorizontalInset: Dp = 0.dp

    /**
     * Default wheel curvature factor (`0f` = flat, `1f` = maximum 3D perspective curvature).
     */
    public const val WheelCurvature: Float = 0f

    /**
     * Creates a [PickerColors] with the provided colors.
     *
     * @param dividerColor The color of the dividers.
     * @param selectedItemBackgroundColor The background color of the selected item area.
     * @param textColor The color of unselected item text.
     * @param selectedTextColor The color of the selected item text.
     * @param disabledDividerColor The divider color used when the picker is disabled.
     * @param disabledSelectedItemBackgroundColor The selected item background color used when the picker is disabled.
     * @param disabledTextColor The unselected item text color used when the picker is disabled.
     * @param disabledSelectedTextColor The selected item text color used when the picker is disabled.
     * @return A [PickerColors] instance with the specified colors.
     */
    @Composable
    public fun colors(
        dividerColor: Color = LocalContentColor.current.copy(alpha = 0.2f),
        selectedItemBackgroundColor: Color = Color.Transparent,
        textColor: Color = LocalContentColor.current.copy(alpha = 0.7f),
        selectedTextColor: Color = LocalContentColor.current,
        disabledDividerColor: Color = dividerColor.copy(alpha = dividerColor.alpha * DISABLED_CONTAINER_ALPHA),
        disabledSelectedItemBackgroundColor: Color = selectedItemBackgroundColor.copy(
            alpha = selectedItemBackgroundColor.alpha * DISABLED_CONTAINER_ALPHA
        ),
        disabledTextColor: Color = textColor.copy(alpha = textColor.alpha * DISABLED_CONTENT_ALPHA),
        disabledSelectedTextColor: Color = selectedTextColor.copy(
            alpha = selectedTextColor.alpha * DISABLED_CONTENT_ALPHA
        )
    ): PickerColors = PickerColors(
        dividerColor = dividerColor,
        selectedItemBackgroundColor = selectedItemBackgroundColor,
        textColor = textColor,
        selectedTextColor = selectedTextColor,
        disabledDividerColor = disabledDividerColor,
        disabledSelectedItemBackgroundColor = disabledSelectedItemBackgroundColor,
        disabledTextColor = disabledTextColor,
        disabledSelectedTextColor = disabledSelectedTextColor
    )

    /**
     * Creates a [PickerTextStyles] with the provided text styles.
     *
     * @param textStyle The style of the text for unselected items.
     * @param selectedTextStyle The style of the text for the selected item.
     * @return A [PickerTextStyles] instance with the specified styles.
     */
    @Composable
    public fun textStyles(
        textStyle: TextStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
        selectedTextStyle: TextStyle = LocalTextStyle.current.copy(fontSize = 22.sp)
    ): PickerTextStyles = PickerTextStyles(
        textStyle = textStyle,
        selectedTextStyle = selectedTextStyle
    )

    /**
     * Creates a [PickerStyle] that groups picker visual and layout styling.
     *
     * @param visibleItemsCount The number of items visible at once. Must be a positive odd number.
     * @param colors The colors used by the picker.
     * @param textStyles The text styles used by the picker.
     * @param selectedItemBackgroundShape The shape of the selected item background.
     * @param itemPadding The padding around each item.
     * @param fadingEdgeGradient The gradient used for fading edges.
     * @param horizontalAlignment The horizontal alignment of items.
     * @param dividerThickness The thickness of the selection dividers.
     * @param dividerShape The shape of the selection dividers.
     * @param dividerWidth The width of the selection dividers. Use [PickerDividerWidth.Fill] for the
     * full column width, [PickerDividerWidth.Fraction] for a fraction of it, or
     * [PickerDividerWidth.Fixed] for an absolute width.
     * @param isDividerVisible Whether selection dividers are visible.
     * @param hapticFeedbackEnabled Whether haptic tick feedback is performed when user interaction
     * moves the centered item to a different item.
     * @param wheelCurvature Controls subtle 3D wheel perspective curvature in `0f..1f`. `0f`
     * renders a flat wheel (default); higher values tilt and subtly scale non-centered rows as
     * they recede along a vertical cylinder.
     * @return A [PickerStyle] instance with the specified styling.
     * @throws IllegalArgumentException if [wheelCurvature] is not a finite value in `0f..1f`.
     */
    @Composable
    public fun style(
        visibleItemsCount: Int = VisibleItemsCount,
        colors: PickerColors = PickerDefaults.colors(),
        textStyles: PickerTextStyles = PickerDefaults.textStyles(),
        selectedItemBackgroundShape: Shape = SelectedItemBackgroundShape,
        itemPadding: PaddingValues = ItemPadding,
        fadingEdgeGradient: Brush = fadingEdgeGradient(),
        horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
        dividerThickness: Dp = DividerThickness,
        dividerShape: Shape = DividerShape,
        dividerWidth: PickerDividerWidth = DividerWidth,
        isDividerVisible: Boolean = true,
        hapticFeedbackEnabled: Boolean = true,
        wheelCurvature: Float = WheelCurvature
    ): PickerStyle = PickerStyle(
        visibleItemsCount = visibleItemsCount,
        colors = colors,
        textStyles = textStyles,
        selectedItemBackgroundShape = selectedItemBackgroundShape,
        itemPadding = itemPadding,
        fadingEdgeGradient = fadingEdgeGradient,
        horizontalAlignment = horizontalAlignment,
        dividerThickness = dividerThickness,
        dividerShape = dividerShape,
        dividerWidth = dividerWidth,
        isDividerVisible = isDividerVisible,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        wheelCurvature = wheelCurvature
    )

    /**
     * Creates an iOS/Cupertino-inspired [PickerStyle] preset with a subtle rounded selection
     * highlight bar, dividerless presentation, crisp typography contrast, haptic detents, and
     * gentle 3D wheel perspective curvature.
     *
     * Colors adapt automatically to the host [LocalContentColor], working in both light and dark
     * themes across Android, iOS, Desktop, and Web.
     *
     * @param visibleItemsCount The number of items visible at once. Defaults to `5`.
     * @param colors The colors used by the picker. Defaults to a translucent selection pill and
     * high-contrast centered text.
     * @param textStyles The text styles used by the picker.
     * @param selectedItemBackgroundShape The shape of the centered selection pill.
     * @param itemPadding The padding around each item.
     * @param fadingEdgeGradient The gradient used for fading edges.
     * @param horizontalAlignment The horizontal alignment of items.
     * @param isDividerVisible Whether selection dividers are visible. Defaults to `false`.
     * @param hapticFeedbackEnabled Whether haptic tick feedback is enabled. Defaults to `true`.
     * @param wheelCurvature 3D wheel perspective curvature factor in `0f..1f`. Defaults to `0.5f`.
     * @return A Cupertino-styled [PickerStyle] instance.
     * @throws IllegalArgumentException if [wheelCurvature] is not a finite value in `0f..1f`.
     */
    @Composable
    public fun cupertinoStyle(
        visibleItemsCount: Int = 5,
        colors: PickerColors = colors(
            dividerColor = Color.Transparent,
            selectedItemBackgroundColor = LocalContentColor.current.copy(alpha = 0.10f),
            textColor = LocalContentColor.current.copy(alpha = 0.45f),
            selectedTextColor = LocalContentColor.current
        ),
        textStyles: PickerTextStyles = textStyles(
            textStyle = LocalTextStyle.current.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal
            ),
            selectedTextStyle = LocalTextStyle.current.copy(
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium
            )
        ),
        selectedItemBackgroundShape: Shape = RoundedCornerShape(10.dp),
        itemPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        fadingEdgeGradient: Brush = fadingEdgeGradient(),
        horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
        isDividerVisible: Boolean = false,
        hapticFeedbackEnabled: Boolean = true,
        wheelCurvature: Float = 0.5f
    ): PickerStyle = style(
        visibleItemsCount = visibleItemsCount,
        colors = colors,
        textStyles = textStyles,
        selectedItemBackgroundShape = selectedItemBackgroundShape,
        itemPadding = itemPadding,
        fadingEdgeGradient = fadingEdgeGradient,
        horizontalAlignment = horizontalAlignment,
        isDividerVisible = isDividerVisible,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        wheelCurvature = wheelCurvature
    )

    /**
     * Creates a Material 3 [PickerStyle] preset using the host [MaterialTheme.colorScheme] and
     * [MaterialTheme.typography], with a tonal `primaryContainer` selection highlight and clean
     * contrast in both light and dark themes.
     *
     * @param visibleItemsCount The number of items visible at once. Defaults to [VisibleItemsCount].
     * @param colors The colors used by the picker. Defaults to `primaryContainer` selection
     * highlight with `onPrimaryContainer` selected text and `onSurfaceVariant` unselected text.
     * @param textStyles The text styles used by the picker. Defaults to `titleMedium` for
     * unselected items and `titleLarge` for the selected item.
     * @param selectedItemBackgroundShape The shape of the tonal selection container.
     * @param itemPadding The padding around each item.
     * @param fadingEdgeGradient The gradient used for fading edges.
     * @param horizontalAlignment The horizontal alignment of items.
     * @param isDividerVisible Whether selection dividers are visible. Defaults to `false`.
     * @param hapticFeedbackEnabled Whether haptic tick feedback is enabled. Defaults to `true`.
     * @param wheelCurvature 3D wheel perspective curvature factor in `0f..1f`. Defaults to `0f`.
     * @return A Material 3 styled [PickerStyle] instance.
     * @throws IllegalArgumentException if [wheelCurvature] is not a finite value in `0f..1f`.
     */
    @Composable
    public fun material3Style(
        visibleItemsCount: Int = VisibleItemsCount,
        colors: PickerColors = colors(
            dividerColor = MaterialTheme.colorScheme.outlineVariant,
            selectedItemBackgroundColor = MaterialTheme.colorScheme.primaryContainer,
            textColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        textStyles: PickerTextStyles = textStyles(
            textStyle = MaterialTheme.typography.titleMedium,
            selectedTextStyle = MaterialTheme.typography.titleLarge
        ),
        selectedItemBackgroundShape: Shape = RoundedCornerShape(16.dp),
        itemPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        fadingEdgeGradient: Brush = fadingEdgeGradient(),
        horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
        isDividerVisible: Boolean = false,
        hapticFeedbackEnabled: Boolean = true,
        wheelCurvature: Float = WheelCurvature
    ): PickerStyle = style(
        visibleItemsCount = visibleItemsCount,
        colors = colors,
        textStyles = textStyles,
        selectedItemBackgroundShape = selectedItemBackgroundShape,
        itemPadding = itemPadding,
        fadingEdgeGradient = fadingEdgeGradient,
        horizontalAlignment = horizontalAlignment,
        isDividerVisible = isDividerVisible,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        wheelCurvature = wheelCurvature
    )

    /**
     * Creates a [PickerSelectionIndicator] for composite pickers (e.g.
     * [io.github.kezlab.compose.pickers.time.TimePicker], [io.github.kezlab.compose.pickers.date.DatePicker]).
     *
     * Composite pickers render a single selection band spanning the whole picker instead of one
     * divider per column, so per-column [PickerStyle] divider settings do not apply to them. The
     * defaults derive from [style] so existing divider customizations carry over.
     *
     * @param style The picker style used to derive default indicator values.
     * @param color The color of the selection band lines.
     * @param thickness The thickness of each selection band line.
     * @param shape The shape of each selection band line.
     * @param horizontalInset The inset applied to each side of the band so it can be narrower than
     * the full picker width while staying centered.
     * @param isVisible Whether the selection band is drawn.
     * @param disabledColor The color of the selection band lines when the composite picker is disabled.
     * @return A [PickerSelectionIndicator] instance with the specified values.
     */
    public fun selectionIndicator(
        style: PickerStyle,
        color: Color = style.colors.dividerColor,
        thickness: Dp = style.dividerThickness,
        shape: Shape = style.dividerShape,
        horizontalInset: Dp = SelectionIndicatorHorizontalInset,
        isVisible: Boolean = style.isDividerVisible,
        disabledColor: Color = style.colors.disabledDividerColor,
        backgroundMode: PickerSelectionBackgroundMode = PickerSelectionBackgroundMode.AUTO
    ): PickerSelectionIndicator = PickerSelectionIndicator(
        color = color,
        thickness = thickness,
        shape = shape,
        horizontalInset = horizontalInset,
        isVisible = isVisible,
        disabledColor = disabledColor,
        backgroundMode = backgroundMode
    )

    /**
     * Creates a [PickerSelectionIndicator] without requiring a [PickerStyle].
     *
     * Use this overload when only the composite selection band itself should be customized, for
     * example `PickerDefaults.selectionIndicator(horizontalInset = 16.dp)`. Use the [style]-based
     * overload when a custom [PickerStyle] should drive indicator defaults.
     *
     * @param color The color of the selection band lines.
     * @param thickness The thickness of each selection band line.
     * @param shape The shape of each selection band line.
     * @param horizontalInset The inset applied to each side of the band so it can be narrower than
     * the full picker width while staying centered.
     * @param isVisible Whether the selection band is drawn.
     * @param disabledColor The color of the selection band lines when the composite picker is disabled.
     * @return A [PickerSelectionIndicator] instance with the specified values.
     */
    @Composable
    public fun selectionIndicator(
        color: Color = LocalContentColor.current.copy(alpha = 0.2f),
        thickness: Dp = DividerThickness,
        shape: Shape = DividerShape,
        horizontalInset: Dp = SelectionIndicatorHorizontalInset,
        isVisible: Boolean = true,
        disabledColor: Color = color.copy(alpha = color.alpha * DISABLED_CONTAINER_ALPHA),
        backgroundMode: PickerSelectionBackgroundMode = PickerSelectionBackgroundMode.AUTO
    ): PickerSelectionIndicator = PickerSelectionIndicator(
        color = color,
        thickness = thickness,
        shape = shape,
        horizontalInset = horizontalInset,
        isVisible = isVisible,
        disabledColor = disabledColor,
        backgroundMode = backgroundMode
    )

    /**
     * Creates layout options for [io.github.kezlab.compose.pickers.time.TimePicker] columns.
     *
     * Pass `null` for a column weight when [io.github.kezlab.compose.pickers.time.TimePicker] should use
     * `pickerModifier` to define that column width instead of filling weighted row space.
     *
     * @param periodWeight The AM/PM column weight in 12-hour mode.
     * @param hourWeight The hour column weight.
     * @param minuteWeight The minute column weight.
     * @param columnOrder The visual column order. Must contain every [TimePickerColumn] exactly
     * once. [TimePickerColumn.PERIOD] is still required in 24-hour mode, but its position is ignored.
     * @return A [TimePickerLayout] instance with the specified column weights.
     */
    public fun timePickerLayout(
        periodWeight: Float? = 1f,
        hourWeight: Float? = 1f,
        minuteWeight: Float? = 1f,
        columnOrder: List<TimePickerColumn> = listOf(
            TimePickerColumn.PERIOD,
            TimePickerColumn.HOUR,
            TimePickerColumn.MINUTE
        )
    ): TimePickerLayout = TimePickerLayout(
        periodWeight = periodWeight,
        hourWeight = hourWeight,
        minuteWeight = minuteWeight,
        columnOrder = columnOrder.toImmutableList()
    )

    /**
     * Creates layout options for [io.github.kezlab.compose.pickers.duration.DurationPicker] columns.
     *
     * @param hourWeight The elapsed-hour column weight.
     * @param minuteWeight The minute-within-hour column weight.
     * @param columnOrder The visual order containing each [DurationPickerColumn] exactly once.
     * @return A [DurationPickerLayout] instance with the specified column weights and order.
     * @throws IllegalArgumentException if a provided weight is not positive or [columnOrder] is invalid.
     */
    public fun durationPickerLayout(
        hourWeight: Float? = 1f,
        minuteWeight: Float? = 1f,
        columnOrder: List<DurationPickerColumn> = listOf(
            DurationPickerColumn.HOUR,
            DurationPickerColumn.MINUTE
        )
    ): DurationPickerLayout = DurationPickerLayout(
        hourWeight = hourWeight,
        minuteWeight = minuteWeight,
        columnOrder = columnOrder.toImmutableList()
    )

    /**
     * Creates layout options for [io.github.kezlab.compose.pickers.date.DatePicker] columns.
     *
     * Pass `null` for a column weight when [io.github.kezlab.compose.pickers.date.DatePicker] should use
     * `pickerModifier` to define that column width instead of filling weighted row space.
     *
     * @param yearWeight The year column weight.
     * @param monthWeight The month column weight.
     * @param dayWeight The day column weight.
     * @param columnOrder The visual column order. Must contain every [DatePickerColumn] exactly once.
     * @return A [DatePickerLayout] instance with the specified column weights.
     */
    public fun datePickerLayout(
        yearWeight: Float? = 1.2f,
        monthWeight: Float? = 0.8f,
        dayWeight: Float? = 0.8f,
        columnOrder: List<DatePickerColumn> = listOf(
            DatePickerColumn.YEAR,
            DatePickerColumn.MONTH,
            DatePickerColumn.DAY
        )
    ): DatePickerLayout = DatePickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        dayWeight = dayWeight,
        columnOrder = columnOrder.toImmutableList()
    )

    /**
     * Creates layout options for [io.github.kezlab.compose.pickers.datetime.DateTimePicker] columns.
     *
     * Pass `null` for a column weight when [io.github.kezlab.compose.pickers.datetime.DateTimePicker]
     * should use `pickerModifier` to define that column width instead of filling weighted row space.
     *
     * @param yearWeight The year column weight.
     * @param monthWeight The month column weight.
     * @param dayWeight The day column weight.
     * @param hourWeight The hour column weight.
     * @param minuteWeight The minute column weight.
     * @param columnOrder The visual column order. Must contain every [DateTimePickerColumn] exactly once.
     * @return A [DateTimePickerLayout] instance with the specified column weights and order.
     */
    public fun dateTimePickerLayout(
        yearWeight: Float? = 1.4f,
        monthWeight: Float? = 0.9f,
        dayWeight: Float? = 0.9f,
        hourWeight: Float? = 0.9f,
        minuteWeight: Float? = 0.9f,
        columnOrder: List<DateTimePickerColumn> = listOf(
            DateTimePickerColumn.YEAR,
            DateTimePickerColumn.MONTH,
            DateTimePickerColumn.DAY,
            DateTimePickerColumn.HOUR,
            DateTimePickerColumn.MINUTE
        )
    ): DateTimePickerLayout = DateTimePickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        dayWeight = dayWeight,
        hourWeight = hourWeight,
        minuteWeight = minuteWeight,
        columnOrder = columnOrder.toImmutableList()
    )

    /**
     * Creates layout options for [io.github.kezlab.compose.pickers.date.YearMonthPicker] columns.
     *
     * Pass `null` for a column weight when [io.github.kezlab.compose.pickers.date.YearMonthPicker] should use
     * `pickerModifier` to define that column width instead of filling weighted row space.
     *
     * @param yearWeight The year column weight.
     * @param monthWeight The month column weight.
     * @param columnOrder The visual column order. Must contain every [YearMonthPickerColumn] exactly once.
     * @return A [YearMonthPickerLayout] instance with the specified column weights.
     */
    public fun yearMonthPickerLayout(
        yearWeight: Float? = 1f,
        monthWeight: Float? = 1f,
        columnOrder: List<YearMonthPickerColumn> = listOf(
            YearMonthPickerColumn.YEAR,
            YearMonthPickerColumn.MONTH
        )
    ): YearMonthPickerLayout = YearMonthPickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        columnOrder = columnOrder.toImmutableList()
    )

    /**
     * Creates semantics configuration for one picker column.
     *
     * Value descriptions are configured with [itemFormat].
     *
     * @param pickerLabel Optional label used as the accessibility prefix for the picker column.
     * @param previousItemActionLabel Accessibility action label for selecting the previous item. Pass null or blank to omit the action.
     * @param nextItemActionLabel Accessibility action label for selecting the next item. Pass null or blank to omit the action.
     * @return A [PickerSemantics] instance with the specified semantics behavior.
     */
    public fun semantics(
        pickerLabel: String? = null,
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): PickerSemantics = PickerSemantics(
        pickerLabel = pickerLabel,
        previousItemActionLabel = previousItemActionLabel,
        nextItemActionLabel = nextItemActionLabel
    )

    /**
     * Creates value formatting for one picker column.
     *
     * @param itemText Text displayed for each item value.
     * @param itemContentDescription Optional accessibility description for each item value. When null,
     * [itemText] is used as the default value description.
     * @return A [PickerItemFormat] instance with the specified value formatters.
     */
    public fun <T : Any> itemFormat(
        itemText: (T) -> String = { it.toString() },
        itemContentDescription: ((T) -> String)? = null
    ): PickerItemFormat<T> = PickerItemFormat(
        itemText = itemText,
        itemContentDescription = itemContentDescription
    )

    /**
     * Creates value formatting for a time picker.
     *
     * @param hourItemText Text displayed for each hour value.
     * @param minuteItemText Text displayed for each minute value.
     * @param periodItemText Text displayed for each AM/PM value.
     * @param hourItemContentDescription Optional accessibility description for each hour value.
     * @param minuteItemContentDescription Optional accessibility description for each minute value.
     * @param periodItemContentDescription Optional accessibility description for each AM/PM value.
     * @return A [TimePickerFormat] instance with the specified value formatters.
     */
    public fun timePickerFormat(
        hourItemText: (Int) -> String = DefaultIntegerItemText,
        minuteItemText: (Int) -> String = DefaultIntegerItemText,
        periodItemText: (TimePeriod) -> String = DefaultPeriodItemText,
        hourItemContentDescription: ((Int) -> String)? = null,
        minuteItemContentDescription: ((Int) -> String)? = null,
        periodItemContentDescription: ((TimePeriod) -> String)? = null
    ): TimePickerFormat = TimePickerFormat(
        hour = itemFormat(
            itemText = hourItemText,
            itemContentDescription = hourItemContentDescription
        ),
        minute = itemFormat(
            itemText = minuteItemText,
            itemContentDescription = minuteItemContentDescription
        ),
        period = itemFormat(
            itemText = periodItemText,
            itemContentDescription = periodItemContentDescription
        )
    )

    /**
     * Creates value formatting for a duration picker.
     *
     * @param hourItemText Text displayed for each elapsed-hour value.
     * @param minuteItemText Text displayed for each minute-within-hour value.
     * @param hourItemContentDescription Optional accessibility description for each hour value.
     * @param minuteItemContentDescription Optional accessibility description for each minute value.
     * @return A [DurationPickerFormat] instance with the specified value formatting.
     */
    public fun durationPickerFormat(
        hourItemText: (Int) -> String = DefaultIntegerItemText,
        minuteItemText: (Int) -> String = DefaultIntegerItemText,
        hourItemContentDescription: ((Int) -> String)? = null,
        minuteItemContentDescription: ((Int) -> String)? = null
    ): DurationPickerFormat = DurationPickerFormat(
        hour = itemFormat(
            itemText = hourItemText,
            itemContentDescription = hourItemContentDescription
        ),
        minute = itemFormat(
            itemText = minuteItemText,
            itemContentDescription = minuteItemContentDescription
        )
    )

    /**
     * Creates value formatting for a date picker.
     *
     * @param yearItemText Text displayed for each year value.
     * @param monthItemText Text displayed for each month value.
     * @param dayItemText Text displayed for each day value.
     * @param yearItemContentDescription Optional accessibility description for each year value.
     * @param monthItemContentDescription Optional accessibility description for each month value.
     * @param dayItemContentDescription Optional accessibility description for each day value.
     * @return A [DatePickerFormat] instance with the specified value formatters.
     */
    public fun datePickerFormat(
        yearItemText: (Int) -> String = DefaultIntegerItemText,
        monthItemText: (Int) -> String = DefaultIntegerItemText,
        dayItemText: (Int) -> String = DefaultIntegerItemText,
        yearItemContentDescription: ((Int) -> String)? = null,
        monthItemContentDescription: ((Int) -> String)? = null,
        dayItemContentDescription: ((Int) -> String)? = null
    ): DatePickerFormat = DatePickerFormat(
        year = itemFormat(
            itemText = yearItemText,
            itemContentDescription = yearItemContentDescription
        ),
        month = itemFormat(
            itemText = monthItemText,
            itemContentDescription = monthItemContentDescription
        ),
        day = itemFormat(
            itemText = dayItemText,
            itemContentDescription = dayItemContentDescription
        )
    )

    /**
     * Creates value formatting for a date-time picker.
     *
     * @param yearItemText Text displayed for each year value.
     * @param monthItemText Text displayed for each month value.
     * @param dayItemText Text displayed for each day value.
     * @param hourItemText Text displayed for each 24-hour clock hour value.
     * @param minuteItemText Text displayed for each minute value.
     * @param yearItemContentDescription Optional accessibility description for each year value.
     * @param monthItemContentDescription Optional accessibility description for each month value.
     * @param dayItemContentDescription Optional accessibility description for each day value.
     * @param hourItemContentDescription Optional accessibility description for each hour value.
     * @param minuteItemContentDescription Optional accessibility description for each minute value.
     * @return A [DateTimePickerFormat] instance with the specified value formatters.
     */
    public fun dateTimePickerFormat(
        yearItemText: (Int) -> String = DefaultIntegerItemText,
        monthItemText: (Int) -> String = DefaultIntegerItemText,
        dayItemText: (Int) -> String = DefaultIntegerItemText,
        hourItemText: (Int) -> String = DefaultIntegerItemText,
        minuteItemText: (Int) -> String = DefaultIntegerItemText,
        yearItemContentDescription: ((Int) -> String)? = null,
        monthItemContentDescription: ((Int) -> String)? = null,
        dayItemContentDescription: ((Int) -> String)? = null,
        hourItemContentDescription: ((Int) -> String)? = null,
        minuteItemContentDescription: ((Int) -> String)? = null
    ): DateTimePickerFormat = DateTimePickerFormat(
        year = itemFormat(
            itemText = yearItemText,
            itemContentDescription = yearItemContentDescription
        ),
        month = itemFormat(
            itemText = monthItemText,
            itemContentDescription = monthItemContentDescription
        ),
        day = itemFormat(
            itemText = dayItemText,
            itemContentDescription = dayItemContentDescription
        ),
        hour = itemFormat(
            itemText = hourItemText,
            itemContentDescription = hourItemContentDescription
        ),
        minute = itemFormat(
            itemText = minuteItemText,
            itemContentDescription = minuteItemContentDescription
        )
    )

    /**
     * Creates value formatting for a year-month picker.
     *
     * @param yearItemText Text displayed for each year value.
     * @param monthItemText Text displayed for each month value.
     * @param yearItemContentDescription Optional accessibility description for each year value.
     * @param monthItemContentDescription Optional accessibility description for each month value.
     * @return A [YearMonthPickerFormat] instance with the specified value formatters.
     */
    public fun yearMonthPickerFormat(
        yearItemText: (Int) -> String = DefaultIntegerItemText,
        monthItemText: (Int) -> String = DefaultIntegerItemText,
        yearItemContentDescription: ((Int) -> String)? = null,
        monthItemContentDescription: ((Int) -> String)? = null
    ): YearMonthPickerFormat = YearMonthPickerFormat(
        year = itemFormat(
            itemText = yearItemText,
            itemContentDescription = yearItemContentDescription
        ),
        month = itemFormat(
            itemText = monthItemText,
            itemContentDescription = monthItemContentDescription
        )
    )

    /**
     * Creates semantics configuration for a time picker.
     *
     * Shared previous/next action labels are applied to all child picker columns. Use
     * [TimePickerSemantics.copy] with [semantics] when one column needs a custom label.
     *
     * @param hourPickerLabel Accessibility label for the hour picker. Pass null to omit the picker label prefix.
     * @param minutePickerLabel Accessibility label for the minute picker. Pass null to omit the picker label prefix.
     * @param periodPickerLabel Accessibility label for the AM/PM picker in 12-hour time. Pass null to omit the picker label prefix.
     * @param previousItemActionLabel Accessibility action label used by child pickers to select the previous item.
     * @param nextItemActionLabel Accessibility action label used by child pickers to select the next item.
     * @return A [TimePickerSemantics] instance with the specified semantics behavior.
     */
    public fun timePickerSemantics(
        hourPickerLabel: String? = "Hour",
        minutePickerLabel: String? = "Minute",
        periodPickerLabel: String? = "AM/PM",
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): TimePickerSemantics = TimePickerSemantics(
        hour = semantics(
            pickerLabel = hourPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        minute = semantics(
            pickerLabel = minutePickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        period = semantics(
            pickerLabel = periodPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        )
    )

    /**
     * Creates accessibility configuration for a duration picker.
     *
     * @param hourPickerLabel Accessibility label for the elapsed-hour column.
     * @param minutePickerLabel Accessibility label for the minute-within-hour column.
     * @param previousItemActionLabel Accessibility action label used to select the previous item.
     * @param nextItemActionLabel Accessibility action label used to select the next item.
     * @return A [DurationPickerSemantics] instance with the specified labels and actions.
     */
    public fun durationPickerSemantics(
        hourPickerLabel: String? = "Hours",
        minutePickerLabel: String? = "Minutes",
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): DurationPickerSemantics = DurationPickerSemantics(
        hour = semantics(
            pickerLabel = hourPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        minute = semantics(
            pickerLabel = minutePickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        )
    )

    /**
     * Creates semantics configuration for a date picker.
     *
     * @param yearPickerLabel Accessibility label for the year picker. Pass null to omit the picker label prefix.
     * @param monthPickerLabel Accessibility label for the month picker. Pass null to omit the picker label prefix.
     * @param dayPickerLabel Accessibility label for the day picker. Pass null to omit the picker label prefix.
     * @param previousItemActionLabel Accessibility action label used by child pickers to select the previous item.
     * @param nextItemActionLabel Accessibility action label used by child pickers to select the next item.
     * @return A [DatePickerSemantics] instance with the specified semantics behavior.
     */
    public fun datePickerSemantics(
        yearPickerLabel: String? = "Year",
        monthPickerLabel: String? = "Month",
        dayPickerLabel: String? = "Day",
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): DatePickerSemantics = DatePickerSemantics(
        year = semantics(
            pickerLabel = yearPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        month = semantics(
            pickerLabel = monthPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        day = semantics(
            pickerLabel = dayPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        )
    )

    /**
     * Creates semantics configuration for a date-time picker.
     *
     * @param yearPickerLabel Accessibility label for the year column. Pass null to omit the picker label prefix.
     * @param monthPickerLabel Accessibility label for the month column. Pass null to omit the picker label prefix.
     * @param dayPickerLabel Accessibility label for the day column. Pass null to omit the picker label prefix.
     * @param hourPickerLabel Accessibility label for the hour column. Pass null to omit the picker label prefix.
     * @param minutePickerLabel Accessibility label for the minute column. Pass null to omit the picker label prefix.
     * @param previousItemActionLabel Accessibility action label used by child pickers to select the previous item.
     * @param nextItemActionLabel Accessibility action label used by child pickers to select the next item.
     * @return A [DateTimePickerSemantics] instance with the specified semantics behavior.
     */
    public fun dateTimePickerSemantics(
        yearPickerLabel: String? = "Year",
        monthPickerLabel: String? = "Month",
        dayPickerLabel: String? = "Day",
        hourPickerLabel: String? = "Hour",
        minutePickerLabel: String? = "Minute",
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): DateTimePickerSemantics = DateTimePickerSemantics(
        year = semantics(
            pickerLabel = yearPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        month = semantics(
            pickerLabel = monthPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        day = semantics(
            pickerLabel = dayPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        hour = semantics(
            pickerLabel = hourPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        minute = semantics(
            pickerLabel = minutePickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        )
    )

    /**
     * Creates semantics configuration for a date range picker.
     *
     * @param start Accessibility configuration for the start date picker.
     * @param end Accessibility configuration for the end date picker.
     * @return A [DateRangePickerSemantics] instance with the specified semantics behavior.
     */
    public fun dateRangePickerSemantics(
        start: DatePickerSemantics = datePickerSemantics(
            yearPickerLabel = "Start year",
            monthPickerLabel = "Start month",
            dayPickerLabel = "Start day"
        ),
        end: DatePickerSemantics = datePickerSemantics(
            yearPickerLabel = "End year",
            monthPickerLabel = "End month",
            dayPickerLabel = "End day"
        )
    ): DateRangePickerSemantics = DateRangePickerSemantics(
        start = start,
        end = end
    )

    /**
     * Creates semantics configuration for a year-month picker.
     *
     * @param yearPickerLabel Accessibility label for the year picker. Pass null to omit the picker label prefix.
     * @param monthPickerLabel Accessibility label for the month picker. Pass null to omit the picker label prefix.
     * @param previousItemActionLabel Accessibility action label used by child pickers to select the previous item.
     * @param nextItemActionLabel Accessibility action label used by child pickers to select the next item.
     * @return A [YearMonthPickerSemantics] instance with the specified semantics behavior.
     */
    public fun yearMonthPickerSemantics(
        yearPickerLabel: String? = "Year",
        monthPickerLabel: String? = "Month",
        previousItemActionLabel: String? = PreviousItemActionLabel,
        nextItemActionLabel: String? = NextItemActionLabel
    ): YearMonthPickerSemantics = YearMonthPickerSemantics(
        year = semantics(
            pickerLabel = yearPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        ),
        month = semantics(
            pickerLabel = monthPickerLabel,
            previousItemActionLabel = previousItemActionLabel,
            nextItemActionLabel = nextItemActionLabel
        )
    )

    /**
     * Creates inclusive time constraints for a time picker.
     *
     * @param minTime The earliest selectable time, inclusive. Pass null to omit the lower bound.
     * @param maxTime The latest selectable time, inclusive. Pass null to omit the upper bound.
     * @return A [TimePickerConstraints] instance with the specified bounds.
     */
    public fun timePickerConstraints(
        minTime: LocalTime? = null,
        maxTime: LocalTime? = null
    ): TimePickerConstraints = TimePickerConstraints(
        minTime = minTime,
        maxTime = maxTime
    )

    /**
     * Creates inclusive whole-minute scalar constraints for a duration picker.
     *
     * @param minDuration The smallest selectable duration, inclusive. Pass null to omit the lower bound.
     * @param maxDuration The largest selectable duration, inclusive. Pass null to omit the upper bound.
     * @return A [DurationPickerConstraints] instance with the specified bounds.
     * @throws IllegalArgumentException if a bound is outside the supported duration domain or the
     * lower bound is greater than the upper bound.
     */
    public fun durationPickerConstraints(
        minDuration: Duration? = null,
        maxDuration: Duration? = null
    ): DurationPickerConstraints = DurationPickerConstraints(
        minDuration = minDuration,
        maxDuration = maxDuration
    )

    /**
     * Creates selectable item sources for a duration picker.
     *
     * The default elapsed-hour source is `0..23`. Pass a custom source to select durations of 24
     * hours or longer. Item-list validation is performed when the result is coerced or composed.
     *
     * @param hourItems Non-negative elapsed whole-hour values. Defaults to `0..23`.
     * @param minuteItems Minute-within-hour values in `0..59`.
     * @param minDuration The smallest selectable duration, inclusive.
     * @param maxDuration The largest selectable duration, inclusive.
     * @return A [DurationPickerItems] instance with the specified item sources and scalar bounds.
     * @throws IllegalArgumentException if a scalar bound is outside the supported duration domain
     * or the lower bound is greater than the upper bound.
     */
    public fun durationPickerItems(
        hourItems: List<Int> = DEFAULT_DURATION_HOUR_ITEMS,
        minuteItems: List<Int> = MINUTE_RANGE,
        minDuration: Duration? = null,
        maxDuration: Duration? = null
    ): DurationPickerItems = DurationPickerItems(
        hourItems = hourItems,
        minuteItems = minuteItems,
        constraints = durationPickerConstraints(
            minDuration = minDuration,
            maxDuration = maxDuration
        )
    )

    /**
     * Creates selectable item lists for a time picker.
     *
     * @param minuteItems Minute values available for selection. Values must be in 0..59.
     * @param hour24Items Hour values available when using 24-hour time. Values must be in 0..23.
     * @param hour12Items Display-hour values available when using 12-hour time. Values must be in 1..12.
     * @param periodItems AM/PM values available when using 12-hour time.
     * @param minTime The earliest selectable time, inclusive. Pass null to omit the lower bound.
     * @param maxTime The latest selectable time, inclusive. Pass null to omit the upper bound.
     * @return A [TimePickerItems] instance with the specified item lists.
     */
    public fun timePickerItems(
        minuteItems: List<Int> = MINUTE_RANGE,
        hour24Items: List<Int> = HOUR24_RANGE,
        hour12Items: List<Int> = HOUR12_RANGE,
        periodItems: List<TimePeriod> = TimePeriod.entries,
        minTime: LocalTime? = null,
        maxTime: LocalTime? = null
    ): TimePickerItems = TimePickerItems(
        minuteItems = minuteItems,
        hour24Items = hour24Items,
        hour12Items = hour12Items,
        periodItems = periodItems,
        constraints = timePickerConstraints(
            minTime = minTime,
            maxTime = maxTime
        )
    )

    /**
     * Creates inclusive date constraints for a date picker.
     *
     * @param minDate The earliest selectable date, inclusive. Pass null to omit the lower bound.
     * @param maxDate The latest selectable date, inclusive. Pass null to omit the upper bound.
     * @return A [DatePickerConstraints] instance with the specified bounds.
     */
    public fun datePickerConstraints(
        minDate: LocalDate? = null,
        maxDate: LocalDate? = null
    ): DatePickerConstraints = DatePickerConstraints(
        minDate = minDate,
        maxDate = maxDate
    )

    /**
     * Creates selectable item lists for a date picker.
     *
     * @param yearItems Year values available for selection. Values must be in 1000..9999.
     * @param monthItems Month values available for selection. Values must be in 1..12.
     * @param dayItems Day values available for selection. Values must be in 1..31.
     * @param minDate The earliest selectable date, inclusive. Pass null to omit the lower bound.
     * @param maxDate The latest selectable date, inclusive. Pass null to omit the upper bound.
     * @return A [DatePickerItems] instance with the specified item lists.
     */
    public fun datePickerItems(
        yearItems: List<Int> = YEAR_RANGE,
        monthItems: List<Int> = MONTH_RANGE,
        dayItems: List<Int> = DAY_RANGE,
        minDate: LocalDate? = null,
        maxDate: LocalDate? = null
    ): DatePickerItems = DatePickerItems(
        yearItems = yearItems,
        monthItems = monthItems,
        dayItems = dayItems,
        constraints = datePickerConstraints(
            minDate = minDate,
            maxDate = maxDate
        )
    )

    /**
     * Creates inclusive date-time constraints for a date-time picker.
     *
     * @param minDateTime The earliest selectable date-time, inclusive. Pass null to omit the lower bound.
     * @param maxDateTime The latest selectable date-time, inclusive. Pass null to omit the upper bound.
     * @return A [DateTimePickerConstraints] instance with the specified bounds.
     */
    public fun dateTimePickerConstraints(
        minDateTime: LocalDateTime? = null,
        maxDateTime: LocalDateTime? = null
    ): DateTimePickerConstraints = DateTimePickerConstraints(
        minDateTime = minDateTime,
        maxDateTime = maxDateTime
    )

    /**
     * Creates selectable item lists for a date-time picker.
     *
     * @param yearItems Year values available for selection. Values must be in `1000..9999`.
     * @param monthItems Month values available for selection. Values must be in `1..12`.
     * @param dayItems Day-of-month values available for selection. Values must be in `1..31`.
     * @param hourItems 24-hour clock hour values available for selection. Values must be in `0..23`.
     * @param minuteItems Minute values available for selection. Values must be in `0..59`.
     * @param minDateTime The earliest selectable date-time, inclusive. Pass null to omit the lower bound.
     * @param maxDateTime The latest selectable date-time, inclusive. Pass null to omit the upper bound.
     * @return A [DateTimePickerItems] instance with the specified item lists and bounds.
     */
    public fun dateTimePickerItems(
        yearItems: List<Int> = YEAR_RANGE,
        monthItems: List<Int> = MONTH_RANGE,
        dayItems: List<Int> = DAY_RANGE,
        hourItems: List<Int> = HOUR24_RANGE,
        minuteItems: List<Int> = MINUTE_RANGE,
        minDateTime: LocalDateTime? = null,
        maxDateTime: LocalDateTime? = null
    ): DateTimePickerItems = DateTimePickerItems(
        yearItems = yearItems,
        monthItems = monthItems,
        dayItems = dayItems,
        hourItems = hourItems,
        minuteItems = minuteItems,
        constraints = dateTimePickerConstraints(
            minDateTime = minDateTime,
            maxDateTime = maxDateTime
        )
    )

    /**
     * Creates inclusive year/month constraints for a year-month picker.
     *
     * @param minYearMonth The earliest selectable year/month, inclusive. Pass null to omit the lower bound.
     * @param maxYearMonth The latest selectable year/month, inclusive. Pass null to omit the upper bound.
     * @return A [YearMonthPickerConstraints] instance with the specified bounds.
     */
    public fun yearMonthPickerConstraints(
        minYearMonth: YearMonth? = null,
        maxYearMonth: YearMonth? = null
    ): YearMonthPickerConstraints = YearMonthPickerConstraints(
        minYearMonth = minYearMonth,
        maxYearMonth = maxYearMonth
    )

    /**
     * Creates selectable item lists for a year-month picker.
     *
     * @param yearItems Year values available for selection. Values must be in 1000..9999.
     * @param monthItems Month values available for selection. Values must be in 1..12.
     * @param minYearMonth The earliest selectable year/month, inclusive. Pass null to omit the lower bound.
     * @param maxYearMonth The latest selectable year/month, inclusive. Pass null to omit the upper bound.
     * @return A [YearMonthPickerItems] instance with the specified item lists.
     */
    public fun yearMonthPickerItems(
        yearItems: List<Int> = YEAR_RANGE,
        monthItems: List<Int> = MONTH_RANGE,
        minYearMonth: YearMonth? = null,
        maxYearMonth: YearMonth? = null
    ): YearMonthPickerItems = YearMonthPickerItems(
        yearItems = yearItems,
        monthItems = monthItems,
        constraints = yearMonthPickerConstraints(
            minYearMonth = minYearMonth,
            maxYearMonth = maxYearMonth
        )
    )

    /**
     * Creates the default fading edge gradient.
     *
     * @return A vertical [Brush] with transparent edges and opaque center.
     */
    public fun fadingEdgeGradient(): Brush = Brush.verticalGradient(
        0f to Color.Transparent,
        0.5f to Color.Black,
        1f to Color.Transparent
    )
}

/**
 * Represents the colors used by [Picker] and related components.
 *
 * @param dividerColor The color of the dividers.
 * @param selectedItemBackgroundColor The background color of the selected item area.
 * @param textColor The color of unselected item text.
 * @param selectedTextColor The color of the selected item text.
 * @param disabledDividerColor The divider color used when the picker is disabled.
 * @param disabledSelectedItemBackgroundColor The selected item background color used when the picker is disabled.
 * @param disabledTextColor The unselected item text color used when the picker is disabled.
 * @param disabledSelectedTextColor The selected item text color used when the picker is disabled.
 * @see PickerDefaults.colors
 */
@Immutable
public class PickerColors(
    public val dividerColor: Color,
    public val selectedItemBackgroundColor: Color,
    public val textColor: Color,
    public val selectedTextColor: Color,
    public val disabledDividerColor: Color = dividerColor.copy(alpha = dividerColor.alpha * DISABLED_CONTAINER_ALPHA),
    public val disabledSelectedItemBackgroundColor: Color = selectedItemBackgroundColor.copy(
        alpha = selectedItemBackgroundColor.alpha * DISABLED_CONTAINER_ALPHA
    ),
    public val disabledTextColor: Color = textColor.copy(alpha = textColor.alpha * DISABLED_CONTENT_ALPHA),
    public val disabledSelectedTextColor: Color = selectedTextColor.copy(
        alpha = selectedTextColor.alpha * DISABLED_CONTENT_ALPHA
    )
) {
    public fun copy(
        dividerColor: Color = this.dividerColor,
        selectedItemBackgroundColor: Color = this.selectedItemBackgroundColor,
        textColor: Color = this.textColor,
        selectedTextColor: Color = this.selectedTextColor,
        disabledDividerColor: Color = this.disabledDividerColor,
        disabledSelectedItemBackgroundColor: Color = this.disabledSelectedItemBackgroundColor,
        disabledTextColor: Color = this.disabledTextColor,
        disabledSelectedTextColor: Color = this.disabledSelectedTextColor
    ): PickerColors = PickerColors(
        dividerColor = dividerColor,
        selectedItemBackgroundColor = selectedItemBackgroundColor,
        textColor = textColor,
        selectedTextColor = selectedTextColor,
        disabledDividerColor = disabledDividerColor,
        disabledSelectedItemBackgroundColor = disabledSelectedItemBackgroundColor,
        disabledTextColor = disabledTextColor,
        disabledSelectedTextColor = disabledSelectedTextColor
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerColors) return false
        return dividerColor == other.dividerColor &&
                selectedItemBackgroundColor == other.selectedItemBackgroundColor &&
                textColor == other.textColor &&
                selectedTextColor == other.selectedTextColor &&
                disabledDividerColor == other.disabledDividerColor &&
                disabledSelectedItemBackgroundColor == other.disabledSelectedItemBackgroundColor &&
                disabledTextColor == other.disabledTextColor &&
                disabledSelectedTextColor == other.disabledSelectedTextColor
    }

    override fun hashCode(): Int {
        var result = dividerColor.hashCode()
        result = 31 * result + selectedItemBackgroundColor.hashCode()
        result = 31 * result + textColor.hashCode()
        result = 31 * result + selectedTextColor.hashCode()
        result = 31 * result + disabledDividerColor.hashCode()
        result = 31 * result + disabledSelectedItemBackgroundColor.hashCode()
        result = 31 * result + disabledTextColor.hashCode()
        result = 31 * result + disabledSelectedTextColor.hashCode()
        return result
    }

    override fun toString(): String =
        "PickerColors(dividerColor=$dividerColor, " +
                "selectedItemBackgroundColor=$selectedItemBackgroundColor, " +
                "textColor=$textColor, selectedTextColor=$selectedTextColor, " +
                "disabledDividerColor=$disabledDividerColor, " +
                "disabledSelectedItemBackgroundColor=$disabledSelectedItemBackgroundColor, " +
                "disabledTextColor=$disabledTextColor, " +
                "disabledSelectedTextColor=$disabledSelectedTextColor)"
}

/**
 * Represents the text styles used by [Picker] and related components.
 *
 * @param textStyle The style of the text for unselected items.
 * @param selectedTextStyle The style of the text for the selected item.
 * @see PickerDefaults.textStyles
 */
@Immutable
public class PickerTextStyles(
    public val textStyle: TextStyle,
    public val selectedTextStyle: TextStyle
) {
    public fun copy(
        textStyle: TextStyle = this.textStyle,
        selectedTextStyle: TextStyle = this.selectedTextStyle
    ): PickerTextStyles = PickerTextStyles(
        textStyle = textStyle,
        selectedTextStyle = selectedTextStyle
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerTextStyles) return false
        return textStyle == other.textStyle &&
                selectedTextStyle == other.selectedTextStyle
    }

    override fun hashCode(): Int {
        var result = textStyle.hashCode()
        result = 31 * result + selectedTextStyle.hashCode()
        return result
    }

    override fun toString(): String =
        "PickerTextStyles(textStyle=$textStyle, selectedTextStyle=$selectedTextStyle)"
}

/**
 * Represents visual and layout styling shared by [Picker] and related components.
 *
 * @param visibleItemsCount The number of items visible at once.
 * @param colors The colors used by the picker.
 * @param textStyles The text styles used by the picker.
 * @param selectedItemBackgroundShape The shape of the selected item background.
 * @param itemPadding The padding around each item.
 * @param fadingEdgeGradient The gradient used for fading edges.
 * @param horizontalAlignment The horizontal alignment of items.
 * @param dividerThickness The thickness of the selection dividers.
 * @param dividerShape The shape of the selection dividers.
 * @param dividerWidth The width of the selection dividers.
 * @param isDividerVisible Whether selection dividers are visible.
 * @param hapticFeedbackEnabled Whether haptic tick feedback is performed when user interaction
 * moves the centered item to a different item.
 * @param wheelCurvature Controls subtle 3D wheel perspective curvature in `0f..1f`. `0f` renders a
 * flat wheel; higher values tilt and subtly scale non-centered items.
 * @see PickerDefaults.style
 * @see PickerDefaults.cupertinoStyle
 * @see PickerDefaults.material3Style
 */
@Immutable
public class PickerStyle(
    public val visibleItemsCount: Int,
    public val colors: PickerColors,
    public val textStyles: PickerTextStyles,
    public val selectedItemBackgroundShape: Shape,
    public val itemPadding: PaddingValues,
    public val fadingEdgeGradient: Brush,
    public val horizontalAlignment: Alignment.Horizontal,
    public val dividerThickness: Dp,
    public val dividerShape: Shape,
    public val dividerWidth: PickerDividerWidth,
    public val isDividerVisible: Boolean,
    public val hapticFeedbackEnabled: Boolean = true,
    public val wheelCurvature: Float = PickerDefaults.WheelCurvature
) {
    init {
        require(wheelCurvature.isFinite() && wheelCurvature in 0f..1f) {
            "PickerStyle.wheelCurvature must be a finite value in 0f..1f, but was $wheelCurvature."
        }
    }

    public fun copy(
        visibleItemsCount: Int = this.visibleItemsCount,
        colors: PickerColors = this.colors,
        textStyles: PickerTextStyles = this.textStyles,
        selectedItemBackgroundShape: Shape = this.selectedItemBackgroundShape,
        itemPadding: PaddingValues = this.itemPadding,
        fadingEdgeGradient: Brush = this.fadingEdgeGradient,
        horizontalAlignment: Alignment.Horizontal = this.horizontalAlignment,
        dividerThickness: Dp = this.dividerThickness,
        dividerShape: Shape = this.dividerShape,
        dividerWidth: PickerDividerWidth = this.dividerWidth,
        isDividerVisible: Boolean = this.isDividerVisible,
        hapticFeedbackEnabled: Boolean = this.hapticFeedbackEnabled,
        wheelCurvature: Float = this.wheelCurvature
    ): PickerStyle = PickerStyle(
        visibleItemsCount = visibleItemsCount,
        colors = colors,
        textStyles = textStyles,
        selectedItemBackgroundShape = selectedItemBackgroundShape,
        itemPadding = itemPadding,
        fadingEdgeGradient = fadingEdgeGradient,
        horizontalAlignment = horizontalAlignment,
        dividerThickness = dividerThickness,
        dividerShape = dividerShape,
        dividerWidth = dividerWidth,
        isDividerVisible = isDividerVisible,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        wheelCurvature = wheelCurvature
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerStyle) return false
        return visibleItemsCount == other.visibleItemsCount &&
                colors == other.colors &&
                textStyles == other.textStyles &&
                selectedItemBackgroundShape == other.selectedItemBackgroundShape &&
                itemPadding == other.itemPadding &&
                fadingEdgeGradient == other.fadingEdgeGradient &&
                horizontalAlignment == other.horizontalAlignment &&
                dividerThickness == other.dividerThickness &&
                dividerShape == other.dividerShape &&
                dividerWidth == other.dividerWidth &&
                isDividerVisible == other.isDividerVisible &&
                hapticFeedbackEnabled == other.hapticFeedbackEnabled &&
                wheelCurvature == other.wheelCurvature
    }

    override fun hashCode(): Int {
        var result = visibleItemsCount
        result = 31 * result + colors.hashCode()
        result = 31 * result + textStyles.hashCode()
        result = 31 * result + selectedItemBackgroundShape.hashCode()
        result = 31 * result + itemPadding.hashCode()
        result = 31 * result + fadingEdgeGradient.hashCode()
        result = 31 * result + horizontalAlignment.hashCode()
        result = 31 * result + dividerThickness.hashCode()
        result = 31 * result + dividerShape.hashCode()
        result = 31 * result + dividerWidth.hashCode()
        result = 31 * result + isDividerVisible.hashCode()
        result = 31 * result + hapticFeedbackEnabled.hashCode()
        result = 31 * result + wheelCurvature.hashCode()
        return result
    }

    override fun toString(): String =
        "PickerStyle(visibleItemsCount=$visibleItemsCount, colors=$colors, " +
                "textStyles=$textStyles, " +
                "selectedItemBackgroundShape=$selectedItemBackgroundShape, " +
                "itemPadding=$itemPadding, fadingEdgeGradient=$fadingEdgeGradient, " +
                "horizontalAlignment=$horizontalAlignment, dividerThickness=$dividerThickness, " +
                "dividerShape=$dividerShape, dividerWidth=$dividerWidth, " +
                "isDividerVisible=$isDividerVisible, " +
                "hapticFeedbackEnabled=$hapticFeedbackEnabled, " +
                "wheelCurvature=$wheelCurvature)"
}

/**
 * Describes how wide the selection dividers of a [Picker] should be rendered.
 *
 * @see PickerDefaults.style
 */
@Immutable
public sealed interface PickerDividerWidth {
    /**
     * The divider fills the full width of the picker column.
     */
    public data object Fill : PickerDividerWidth

    /**
     * The divider spans a [fraction] of the picker column width, centered horizontally.
     *
     * @param fraction The portion of the column width to occupy, in `0f..1f`.
     */
    @Immutable
    public class Fraction(public val fraction: Float) : PickerDividerWidth {
        init {
            require(fraction in 0f..1f) {
                "PickerDividerWidth.Fraction.fraction must be in 0f..1f, but was $fraction."
            }
        }

        public fun copy(fraction: Float = this.fraction): Fraction = Fraction(fraction = fraction)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Fraction) return false
            return fraction == other.fraction
        }

        override fun hashCode(): Int = fraction.hashCode()

        override fun toString(): String = "Fraction(fraction=$fraction)"
    }

    /**
     * The divider has a fixed [width], centered horizontally.
     *
     * @param width The absolute divider width. Must be finite and non-negative.
     */
    @Immutable
    public class Fixed(public val width: Dp) : PickerDividerWidth {
        init {
            width.requireFiniteNonNegative(name = "PickerDividerWidth.Fixed.width")
        }

        public fun copy(width: Dp = this.width): Fixed = Fixed(width = width)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Fixed) return false
            return width == other.width
        }

        override fun hashCode(): Int = width.hashCode()

        override fun toString(): String = "Fixed(width=$width)"
    }
}

/**
 * Controls how a multi-column picker renders [PickerColors.selectedItemBackgroundColor].
 *
 * @see PickerSelectionIndicator
 * @see PickerDefaults.selectionIndicator
 */
@Immutable
public enum class PickerSelectionBackgroundMode {
    /**
     * Renders a single unified selection band background when columns are contiguous
     * (`spacingBetweenPickers == 0.dp`), and falls back to per-column backgrounds when columns are
     * spaced apart.
     */
    AUTO,

    /**
     * Always renders a single unified selection band background spanning the whole picker width,
     * even when columns have spacing between them.
     */
    SHARED,

    /**
     * Always renders each column's selection background independently.
     */
    PER_COLUMN
}

/**
 * Describes the single selection band drawn by composite pickers (e.g.
 * [io.github.kezlab.compose.pickers.time.TimePicker], [io.github.kezlab.compose.pickers.date.DatePicker])
 * and [WheelPickerGroup].
 *
 * The band spans the whole picker width (minus [horizontalInset] on each side) and stays centered,
 * so the selection lines stay aligned regardless of per-column widths and column spacing.
 *
 * @param color The color of the band lines.
 * @param thickness The thickness of each band line. Must be finite and non-negative.
 * @param shape The shape of each band line.
 * @param horizontalInset The inset applied to each side of the band. Must be finite and non-negative.
 * @param isVisible Whether the band lines are drawn.
 * @param disabledColor The color of the band lines when the picker is disabled.
 * @param backgroundMode Controls whether [PickerColors.selectedItemBackgroundColor] is drawn as
 * one shared band behind all columns or separately per column.
 * @see PickerDefaults.selectionIndicator
 */
@Immutable
public class PickerSelectionIndicator(
    public val color: Color,
    public val thickness: Dp,
    public val shape: Shape,
    public val horizontalInset: Dp,
    public val isVisible: Boolean,
    public val disabledColor: Color = color.copy(alpha = color.alpha * DISABLED_CONTAINER_ALPHA),
    public val backgroundMode: PickerSelectionBackgroundMode = PickerSelectionBackgroundMode.AUTO
) {
    init {
        thickness.requireFiniteNonNegative(name = "PickerSelectionIndicator.thickness")
        horizontalInset.requireFiniteNonNegative(name = "PickerSelectionIndicator.horizontalInset")
    }

    public fun copy(
        color: Color = this.color,
        thickness: Dp = this.thickness,
        shape: Shape = this.shape,
        horizontalInset: Dp = this.horizontalInset,
        isVisible: Boolean = this.isVisible,
        disabledColor: Color = this.disabledColor,
        backgroundMode: PickerSelectionBackgroundMode = this.backgroundMode
    ): PickerSelectionIndicator = PickerSelectionIndicator(
        color = color,
        thickness = thickness,
        shape = shape,
        horizontalInset = horizontalInset,
        isVisible = isVisible,
        disabledColor = disabledColor,
        backgroundMode = backgroundMode
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PickerSelectionIndicator) return false
        return color == other.color &&
                thickness == other.thickness &&
                shape == other.shape &&
                horizontalInset == other.horizontalInset &&
                isVisible == other.isVisible &&
                disabledColor == other.disabledColor &&
                backgroundMode == other.backgroundMode
    }

    override fun hashCode(): Int {
        var result = color.hashCode()
        result = 31 * result + thickness.hashCode()
        result = 31 * result + shape.hashCode()
        result = 31 * result + horizontalInset.hashCode()
        result = 31 * result + isVisible.hashCode()
        result = 31 * result + disabledColor.hashCode()
        result = 31 * result + backgroundMode.hashCode()
        return result
    }

    override fun toString(): String =
        "PickerSelectionIndicator(color=$color, thickness=$thickness, shape=$shape, " +
                "horizontalInset=$horizontalInset, isVisible=$isVisible, " +
                "disabledColor=$disabledColor, backgroundMode=$backgroundMode)"
}

private fun Dp.requireFiniteNonNegative(name: String) {
    require(value.isFinite() && value >= 0f) {
        "$name must be a finite, non-negative Dp, but was $this."
    }
}

/**
 * Identifies a [io.github.kezlab.compose.pickers.time.TimePicker] column for layout ordering.
 */
public enum class TimePickerColumn {
    /**
     * AM/PM period column. This column is rendered only in 12-hour mode.
     */
    PERIOD,

    /**
     * Hour column.
     */
    HOUR,

    /**
     * Minute column.
     */
    MINUTE
}

/**
 * Identifies a [io.github.kezlab.compose.pickers.date.DatePicker] column for layout ordering.
 */
public enum class DatePickerColumn {
    /**
     * Year column.
     */
    YEAR,

    /**
     * Month column.
     */
    MONTH,

    /**
     * Day column.
     */
    DAY
}

/**
 * Identifies a [io.github.kezlab.compose.pickers.date.YearMonthPicker] column for layout ordering.
 */
public enum class YearMonthPickerColumn {
    /**
     * Year column.
     */
    YEAR,

    /**
     * Month column.
     */
    MONTH
}

/**
 * Represents layout options used by [io.github.kezlab.compose.pickers.time.TimePicker] columns.
 *
 * Set a column weight to `null` to leave that column unweighted so `pickerModifier` can provide an
 * explicit width.
 *
 * @param periodWeight The AM/PM column weight in 12-hour mode.
 * @param hourWeight The hour column weight.
 * @param minuteWeight The minute column weight.
 * @param columnOrder The visual column order. Must contain every [TimePickerColumn] exactly once.
 * [TimePickerColumn.PERIOD] is still required in 24-hour mode, but its position is ignored.
 * @see PickerDefaults.timePickerLayout
 */
@Immutable
public class TimePickerLayout(
    public val periodWeight: Float?,
    public val hourWeight: Float?,
    public val minuteWeight: Float?,
    public val columnOrder: ImmutableList<TimePickerColumn> = persistentListOf(
        TimePickerColumn.PERIOD,
        TimePickerColumn.HOUR,
        TimePickerColumn.MINUTE
    )
) {
    init {
        requirePickerWeight("periodWeight", periodWeight)
        requirePickerWeight("hourWeight", hourWeight)
        requirePickerWeight("minuteWeight", minuteWeight)
        requireColumnOrder(
            name = "TimePickerLayout.columnOrder",
            columnOrder = columnOrder,
            expectedColumns = TimePickerColumn.entries
        )
    }

    public fun copy(
        periodWeight: Float? = this.periodWeight,
        hourWeight: Float? = this.hourWeight,
        minuteWeight: Float? = this.minuteWeight,
        columnOrder: ImmutableList<TimePickerColumn> = this.columnOrder
    ): TimePickerLayout = TimePickerLayout(
        periodWeight = periodWeight,
        hourWeight = hourWeight,
        minuteWeight = minuteWeight,
        columnOrder = columnOrder
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TimePickerLayout) return false
        return periodWeight == other.periodWeight &&
                hourWeight == other.hourWeight &&
                minuteWeight == other.minuteWeight &&
                columnOrder == other.columnOrder
    }

    override fun hashCode(): Int {
        var result = periodWeight?.hashCode() ?: 0
        result = 31 * result + (hourWeight?.hashCode() ?: 0)
        result = 31 * result + (minuteWeight?.hashCode() ?: 0)
        result = 31 * result + columnOrder.hashCode()
        return result
    }

    override fun toString(): String =
        "TimePickerLayout(periodWeight=$periodWeight, hourWeight=$hourWeight, " +
                "minuteWeight=$minuteWeight, columnOrder=$columnOrder)"
}

/**
 * Represents layout options used by [io.github.kezlab.compose.pickers.date.DatePicker] columns.
 *
 * Set a column weight to `null` to leave that column unweighted so `pickerModifier` can provide an
 * explicit width.
 *
 * @param yearWeight The year column weight.
 * @param monthWeight The month column weight.
 * @param dayWeight The day column weight.
 * @param columnOrder The visual column order. Must contain every [DatePickerColumn] exactly once.
 * @see PickerDefaults.datePickerLayout
 */
@Immutable
public class DatePickerLayout(
    public val yearWeight: Float?,
    public val monthWeight: Float?,
    public val dayWeight: Float?,
    public val columnOrder: ImmutableList<DatePickerColumn> = persistentListOf(
        DatePickerColumn.YEAR,
        DatePickerColumn.MONTH,
        DatePickerColumn.DAY
    )
) {
    init {
        requirePickerWeight("yearWeight", yearWeight)
        requirePickerWeight("monthWeight", monthWeight)
        requirePickerWeight("dayWeight", dayWeight)
        requireColumnOrder(
            name = "DatePickerLayout.columnOrder",
            columnOrder = columnOrder,
            expectedColumns = DatePickerColumn.entries
        )
    }

    public fun copy(
        yearWeight: Float? = this.yearWeight,
        monthWeight: Float? = this.monthWeight,
        dayWeight: Float? = this.dayWeight,
        columnOrder: ImmutableList<DatePickerColumn> = this.columnOrder
    ): DatePickerLayout = DatePickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        dayWeight = dayWeight,
        columnOrder = columnOrder
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is DatePickerLayout) return false
        return yearWeight == other.yearWeight &&
                monthWeight == other.monthWeight &&
                dayWeight == other.dayWeight &&
                columnOrder == other.columnOrder
    }

    override fun hashCode(): Int {
        var result = yearWeight?.hashCode() ?: 0
        result = 31 * result + (monthWeight?.hashCode() ?: 0)
        result = 31 * result + (dayWeight?.hashCode() ?: 0)
        result = 31 * result + columnOrder.hashCode()
        return result
    }

    override fun toString(): String =
        "DatePickerLayout(yearWeight=$yearWeight, monthWeight=$monthWeight, " +
                "dayWeight=$dayWeight, columnOrder=$columnOrder)"
}

/**
 * Represents layout options used by [io.github.kezlab.compose.pickers.date.YearMonthPicker] columns.
 *
 * Set a column weight to `null` to leave that column unweighted so `pickerModifier` can provide an
 * explicit width.
 *
 * @param yearWeight The year column weight.
 * @param monthWeight The month column weight.
 * @param columnOrder The visual column order. Must contain every [YearMonthPickerColumn] exactly once.
 * @see PickerDefaults.yearMonthPickerLayout
 */
@Immutable
public class YearMonthPickerLayout(
    public val yearWeight: Float?,
    public val monthWeight: Float?,
    public val columnOrder: ImmutableList<YearMonthPickerColumn> = persistentListOf(
        YearMonthPickerColumn.YEAR,
        YearMonthPickerColumn.MONTH
    )
) {
    init {
        requirePickerWeight("yearWeight", yearWeight)
        requirePickerWeight("monthWeight", monthWeight)
        requireColumnOrder(
            name = "YearMonthPickerLayout.columnOrder",
            columnOrder = columnOrder,
            expectedColumns = YearMonthPickerColumn.entries
        )
    }

    public fun copy(
        yearWeight: Float? = this.yearWeight,
        monthWeight: Float? = this.monthWeight,
        columnOrder: ImmutableList<YearMonthPickerColumn> = this.columnOrder
    ): YearMonthPickerLayout = YearMonthPickerLayout(
        yearWeight = yearWeight,
        monthWeight = monthWeight,
        columnOrder = columnOrder
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is YearMonthPickerLayout) return false
        return yearWeight == other.yearWeight &&
                monthWeight == other.monthWeight &&
                columnOrder == other.columnOrder
    }

    override fun hashCode(): Int {
        var result = yearWeight?.hashCode() ?: 0
        result = 31 * result + (monthWeight?.hashCode() ?: 0)
        result = 31 * result + columnOrder.hashCode()
        return result
    }

    override fun toString(): String =
        "YearMonthPickerLayout(yearWeight=$yearWeight, monthWeight=$monthWeight, " +
                "columnOrder=$columnOrder)"
}

private fun requirePickerWeight(name: String, weight: Float?) {
    require(weight == null || weight > 0f) {
        "$name must be positive when provided, but was $weight."
    }
}

private fun <T> requireColumnOrder(
    name: String,
    columnOrder: List<T>,
    expectedColumns: List<T>
) {
    require(columnOrder.size == expectedColumns.size && columnOrder.toSet() == expectedColumns.toSet()) {
        "$name must contain each of $expectedColumns exactly once, but was $columnOrder."
    }
}
