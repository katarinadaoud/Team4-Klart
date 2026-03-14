package no.uio.ifi.in2000.team4.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team4.ui.data.Result
import no.uio.ifi.in2000.team4.ui.data.withRetry
import no.uio.ifi.in2000.team4.ui.data.repository.Data
import no.uio.ifi.in2000.team4.ui.data.repository.TestRepository

class HomeScreenViewModel : ViewModel() {
    private val testRepository = TestRepository()

    private val _data = MutableStateFlow<Result<Data>>(Result.Loading)
    val data: StateFlow<Result<Data>> = _data.asStateFlow()

    fun getData() {
        viewModelScope.launch {
            _data.value = withRetry { testRepository.getData() }
        }
    }

    init {
        getData()
    }
}