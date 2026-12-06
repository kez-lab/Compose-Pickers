package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PickerStylePresetsTest {

    private fun testStyle(
        selectedItemBackgroundColor: Color = Color.Transparent,
        wheelCurvature: Float = 0f
    ): PickerStyle = PickerStyle(
        visibleItemsCount = 3,
        colors = PickerColors(
            dividerColor = Color.Gray,
            selectedItemBackgroundColor = selectedItemBackgroundColor,
            textColor = Color.DarkGray,
            selectedTextColor = Color.Black
        ),
        textStyles = PickerTextStyles(
            textStyle = TextStyle(fontSize = 16.sp),
            selectedTextStyle = TextStyle(fontSize = 22.sp)
        ),
        selectedItemBackgroundShape = RoundedCornerShape(10.dp),
        itemPadding = PaddingValues(8.dp),
        fadingEdgeGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
        horizontalAlignment = Alignment.CenterHorizontally,
        dividerThickness = 1.dp,
        dividerShape = RoundedCornerShape(4.dp),
        dividerWidth = PickerDividerWidth.Fill,
        isDividerVisible = true,
        wheelCurvature = wheelCurvature
    )

    @Test
    fun pickerStyle_invalidWheelCurvature_throwsIllegalArgumentException() {
        assertFailsWith<IllegalArgumentException> { testStyle(wheelCurvature = -0.01f) }
        assertFailsWith<IllegalArgumentException> { testStyle(wheelCurvature = 1.01f) }
        assertFailsWith<IllegalArgumentException> { testStyle(wheelCurvature = Float.NaN) }
        assertFailsWith<IllegalArgumentException> { testStyle(wheelCurvature = Float.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { testStyle(wheelCurvature = Float.NEGATIVE_INFINITY) }
    }

    @Test
    fun pickerStyle_boundaryWheelCurvature_succeeds() {
        assertEquals(0f, testStyle(wheelCurvature = 0f).wheelCurvature)
        assertEquals(0.5f, testStyle(wheelCurvature = 0.5f).wheelCurvature)
        assertEquals(1f, testStyle(wheelCurvature = 1f).wheelCurvature)
    }

    @Test
    fun wheelCurvatureTransform_zeroCurvature_returnsIdentity() {
        val transform = wheelCurvatureTransform(signedDistance = -1f, wheelCurvature = 0f)
        assertEquals(0f, transform.rotationX)
        assertEquals(1f, transform.scaleX)
        assertEquals(1f, transform.scaleY)
    }

    @Test
    fun wheelCurvatureTransform_centerItem_returnsIdentityEvenWithCurvature() {
        val transform = wheelCurvatureTransform(signedDistance = 0f, wheelCurvature = 1f)
        assertEquals(0f, transform.rotationX)
        assertEquals(1f, transform.scaleX)
        assertEquals(1f, transform.scaleY)
    }

    @Test
    fun wheelCurvatureTransform_aboveAndBelowCenter_areSymmetric() {
        val top = wheelCurvatureTransform(signedDistance = -0.5f, wheelCurvature = 0.5f)
        val bottom = wheelCurvatureTransform(signedDistance = 0.5f, wheelCurvature = 0.5f)

        assertTrue(top.rotationX > 0f)
        assertTrue(bottom.rotationX < 0f)
        assertEquals(-bottom.rotationX, top.rotationX)
        assertEquals(top.scaleX, bottom.scaleX)
        assertEquals(top.scaleY, bottom.scaleY)
        assertTrue(top.scaleX in 0.85f..1f)
        assertTrue(top.scaleY in 0.85f..1f)
    }

    @Test
    fun wheelCurvatureTransform_clampsOutOfRangeDistance() {
        val clamped = wheelCurvatureTransform(signedDistance = 2.5f, wheelCurvature = 0.5f)
        val edge = wheelCurvatureTransform(signedDistance = 1f, wheelCurvature = 0.5f)
        assertEquals(edge, clamped)
    }

    @Test
    fun sharedSelectionBackground_usedOnlyWhenZeroSpacingAndVisibleFill() {
        val transparentStyle = testStyle(selectedItemBackgroundColor = Color.Transparent)
        val tintedStyle = testStyle(selectedItemBackgroundColor = Color.LightGray)

        assertFalse(transparentStyle.shouldUseSharedSelectionBackground(spacingBetweenPickers = 0.dp))
        assertTrue(tintedStyle.shouldUseSharedSelectionBackground(spacingBetweenPickers = 0.dp))
        assertFalse(tintedStyle.shouldUseSharedSelectionBackground(spacingBetweenPickers = 8.dp))

        val columnStyle = tintedStyle.asCompositeColumnStyle(useSharedSelectionBackground = true)
        assertFalse(columnStyle.isDividerVisible)
        assertEquals(Color.Transparent, columnStyle.colors.selectedItemBackgroundColor)
        assertEquals(Color.Transparent, columnStyle.colors.disabledSelectedItemBackgroundColor)

        assertEquals(
            Color.LightGray,
            tintedStyle.selectionBandBackgroundColor(enabled = true, useSharedSelectionBackground = true)
        )
        assertEquals(
            tintedStyle.colors.disabledSelectedItemBackgroundColor,
            tintedStyle.selectionBandBackgroundColor(enabled = false, useSharedSelectionBackground = true)
        )
        assertEquals(
            Color.Transparent,
            tintedStyle.selectionBandBackgroundColor(enabled = true, useSharedSelectionBackground = false)
        )
    }

    @Test
    fun sharedSelectionBackground_respectsExplicitBackgroundMode() {
        val transparentStyle = testStyle(selectedItemBackgroundColor = Color.Transparent)
        val tintedStyle = testStyle(selectedItemBackgroundColor = Color.LightGray)

        assertFalse(
            transparentStyle.shouldUseSharedSelectionBackground(
                spacingBetweenPickers = 0.dp,
                backgroundMode = PickerSelectionBackgroundMode.SHARED
            )
        )
        assertTrue(
            tintedStyle.shouldUseSharedSelectionBackground(
                spacingBetweenPickers = 12.dp,
                backgroundMode = PickerSelectionBackgroundMode.SHARED
            )
        )
        assertFalse(
            tintedStyle.shouldUseSharedSelectionBackground(
                spacingBetweenPickers = 0.dp,
                backgroundMode = PickerSelectionBackgroundMode.PER_COLUMN
            )
        )
        assertTrue(
            tintedStyle.shouldUseSharedSelectionBackground(
                spacingBetweenPickers = 0.dp,
                backgroundMode = PickerSelectionBackgroundMode.AUTO
            )
        )
        assertFalse(
            tintedStyle.shouldUseSharedSelectionBackground(
                spacingBetweenPickers = 4.dp,
                backgroundMode = PickerSelectionBackgroundMode.AUTO
            )
        )
    }

    @Test
    fun interpolatePickerTextStyle_interpolatesFullStyleAndOverridesColor() {
        val selectedStyle = TextStyle(
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            fontFamily = FontFamily.Monospace,
            fontFeatureSettings = "tnum",
            color = Color.Red
        )
        val unselectedStyle = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp,
            fontFamily = FontFamily.SansSerif,
            fontFeatureSettings = "kern",
            color = Color.Blue
        )

        val atCenter = interpolatePickerTextStyle(
            selectedTextStyle = selectedStyle,
            textStyle = unselectedStyle,
            contentColor = Color.Black,
            fraction = 0f
        )
        assertEquals(22.sp, atCenter.fontSize)
        assertEquals(FontWeight.Bold, atCenter.fontWeight)
        assertEquals(2.sp, atCenter.letterSpacing)
        assertEquals(FontFamily.Monospace, atCenter.fontFamily)
        assertEquals("tnum", atCenter.fontFeatureSettings)
        assertEquals(Color.Black, atCenter.color)

        val atMid = interpolatePickerTextStyle(
            selectedTextStyle = selectedStyle,
            textStyle = unselectedStyle,
            contentColor = Color.DarkGray,
            fraction = 0.5f
        )
        assertEquals(19.sp, atMid.fontSize)
        assertEquals(1.sp, atMid.letterSpacing)
        assertEquals(Color.DarkGray, atMid.color)

        val atEdge = interpolatePickerTextStyle(
            selectedTextStyle = selectedStyle,
            textStyle = unselectedStyle,
            contentColor = Color.Gray,
            fraction = 1f
        )
        assertEquals(16.sp, atEdge.fontSize)
        assertEquals(FontWeight.Normal, atEdge.fontWeight)
        assertEquals(0.sp, atEdge.letterSpacing)
        assertEquals(FontFamily.SansSerif, atEdge.fontFamily)
        assertEquals("kern", atEdge.fontFeatureSettings)
        assertEquals(Color.Gray, atEdge.color)
    }

    @Test
    fun interpolatePickerTextStyle_handlesUnspecifiedUnitsSafely() {
        val style = interpolatePickerTextStyle(
            selectedTextStyle = TextStyle(fontSize = TextUnit.Unspecified, letterSpacing = TextUnit.Unspecified),
            textStyle = TextStyle(fontSize = 16.sp, letterSpacing = 0.5.sp),
            contentColor = Color.Black,
            fraction = 0.5f
        )
        assertEquals(Color.Black, style.color)
    }
}
