package io.github.kezlab.compose.pickers.sample.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.Clock
import io.github.kezlab.compose.pickers.PickerDefaults
import io.github.kezlab.compose.pickers.datetime.DateTimePicker
import io.github.kezlab.compose.pickers.datetime.rememberDateTimePickerState
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

@Composable
internal fun DateTimePickerSampleScreen(
    onBackPressed: () -> Unit
) {
    val items = remember {
        PickerDefaults.dateTimePickerItems(
            yearItems = listOf(2026),
            minuteItems = listOf(0, 30),
            minDateTime = LocalDateTime(2026, 2, 28, 23, 0),
            maxDateTime = LocalDateTime(2026, 3, 1, 1, 30)
        )
    }
    val initialDateTime = remember { LocalDateTime(2026, 2, 28, 23, 30) }
    val state = rememberDateTimePickerState(
        items = items,
        initialDateTime = initialDateTime
    )
    var userCallbackCount by rememberSaveable { mutableIntStateOf(0) }
    var lastUserSelection by rememberSaveable { mutableStateOf("No user change") }

    Scaffold(
        topBar = {
            SampleTopAppBar(
                title = "DateTimePicker Sample",
                onBackPressed = onBackPressed
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SelectedValueCard(
                icon = FeatherIcons.Clock,
                label = "Selected date-time",
                value = state.selectedDateTime.toDisplayText(),
                supportingText = "User callbacks: $userCallbackCount · Last: $lastUserSelection"
            )

            Spacer(modifier = Modifier.height(16.dp))

            SampleActionRow {
                Button(
                    onClick = {
                        state.selectDateTime(
                            dateTime = LocalDateTime(2026, 3, 1, 0, 30),
                            items = items
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Set Mar 1, 00:30 programmatically")
                }
                OutlinedButton(
                    onClick = {
                        state.selectDateTime(
                            dateTime = initialDateTime,
                            items = items
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset Feb 28, 23:30")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Constrained 30-minute slots crossing midnight (2026-02-28 23:00 through " +
                        "2026-03-01 01:30). Changing February to March updates day, hour, and " +
                        "minute together in one atomic commit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            PickerPanel {
                DateTimePicker(
                    state = state,
                    items = items,
                    onSelectedDateTimeChange = { dateTime ->
                        lastUserSelection = dateTime.toDisplayText()
                        userCallbackCount += 1
                    },
                    format = PickerDefaults.dateTimePickerFormat(
                        monthItemText = { it.twoDigits() },
                        dayItemText = { it.twoDigits() },
                        hourItemText = { it.twoDigits() },
                        minuteItemText = { it.twoDigits() }
                    ),
                    style = PickerDefaults.style(visibleItemsCount = 3)
                )
            }
        }
    }
}

private fun LocalDateTime.toDisplayText(): String =
    "$year-${month.number.twoDigits()}-${day.twoDigits()} " +
            "${hour.twoDigits()}:${minute.twoDigits()}"

private fun Int.twoDigits(): String = toString().padStart(length = 2, padChar = '0')
