package io.github.kezlab.compose.pickers.sample.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object WheelPicker : Screen("wheel_picker")
    object DateTimePicker : Screen("date_time_picker")
    object Integrated : Screen("integrated")
    object TimePicker : Screen("time_picker")
    object DurationPicker : Screen("duration_picker")
    object QuantityUnitPicker : Screen("quantity_unit_picker")
    object YearMonthPicker : Screen("year_month_picker")
    object DatePicker : Screen("date_picker")
    object DateRangePicker : Screen("date_range_picker")
    object BottomSheet : Screen("bottom_sheet")
    object StylePresets : Screen("style_presets")
    object BackgroundStyle : Screen("background_style")
}
