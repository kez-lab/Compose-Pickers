package io.github.kezlab.compose.pickers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.DateRangePicker
import io.github.kezlab.compose.pickers.date.YearMonthPicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import io.github.kezlab.compose.pickers.date.rememberDateRangePickerState
import io.github.kezlab.compose.pickers.date.rememberYearMonthPickerState
import io.github.kezlab.compose.pickers.datetime.DateTimePicker
import io.github.kezlab.compose.pickers.datetime.rememberDateTimePickerState
import io.github.kezlab.compose.pickers.duration.DurationPicker
import io.github.kezlab.compose.pickers.duration.rememberDurationPickerState
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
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

    @Test
    fun wheelPickerGroup_sharesStyleAndSupportsSideBySideSelectionAndDisabledState() {
        var selectedLeft = "10"
        var selectedRight = "30"

        composeRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                var left by remember { mutableStateOf("10") }
                var right by remember { mutableStateOf("30") }
                val cupertino = PickerDefaults.cupertinoStyle()

                Column {
                    WheelPickerGroup(
                        style = cupertino,
                        spacing = 8.dp
                    ) {
                        WheelPicker(
                            items = listOf("09", "10", "11"),
                            selectedItem = left,
                            onSelectedItemChange = {
                                left = it
                                selectedLeft = it
                            },
                            modifier = Modifier.weight(1f),
                            semantics = PickerDefaults.semantics(pickerLabel = "Left"),
                            isInfinity = false
                        )
                        BasicText(":", style = cupertino.textStyles.selectedTextStyle)
                        WheelPicker(
                            items = listOf("15", "30", "45"),
                            selectedItem = right,
                            onSelectedItemChange = {
                                right = it
                                selectedRight = it
                            },
                            modifier = Modifier.weight(1f),
                            semantics = PickerDefaults.semantics(pickerLabel = "Right"),
                            isInfinity = false
                        )
                    }

                    WheelPickerGroup(
                        enabled = false,
                        style = cupertino
                    ) {
                        WheelPicker(
                            items = listOf("A", "B", "C"),
                            selectedItem = "B",
                            onSelectedItemChange = {},
                            modifier = Modifier.weight(1f),
                            semantics = PickerDefaults.semantics(pickerLabel = "DisabledGroup"),
                            isInfinity = false
                        )
                    }
                }
            }
        }

        composeRule.onNode(hasContentDescription("Left: 10") and isSelected()).assertIsDisplayed()
        composeRule.onNode(hasContentDescription("Right: 30") and isSelected()).assertIsDisplayed()
        composeRule.onNodeWithText(":").assertIsDisplayed()
        composeRule.onNode(hasContentDescription("DisabledGroup: B") and isSelected()).assertIsNotEnabled()

        composeRule.onNode(hasContentDescription("Left: 11")).performClick()
        composeRule.waitForIdle()
        assertEquals("11", selectedLeft)
        assertEquals("30", selectedRight)
    }

    @Test
    fun compositePickers_renderCustomItemContentAndSharedBackgroundWithSpacing() {
        var activeCase by mutableIntStateOf(0)

        composeRule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                val style = PickerDefaults.cupertinoStyle()
                val sharedIndicator = PickerDefaults.selectionIndicator(
                    style = style,
                    backgroundMode = PickerSelectionBackgroundMode.SHARED
                )

                when (activeCase) {
                    0 -> DatePicker(
                        state = rememberDatePickerState(initialDate = LocalDate(2026, 6, 15)),
                        style = style,
                        selectionIndicator = sharedIndicator,
                        spacingBetweenPickers = 8.dp
                    ) { scope ->
                        BasicText(text = "[${scope.text}]", style = scope.textStyle)
                    }

                    1 -> TimePicker(
                        state = rememberTimePickerState(
                            initialTime = LocalTime(9, 30),
                            timeFormat = TimeFormat.HOUR_24
                        ),
                        style = style,
                        selectionIndicator = sharedIndicator,
                        spacingBetweenPickers = 8.dp
                    ) { scope ->
                        BasicText(text = "T:${scope.text}", style = scope.textStyle)
                    }

                    2 -> YearMonthPicker(
                        state = rememberYearMonthPickerState(initialYearMonth = YearMonth(2026, 7)),
                        style = style
                    ) { scope ->
                        BasicText(text = "YM:${scope.text}", style = scope.textStyle)
                    }

                    3 -> DurationPicker(
                        state = rememberDurationPickerState(initialDuration = 1.hours + 20.minutes),
                        style = style
                    ) { scope ->
                        BasicText(text = "D:${scope.text}", style = scope.textStyle)
                    }

                    4 -> DateTimePicker(
                        state = rememberDateTimePickerState(
                            initialDateTime = LocalDateTime(2026, 8, 19, 14, 45)
                        ),
                        style = style
                    ) { scope ->
                        BasicText(text = "DT:${scope.text}", style = scope.textStyle)
                    }

                    5 -> DateRangePicker(
                        state = rememberDateRangePickerState(
                            initialStartDate = LocalDate(2026, 5, 1),
                            initialEndDate = LocalDate(2026, 5, 10)
                        ),
                        style = PickerDefaults.material3Style()
                    ) { scope ->
                        BasicText(text = "DR:${scope.text}", style = scope.textStyle)
                    }
                }
            }
        }

        composeRule.onNodeWithText("[2026]").assertIsDisplayed()

        activeCase = 1
        composeRule.onNodeWithText("T:30").assertIsDisplayed()

        activeCase = 2
        composeRule.onNodeWithText("YM:2026").assertIsDisplayed()

        activeCase = 3
        composeRule.onNodeWithText("D:20").assertIsDisplayed()

        activeCase = 4
        composeRule.onNodeWithText("DT:45").assertIsDisplayed()

        activeCase = 5
        composeRule.onNodeWithText("DR:10").assertIsDisplayed()
    }
}
