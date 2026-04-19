package no.uio.ifi.in2000.team4.ui.components.widgets


object WidgetRegistry {
    private val widgets: List<Widget> = listOf(
        FixedWidget(),
        DayForecastWidget(),
        TextForecastWidget(),
        LongTermForecastWidget(),
        SunUpAndDownWidget(),
        AlertsWidget()
    )

    fun getAll(): List<Widget> {
        return widgets
    }
}