package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PickerStylePresetsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cupertinoStyle_defaults_haveExpectedVisualTokensAndCurvature() {
        var style: PickerStyle? = null

        composeRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                style = PickerDefaults.cupertinoStyle()
            }
        }

        val resolved = requireNotNull(style)
        assertEquals(5, resolved.visibleItemsCount)
        assertFalse(resolved.isDividerVisible)
        assertTrue(resolved.hapticFeedbackEnabled)
        assertEquals(0.5f, resolved.wheelCurvature)
        assertEquals(RoundedCornerShape(10.dp), resolved.selectedItemBackgroundShape)
        assertTrue(resolved.colors.selectedItemBackgroundColor.alpha > 0f)
        assertTrue(resolved.colors.textColor.alpha < resolved.colors.selectedTextColor.alpha)
    }

    @Test
    fun material3Style_usesMaterialThemeColorSchemeAndTypography() {
        val lightScheme = lightColorScheme()
        val darkScheme = darkColorScheme()
        var lightStyle: PickerStyle? = null
        var darkStyle: PickerStyle? = null

        composeRule.setContent {
            MaterialTheme(colorScheme = lightScheme) {
                lightStyle = PickerDefaults.material3Style()
            }
            MaterialTheme(colorScheme = darkScheme) {
                darkStyle = PickerDefaults.material3Style()
            }
        }

        val resolvedLight = requireNotNull(lightStyle)
        val resolvedDark = requireNotNull(darkStyle)

        assertEquals(PickerDefaults.VisibleItemsCount, resolvedLight.visibleItemsCount)
        assertFalse(resolvedLight.isDividerVisible)
        assertTrue(resolvedLight.hapticFeedbackEnabled)
        assertEquals(0f, resolvedLight.wheelCurvature)
        assertEquals(lightScheme.primaryContainer, resolvedLight.colors.selectedItemBackgroundColor)
        assertEquals(lightScheme.onPrimaryContainer, resolvedLight.colors.selectedTextColor)
        assertEquals(lightScheme.onSurfaceVariant, resolvedLight.colors.textColor)

        assertEquals(darkScheme.primaryContainer, resolvedDark.colors.selectedItemBackgroundColor)
        assertEquals(darkScheme.onPrimaryContainer, resolvedDark.colors.selectedTextColor)
        assertNotEquals(
            resolvedLight.colors.selectedItemBackgroundColor,
            resolvedDark.colors.selectedItemBackgroundColor
        )
    }

    @Test
    fun presets_supportOptionalOverridesAndCopy() {
        var customCupertino: PickerStyle? = null
        var customMaterial3: PickerStyle? = null

        composeRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                customCupertino = PickerDefaults.cupertinoStyle(
                    visibleItemsCount = 3,
                    wheelCurvature = 0.25f,
                    hapticFeedbackEnabled = false
                )
                customMaterial3 = PickerDefaults.material3Style(
                    visibleItemsCount = 5,
                    wheelCurvature = 0.35f,
                    isDividerVisible = true
                ).copy(selectedItemBackgroundShape = RoundedCornerShape(24.dp))
            }
        }

        val cupertino = requireNotNull(customCupertino)
        assertEquals(3, cupertino.visibleItemsCount)
        assertEquals(0.25f, cupertino.wheelCurvature)
        assertFalse(cupertino.hapticFeedbackEnabled)

        val material3 = requireNotNull(customMaterial3)
        assertEquals(5, material3.visibleItemsCount)
        assertEquals(0.35f, material3.wheelCurvature)
        assertTrue(material3.isDividerVisible)
        assertEquals(RoundedCornerShape(24.dp), material3.selectedItemBackgroundShape)
    }

    @Test
    fun wheelPickerAndDatePicker_composeWithCupertinoPreset() {
        composeRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                Column {
                    WheelPicker(
                        items = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon"),
                        selectedItem = "Gamma",
                        onSelectedItemChange = {},
                        style = PickerDefaults.cupertinoStyle(),
                        semantics = PickerDefaults.semantics(pickerLabel = "Option"),
                        isInfinity = false
                    )
                    DatePicker(
                        state = rememberDatePickerState(initialDate = LocalDate(2026, 6, 15)),
                        style = PickerDefaults.cupertinoStyle()
                    )
                }
            }
        }

        composeRule.onNode(hasContentDescription("Option: Gamma") and isSelected()).assertIsDisplayed()
        composeRule.onNode(hasContentDescription("Year: 2026") and isSelected()).assertIsDisplayed()
    }

    @Test
    fun timePicker_composesWithMaterial3Preset() {
        composeRule.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                TimePicker(
                    state = rememberTimePickerState(
                        initialTime = LocalTime(9, 30),
                        timeFormat = TimeFormat.HOUR_12
                    ),
                    style = PickerDefaults.material3Style()
                )
            }
        }

        composeRule.onNode(hasContentDescription("Hour: 9") and isSelected()).assertIsDisplayed()
        composeRule.onNode(hasContentDescription("Minute: 30") and isSelected()).assertIsDisplayed()
    }
}
