package no.uio.ifi.in2000.team4.ui.components.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RenderWidgets(
    modifier: Modifier = Modifier,
    widgets: List<Widget<*>>,
    viewModels: List<BaseWidgetViewModel>,
) {
    // TODO: Have a helper function for screens that creates the
    //       the ViewModels and zips them to make this harder to
    //       mess up.

    // Unchecked cast is safe here because widgets and viewModels are
    // in the same order. Kotlin's type system prevents expressing
    // this relation clearly.
    widgets.zip(viewModels).forEach { (widget, vm) ->
        @Suppress("UNCHECKED_CAST")
        (widget as Widget<BaseWidgetViewModel>).Content(
            modifier = modifier,
            viewModel = vm
        )
    }
}