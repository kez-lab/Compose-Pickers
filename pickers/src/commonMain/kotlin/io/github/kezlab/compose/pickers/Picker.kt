package io.github.kezlab.compose.pickers

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.lerp as lerpTextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max

/**
 * Multiplier for infinite scroll list size.
 * Uses a reasonable multiplier instead of Int.MAX_VALUE to prevent memory issues
 * while still providing a virtually infinite scrolling experience.
 */
private const val INFINITE_SCROLL_MULTIPLIER = 1000

private val ItemHeightProbeTexts = listOf(
    "0123456789",
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz",
    "가나다라마바사아자차카타파하",
    "년월일"
)

private val ItemHeightSafetyPadding = 4.dp

/**
 * Returns the visible texts used to calculate one-line picker row height.
 *
 * The exact path formats every item so arbitrary fallback fonts and combining sequences remain
 * covered. Library-owned numeric and period formatters use known bounded probes instead.
 */
internal fun <T : Any> pickerItemHeightTexts(
    items: List<T>,
    format: PickerItemFormat<T>
): List<String> = defaultPickerItemHeightProbeText(format.itemText)?.let(::listOf)
    ?: items.map(format.itemText)

/**
 * Information passed to custom [Picker] item content.
 *
 * @param T The picker item type.
 * @property item The item value represented by this row.
 * @property text The visible text produced by [PickerItemFormat] for this item.
 * @property isSelected Whether this item is the currently selected item.
 * @property isEnabled Whether the picker currently allows user interaction.
 * @property distanceFraction A value from `0f` to `1f` where `0f` is the centered selected row and
 * `1f` is the outer visible edge.
 * @property textStyle The default interpolated text style for this item.
 * @property contentColor The default interpolated content color for this item.
 */
public class PickerItemScope<T : Any> internal constructor(
    public val item: T,
    public val text: String,
    public val isSelected: Boolean,
    public val isEnabled: Boolean,
    public val distanceFraction: Float,
    public val textStyle: TextStyle,
    public val contentColor: Color
)

@Composable
internal fun <T : Any> rememberPickerItemHeight(
    items: List<T>,
    format: PickerItemFormat<T>,
    style: PickerStyle
): Dp {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer(cacheSize = 16)
    val itemPadding = style.itemPadding
    val textStyle = style.textStyles.textStyle
    val selectedTextStyle = style.textStyles.selectedTextStyle
    val measuredTextHeight = remember(items, format, textStyle, selectedTextStyle, textMeasurer) {
        (pickerItemHeightTexts(items, format) + ItemHeightProbeTexts).distinct().maxOf { itemText ->
            val text = AnnotatedString(itemText)
            max(
                textMeasurer.measure(
                    text = text,
                    style = textStyle,
                    overflow = TextOverflow.Clip,
                    softWrap = false,
                    maxLines = 1
                ).size.height,
                textMeasurer.measure(
                    text = text,
                    style = selectedTextStyle,
                    overflow = TextOverflow.Clip,
                    softWrap = false,
                    maxLines = 1
                ).size.height
            )
        }
    }

    return with(density) {
        measuredTextHeight.toDp() +
            itemPadding.calculateTopPadding() +
            itemPadding.calculateBottomPadding() +
            ItemHeightSafetyPadding
    }
}

/**
 * The settled-only single-column picker used by this library's composite pickers.
 *
 * Composite pickers rebuild dependent columns from one logical selection, so they must not observe
 * a value that is still moving. This entry point therefore reports a selection once per settled
 * interaction and never during scroll. It is intentionally not part of the public API: apps use
 * [WheelPicker] and opt into the same behavior by leaving `onSelectedItemChange` empty and handling
 * `onSelectionSettled`.
 *
 * @param items The list of items to display. Treat this list as immutable while the picker is
 * composed; create and pass a new list when available values change.
 * @param selectedItem The currently selected item. It must exist in [items].
 * @param onSelectedItemChange Called once after scroll, click, or semantics interaction settles on
 * a new item. Update the controlled [selectedItem] from this callback. Programmatic
 * [selectedItem] changes do not invoke it.
 * @param modifier The modifier to be applied to the picker.
 * @param enabled Whether user scroll, click, and semantics selection actions are enabled.
 * @param format Visible item text and optional accessibility value descriptions. When [content] is
 * provided, visible text is still exposed through [PickerItemScope.text].
 * @param style Visual and layout styling for the picker.
 * @param semantics Accessibility label and custom action labels for the picker.
 * @param isInfinity Whether the picker should loop infinitely.
 * @param content Optional custom content composable for rendering each item.
 */
