package io.github.kezlab.compose.pickers.sample.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Calendar
import compose.icons.feathericons.Clock
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.WheelPicker
import io.github.kezlab.compose.pickers.WheelPickerGroup
import io.github.kezlab.compose.pickers.currentDateTime
import io.github.kezlab.compose.pickers.date.DatePicker
import io.github.kezlab.compose.pickers.date.rememberDatePickerState
import io.github.kezlab.compose.pickers.sample.formatTime12
import io.github.kezlab.compose.pickers.sample.getMonthName
import io.github.kezlab.compose.pickers.sample.getTimePeriodContentDescription
import io.github.kezlab.compose.pickers.time.TimeFormat
import io.github.kezlab.compose.pickers.time.TimePicker
import io.github.kezlab.compose.pickers.time.rememberTimePickerState

private enum class SampleStylePreset(
    val label: String,
    val apiLabel: String
) {
    DEFAULT("Default", "PickerDefaults.style()"),
    CUPERTINO("Cupertino", "PickerDefaults.cupertinoStyle()"),
    MATERIAL3("Material 3", "PickerDefaults.material3Style()")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StylePresetsSampleScreen(
    onBackPressed: () -> Unit = {}
) {
    val now = remember { currentDateTime() }
    val dateState = rememberDatePickerState(initialDate = now.date)
    val timeState = rememberTimePickerState(
        initialTime = now.time,
        timeFormat = TimeFormat.HOUR_12
    )
    var selectedPreset by remember { mutableStateOf(SampleStylePreset.CUPERTINO) }
    var customMinutes by remember { mutableStateOf(15) }
    var customSeconds by remember { mutableStateOf(30) }

    val pickerStyle = when (selectedPreset) {
        SampleStylePreset.DEFAULT -> PickerDefaults.style()
        SampleStylePreset.CUPERTINO -> PickerDefaults.cupertinoStyle()
        SampleStylePreset.MATERIAL3 -> PickerDefaults.material3Style()
    }

    val selectedDateText = remember(dateState.selectedDate) {
        "${getMonthName(dateState.selectedMonth)} ${dateState.selectedDay}, ${dateState.selectedYear}"
    }
    val selectedTimeText = remember(
        timeState.selectedHour,
        timeState.selectedMinute,
        timeState.selectedPeriod
    ) {
        formatTime12(timeState.selectedHour, timeState.selectedMinute, timeState.selectedPeriod)
    }

    Scaffold(
        topBar = {
            SampleTopAppBar(
                title = "Style Presets",
                onBackPressed = onBackPressed
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                SampleStylePreset.entries.forEach { preset ->
                    FilterChip(
                        selected = selectedPreset == preset,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.label) }
                    )
                }
            }

            Text(
                text = "Active preset: ${selectedPreset.apiLabel}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SelectedValueCard(
                icon = FeatherIcons.Calendar,
                label = "Selected date",
                value = selectedDateText,
                supportingText = selectedPreset.apiLabel
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DatePicker(
                        state = dateState,
                        style = pickerStyle,
                        format = PickerDefaults.datePickerFormat(
                            monthItemText = { getMonthName(it) }
                        )
                    )
                }
            }

            SelectedValueCard(
                icon = FeatherIcons.Clock,
                label = "Selected time",
                value = selectedTimeText,
                supportingText = selectedPreset.apiLabel
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TimePicker(
                        state = timeState,
                        style = pickerStyle,
                        format = PickerDefaults.timePickerFormat(
                            hourItemText = { it.toString().padStart(2, '0') },
                            minuteItemText = { it.toString().padStart(2, '0') },
                            periodItemText = { getTimePeriodContentDescription(it) }
                        )
                    )
                }
            }

            SelectedValueCard(
                icon = FeatherIcons.Clock,
                label = "WheelPickerGroup (side-by-side)",
                value = "${customMinutes.toString().padStart(2, '0')}:${customSeconds.toString().padStart(2, '0')}",
                supportingText = "Shared selection band with separator"
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    WheelPickerGroup(
                        style = pickerStyle,
                        spacing = 8.dp
                    ) {
                        WheelPicker(
                            items = (0..59).toList(),
                            selectedItem = customMinutes,
                            onSelectedItemChange = { customMinutes = it },
                            modifier = Modifier.weight(1f),
                            format = PickerDefaults.itemFormat(
                                itemText = { it.toString().padStart(2, '0') }
                            )
                        )
                        Text(
                            text = ":",
                            style = pickerStyle.textStyles.selectedTextStyle,
                            color = pickerStyle.colors.selectedTextColor
                        )
                        WheelPicker(
                            items = (0..59).toList(),
                            selectedItem = customSeconds,
                            onSelectedItemChange = { customSeconds = it },
                            modifier = Modifier.weight(1f),
                            format = PickerDefaults.itemFormat(
                                itemText = { it.toString().padStart(2, '0') }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PreviewStylePresetsSampleScreen() {
    StylePresetsSampleScreen()
}
