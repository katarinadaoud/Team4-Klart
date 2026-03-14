package no.uio.ifi.in2000.team4.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import no.uio.ifi.in2000.team4.ui.data.Query
import no.uio.ifi.in2000.team4.ui.data.repository.TestRepository

class HomeScreenViewModel : ViewModel() {
    private val testRepository = TestRepository()

    val data = Query({ testRepository.getData() }, viewModelScope)

    fun refresh() {
        data.refetch()
    }
}