@Composable
internal fun <T : Any> Picker(
    items: List<T>,
    selectedItem: T,
    onSelectedItemChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    format: PickerItemFormat<T> = PickerDefaults.itemFormat(),
    style: PickerStyle = PickerDefaults.style(),
    semantics: PickerSemantics = PickerDefaults.semantics(),
    isInfinity: Boolean = true,
    content: @Composable ((PickerItemScope<T>) -> Unit)? = null
) {
    PickerImpl(
        items = items,
        selectedItem = selectedItem,
        onCenteredItemChange = {},
        onSelectionSettled = { settledItem ->
            if (settledItem != selectedItem) {
                onSelectedItemChange(settledItem)
            }
        },
        modifier = modifier,
        enabled = enabled,
        format = format,
        style = style,
        semantics = semantics,
        isInfinity = isInfinity,
        content = content
    )
}

/**
 * A controlled single-column wheel picker with separate live and settled selection callbacks.
 *
 * Update [selectedItem] synchronously from [onSelectedItemChange]. The callback runs while a user
 * scroll, item click, or semantics action moves a new item into the center. [onSelectionSettled]
 * runs once after an interaction that changed the centered item stops. App-driven [selectedItem]
 * changes synchronize the wheel without invoking either callback.
 *
 * `WheelPicker` does not own or save arbitrary [T] values. Keep the selected value in app state;
 * when [T] is not saveable, persist a stable saveable key and map it back to an item before
 * composition.
 *
 * To react only to settled selections - for example when a change triggers a query or rebuilds a
 * dependent column - leave [onSelectedItemChange] empty and handle [onSelectionSettled] instead.
 *
 * @param items The immutable list of unique items to display.
 * @param selectedItem The controlled item currently selected by the app. It must exist in [items].
 * @param onSelectedItemChange Called whenever user interaction moves a different item into the
 * center. Update [selectedItem] from this callback.
 * @param modifier The modifier to be applied to the wheel picker.
 * @param enabled Whether user scroll, click, and semantics selection actions are enabled.
 * @param format Visible item text and optional accessibility value descriptions.
 * @param style Visual and layout styling for the wheel picker.
 * @param semantics Accessibility label and custom action labels for the wheel picker.
 * @param isInfinity Whether the picker should loop infinitely.
 * @param onSelectionSettled Called once when an interaction that changed the centered item settles.
 * App-driven [selectedItem] synchronization does not invoke it.
 * @param content Optional custom content composable for rendering each item.
 */
@Composable
public fun <T : Any> WheelPicker(
    items: List<T>,
    selectedItem: T,
    onSelectedItemChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    format: PickerItemFormat<T> = PickerDefaults.itemFormat(),
    style: PickerStyle = LocalPickerGroupStyle.current ?: PickerDefaults.style(),
    semantics: PickerSemantics = PickerDefaults.semantics(),
    isInfinity: Boolean = true,
    onSelectionSettled: (T) -> Unit = {},
    content: @Composable ((PickerItemScope<T>) -> Unit)? = null
) {
    val groupConfig = LocalPickerGroupConfig.current
    val effectiveEnabled = enabled && (groupConfig?.enabled ?: true)
    val effectiveStyle = if (groupConfig != null) {
        remember(style, groupConfig.suppressSelectionBackground) {
            style.asCompositeColumnStyle(groupConfig.suppressSelectionBackground)
        }
    } else {
        style
    }

    PickerImpl(
        items = items,
        selectedItem = selectedItem,
        onCenteredItemChange = onSelectedItemChange,
        onSelectionSettled = onSelectionSettled,
        modifier = modifier,
        enabled = effectiveEnabled,
        format = format,
        style = effectiveStyle,
        semantics = semantics,
        isInfinity = isInfinity,
        content = content
    )
}

