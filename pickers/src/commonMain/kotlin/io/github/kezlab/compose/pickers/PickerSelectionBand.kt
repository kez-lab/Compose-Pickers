package io.github.kezlab.compose.pickers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Wraps a composite picker's column [content] (the row of child pickers) and overlays a single
 * selection band spanning the whole picker width.
 *
 * When [backgroundColor] is visible, it is drawn behind [content] across the full band width so
 * contiguous composite pickers render one unified selection pill instead of separate rounded
 * column boxes.
 *
 * The band height uses the same item height as the child picker columns. This keeps the band aligned
 * with the centered selection row even when apps pass a custom [Modifier] height to child pickers.
 *
 * @param indicator The selection band appearance.
 * @param itemHeight The selected row height shared by child picker columns.
 * @param enabled Whether the composite picker is enabled. Disabled pickers dim the band color.
 * @param modifier The modifier applied to the band container.
 * @param backgroundColor Optional unified background color drawn behind the selected row.
 * @param backgroundShape Shape applied to the unified selection background.
 * @param content The row of child picker columns to overlay.
 */
@Composable
internal fun PickerSelectionBand(
    indicator: PickerSelectionIndicator,
    itemHeight: Dp,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.Transparent,
    backgroundShape: Shape = PickerDefaults.SelectedItemBackgroundShape,
    content: @Composable () -> Unit
) {
    Layout(
        modifier = modifier,
        contents = listOf(
            {
                SelectionBandBackground(
                    color = backgroundColor,
                    shape = backgroundShape,
                    horizontalInset = indicator.horizontalInset
                )
            },
            content,
            { SelectionBandLines(indicator = indicator, enabled = enabled) }
        )
    ) { measurables, constraints ->
        val backgroundMeasurables = measurables[0]
        val contentMeasurables = measurables[1]
        val bandMeasurables = measurables[2]

        val contentPlaceables = contentMeasurables.map { it.measure(constraints) }
        val width = contentPlaceables.maxOfOrNull { it.width } ?: 0
        val height = contentPlaceables.maxOfOrNull { it.height } ?: 0
        val itemHeightPx = itemHeight.roundToPx()
        val bandConstraints = Constraints.fixed(width = width, height = itemHeightPx)

        val backgroundPlaceables = backgroundMeasurables.map { it.measure(bandConstraints) }
        val bandPlaceables = bandMeasurables.map { it.measure(bandConstraints) }

        layout(width, height) {
            val bandY = (height - itemHeightPx) / 2
            backgroundPlaceables.forEach { it.placeRelative(0, bandY) }
            contentPlaceables.forEach { it.placeRelative(0, 0) }
            // Draw the band above child picker backgrounds so custom selected backgrounds do not
            // hide it. The lines sit at the band edges, matching Picker's own divider overlay.
            bandPlaceables.forEach { it.placeRelative(0, bandY) }
        }
    }
}

internal fun PickerStyle.shouldUseSharedSelectionBackground(
    spacingBetweenPickers: Dp,
    backgroundMode: PickerSelectionBackgroundMode = PickerSelectionBackgroundMode.AUTO
): Boolean {
    val hasVisibleBackground = colors.selectedItemBackgroundColor.hasVisibleFill() ||
        colors.disabledSelectedItemBackgroundColor.hasVisibleFill()
    if (!hasVisibleBackground) return false
    return when (backgroundMode) {
        PickerSelectionBackgroundMode.AUTO -> spacingBetweenPickers == 0.dp
        PickerSelectionBackgroundMode.SHARED -> true
        PickerSelectionBackgroundMode.PER_COLUMN -> false
    }
}

internal fun PickerStyle.asCompositeColumnStyle(useSharedSelectionBackground: Boolean): PickerStyle =
    if (useSharedSelectionBackground) {
        copy(
            isDividerVisible = false,
            colors = colors.copy(
                selectedItemBackgroundColor = Color.Transparent,
                disabledSelectedItemBackgroundColor = Color.Transparent
            )
        )
    } else {
        copy(isDividerVisible = false)
    }

internal fun PickerStyle.selectionBandBackgroundColor(
    enabled: Boolean,
    useSharedSelectionBackground: Boolean
): Color {
    if (!useSharedSelectionBackground) return Color.Transparent
    return if (enabled) {
        colors.selectedItemBackgroundColor
    } else {
        colors.disabledSelectedItemBackgroundColor
    }
}

private fun Color.hasVisibleFill(): Boolean =
    this != Color.Unspecified && this != Color.Transparent && alpha > 0f

@Composable
private fun SelectionBandBackground(
    color: Color,
    shape: Shape,
    horizontalInset: Dp
) {
    if (!color.hasVisibleFill()) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalInset)
            .background(color = color, shape = shape)
    )
}

internal fun maxPickerItemHeight(first: Dp, second: Dp): Dp =
    if (first.value >= second.value) first else second

internal fun maxPickerItemHeight(first: Dp, second: Dp, third: Dp): Dp =
    maxPickerItemHeight(maxPickerItemHeight(first, second), third)

/**
 * Renders the top and bottom selection band lines inside the band-height box provided by
 * [PickerSelectionBand].
 */
@Composable
private fun SelectionBandLines(
    indicator: PickerSelectionIndicator,
    enabled: Boolean
) {
    if (!indicator.isVisible) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = indicator.horizontalInset)
    ) {
        val lineModifier = Modifier
            .fillMaxWidth()
            .height(indicator.thickness)
            .background(color = indicator.lineColor(enabled), shape = indicator.shape)
        Box(modifier = Modifier.then(lineModifier).align(Alignment.TopCenter))
        Box(modifier = Modifier.then(lineModifier).align(Alignment.BottomCenter))
    }
}

internal fun PickerSelectionIndicator.lineColor(enabled: Boolean): Color =
    if (enabled) color else disabledColor
