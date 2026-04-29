package no.uio.ifi.in2000.team4.ui.components.widgets

import no.uio.ifi.in2000.team4.ui.components.widgets.CompactDayForecastWidget.CompactDayForecastWidget


object WidgetRegistry {
    private val widgets: List<Widget> = listOf(
        FixedWidget(),
        DayForecastWidget(),
        CompactDayForecastWidget(),
        TextForecastWidget(),
        LongTermForecastWidget(),
        SunUpAndDownWidget(),
        AlertsWidget()
    )

    fun getAll(): List<Widget> {
        return widgets
    }
}