@Composable
private fun <T : Any> PickerImpl(
    items: List<T>,
    selectedItem: T,
    onCenteredItemChange: (T) -> Unit,
    onSelectionSettled: (T) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    format: PickerItemFormat<T>,
    style: PickerStyle,
    semantics: PickerSemantics,
    isInfinity: Boolean,
    content: @Composable ((PickerItemScope<T>) -> Unit)?
) {
    val visibleItemsCount = style.visibleItemsCount
    remember(items, selectedItem, visibleItemsCount) {
        validatePickerInput(
            items = items,
            selectedItem = selectedItem,
            visibleItemsCount = visibleItemsCount
        )
    }

    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val visibleItemsMiddle = remember(visibleItemsCount) { visibleItemsCount / 2 }
    val scope = rememberCoroutineScope()
    val currentOnCenteredItemChange by rememberUpdatedState(onCenteredItemChange)
    val currentOnSelectionSettled by rememberUpdatedState(onSelectionSettled)
    val currentSelectedItem by rememberUpdatedState(selectedItem)
    val currentHapticFeedback by rememberUpdatedState(hapticFeedback)
    val currentHapticFeedbackEnabled by rememberUpdatedState(style.hapticFeedbackEnabled)
    var centeredItemChangedDuringScroll by remember { mutableStateOf(false) }
    val selectedItemIndex = items.indexOf(selectedItem)
    val colors = style.colors
    val textStyles = style.textStyles
    val selectedItemBackgroundShape = style.selectedItemBackgroundShape
    val itemPadding = style.itemPadding
    val fadingEdgeGradient = style.fadingEdgeGradient
    val horizontalAlignment = style.horizontalAlignment
    val dividerThickness = style.dividerThickness
    val dividerShape = style.dividerShape
    val dividerWidth = style.dividerWidth
    val isDividerVisible = style.isDividerVisible
    val wheelCurvature = style.wheelCurvature
    val itemHeight = rememberPickerItemHeight(
        items = items,
        format = format,
        style = style
    )
    val itemHeightPx = with(density) { itemHeight.toPx() }

    val adjustedItems: List<T?> = remember(items, isInfinity, visibleItemsMiddle) {
        if (!isInfinity) {
            List(visibleItemsMiddle) { null } + items + List(visibleItemsMiddle) { null }
        } else {
            items
        }
    }

    val listScrollCount = if (isInfinity) {
        adjustedItems.size * INFINITE_SCROLL_MULTIPLIER
    } else {
        adjustedItems.size
    }

    val listScrollMiddle = remember(listScrollCount) { listScrollCount / 2 }
    val listStartIndex =
        remember(listScrollCount, adjustedItems.size, visibleItemsMiddle, selectedItemIndex) {
            if (isInfinity) {
                listScrollMiddle - listScrollMiddle % adjustedItems.size - visibleItemsMiddle + selectedItemIndex
            } else {
                selectedItemIndex
            }
        }

    fun getItem(index: Int): T? {
        if (adjustedItems.isEmpty()) return null
        return if (isInfinity) {
            val safeIndex = index.mod(adjustedItems.size)
            adjustedItems.getOrNull(safeIndex)
        } else {
            adjustedItems.getOrNull(index)
        }
    }

    val listState = key(items, isInfinity, visibleItemsCount, listScrollCount) {
        rememberLazyListState(initialFirstVisibleItemIndex = listStartIndex)
    }
    var isProgrammaticSync by remember(listState) { mutableStateOf(false) }
    val dispatchedItemsDuringScroll = remember(listState) { mutableSetOf<T>() }
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    val textStyle = textStyles.textStyle
    val selectedTextStyle = textStyles.selectedTextStyle
    val dividerColor = if (enabled) colors.dividerColor else colors.disabledDividerColor
    val selectedItemBackgroundColor = if (enabled) {
        colors.selectedItemBackgroundColor
    } else {
        colors.disabledSelectedItemBackgroundColor
    }
    val textColor = if (enabled) colors.textColor else colors.disabledTextColor
    val selectedTextColor = if (enabled) {
        colors.selectedTextColor
    } else {
        colors.disabledSelectedTextColor
    }

    LaunchedEffect(listState, adjustedItems, visibleItemsMiddle, enabled) {
        var lastCenteredItem: T? = null
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.isScrollInProgress,
                isProgrammaticSync
            )
        }
            .mapNotNull { (index, isScrollInProgress, programmaticSync) ->
                getItem(index + visibleItemsMiddle)?.let { item ->
                    Triple(item, isScrollInProgress, programmaticSync)
                }
            }
            .distinctUntilChanged()
            .collect { (item, isScrollInProgress, programmaticSync) ->
                if (!enabled || programmaticSync) {
                    centeredItemChangedDuringScroll = false
                    dispatchedItemsDuringScroll.clear()
                } else if (isScrollInProgress) {
                    if (lastCenteredItem != null && item != lastCenteredItem && currentHapticFeedbackEnabled) {
                        currentHapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                    }
                    if (item != currentSelectedItem) {
                        centeredItemChangedDuringScroll = true
                        dispatchedItemsDuringScroll.add(item)
                        currentOnCenteredItemChange(item)
                    }
                } else if (centeredItemChangedDuringScroll) {
                    centeredItemChangedDuringScroll = false
                    dispatchedItemsDuringScroll.clear()
                    currentOnSelectionSettled(item)
                } else {
                    dispatchedItemsDuringScroll.clear()
                }
                lastCenteredItem = item
            }
    }

    LaunchedEffect(
        listState,
        items,
        visibleItemsMiddle,
        visibleItemsCount,
        isInfinity,
        listScrollCount,
        selectedItem
    ) {
        val currentCenterIndex = listState.firstVisibleItemIndex + visibleItemsMiddle
        val currentCenteredItem = getItem(currentCenterIndex)
        if (currentCenteredItem == selectedItem) {
            return@LaunchedEffect
        }
        if (listState.isScrollInProgress && selectedItem in dispatchedItemsDuringScroll) {
            return@LaunchedEffect
        }

        val maxFirstVisibleIndex = (listScrollCount - visibleItemsCount).coerceAtLeast(0)
        val targetFirstVisibleIndex = if (isInfinity) {
            val itemCount = items.size
            val currentCycleStart = currentCenterIndex - currentCenterIndex.mod(itemCount)
            val targetFirstVisibleIndex = listOf(
                currentCycleStart - itemCount + selectedItemIndex,
                currentCycleStart + selectedItemIndex,
                currentCycleStart + itemCount + selectedItemIndex
            )
                .map { targetCenterIndex -> targetCenterIndex - visibleItemsMiddle }
                .filter { it in 0..maxFirstVisibleIndex }
                .minByOrNull { abs((it + visibleItemsMiddle) - currentCenterIndex) }

            targetFirstVisibleIndex
                ?: (listScrollMiddle - listScrollMiddle % itemCount - visibleItemsMiddle + selectedItemIndex)
        } else {
            selectedItemIndex
        }.coerceIn(0, maxFirstVisibleIndex)

        if (targetFirstVisibleIndex != listState.firstVisibleItemIndex) {
            isProgrammaticSync = true
            try {
                listState.scrollToItem(targetFirstVisibleIndex)
            } finally {
                isProgrammaticSync = false
            }
        }
    }

    val normalizedPickerLabel = semantics.pickerLabel.asPickerSemanticsLabelOrNull()
    val normalizedPreviousItemActionLabel =
        semantics.previousItemActionLabel.asPickerSemanticsLabelOrNull()
    val normalizedNextItemActionLabel =
        semantics.nextItemActionLabel.asPickerSemanticsLabelOrNull()
    val selectedItemText = format.itemText(selectedItem)
    val selectedItemDescription = format.itemContentDescription?.invoke(selectedItem) ?: selectedItemText
    val pickerDescription = pickerSemanticsDescription(normalizedPickerLabel, selectedItemDescription)
    val hasPickerDescription = pickerDescription.isNotBlank()

    fun scrollToFirstVisibleItemIndex(targetFirstVisibleIndex: Int): Boolean {
        if (targetFirstVisibleIndex == listState.firstVisibleItemIndex) return false

        scope.launch {
            listState.animateScrollToItem(targetFirstVisibleIndex)
        }
        return true
    }

    fun adjacentFirstVisibleItemIndex(offset: Int): Int? = pickerTargetFirstVisibleItemIndex(
        currentFirstVisibleItemIndex = listState.firstVisibleItemIndex,
        itemCount = items.size,
        visibleItemsCount = visibleItemsCount,
        listScrollCount = listScrollCount,
        isInfinity = isInfinity,
        offset = offset
    )

    fun selectAdjacentItem(offset: Int): Boolean {
        val targetFirstVisibleIndex = adjacentFirstVisibleItemIndex(offset) ?: return false
        return scrollToFirstVisibleItemIndex(targetFirstVisibleIndex)
    }

    fun selectBoundaryItem(isStart: Boolean): Boolean {
        if (isInfinity || items.size <= 1) return false

        val maxFirstVisibleIndex = (listScrollCount - visibleItemsCount).coerceAtLeast(0)
        val targetFirstVisibleIndex = if (isStart) 0 else maxFirstVisibleIndex
        return scrollToFirstVisibleItemIndex(targetFirstVisibleIndex)
    }

    fun handleKeyEvent(keyEvent: KeyEvent): Boolean {
        if (!enabled || keyEvent.type != KeyEventType.KeyDown) return false

        return when (keyEvent.key) {
            Key.DirectionUp -> {
                selectAdjacentItem(offset = -1)
                true
            }
            Key.DirectionDown -> {
                selectAdjacentItem(offset = 1)
                true
            }
            Key.PageUp -> {
                selectAdjacentItem(offset = -visibleItemsCount)
                true
            }
            Key.PageDown -> {
                selectAdjacentItem(offset = visibleItemsCount)
                true
            }
            Key.MoveHome -> {
                if (isInfinity) {
                    false
                } else {
                    selectBoundaryItem(isStart = true)
                    true
                }
            }
            Key.MoveEnd -> {
                if (isInfinity) {
                    false
                } else {
                    selectBoundaryItem(isStart = false)
                    true
                }
            }
            else -> false
        }
    }

    fun fallbackDistanceFractionFor(index: Int): Float {
        val centerIndex = listState.firstVisibleItemIndex + visibleItemsMiddle
        val itemDistance = (index - centerIndex).coerceIn(-1, 1)
        return abs(itemDistance).toFloat()
    }

    fun fallbackSignedWheelDistanceFor(index: Int): Float {
        val centerIndex = listState.firstVisibleItemIndex + visibleItemsMiddle
        val maxDistance = visibleItemsMiddle.coerceAtLeast(1).toFloat()
        return ((index - centerIndex) / maxDistance).coerceIn(-1f, 1f)
    }

    val semanticsActions = buildList {
        if (enabled && normalizedPreviousItemActionLabel != null && adjacentFirstVisibleItemIndex(offset = -1) != null) {
            add(
                CustomAccessibilityAction(
                    label = normalizedPreviousItemActionLabel,
                    action = { selectAdjacentItem(offset = -1) }
                )
            )
        }
        if (enabled && normalizedNextItemActionLabel != null && adjacentFirstVisibleItemIndex(offset = 1) != null) {
            add(
                CustomAccessibilityAction(
                    label = normalizedNextItemActionLabel,
                    action = { selectAdjacentItem(offset = 1) }
                )
            )
        }
    }

    Box(
        modifier = modifier
            .onPreviewKeyEvent(::handleKeyEvent)
            .focusable(enabled = enabled)
            .semantics {
            // Provide picker-level semantics information
            if (hasPickerDescription) {
                contentDescription = pickerDescription
                stateDescription = selectedItemDescription
                liveRegion = LiveRegionMode.Polite
            }
            if (!enabled) {
                disabled()
            }
            collectionInfo = CollectionInfo(rowCount = items.size, columnCount = 1)
            if (hasPickerDescription && semanticsActions.isNotEmpty()) {
                customActions = semanticsActions
            }
        }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .background(
                    color = selectedItemBackgroundColor,
                    shape = selectedItemBackgroundShape
                )
                .fillMaxWidth()
                .height(itemHeight)
        ) {
            if (isDividerVisible) {
                PickerDivider(
                    width = dividerWidth,
                    color = dividerColor,
                    thickness = dividerThickness,
                    shape = dividerShape,
                    alignment = Alignment.TopCenter
                )

                PickerDivider(
                    width = dividerWidth,
                    color = dividerColor,
                    thickness = dividerThickness,
                    shape = dividerShape,
                    alignment = Alignment.BottomCenter
                )
            }
        }

        val sharedInteractionSource = remember { MutableInteractionSource() }

        key(adjustedItems, listScrollCount) {
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                userScrollEnabled = enabled,
                horizontalAlignment = horizontalAlignment,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .height(itemHeight * visibleItemsCount)
                    .fadingEdge(fadingEdgeGradient)
            ) {
                items(
                    listScrollCount,
                    key = { it },
                ) { index ->
                    val item = getItem(index)
                    val isSelected = item == selectedItem
                    val fraction by remember(listState, index, itemHeightPx, visibleItemsMiddle) {
                        derivedStateOf {
                            val currentItem =
                                listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == index }
                            currentItem?.offset?.let { offset ->
                                if (itemHeightPx <= 0f) {
                                    fallbackDistanceFractionFor(index)
                                } else {
                                    val fraction =
                                        (offset - itemHeightPx * visibleItemsMiddle) / itemHeightPx
                                    abs(fraction.coerceIn(-1f, 1f))
                                }
                            } ?: fallbackDistanceFractionFor(index)
                        }
                    }

                    val signedWheelDistance by remember(listState, index, itemHeightPx, visibleItemsMiddle, wheelCurvature) {
                        derivedStateOf {
                            if (wheelCurvature == 0f) {
                                0f
                            } else {
                                val currentItem =
                                    listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == index }
                                currentItem?.offset?.let { offset ->
                                    if (itemHeightPx <= 0f) {
                                        fallbackSignedWheelDistanceFor(index)
                                    } else {
                                        val maxOffset = itemHeightPx * visibleItemsMiddle.coerceAtLeast(1)
                                        ((offset - itemHeightPx * visibleItemsMiddle) / maxOffset)
                                            .coerceIn(-1f, 1f)
                                    }
                                } ?: fallbackSignedWheelDistanceFor(index)
                            }
                        }
                    }

                    val itemText = item?.let(format.itemText) ?: ""
                    val itemDescription = item?.let { value ->
                        format.itemContentDescription?.invoke(value) ?: itemText
                    } ?: ""
                    val itemContentColor = lerp(
                        start = selectedTextColor,
                        stop = textColor,
                        fraction = fraction
                    )
                    val itemTextStyle = interpolatePickerTextStyle(
                        selectedTextStyle = selectedTextStyle,
                        textStyle = textStyle,
                        contentColor = itemContentColor,
                        fraction = fraction
                    )
                    val itemIndex = if (isInfinity) {
                        index % items.size
                    } else {
                        (index - visibleItemsMiddle).coerceAtLeast(0)
                    }
                    val curvatureModifier = if (wheelCurvature > 0f) {
                        val transform = wheelCurvatureTransform(
                            signedDistance = signedWheelDistance,
                            wheelCurvature = wheelCurvature
                        )
                        Modifier.graphicsLayer {
                            rotationX = transform.rotationX
                            scaleX = transform.scaleX
                            scaleY = transform.scaleY
                            cameraDistance = transform.cameraDistance
                        }
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .height(itemHeight)
                            .fillMaxWidth()
                            .then(curvatureModifier)
                            .semantics {
                                if (item != null) {
                                    role = Role.Button
                                    // Enhanced content description with picker context
                                    contentDescription =
                                        pickerSemanticsDescription(normalizedPickerLabel, itemDescription)
                                    selected = isSelected
                                    collectionItemInfo = CollectionItemInfo(
                                        rowIndex = itemIndex,
                                        rowSpan = 1,
                                        columnIndex = 0,
                                        columnSpan = 1
                                    )
                                }
                            }
                            .clickable(
                                enabled = enabled && item != null,
                                role = Role.Button,
                                indication = null,
                                interactionSource = sharedInteractionSource,
                                onClick = {
                                    val currentCenterIndex =
                                        listState.firstVisibleItemIndex + visibleItemsMiddle
                                    if (index != currentCenterIndex) {
                                        scope.launch {
                                            val targetIndex = (index - visibleItemsMiddle)
                                                .coerceIn(0, listScrollCount - 1)
                                            listState.animateScrollToItem(targetIndex)
                                        }
                                    }
                                }
                            )
                            .padding(itemPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item != null) {
                            if (content != null) {
                                content(
                                    PickerItemScope(
                                        item = item,
                                        text = itemText,
                                        isSelected = isSelected,
                                        isEnabled = enabled,
                                        distanceFraction = fraction,
                                        textStyle = itemTextStyle,
                                        contentColor = itemContentColor
                                    )
                                )
                            } else {
                                // BasicText, not material3 Text: itemTextStyle already carries
                                // the interpolated color and size, so the material3 wrapper would
                                // only re-derive values this picker has already resolved.
                                BasicText(
                                    text = itemText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = itemTextStyle.copy(textAlign = TextAlign.Center)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders a single selection divider line for [Picker].
 *
 * Uses a plain [Box] rather than [androidx.compose.material3.HorizontalDivider] because the latter
 * forces `fillMaxWidth`, which would prevent [PickerDividerWidth.Fraction] and
 * [PickerDividerWidth.Fixed] from controlling the divider width.
 */
@Composable
private fun BoxScope.PickerDivider(
    width: PickerDividerWidth,
    color: Color,
    thickness: Dp,
    shape: Shape,
    alignment: Alignment
) {
    val widthModifier = when (width) {
        PickerDividerWidth.Fill -> Modifier.fillMaxWidth()
        is PickerDividerWidth.Fraction -> Modifier.fillMaxWidth(width.fraction)
        is PickerDividerWidth.Fixed -> Modifier.width(width.width)
    }
    Box(
        modifier = Modifier
            .then(widthModifier)
            .height(thickness)
            .background(color = color, shape = shape)
            .align(alignment)
    )
}

private const val WHEEL_CURVATURE_MAX_ROTATION_X_DEGREES = 45f
private const val WHEEL_CURVATURE_MAX_SCALE_X_REDUCTION = 0.12f
private const val WHEEL_CURVATURE_MAX_SCALE_Y_REDUCTION = 0.15f
private const val WHEEL_CURVATURE_CAMERA_DISTANCE = 12f

internal data class WheelCurvatureTransform(
    val rotationX: Float,
    val scaleX: Float,
    val scaleY: Float,
    val cameraDistance: Float
)

internal fun wheelCurvatureTransform(
    signedDistance: Float,
    wheelCurvature: Float
): WheelCurvatureTransform {
    val clampedCurvature = wheelCurvature.coerceIn(0f, 1f)
    val clampedDistance = signedDistance.coerceIn(-1f, 1f)
    if (clampedCurvature == 0f || clampedDistance == 0f) {
        return WheelCurvatureTransform(
            rotationX = 0f,
            scaleX = 1f,
            scaleY = 1f,
            cameraDistance = WHEEL_CURVATURE_CAMERA_DISTANCE
        )
    }
    val absDistance = abs(clampedDistance)
    return WheelCurvatureTransform(
        rotationX = -clampedDistance * clampedCurvature * WHEEL_CURVATURE_MAX_ROTATION_X_DEGREES,
        scaleX = 1f - absDistance * clampedCurvature * WHEEL_CURVATURE_MAX_SCALE_X_REDUCTION,
        scaleY = 1f - absDistance * clampedCurvature * WHEEL_CURVATURE_MAX_SCALE_Y_REDUCTION,
        cameraDistance = WHEEL_CURVATURE_CAMERA_DISTANCE
    )
}

internal fun pickerTargetFirstVisibleItemIndex(
    currentFirstVisibleItemIndex: Int,
    itemCount: Int,
    visibleItemsCount: Int,
    listScrollCount: Int,
    isInfinity: Boolean,
    offset: Int
): Int? {
    if (itemCount <= 1 || offset == 0) return null

    val maxFirstVisibleIndex = (listScrollCount - visibleItemsCount).coerceAtLeast(0)
    val rawTarget = currentFirstVisibleItemIndex + offset

    return if (isInfinity) {
        if (rawTarget in 0..maxFirstVisibleIndex) {
            rawTarget
        } else {
            val visibleItemsMiddle = visibleItemsCount / 2
            val listScrollMiddle = listScrollCount / 2
            val currentCenterIndex = currentFirstVisibleItemIndex + visibleItemsMiddle
            val targetItemIndex = (currentCenterIndex + offset).mod(itemCount)
            (listScrollMiddle - listScrollMiddle % itemCount - visibleItemsMiddle + targetItemIndex)
                .coerceIn(0, maxFirstVisibleIndex)
        }
    } else {
        rawTarget
            .coerceIn(0, maxFirstVisibleIndex)
            .takeIf { it != currentFirstVisibleItemIndex }
    }
}

internal fun interpolatePickerTextStyle(
    selectedTextStyle: TextStyle,
    textStyle: TextStyle,
    contentColor: Color,
    fraction: Float
): TextStyle = lerpTextStyle(
    start = selectedTextStyle,
    stop = textStyle,
    fraction = fraction
).copy(
    color = contentColor
)

@Composable
internal fun <T : Any> rememberAdaptedPickerItemContent(
    itemContent: (@Composable (PickerItemScope<String>) -> Unit)?
): (@Composable (PickerItemScope<T>) -> Unit)? = remember(itemContent) {
    if (itemContent == null) {
        null
    } else {
        { scope ->
            itemContent(
                PickerItemScope(
                    item = scope.text,
                    text = scope.text,
                    isSelected = scope.isSelected,
                    isEnabled = scope.isEnabled,
                    distanceFraction = scope.distanceFraction,
                    textStyle = scope.textStyle,
                    contentColor = scope.contentColor
                )
            )
        }
    }
}

internal fun <T : Any> validatePickerInput(
    items: List<T>,
    selectedItem: T,
    visibleItemsCount: Int
) {
    require(items.isNotEmpty()) {
        "Picker items must not be empty. Provide at least one item and keep selectedItem from that list."
    }
    require(items.distinct().size == items.size) {
        "Picker items must not contain duplicate values because Picker uses item equality as its " +
                "selection key. Use stable unique item values or pass unique IDs as items when " +
                "display labels repeat."
    }
    require(selectedItem in items) {
        "selectedItem must exist in items. Picker<T> is controlled, so update the app-owned " +
                "selectedItem when items change or coerce it to one of items before composing " +
                "Picker. selectedItem=$selectedItem, items=$items"
    }
    require(visibleItemsCount > 0 && visibleItemsCount % 2 == 1) {
        "PickerDefaults.style(visibleItemsCount = ...) must use a positive odd number, but was " +
                "$visibleItemsCount."
    }
}

private fun String?.asPickerSemanticsLabelOrNull(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() }

internal fun pickerSemanticsDescription(label: String?, value: String): String {
    val normalizedLabel = label.asPickerSemanticsLabelOrNull()
    return when {
        normalizedLabel != null && value.isNotBlank() -> "$normalizedLabel: $value"
        normalizedLabel != null -> normalizedLabel
        else -> value
    }
}

/**
 * Apply a fading edge effect to a modifier.
 *
 * @param brush The gradient brush to use for the fading effect.
 * @return The modified modifier with the fading edge effect.
 */
private fun Modifier.fadingEdge(brush: Brush) = this
    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        drawRect(brush = brush, blendMode = BlendMode.DstIn)
    }

@Preview(name = "Basic Picker", group = "Picker - Basic", showBackground = true)
@Composable
private fun PickerPreview() {
    val items = listOf("1", "2", "3")
    var selectedItem by remember { mutableStateOf("1") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it }
    )
}

@Preview(name = "Long Text Items", group = "Picker - Variations", showBackground = true)
@Composable
private fun PickerLongTextPreview() {
    val items = listOf("Long Item 1", "Long Item 2", "Long Item 3")
    var selectedItem by remember { mutableStateOf("Long Item 1") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it }
    )
}

@Preview(name = "Many Items", group = "Picker - Variations", showBackground = true)
@Composable
private fun PickerManyItemsPreview() {
    val items = (1..100).map { "Item $it" }
    var selectedItem by remember { mutableStateOf("Item 50") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it }
    )
}

