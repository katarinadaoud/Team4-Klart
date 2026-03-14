package no.uio.ifi.in2000.team4.ui.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.pow

// https://github.com/android/nowinandroid/blob/main/core/common/src/main/kotlin/com/google/samples/apps/nowinandroid/core/common/result/Result.kt
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}

// https://github.com/TanStack/query/blob/main/packages/query-core/src/retryer.ts#L48
fun retryDelay(failureCount: Int): Long {
    return (1000.0 * 2.0.pow(failureCount.toDouble())).coerceAtMost(30000.0).toLong()
}

suspend fun <T> withRetry(retry: Int = 3, function: suspend () -> T): Result<T> {
    var exception: Exception? = null

    repeat(retry) { failureCount ->
        try {
            return Result.Success(function())
        } catch (e: Exception) {
            currentCoroutineContext().ensureActive()
            exception = e
        }

        if (failureCount < (retry - 1)) delay(retryDelay(failureCount))
    }

    return Result.Error(exception!!)
}

class Query<T> (
    private val function: suspend () -> T,
    private val scope: CoroutineScope
    ) {
    private val _isFetching: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isFetching: StateFlow<Boolean> = _isFetching.asStateFlow()

    private val _state: MutableStateFlow<Result<T>> = MutableStateFlow(Result.Loading)
    val state: StateFlow<Result<T>> = _state.asStateFlow()

    private fun fetch() {
        if(isFetching.value) return

        scope.launch {
            _isFetching.value = true

            _state.value = withRetry {
                function()
            }

            _isFetching.value = false
        }
    }

    fun refetch() {
        fetch()
    }

    init {
        fetch()
    }
}