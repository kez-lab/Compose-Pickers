package io.github.kezlab.compose.pickers

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PickerKeyboardTargetIndexTest {

    @Test
    fun boundedMode_stepsAndClampsAtBoundaries() {
        // 5 items, visibleItemsCount = 3 -> listScrollCount = 7, maxFirstVisibleIndex = 4
        assertNull(
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 0,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = -1
            )
        )
        assertEquals(
            1,
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 0,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = 1
            )
        )
        // PageUp from index 1 clamps to 0
        assertEquals(
            0,
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 1,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = -3
            )
        )
        // PageDown from index 3 clamps to 4
        assertEquals(
            4,
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 3,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = 3
            )
        )
        // Already at last item
        assertNull(
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 4,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = 1
            )
        )
    }

    @Test
    fun infiniteMode_stepsAndRecentersAtBufferEdges() {
        // 5 items, visibleItemsCount = 3, listScrollCount = 5000 -> maxFirstVisibleIndex = 4997
        assertEquals(
            2500,
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 2499,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 5000,
                isInfinity = true,
                offset = 1
            )
        )
        // Stepping below 0 re-centers near listScrollMiddle with the exact wrapped item
        val lowerEdgeTarget = pickerTargetFirstVisibleItemIndex(
            currentFirstVisibleItemIndex = 0,
            itemCount = 5,
            visibleItemsCount = 3,
            listScrollCount = 5000,
            isInfinity = true,
            offset = -1
        )
        assertEquals(2499, lowerEdgeTarget)
        assertEquals(0, (lowerEdgeTarget!! + 1).mod(5))

        // Stepping past maxFirstVisibleIndex re-centers with the exact wrapped item
        val upperEdgeTarget = pickerTargetFirstVisibleItemIndex(
            currentFirstVisibleItemIndex = 4997,
            itemCount = 5,
            visibleItemsCount = 3,
            listScrollCount = 5000,
            isInfinity = true,
            offset = 1
        )
        assertEquals(2503, upperEdgeTarget)
        assertEquals(4, (upperEdgeTarget!! + 1).mod(5))
    }

    @Test
    fun singleItemOrZeroOffset_returnsNull() {
        assertNull(
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 0,
                itemCount = 1,
                visibleItemsCount = 3,
                listScrollCount = 3,
                isInfinity = false,
                offset = 1
            )
        )
        assertNull(
            pickerTargetFirstVisibleItemIndex(
                currentFirstVisibleItemIndex = 2,
                itemCount = 5,
                visibleItemsCount = 3,
                listScrollCount = 7,
                isInfinity = false,
                offset = 0
            )
        )
    }
}