@Preview(name = "No Divider", group = "Picker - Variations", showBackground = true)
@Composable
private fun PickerNoDividerPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3")
    var selectedItem by remember { mutableStateOf("Item 2") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(isDividerVisible = false)
    )
}

@Preview(name = "Custom Colors", group = "Picker - Styles", showBackground = true)
@Composable
private fun PickerCustomColorsPreview() {
    val items = listOf("Red", "Green", "Blue")
    var selectedItem by remember { mutableStateOf("Blue") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(
            colors = PickerDefaults.colors(
                dividerColor = androidx.compose.ui.graphics.Color.Blue,
                selectedTextColor = androidx.compose.ui.graphics.Color.Blue,
                textColor = androidx.compose.ui.graphics.Color.Gray
            )
        )
    )
}

@Preview(name = "Bounded Scroll", group = "Picker - Variations", showBackground = true)
@Composable
private fun PickerBoundedPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5")
    var selectedItem by remember { mutableStateOf("Item 2") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        isInfinity = false
    )
}

@Preview(name = "5 Visible Items", group = "Picker - Styles", showBackground = true)
@Composable
private fun Picker5VisibleItemsPreview() {
    val items = (1..10).map { "Item $it" }
    var selectedItem by remember { mutableStateOf("Item 5") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(visibleItemsCount = 5)
    )
}

