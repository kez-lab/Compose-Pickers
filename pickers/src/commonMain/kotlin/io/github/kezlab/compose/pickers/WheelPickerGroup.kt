package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified

@Immutable
internal data class PickerGroupConfig(
    val enabled: Boolean,
    val suppressSelectionBackground: Boolean
)

internal val LocalPickerGroupConfig: ProvidableCompositionLocal<PickerGroupConfig?> =
    compositionLocalOf { null }

internal val LocalPickerGroupStyle: ProvidableCompositionLocal<PickerStyle?> =
    compositionLocalOf { null }

/**
 * Groups multiple [WheelPicker] columns (and optional separators such as `:` or unit labels)
 * horizontally inside one shared selection band.
 *
 * Placing standalone [WheelPicker] components side by side in a plain [Row] causes each wheel to
 * draw its own divider lines and rounded selection background, which creates visible seams where
 * adjacent columns meet. `WheelPickerGroup` suppresses each child [WheelPicker]'s per-column
 * divider and (when shared background mode is active) per-column selection background, drawing one
 * continuous [PickerSelectionIndicator] band behind and across the entire group instead.
 *
 * Child [WheelPicker] calls inside `WheelPickerGroup` automatically inherit [style] when they omit
 * an explicit `style` argument, and become disabled when [enabled] is `false`. For accurate band
 * alignment, keep all child [WheelPicker] columns in the group on matching row heights (for
 * example, by sharing [style] or passing an explicit [itemHeight]).
 *
 * @param modifier The modifier applied to the group container.
 * @param enabled Whether child [WheelPicker] columns and the shared selection band are enabled.
 * @param style Shared visual and layout styling inherited by child [WheelPicker] columns and used
 * to derive the default selection band background and row height.
 * @param selectionIndicator The single selection band drawn across the whole group. Defaults to
 * [PickerSelectionBackgroundMode.SHARED] so unified pill styles such as
 * [PickerDefaults.cupertinoStyle] and [PickerDefaults.material3Style] remain continuous even when
 * [spacing] is non-zero or separator composables sit between wheels.
 * @param spacing Horizontal spacing between child composables in the row.
 * @param itemHeight Optional explicit height for the centered selection band. When
 * [Dp.Unspecified] (the default), the height is measured from [style] using the library's standard
 * probe texts.
 * @param content The horizontal row content, typically two or more [WheelPicker] composables and
 * optional static separators.
 */
@Composable
public fun WheelPickerGroup(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: PickerStyle = PickerDefaults.style(),
    selectionIndicator: PickerSelectionIndicator = PickerDefaults.selectionIndicator(
        style = style,
        backgroundMode = PickerSelectionBackgroundMode.SHARED
    ),
    spacing: Dp = PickerDefaults.SpacingBetweenPickers,
    itemHeight: Dp = Dp.Unspecified,
    content: @Composable RowScope.() -> Unit
) {
    val useSharedSelectionBackground = style.shouldUseSharedSelectionBackground(
        spacingBetweenPickers = spacing,
        backgroundMode = selectionIndicator.backgroundMode
    )
    val measuredItemHeight = if (itemHeight.isSpecified) {
        itemHeight
    } else {
        val defaultFormat = remember { PickerDefaults.itemFormat<String>() }
        rememberPickerItemHeight(
            items = emptyList(),
            format = defaultFormat,
            style = style
        )
    }
    val groupConfig = remember(enabled, useSharedSelectionBackground) {
        PickerGroupConfig(
            enabled = enabled,
            suppressSelectionBackground = useSharedSelectionBackground
        )
    }

    Box(modifier = modifier) {
        PickerSelectionBand(
            indicator = selectionIndicator,
            itemHeight = measuredItemHeight,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = style.selectionBandBackgroundColor(
                enabled = enabled,
                useSharedSelectionBackground = useSharedSelectionBackground
            ),
            backgroundShape = style.selectedItemBackgroundShape
        ) {
            CompositionLocalProvider(
                LocalPickerGroupConfig provides groupConfig,
                LocalPickerGroupStyle provides style
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        spacing,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}