@Preview(name = "Fraction Divider Width", group = "Picker - Styles", showBackground = true)
@Composable
private fun PickerFractionDividerWidthPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3")
    var selectedItem by remember { mutableStateOf("Item 2") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(dividerWidth = PickerDividerWidth.Fraction(0.6f))
    )
}

@Preview(name = "Fixed Divider Width", group = "Picker - Styles", showBackground = true)
@Composable
private fun PickerFixedDividerWidthPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3")
    var selectedItem by remember { mutableStateOf("Item 2") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(dividerWidth = PickerDividerWidth.Fixed(48.dp))
    )
}

@Preview(name = "Selected Background", group = "Picker - Styles", showBackground = true)
@Composable
private fun PickerSelectedBackgroundPreview() {
    val items = listOf("Item 1", "Item 2", "Item 3")
    var selectedItem by remember { mutableStateOf("Item 2") }
    Picker(
        items = items,
        selectedItem = selectedItem,
        onSelectedItemChange = { selectedItem = it },
        style = PickerDefaults.style(
            colors = PickerDefaults.colors(
                dividerColor = androidx.compose.ui.graphics.Color.Blue,
                selectedTextColor = androidx.compose.ui.graphics.Color.Blue,
                textColor = androidx.compose.ui.graphics.Color.Gray,
                selectedItemBackgroundColor = androidx.compose.ui.graphics.Color.Blue.copy(alpha = 0.1f)
            )
        )
    )
}
